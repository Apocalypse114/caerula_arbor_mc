package net.apocalypse.careunite.client.boss_bgm;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;

public class BossBgmHandler {
    public static void startBossBgm(LivingEntity living, BossWithBGM boss){
        if (living.level().isClientSide())
            DistExecutor.unsafeRunForDist(
                    () -> () -> ClientBgmHandler.startBossBgm(living, boss, living.getRandom()),
                    () -> () -> 0
            );
    }

    public static void fastBossBgmTick(LivingEntity entity, BossWithBGM boss){
        if (entity.tickCount == 1){
            startBossBgm(entity, boss);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class ClientBgmHandler{
        public static int startBossBgm( LivingEntity living, BossWithBGM boss, RandomSource source){
            BossBGM bgm = new BossBGM(boss.getBgm(), SoundSource.MUSIC, source, living);
            Minecraft.getInstance().getSoundManager().stop();
            Minecraft.getInstance().getSoundManager().play(bgm);
            return 0;
        }
    }
}
