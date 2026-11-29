package net.apocalypse.careunite.item;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.PlayerEvolution;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.network.CaerulaArborModVariables.PlayerVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

abstract class GeneSampleItem extends Item {
	protected GeneSampleItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
		InteractionResultHolder<ItemStack> result = super.use(world, player, hand);
		Vec3 position = player.position();
		ItemStack stack = result.getObject();
		boolean creative = false;
		if (player instanceof ServerPlayer serverPlayer) {
			creative = serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
		} else if (player.level().isClientSide()) {
			creative = ClientMode.isCreative(player);
		}
		int xp = 0, quantity = 0, quality = 0;
		if (stack.getItem() == CaerulaArborModItems.GENE_SAMPLE_NORMAL.get()) {
			xp = 1;
			quantity = 1;
		} else if (stack.getItem() == CaerulaArborModItems.GENE_SAMPLE_UPGRADED.get()) {
			xp = 2;
			quantity = 4;
		} else if (stack.getItem() == CaerulaArborModItems.GENE_SAMPLE_SUPERB.get()) {
			xp = 3;
			quality = 1;
		}
		if (xp > 0) {
			boolean consumed = true;
			if (PlayerEvolution.isComplete(player)) {
				player.giveExperienceLevels((int) Math.round(xp * 0.5));
			} else if (player.experienceLevel >= xp || creative) {
				double newQuantity = player.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(PlayerVariables::new).reserve_quantity + quantity;
				player.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(data -> {
					data.reserve_quantity = newQuantity;
					data.syncPlayerVariables(player);
				});
				double newQuality = player.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(PlayerVariables::new).reserve_quality + quality;
				player.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(data -> {
					data.reserve_quality = newQuality;
					data.syncPlayerVariables(player);
				});
				if (!creative) {
					player.giveExperienceLevels(-xp);
				}
			} else {
				consumed = false;
				if (!player.level().isClientSide()) {
					player.displayClientMessage(Component.literal(Component.translatable("item." + CaerulaArborMod.MODID + ".gene_sample.no_exp").getString()), true);
				}
			}
			if (consumed) {
				SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.experience_orb.pickup"));
				if (world.isClientSide()) {
					world.playLocalSound(position.x, position.y, position.z, sound, SoundSource.PLAYERS, 2, 1, false);
				} else {
					world.playSound(null, BlockPos.containing(position.x, position.y, position.z), sound, SoundSource.PLAYERS, 2, 1);
				}
				stack.shrink(1);
			}
		}
		return result;
	}

	private static final class ClientMode {
		static boolean isCreative(Player player) {
			PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(player.getGameProfile().getId());
			return info != null && info.getGameMode() == GameType.CREATIVE;
		}
	}
}
