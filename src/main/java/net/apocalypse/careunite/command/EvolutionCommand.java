
package net.apocalypse.careunite.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.apocalypse.careunite.core.WorldEvolution;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;

public class EvolutionCommand {
	public static LiteralArgumentBuilder<CommandSourceStack> registerCommand() {
		return Commands.literal("evolution").requires(s -> s.hasPermission(2)).then(commonRoutes()).then(Commands.literal("special").then(Commands.literal("silence").then(Commands.literal("rise").executes(arguments -> {
			Level world = arguments.getSource().getUnsidedLevel();
			double x = arguments.getSource().getPosition().x();
			double y = arguments.getSource().getPosition().y();
			double z = arguments.getSource().getPosition().z();
			Entity entity = arguments.getSource().getEntity();
			if (entity == null && world instanceof ServerLevel _servLevel)
				entity = FakePlayerFactory.getMinecraft(_servLevel);
			Direction direction = Direction.DOWN;
			if (entity != null)
				direction = entity.getDirection();

            if (entity != null) {
                String info = "";
                double ss = 0;
                if ((CaerulaArborModVariables.MapVariables.get(world).strategy_grow >= 4 && CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting >= 4 && CaerulaArborModVariables.MapVariables.get(world).strategy_breed >= 4 && CaerulaArborModVariables.MapVariables.get(world).strategy_migration >= 4 && CaerulaArborModVariables.MapVariables.get(world).silence_enabled)) {
                    ss = Math.min(CaerulaArborModVariables.MapVariables.get(world).strategy_silence + 1, 4);
                    CaerulaArborModVariables.MapVariables.get(world).strategy_silence = ss;
                    CaerulaArborModVariables.MapVariables.get(world).syncData(world);
                    if (ss == 1) {
                        if ((LevelAccessor) world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence1")), SoundSource.NEUTRAL, 6, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence1")), SoundSource.NEUTRAL, 6, 1, false);
                            }
                        }
                        if (entity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_6").getString())), true);
                    } else if (ss == 2) {
                        if ((LevelAccessor) world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence2")), SoundSource.NEUTRAL, 6, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence2")), SoundSource.NEUTRAL, 6, 1, false);
                            }
                        }
                        if (entity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_7").getString())), true);
                    } else if (ss == 3) {
                        if ((LevelAccessor) world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence3")), SoundSource.NEUTRAL, 6, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence3")), SoundSource.NEUTRAL, 6, 1, false);
                            }
                        }
                        if (entity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_8").getString())), true);
                    } else if (ss == 4) {
                        if ((LevelAccessor) world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence4")), SoundSource.NEUTRAL, 6, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence4")), SoundSource.NEUTRAL, 6, 1, false);
                            }
                        }
                        if (entity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_9").getString())), true);
                    }
                    info = Component.translatable("command.evolution.silence").getString();
                    info = info.replace("<num>", "" + Math.round(ss));
                    final String _success = info;
                    final boolean _informAdmins = true;
                    arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                } else {
                    if (entity instanceof Player _player && !_player.level().isClientSide())
                        _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_5").getString())), true);
                }
            }
            return 0;
		})).then(Commands.literal("disable").executes(arguments -> {
			Level world = arguments.getSource().getUnsidedLevel();
			double x = arguments.getSource().getPosition().x();
			double y = arguments.getSource().getPosition().y();
			double z = arguments.getSource().getPosition().z();
			Entity entity = arguments.getSource().getEntity();
			if (entity == null && world instanceof ServerLevel _servLevel)
				entity = FakePlayerFactory.getMinecraft(_servLevel);
			Direction direction = Direction.DOWN;
			if (entity != null)
				direction = entity.getDirection();

            CaerulaArborModVariables.MapVariables.get(world).silence_enabled = false;
            CaerulaArborModVariables.MapVariables.get(world).syncData(world);
            CaerulaArborModVariables.MapVariables.get(world).strategy_silence = 0;
            CaerulaArborModVariables.MapVariables.get(world).syncData(world);
            final String _success = (Component.translatable("command.evolution.silence.ban").getString());
            final boolean _informAdmins = true;
            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
            return 0;
		})).then(Commands.argument("lvl", DoubleArgumentType.doubleArg(0, 4)).executes(arguments -> {
			Level world = arguments.getSource().getUnsidedLevel();
			double x = arguments.getSource().getPosition().x();
			double y = arguments.getSource().getPosition().y();
			double z = arguments.getSource().getPosition().z();
			Entity entity = arguments.getSource().getEntity();
			if (entity == null && world instanceof ServerLevel _servLevel)
				entity = FakePlayerFactory.getMinecraft(_servLevel);
			Direction direction = Direction.DOWN;
			if (entity != null)
				direction = entity.getDirection();

            if (entity != null) {
                String info = "";
                double ss = 0;
                if ((CaerulaArborModVariables.MapVariables.get(world).strategy_grow >= 4 && CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting >= 4 && CaerulaArborModVariables.MapVariables.get(world).strategy_breed >= 4 && CaerulaArborModVariables.MapVariables.get(world).strategy_migration >= 4 && CaerulaArborModVariables.MapVariables.get(world).silence_enabled)) {
                    ss = Math.round(DoubleArgumentType.getDouble(arguments, "lvl"));
                    CaerulaArborModVariables.MapVariables.get(world).strategy_silence = ss;
                    CaerulaArborModVariables.MapVariables.get(world).syncData(world);
                    if (ss == 1) {
                        if ((LevelAccessor) world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence1")), SoundSource.NEUTRAL, 4, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence1")), SoundSource.NEUTRAL, 4, 1, false);
                            }
                        }
                        if (entity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_6").getString())), true);
                    } else if (ss == 2) {
                        if ((LevelAccessor) world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence2")), SoundSource.NEUTRAL, 4, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence2")), SoundSource.NEUTRAL, 4, 1, false);
                            }
                        }
                        if (entity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_7").getString())), true);
                    } else if (ss == 3) {
                        if ((LevelAccessor) world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence3")), SoundSource.NEUTRAL, 6, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence3")), SoundSource.NEUTRAL, 6, 1, false);
                            }
                        }
                        if (entity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_8").getString())), true);
                    } else if (ss == 4) {
                        if ((LevelAccessor) world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence4")), SoundSource.NEUTRAL, 6, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence4")), SoundSource.NEUTRAL, 6, 1, false);
                            }
                        }
                        if (entity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_9").getString())), true);
                    }
                    info = Component.translatable("command.evolution.silence").getString();
                    info = info.replace("<num>", "" + Math.round(DoubleArgumentType.getDouble(arguments, "lvl")));
                    final String _success = info;
                    final boolean _informAdmins = true;
                    arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                } else {
                    if (entity instanceof Player _player && !_player.level().isClientSide())
                        _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.language_key.description_5").getString())), true);
                }
            }
            return 0;
		}))).then(Commands.literal("sublimation").then(Commands.literal("rise").executes(arguments -> {
			Level world = arguments.getSource().getUnsidedLevel();
			double x = arguments.getSource().getPosition().x();
			double y = arguments.getSource().getPosition().y();
			double z = arguments.getSource().getPosition().z();
			Entity entity = arguments.getSource().getEntity();
			if (entity == null && world instanceof ServerLevel _servLevel)
				entity = FakePlayerFactory.getMinecraft(_servLevel);
			Direction direction = Direction.DOWN;
			if (entity != null)
				direction = entity.getDirection();

            String info = "";
            double doneLvl = 0;
            if ((CaerulaArborModVariables.MapVariables.get(world).if_sublimation)) {
                doneLvl = Math.min(CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation + 1, 4);
                CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation = doneLvl;
                CaerulaArborModVariables.MapVariables.get(world).syncData(world);
                if (doneLvl >= 3) {
                    if ((LevelAccessor) world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sublimation_2")), SoundSource.NEUTRAL, 4, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sublimation_2")), SoundSource.NEUTRAL, 4, 1, false);
                        }
                    }
                } else if (doneLvl > 0) {
                    if ((LevelAccessor) world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sublimation_1")), SoundSource.NEUTRAL, 4, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sublimation_1")), SoundSource.NEUTRAL, 4, 1, false);
                        }
                    }
                }
                info = Component.translatable("command.evolution.sublimation").getString();
                info = info.replace("<num>", "" + Math.round(doneLvl));
final String _success = info;
final boolean _informAdmins = true;
arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
} else {
                info = Component.translatable("command.evolution.sublimation.fail").getString();
final String _success = info;
final boolean _informAdmins = true;
arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
}
            return 0;
		})).then(Commands.literal("disable").executes(arguments -> {
			Level world = arguments.getSource().getUnsidedLevel();
			double x = arguments.getSource().getPosition().x();
			double y = arguments.getSource().getPosition().y();
			double z = arguments.getSource().getPosition().z();
			Entity entity = arguments.getSource().getEntity();
			if (entity == null && world instanceof ServerLevel _servLevel)
				entity = FakePlayerFactory.getMinecraft(_servLevel);
			Direction direction = Direction.DOWN;
			if (entity != null)
				direction = entity.getDirection();

            CaerulaArborModVariables.MapVariables.get(world).if_sublimation = false;
            CaerulaArborModVariables.MapVariables.get(world).syncData(world);
            CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation = 0;
            CaerulaArborModVariables.MapVariables.get(world).syncData(world);
            final String _success = (Component.translatable("command.evolution.sublimation.ban").getString());
            final boolean _informAdmins = true;
            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
            return 0;
		})).then(Commands.argument("lvl", DoubleArgumentType.doubleArg(0, 4)).executes(arguments -> {
			Level world = arguments.getSource().getUnsidedLevel();
			double x = arguments.getSource().getPosition().x();
			double y = arguments.getSource().getPosition().y();
			double z = arguments.getSource().getPosition().z();
			Entity entity = arguments.getSource().getEntity();
			if (entity == null && world instanceof ServerLevel _servLevel)
				entity = FakePlayerFactory.getMinecraft(_servLevel);
			Direction direction = Direction.DOWN;
			if (entity != null)
				direction = entity.getDirection();

            String info = "";
            if ((CaerulaArborModVariables.MapVariables.get(world).if_sublimation)) {
                CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation = Math.round(DoubleArgumentType.getDouble(arguments, "lvl"));
                CaerulaArborModVariables.MapVariables.get(world).syncData(world);
                if (DoubleArgumentType.getDouble(arguments, "lvl") >= 3) {
                    if ((LevelAccessor) world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sublimation_2")), SoundSource.NEUTRAL, 4, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sublimation_2")), SoundSource.NEUTRAL, 4, 1, false);
                        }
                    }
                } else if (DoubleArgumentType.getDouble(arguments, "lvl") > 0) {
                    if ((LevelAccessor) world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sublimation_1")), SoundSource.NEUTRAL, 4, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sublimation_1")), SoundSource.NEUTRAL, 4, 1, false);
                        }
                    }
                }
                info = Component.translatable("command.evolution.sublimation").getString();
                info = info.replace("<num>", "" + Math.round(DoubleArgumentType.getDouble(arguments, "lvl")));
final String _success = info;
final boolean _informAdmins = true;
arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
} else {
                info = Component.translatable("command.evolution.sublimation.fail").getString();
final String _success = info;
final boolean _informAdmins = true;
arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
}
            return 0;
		}))));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> commonRoutes() {
		LiteralArgumentBuilder<CommandSourceStack> common = Commands.literal("common");
		for (WorldEvolution route : WorldEvolution.values()) {
			common.then(Commands.literal(route.id())
					.then(Commands.literal("update").executes(context -> runCommon(context, Operation.UPDATE, route)))
					.then(Commands.literal("rise").executes(context -> runCommon(context, Operation.RAISE, route)))
					.then(Commands.argument("lvl", DoubleArgumentType.doubleArg(0, 4)).executes(context -> runCommon(context, Operation.SET, route))));
		}
		return common.then(Commands.literal("all")
				.then(Commands.literal("rise").executes(context -> runCommon(context, Operation.RAISE, WorldEvolution.GROW, WorldEvolution.BREED, WorldEvolution.MIGRATION, WorldEvolution.SUBSISTING)))
				.then(Commands.argument("lvl", DoubleArgumentType.doubleArg(0, 4)).executes(context -> runCommon(context, Operation.SET, WorldEvolution.SUBSISTING, WorldEvolution.GROW, WorldEvolution.BREED, WorldEvolution.MIGRATION))));
	}

	private enum Operation { UPDATE, RAISE, SET }

	private static int runCommon(CommandContext<CommandSourceStack> context, Operation operation, WorldEvolution... routes) {
		CommandSourceStack source = context.getSource();
		Level world = source.getUnsidedLevel();
		Vec3 position = source.getPosition();
		Entity entity = source.getEntity();
		if (entity == null && world instanceof ServerLevel serverLevel) {
			entity = FakePlayerFactory.getMinecraft(serverLevel);
		}
		if (entity != null) {
			entity.getDirection();
		}
		for (WorldEvolution route : routes) {
			if (operation == Operation.UPDATE) {
				route.update(world);
			} else {
				boolean raise = operation == Operation.RAISE;
				double requested = raise ? 0 : DoubleArgumentType.getDouble(context, "lvl");
				Component result = route.changeLevel(world, position, raise ? WorldEvolution.Change.RAISE : WorldEvolution.Change.SET, requested);
				source.sendSuccess(() -> result, true);
			}
		}
		return 0;
	}
}
