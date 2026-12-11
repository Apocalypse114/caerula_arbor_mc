package net.apocalypse.careunite.client.boss_bgm;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class BossBGM extends AbstractTickableSoundInstance {

    private final LivingEntity boss;
    public BossBGM(SoundEvent soundEvent, SoundSource soundSource, RandomSource randomSource, LivingEntity boss) {
        super(soundEvent, soundSource, randomSource);
        this.boss = boss;
        this.looping = true;
    }

    @Override
    public void tick() {
        if (boss == null || boss.isDeadOrDying() || boss.isRemoved()){
            this.stop();
        }
    }
}
