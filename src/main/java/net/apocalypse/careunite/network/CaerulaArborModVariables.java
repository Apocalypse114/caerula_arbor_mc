package net.apocalypse.careunite.network;

import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.client.Minecraft;

import net.apocalypse.careunite.CaerulaArborMod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class CaerulaArborModVariables {
	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		CaerulaArborMod.addNetworkMessage(SavedDataSyncMessage.class, SavedDataSyncMessage::buffer, SavedDataSyncMessage::new, SavedDataSyncMessage::handler);
		CaerulaArborMod.addNetworkMessage(PlayerVariablesSyncMessage.class, PlayerVariablesSyncMessage::buffer, PlayerVariablesSyncMessage::new, PlayerVariablesSyncMessage::handler);
	}

	@SubscribeEvent
	public static void init(RegisterCapabilitiesEvent event) {
		event.register(PlayerVariables.class);
	}

	@Mod.EventBusSubscriber
	public static class EventBusVariableHandlers {
		@SubscribeEvent
		public static void onPlayerLoggedInSyncPlayerVariables(PlayerEvent.PlayerLoggedInEvent event) {
			if (!event.getEntity().level().isClientSide())
				((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables())).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void onPlayerRespawnedSyncPlayerVariables(PlayerEvent.PlayerRespawnEvent event) {
			if (!event.getEntity().level().isClientSide())
				((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables())).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void onPlayerChangedDimensionSyncPlayerVariables(PlayerEvent.PlayerChangedDimensionEvent event) {
			if (!event.getEntity().level().isClientSide())
				((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables())).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void clonePlayer(PlayerEvent.Clone event) {
			event.getOriginal().revive();
			PlayerVariables original = ((PlayerVariables) event.getOriginal().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables()));
			PlayerVariables clone = ((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables()));
			clone.player_light = original.player_light;
			clone.disoclusion = original.disoclusion;
			clone.show_stats = original.show_stats;
			clone.player_oceanization = original.player_oceanization;
			clone.plauyer_balance = original.plauyer_balance;
			clone.can_player_evo = original.can_player_evo;
			clone.reserve_quantity = original.reserve_quantity;
			clone.reserve_quality = original.reserve_quality;
			clone.PEVO_NEXUS_no_rejection = original.PEVO_NEXUS_no_rejection;
			clone.PEVO_NEXUS_reg_sanity = original.PEVO_NEXUS_reg_sanity;
			clone.PEVO_NODE_add_def = original.PEVO_NODE_add_def;
			clone.PEVO_NODE_add_resis = original.PEVO_NODE_add_resis;
			clone.PEVO_NODE_add_speed = original.PEVO_NODE_add_speed;
			clone.PEVO_NODE_add_sanity = original.PEVO_NODE_add_sanity;
			clone.PEVO_NEXUS_reg_lights = original.PEVO_NEXUS_reg_lights;
			clone.PEVO_NODE_add_damage = original.PEVO_NODE_add_damage;
			clone.PEVO_NODE_less_damage = original.PEVO_NODE_less_damage;
			clone.PEVO_NODE_living_barrier = original.PEVO_NODE_living_barrier;
			clone.PEVO_NODE_add_miss = original.PEVO_NODE_add_miss;
			clone.PEVO_NEXUS_perc_damage = original.PEVO_NEXUS_perc_damage;
			clone.PEVO_NODE_real_damage = original.PEVO_NODE_real_damage;
			clone.PEVO_NODE_heal_damage = original.PEVO_NODE_heal_damage;
			clone.PEVO_NODE_worse_break = original.PEVO_NODE_worse_break;
			clone.PEVO_NEXUS_expo_shield = original.PEVO_NEXUS_expo_shield;
			clone.PEVO_NODE_eunectes = original.PEVO_NODE_eunectes;
			clone.PEVO_NODE_less_armor = original.PEVO_NODE_less_armor;
			clone.ECHO_EXPLORE = original.ECHO_EXPLORE;
			clone.ECHO_FIGHT = original.ECHO_FIGHT;
			clone.ECHO_ADAPT = original.ECHO_ADAPT;
			clone.ECHO_VISSIS = original.ECHO_VISSIS;
			clone.ECHO_FEED = original.ECHO_FEED;
			clone.ECHO_CROWD = original.ECHO_CROWD;
			clone.ECHO_SPINDLING = original.ECHO_SPINDLING;
			clone.ECHO_REMOULD = original.ECHO_REMOULD;
			clone.reward_limit = original.reward_limit;
			if (!event.isWasDeath()) {
				clone.damage_count = original.damage_count;
			}
		}

		@SubscribeEvent
		public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
			if (!event.getEntity().level().isClientSide()) {
				SavedData mapdata = MapVariables.get(event.getEntity().level());
				SavedData worlddata = WorldVariables.get(event.getEntity().level());
				if (mapdata != null)
					CaerulaArborMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) event.getEntity()), new SavedDataSyncMessage(0, mapdata));
				if (worlddata != null)
					CaerulaArborMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) event.getEntity()), new SavedDataSyncMessage(1, worlddata));
			}
		}

		@SubscribeEvent
		public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
			if (!event.getEntity().level().isClientSide()) {
				SavedData worlddata = WorldVariables.get(event.getEntity().level());
				if (worlddata != null)
					CaerulaArborMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) event.getEntity()), new SavedDataSyncMessage(1, worlddata));
			}
		}
	}

	public static class WorldVariables extends SavedData {
		public static final String DATA_NAME = "caerula_arbor_reunite_worldvars";

		public static WorldVariables load(CompoundTag tag) {
			WorldVariables data = new WorldVariables();
			data.read(tag);
			return data;
		}

		public void read(CompoundTag nbt) {
		}

		@Override
		public CompoundTag save(CompoundTag nbt) {
			return nbt;
		}

		public void syncData(LevelAccessor world) {
			this.setDirty();
			if (world instanceof Level level && !level.isClientSide())
				CaerulaArborMod.PACKET_HANDLER.send(PacketDistributor.DIMENSION.with(level::dimension), new SavedDataSyncMessage(1, this));
		}

		static WorldVariables clientSide = new WorldVariables();

		public static WorldVariables get(LevelAccessor world) {
			if (world instanceof ServerLevel level) {
				return level.getDataStorage().computeIfAbsent(e -> WorldVariables.load(e), WorldVariables::new, DATA_NAME);
			} else {
				return clientSide;
			}
		}
	}

	public static class MapVariables extends SavedData {
		public static final String DATA_NAME = "caerula_arbor_reunite_mapvars";
		public double evo_point_grow = 0;
		public double evo_point_subsisting = 0;
		public double evo_point_breed = 0;
		public double evo_point_migration = 0;
		public double strategy_grow = 0;
		public double strategy_subsisting = 0;
		public double strategy_breed = 0.0;
		public double strategy_migration = 0;
		public double strategy_silence = 0;
		public double evo_point_silence = 0;
		public boolean silence_enabled = false;
		public double endspeaker_abolities = 0;
		public boolean endspeakerSummon = true;
		public double incandescentAnimaUseTick = 0;
		public double evo_point_sublimation = 0;
		public boolean if_sublimation = false;
		public double strategy_sublimation = 0;
		public double traderSpawnRate = 0.01;
		public boolean traderSpawnGapCheck = true;

		public static MapVariables load(CompoundTag tag) {
			MapVariables data = new MapVariables();
			data.read(tag);
			return data;
		}

		public void read(CompoundTag nbt) {
			evo_point_grow = nbt.getDouble("evo_point_grow");
			evo_point_subsisting = nbt.getDouble("evo_point_subsisting");
			evo_point_breed = nbt.getDouble("evo_point_breed");
			evo_point_migration = nbt.getDouble("evo_point_migration");
			strategy_grow = nbt.getDouble("strategy_grow");
			strategy_subsisting = nbt.getDouble("strategy_subsisting");
			strategy_breed = nbt.getDouble("strategy_breed");
			strategy_migration = nbt.getDouble("strategy_migration");
			strategy_silence = nbt.getDouble("strategy_silence");
			evo_point_silence = nbt.getDouble("evo_point_silence");
			silence_enabled = nbt.getBoolean("silence_enabled");
			endspeaker_abolities = nbt.getDouble("endspeaker_abolities");
			endspeakerSummon = nbt.getBoolean("endspeakerSummon");
			incandescentAnimaUseTick = nbt.getDouble("incandescentAnimaUseTick");
			evo_point_sublimation = nbt.getDouble("evo_point_sublimation");
			if_sublimation = nbt.getBoolean("if_sublimation");
			strategy_sublimation = nbt.getDouble("strategy_sublimation");
			traderSpawnRate = nbt.getDouble("traderSpawnRate");
			traderSpawnGapCheck = nbt.getBoolean("traderSpawnGapCheck");
		}

		@Override
		public CompoundTag save(CompoundTag nbt) {
			nbt.putDouble("evo_point_grow", evo_point_grow);
			nbt.putDouble("evo_point_subsisting", evo_point_subsisting);
			nbt.putDouble("evo_point_breed", evo_point_breed);
			nbt.putDouble("evo_point_migration", evo_point_migration);
			nbt.putDouble("strategy_grow", strategy_grow);
			nbt.putDouble("strategy_subsisting", strategy_subsisting);
			nbt.putDouble("strategy_breed", strategy_breed);
			nbt.putDouble("strategy_migration", strategy_migration);
			nbt.putDouble("strategy_silence", strategy_silence);
			nbt.putDouble("evo_point_silence", evo_point_silence);
			nbt.putBoolean("silence_enabled", silence_enabled);
			nbt.putDouble("endspeaker_abolities", endspeaker_abolities);
			nbt.putBoolean("endspeakerSummon", endspeakerSummon);
			nbt.putDouble("incandescentAnimaUseTick", incandescentAnimaUseTick);
			nbt.putDouble("evo_point_sublimation", evo_point_sublimation);
			nbt.putBoolean("if_sublimation", if_sublimation);
			nbt.putDouble("strategy_sublimation", strategy_sublimation);
			nbt.putDouble("traderSpawnRate", traderSpawnRate);
			nbt.putBoolean("traderSpawnGapCheck", traderSpawnGapCheck);
			return nbt;
		}

		public void syncData(LevelAccessor world) {
			this.setDirty();
			if (world instanceof Level && !world.isClientSide())
				CaerulaArborMod.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new SavedDataSyncMessage(0, this));
		}

		static MapVariables clientSide = new MapVariables();

		public static MapVariables get(LevelAccessor world) {
			if (world instanceof ServerLevelAccessor serverLevelAcc) {
				return serverLevelAcc.getLevel().getServer().getLevel(Level.OVERWORLD).getDataStorage().computeIfAbsent(e -> MapVariables.load(e), MapVariables::new, DATA_NAME);
			} else {
				return clientSide;
			}
		}
	}

	public static class SavedDataSyncMessage {
		private final int type;
		private SavedData data;

		public SavedDataSyncMessage(FriendlyByteBuf buffer) {
			this.type = buffer.readInt();
			CompoundTag nbt = buffer.readNbt();
			if (nbt != null) {
				this.data = this.type == 0 ? new MapVariables() : new WorldVariables();
				if (this.data instanceof MapVariables mapVariables)
					mapVariables.read(nbt);
				else if (this.data instanceof WorldVariables worldVariables)
					worldVariables.read(nbt);
			}
		}

		public SavedDataSyncMessage(int type, SavedData data) {
			this.type = type;
			this.data = data;
		}

		public static void buffer(SavedDataSyncMessage message, FriendlyByteBuf buffer) {
			buffer.writeInt(message.type);
			if (message.data != null)
				buffer.writeNbt(message.data.save(new CompoundTag()));
		}

		public static void handler(SavedDataSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			context.enqueueWork(() -> {
				if (!context.getDirection().getReceptionSide().isServer() && message.data != null) {
					if (message.type == 0)
						MapVariables.clientSide = (MapVariables) message.data;
					else
						WorldVariables.clientSide = (WorldVariables) message.data;
				}
			});
			context.setPacketHandled(true);
		}
	}

	public static final Capability<PlayerVariables> PLAYER_VARIABLES_CAPABILITY = CapabilityManager.get(new CapabilityToken<PlayerVariables>() {
	});

	@Mod.EventBusSubscriber
	private static class PlayerVariablesProvider implements ICapabilitySerializable<Tag> {
		@SubscribeEvent
		public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
			if (event.getObject() instanceof Player && !(event.getObject() instanceof FakePlayer))
				event.addCapability(new ResourceLocation("caerula_arbor_reunite", "player_variables"), new PlayerVariablesProvider());
		}

		private final PlayerVariables playerVariables = new PlayerVariables();
		private final LazyOptional<PlayerVariables> instance = LazyOptional.of(() -> playerVariables);

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
			return cap == PLAYER_VARIABLES_CAPABILITY ? instance.cast() : LazyOptional.empty();
		}

		@Override
		public Tag serializeNBT() {
			return playerVariables.writeNBT();
		}

		@Override
		public void deserializeNBT(Tag nbt) {
			playerVariables.readNBT(nbt);
		}
	}

	public static class PlayerVariables {
		public double player_light = 100.0;
		public double disoclusion = 0;
		public boolean show_stats = true;
		public double player_oceanization = 0;
		public double plauyer_balance = 0;
		public boolean can_player_evo = false;
		public double reserve_quantity = 0;
		public double reserve_quality = 0;
		public boolean PEVO_NEXUS_no_rejection = false;
		public boolean PEVO_NEXUS_reg_sanity = false;
		public double PEVO_NODE_add_def = 0;
		public double PEVO_NODE_add_resis = 0;
		public double PEVO_NODE_add_speed = 0;
		public double PEVO_NODE_add_sanity = 0;
		public boolean PEVO_NEXUS_reg_lights = false;
		public double PEVO_NODE_add_damage = 0;
		public double PEVO_NODE_less_damage = 0;
		public double PEVO_NODE_living_barrier = 0;
		public double PEVO_NODE_add_miss = 0;
		public boolean PEVO_NEXUS_perc_damage = false;
		public double PEVO_NODE_real_damage = 0;
		public double PEVO_NODE_heal_damage = 0;
		public double PEVO_NODE_worse_break = 0;
		public boolean PEVO_NEXUS_expo_shield = false;
		public double PEVO_NODE_eunectes = 0;
		public double PEVO_NODE_less_armor = 0;
		public double ECHO_EXPLORE = 0;
		public double ECHO_FIGHT = 0;
		public double ECHO_ADAPT = 0;
		public double ECHO_VISSIS = 0;
		public double ECHO_FEED = 0;
		public double ECHO_CROWD = 0;
		public double ECHO_SPINDLING = 0;
		public double ECHO_REMOULD = 0;
		public double damage_count = 0;
		public double reward_limit = 0;

		public void syncPlayerVariables(Entity entity) {
			if (entity instanceof ServerPlayer serverPlayer)
				CaerulaArborMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new PlayerVariablesSyncMessage(this));
		}

		public Tag writeNBT() {
			CompoundTag nbt = new CompoundTag();
			nbt.putDouble("player_light", player_light);
			nbt.putDouble("disoclusion", disoclusion);
			nbt.putBoolean("show_stats", show_stats);
			nbt.putDouble("player_oceanization", player_oceanization);
			nbt.putDouble("plauyer_balance", plauyer_balance);
			nbt.putBoolean("can_player_evo", can_player_evo);
			nbt.putDouble("reserve_quantity", reserve_quantity);
			nbt.putDouble("reserve_quality", reserve_quality);
			nbt.putBoolean("PEVO_NEXUS_no_rejection", PEVO_NEXUS_no_rejection);
			nbt.putBoolean("PEVO_NEXUS_reg_sanity", PEVO_NEXUS_reg_sanity);
			nbt.putDouble("PEVO_NODE_add_def", PEVO_NODE_add_def);
			nbt.putDouble("PEVO_NODE_add_resis", PEVO_NODE_add_resis);
			nbt.putDouble("PEVO_NODE_add_speed", PEVO_NODE_add_speed);
			nbt.putDouble("PEVO_NODE_add_sanity", PEVO_NODE_add_sanity);
			nbt.putBoolean("PEVO_NEXUS_reg_lights", PEVO_NEXUS_reg_lights);
			nbt.putDouble("PEVO_NODE_add_damage", PEVO_NODE_add_damage);
			nbt.putDouble("PEVO_NODE_less_damage", PEVO_NODE_less_damage);
			nbt.putDouble("PEVO_NODE_living_barrier", PEVO_NODE_living_barrier);
			nbt.putDouble("PEVO_NODE_add_miss", PEVO_NODE_add_miss);
			nbt.putBoolean("PEVO_NEXUS_perc_damage", PEVO_NEXUS_perc_damage);
			nbt.putDouble("PEVO_NODE_real_damage", PEVO_NODE_real_damage);
			nbt.putDouble("PEVO_NODE_heal_damage", PEVO_NODE_heal_damage);
			nbt.putDouble("PEVO_NODE_worse_break", PEVO_NODE_worse_break);
			nbt.putBoolean("PEVO_NEXUS_expo_shield", PEVO_NEXUS_expo_shield);
			nbt.putDouble("PEVO_NODE_eunectes", PEVO_NODE_eunectes);
			nbt.putDouble("PEVO_NODE_less_armor", PEVO_NODE_less_armor);
			nbt.putDouble("ECHO_EXPLORE", ECHO_EXPLORE);
			nbt.putDouble("ECHO_FIGHT", ECHO_FIGHT);
			nbt.putDouble("ECHO_ADAPT", ECHO_ADAPT);
			nbt.putDouble("ECHO_VISSIS", ECHO_VISSIS);
			nbt.putDouble("ECHO_FEED", ECHO_FEED);
			nbt.putDouble("ECHO_CROWD", ECHO_CROWD);
			nbt.putDouble("ECHO_SPINDLING", ECHO_SPINDLING);
			nbt.putDouble("ECHO_REMOULD", ECHO_REMOULD);
			nbt.putDouble("damage_count", damage_count);
			nbt.putDouble("reward_limit", reward_limit);
			return nbt;
		}

		public void readNBT(Tag tag) {
			CompoundTag nbt = (CompoundTag) tag;
			player_light = nbt.getDouble("player_light");
			disoclusion = nbt.getDouble("disoclusion");
			show_stats = nbt.getBoolean("show_stats");
			player_oceanization = nbt.getDouble("player_oceanization");
			plauyer_balance = nbt.getDouble("plauyer_balance");
			can_player_evo = nbt.getBoolean("can_player_evo");
			reserve_quantity = nbt.getDouble("reserve_quantity");
			reserve_quality = nbt.getDouble("reserve_quality");
			PEVO_NEXUS_no_rejection = nbt.getBoolean("PEVO_NEXUS_no_rejection");
			PEVO_NEXUS_reg_sanity = nbt.getBoolean("PEVO_NEXUS_reg_sanity");
			PEVO_NODE_add_def = nbt.getDouble("PEVO_NODE_add_def");
			PEVO_NODE_add_resis = nbt.getDouble("PEVO_NODE_add_resis");
			PEVO_NODE_add_speed = nbt.getDouble("PEVO_NODE_add_speed");
			PEVO_NODE_add_sanity = nbt.getDouble("PEVO_NODE_add_sanity");
			PEVO_NEXUS_reg_lights = nbt.getBoolean("PEVO_NEXUS_reg_lights");
			PEVO_NODE_add_damage = nbt.getDouble("PEVO_NODE_add_damage");
			PEVO_NODE_less_damage = nbt.getDouble("PEVO_NODE_less_damage");
			PEVO_NODE_living_barrier = nbt.getDouble("PEVO_NODE_living_barrier");
			PEVO_NODE_add_miss = nbt.getDouble("PEVO_NODE_add_miss");
			PEVO_NEXUS_perc_damage = nbt.getBoolean("PEVO_NEXUS_perc_damage");
			PEVO_NODE_real_damage = nbt.getDouble("PEVO_NODE_real_damage");
			PEVO_NODE_heal_damage = nbt.getDouble("PEVO_NODE_heal_damage");
			PEVO_NODE_worse_break = nbt.getDouble("PEVO_NODE_worse_break");
			PEVO_NEXUS_expo_shield = nbt.getBoolean("PEVO_NEXUS_expo_shield");
			PEVO_NODE_eunectes = nbt.getDouble("PEVO_NODE_eunectes");
			PEVO_NODE_less_armor = nbt.getDouble("PEVO_NODE_less_armor");
			ECHO_EXPLORE = nbt.getDouble("ECHO_EXPLORE");
			ECHO_FIGHT = nbt.getDouble("ECHO_FIGHT");
			ECHO_ADAPT = nbt.getDouble("ECHO_ADAPT");
			ECHO_VISSIS = nbt.getDouble("ECHO_VISSIS");
			ECHO_FEED = nbt.getDouble("ECHO_FEED");
			ECHO_CROWD = nbt.getDouble("ECHO_CROWD");
			ECHO_SPINDLING = nbt.getDouble("ECHO_SPINDLING");
			ECHO_REMOULD = nbt.getDouble("ECHO_REMOULD");
			damage_count = nbt.getDouble("damage_count");
			reward_limit = nbt.getDouble("reward_limit");
		}
	}

	public static class PlayerVariablesSyncMessage {
		private final PlayerVariables data;

		public PlayerVariablesSyncMessage(FriendlyByteBuf buffer) {
			this.data = new PlayerVariables();
			this.data.readNBT(buffer.readNbt());
		}

		public PlayerVariablesSyncMessage(PlayerVariables data) {
			this.data = data;
		}

		public static void buffer(PlayerVariablesSyncMessage message, FriendlyByteBuf buffer) {
			buffer.writeNbt((CompoundTag) message.data.writeNBT());
		}

		public static void handler(PlayerVariablesSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			context.enqueueWork(() -> {
				if (!context.getDirection().getReceptionSide().isServer()) {
					PlayerVariables variables = ((PlayerVariables) Minecraft.getInstance().player.getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables()));
					variables.player_light = message.data.player_light;
					variables.disoclusion = message.data.disoclusion;
					variables.show_stats = message.data.show_stats;
					variables.player_oceanization = message.data.player_oceanization;
					variables.plauyer_balance = message.data.plauyer_balance;
					variables.can_player_evo = message.data.can_player_evo;
					variables.reserve_quantity = message.data.reserve_quantity;
					variables.reserve_quality = message.data.reserve_quality;
					variables.PEVO_NEXUS_no_rejection = message.data.PEVO_NEXUS_no_rejection;
					variables.PEVO_NEXUS_reg_sanity = message.data.PEVO_NEXUS_reg_sanity;
					variables.PEVO_NODE_add_def = message.data.PEVO_NODE_add_def;
					variables.PEVO_NODE_add_resis = message.data.PEVO_NODE_add_resis;
					variables.PEVO_NODE_add_speed = message.data.PEVO_NODE_add_speed;
					variables.PEVO_NODE_add_sanity = message.data.PEVO_NODE_add_sanity;
					variables.PEVO_NEXUS_reg_lights = message.data.PEVO_NEXUS_reg_lights;
					variables.PEVO_NODE_add_damage = message.data.PEVO_NODE_add_damage;
					variables.PEVO_NODE_less_damage = message.data.PEVO_NODE_less_damage;
					variables.PEVO_NODE_living_barrier = message.data.PEVO_NODE_living_barrier;
					variables.PEVO_NODE_add_miss = message.data.PEVO_NODE_add_miss;
					variables.PEVO_NEXUS_perc_damage = message.data.PEVO_NEXUS_perc_damage;
					variables.PEVO_NODE_real_damage = message.data.PEVO_NODE_real_damage;
					variables.PEVO_NODE_heal_damage = message.data.PEVO_NODE_heal_damage;
					variables.PEVO_NODE_worse_break = message.data.PEVO_NODE_worse_break;
					variables.PEVO_NEXUS_expo_shield = message.data.PEVO_NEXUS_expo_shield;
					variables.PEVO_NODE_eunectes = message.data.PEVO_NODE_eunectes;
					variables.PEVO_NODE_less_armor = message.data.PEVO_NODE_less_armor;
					variables.ECHO_EXPLORE = message.data.ECHO_EXPLORE;
					variables.ECHO_FIGHT = message.data.ECHO_FIGHT;
					variables.ECHO_ADAPT = message.data.ECHO_ADAPT;
					variables.ECHO_VISSIS = message.data.ECHO_VISSIS;
					variables.ECHO_FEED = message.data.ECHO_FEED;
					variables.ECHO_CROWD = message.data.ECHO_CROWD;
					variables.ECHO_SPINDLING = message.data.ECHO_SPINDLING;
					variables.ECHO_REMOULD = message.data.ECHO_REMOULD;
					variables.damage_count = message.data.damage_count;
					variables.reward_limit = message.data.reward_limit;
				}
			});
			context.setPacketHandled(true);
		}
	}
}
