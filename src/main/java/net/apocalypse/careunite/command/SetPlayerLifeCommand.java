
package net.apocalypse.careunite.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.core.EchoRewards;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.GrantRandomExistingRejectionProcedure;
import net.apocalypse.careunite.procedures.RemoveRandomOnRejectionProcedure;
import net.apocalypse.careunite.procedures.SetRejectionOffProcedure;
import net.apocalypse.careunite.procedures.SetRejectionOnProcedure;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.FakePlayerFactory;

public class SetPlayerLifeCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> registerCommand() {
        return Commands.literal("player_data").requires(s -> s.hasPermission(2))
                .then(Commands.argument("name", EntityArgument.players()).then(Commands.literal("lights").then(Commands.literal("ablaze").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            double _setval = 100;
                            entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.player_light = _setval;
                                capability.syncPlayerVariables(entityiterator);
                            });
                            info = Component.translatable("command.set_light").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            info = info.replace("<num>", "100");
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("flicker").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            double _setval = 80;
                            entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.player_light = _setval;
                                capability.syncPlayerVariables(entityiterator);
                            });
                            info = Component.translatable("command.set_light").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            info = info.replace("<num>", "80");
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("dim").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            double _setval = 40;
                            entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.player_light = _setval;
                                capability.syncPlayerVariables(entityiterator);
                            });
                            info = Component.translatable("command.set_light").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            info = info.replace("<num>", "40");
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("tranquil").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            double _setval = 0;
                            entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.player_light = _setval;
                                capability.syncPlayerVariables(entityiterator);
                            });
                            info = Component.translatable("command.set_light").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            info = info.replace("<num>", "0");
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.argument("light", DoubleArgumentType.doubleArg(0, 100)).executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            double _setval = DoubleArgumentType.getDouble(arguments, "light");
                            entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.player_light = _setval;
                                capability.syncPlayerVariables(entityiterator);
                            });
                            info = Component.translatable("command.set_light").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            info = info.replace("<num>", "" + Math.round(DoubleArgumentType.getDouble(arguments, "light")));
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                }))).then(Commands.literal("oceanization").then(Commands.argument("state", DoubleArgumentType.doubleArg(0, 3)).executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            double _setval = DoubleArgumentType.getDouble(arguments, "state");
                            entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.player_oceanization = _setval;
                                capability.syncPlayerVariables(entityiterator);
                            });
                            info = Component.translatable("command.oceanize").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            info = info.replace("<num>", "" + Math.round(DoubleArgumentType.getDouble(arguments, "state")));
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                }))).then(Commands.literal("rejection").then(Commands.literal("clear").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            if ((entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).disoclusion != 0) {
                                double _setval = 0;
                                entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                    capability.disoclusion = _setval;
                                    capability.syncPlayerVariables(entityiterator);
                                });
                                info = Component.translatable("command.rejection.clear").getString();
                                info = info.replace("<player>", entityiterator.getDisplayName().getString());
                                final String _success = info;
                                final boolean _informAdmins = true;
                                arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                            } else {
                                info = Component.translatable("command.rejection.nope").getString();
                                info = info.replace("<player>", entityiterator.getDisplayName().getString());
                                arguments.getSource().sendFailure(Component.literal(info));
                            }
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("random").then(Commands.literal("give").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            if ((entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).disoclusion < 15) {
                                GrantRandomExistingRejectionProcedure.execute(entityiterator);
                                info = Component.translatable("command.rejection.clear.random.give").getString();
                                info = info.replace("<player>", entityiterator.getDisplayName().getString());
                                final String _success = info;
                                final boolean _informAdmins = true;
                                arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                            } else {
                                info = Component.translatable("command.rejection.full").getString();
                                info = info.replace("<player>", entityiterator.getDisplayName().getString());
                                arguments.getSource().sendFailure(Component.literal(info));
                            }
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("remove").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            if ((entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).disoclusion > 0) {
                                RemoveRandomOnRejectionProcedure.execute(entityiterator);
                                info = Component.translatable("command.rejection.clear.random.remove").getString();
                                info = info.replace("<player>", entityiterator.getDisplayName().getString());
                                final String _success = info;
                                final boolean _informAdmins = true;
                                arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                            } else {
                                info = Component.translatable("command.rejection.nope").getString();
                                info = info.replace("<player>", entityiterator.getDisplayName().getString());
                                arguments.getSource().sendFailure(Component.literal(info));
                            }
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                }))).then(Commands.literal("disconcentration").then(Commands.literal("on").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOnProcedure.execute(entityiterator, 0);
                            info = Component.translatable("command.rejection.set_disconcentration").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("off").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOffProcedure.execute(entityiterator, 0);
                            info = Component.translatable("command.rejection.erace_disconcentration").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                }))).then(Commands.literal("haemophilia").then(Commands.literal("on").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOnProcedure.execute(entityiterator, 1);
                            info = Component.translatable("command.rejection.set_haemophilia").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("off").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOffProcedure.execute(entityiterator, 1);
                            info = Component.translatable("command.rejection.erace_haemophilia").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                }))).then(Commands.literal("neurodegression").then(Commands.literal("on").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOnProcedure.execute(entityiterator, 2);
                            info = Component.translatable("command.rejection.set_neurodegression").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("off").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOffProcedure.execute(entityiterator, 2);
                            info = Component.translatable("command.rejection.erace_neurodegression").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                }))).then(Commands.literal("deformity").then(Commands.literal("on").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOnProcedure.execute(entityiterator, 3);
                            info = Component.translatable("command.rejection.set_deformity").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("off").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOffProcedure.execute(entityiterator, 3);
                            info = Component.translatable("command.rejection.erace_deformity").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                }))).then(Commands.literal("all").then(Commands.literal("on").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOnProcedure.execute(entityiterator, 0);
                            SetRejectionOnProcedure.execute(entityiterator, 1);
                            SetRejectionOnProcedure.execute(entityiterator, 2);
                            SetRejectionOnProcedure.execute(entityiterator, 3);
                            info = Component.translatable("command.rejection.set_all").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })).then(Commands.literal("off").executes(arguments -> {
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
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            SetRejectionOffProcedure.execute(entityiterator, 0);
                            SetRejectionOffProcedure.execute(entityiterator, 1);
                            SetRejectionOffProcedure.execute(entityiterator, 2);
                            SetRejectionOffProcedure.execute(entityiterator, 3);
                            info = Component.translatable("command.rejection.erace_all").getString();
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })))).then(Commands.literal("evolution").then(Commands.argument("unlock", BoolArgumentType.bool()).executes(arguments -> {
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
                    boolean unlcok = false;
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            unlcok = BoolArgumentType.getBool(arguments, "unlock");
                            boolean _setval = unlcok;
                            entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.can_player_evo = _setval;
                                capability.syncPlayerVariables(entityiterator);
                            });
                            if (unlcok) {
                                info = Component.translatable("command.caerula_arbor_reunite.p_evo.on").getString();
                            } else {
                                info = Component.translatable("command.caerula_arbor_reunite.p_evo.off").getString();
                            }
                            info = info.replace("<player>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                }))).then(Commands.literal("call_of_we_many").then(Commands.argument("index", DoubleArgumentType.doubleArg(0, 7)).then(Commands.argument("duration", DoubleArgumentType.doubleArg(-1, 4800)).executes(arguments -> {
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

                    double index = 0;
                    double time = 0;
                    String info = "";
                    index = (int) (DoubleArgumentType.getDouble(arguments, "index"));
                    time = (int) (DoubleArgumentType.getDouble(arguments, "duration"));
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            Echo.setDuration(entityiterator, index, time);
                            info = Component.translatable("command.caerula_arbor_reunite.echo.set").getString();
                            info = info.replace("<num>", Echo.displayName((int) index));
                            info = info.replace("<t>", "" + time);
                            info = info.replace("<name>", entityiterator.getDisplayName().getString());
                            EchoRewards.resetLimit(entityiterator, index, time);
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                }))).then(Commands.literal("all").then(Commands.argument("duration", DoubleArgumentType.doubleArg(-1, 4800)).executes(arguments -> {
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

                    double time = 0;
                    String info = "";
                    time = (int) (DoubleArgumentType.getDouble(arguments, "duration"));
                    try {
                        for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
                            for (int index0 = 0; index0 < Echo.BY_ID.size(); index0++) {
                                Echo.setDuration(entityiterator, index0, time);
                                EchoRewards.resetLimit(entityiterator, index0, time);
                            }
                            info = Component.translatable("command.caerula_arbor_reunite.echo.setall").getString();
                            info = info.replace("<t>", "" + (int) time);
                            info = info.replace("<name>", entityiterator.getDisplayName().getString());
                            final String _success = info;
                            final boolean _informAdmins = true;
                            arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                        }
                    } catch (CommandSyntaxException e) {
                        e.printStackTrace();
                    }
                    return 0;
                })))));
    }
}