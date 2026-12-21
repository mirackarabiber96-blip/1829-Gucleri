package com.bilgicom.gucleri;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class PurpleExperienceCommands {
    private PurpleExperienceCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(literal("morxp")
                .then(literal("ver")
                    .then(argument("oyuncu", EntityArgumentType.players())
                        .then(argument("miktar", IntegerArgumentType.integer(1, 1000000))
                            .executes(context -> {
                                var targets = EntityArgumentType.getPlayers(context, "oyuncu");
                                int amount = IntegerArgumentType.getInteger(context, "miktar");
                                for (ServerPlayerEntity target : targets) PurpleExperience.add(target, amount);
                                context.getSource().sendFeedback(() -> Text.literal(amount + " Mor XP " + targets.size() + " oyuncuya verildi."), true);
                                return targets.size();
                            }))))
                .then(literal("al")
                    .then(argument("oyuncu", EntityArgumentType.players())
                        .then(argument("miktar", IntegerArgumentType.integer(1, 1000000))
                            .executes(context -> {
                                var targets = EntityArgumentType.getPlayers(context, "oyuncu");
                                int amount = IntegerArgumentType.getInteger(context, "miktar");
                                for (ServerPlayerEntity target : targets) PurpleExperience.remove(target, amount);
                                context.getSource().sendFeedback(() -> Text.literal(targets.size() + " oyuncudan " + amount + " Mor XP alındı."), true);
                                return targets.size();
                            }))))));
    }
}