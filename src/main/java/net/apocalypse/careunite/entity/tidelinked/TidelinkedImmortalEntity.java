package net.apocalypse.careunite.entity.tidelinked;

import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages;

public class TidelinkedImmortalEntity extends AbstractTidelinkedEntity {
	public TidelinkedImmortalEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.TIDELINKED_IMMORTAL.get(), world);
	}

	public TidelinkedImmortalEntity(EntityType<TidelinkedImmortalEntity> type, Level world) {
		super(type, world, ServerBossEvent.BossBarColor.BLUE);
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 75);
		builder = builder.add(Attributes.ARMOR, 10);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 8);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.65);
		return builder;
	}
}
