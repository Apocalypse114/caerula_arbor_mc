package net.apocalypse.careunite.core;

import net.apocalypse.careunite.core.CaerulaUtil.Rejections;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public final class PlayerRejections {
    private static final Rejections[] TYPES = Rejections.values();
    private static final int FULL_MASK = (1 << TYPES.length) - 1;

    private PlayerRejections() {
    }

    private static double state(Entity entity) {
        double value = 0;
        if (entity != null) {
            value = entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY)
                    .map(data -> data.disoclusion).orElse(0.0);
        }
        return value;
    }

    // 保留旧存档的 -1 语义：总状态非零，但不会激活任一具体排异。
    public static boolean hasState(Entity entity) {
        return state(entity) != 0;
    }

    public static boolean hasActive(Entity entity) {
        return state(entity) > 0;
    }

    public static boolean belowFullMask(Entity entity) {
        return state(entity) < FULL_MASK;
    }

    public static boolean has(Entity entity, Rejections type) {
        double value = state(entity);
        return value >= 0 && ((int) value & (1 << type.index())) != 0;
    }

    private static void write(Entity entity, double value) {
        if (entity != null) {
            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY).ifPresent(data -> {
                data.disoclusion = value;
                data.syncPlayerVariables(entity);
            });
        }
    }

    public static void clear(Entity entity) {
        write(entity, 0);
    }

    public static void suppress(Entity entity) {
        write(entity, -1);
    }

    public static void set(Entity entity, Rejections type, boolean enabled) {
        double value = state(entity);
        int bit = 1 << type.index();
        if (value >= 0) {
            if (enabled) {
                write(entity, (int) value | bit);
            } else if (((int) value & bit) != 0) {
                write(entity, value - bit);
            }
        }
    }

    public static void setRandom(Entity entity, boolean enabled) {
        if (entity != null) {
            List<Rejections> candidates = new ArrayList<>(TYPES.length);
            for (Rejections type : TYPES) {
                if (has(entity, type) != enabled) {
                    candidates.add(type);
                }
            }
            if (!candidates.isEmpty()) {
                int index = Mth.nextInt(entity.level().getRandom(), 0, candidates.size() - 1);
                set(entity, candidates.get(index), enabled);
            }
        }
    }
}
