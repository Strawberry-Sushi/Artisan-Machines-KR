package com.wdiscute.artisan;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ArtisanConfig
{
    private static final ModConfigSpec.Builder BUILDER_CLIENT = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue BOB_AMOUNT = BUILDER_CLIENT
            .comment("Controls much machines bob whilst working")
            .translation("artisan_machines.configuration.bob")
            .defineInRange("bob", 0.4d, 0d, 99d);

    public static final ModConfigSpec.DoubleValue BOB_AMOUNT_UPGRADED = BUILDER_CLIENT
            .comment("Controls much upgraded machines bob whilst working")
            .translation("artisan_machines.configuration.bob_upgrade")
            .defineInRange("bob_upgrade", 0.4d, 0d, 99d);

    public static final ModConfigSpec.BooleanValue RENDER_HARVESTABLE_INDICATOR = BUILDER_CLIENT
            .comment("Renders an exclamation mark above harvestable machines")
            .translation("artisan_machines.configuration.render_harvestable_indicator")
            .define("render_harvestable_indicator", true);

    public static final ModConfigSpec.BooleanValue SHOW_MODIFIER_TOOLTIPS = BUILDER_CLIENT
            .comment("Shows the modifiers of upgrade items in their tooltip")
            .translation("artisan_machines.configuration.show_modifier_tooltips")
            .define("show_modifier_tooltips", true);

    static final ModConfigSpec SPEC = BUILDER_CLIENT.build();


    private static final ModConfigSpec.Builder BUILDER_SERVER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue TICK_DELAY = BUILDER_SERVER
            .comment("Controls how many ticks each machine waits before running ticking logic, higher means better performance")
            .translation("artisan_machines.configuration.tick_delay")
            .defineInRange("tick_delay", 20, 1, 9999);

    public static final ModConfigSpec.IntValue HOPPER_RANGE_X = BUILDER_SERVER
            .comment("How many blocks the artisan hopper reaches on the X axis in each direction")
            .translation("artisan_machines.configuration.hopper_range_x")
            .defineInRange("hopper_range_x", 4, 0, 32);

    public static final ModConfigSpec.IntValue HOPPER_RANGE_Y = BUILDER_SERVER
            .comment("How many blocks the artisan hopper reaches on the Y axis in each direction")
            .translation("artisan_machines.configuration.hopper_range_y")
            .defineInRange("hopper_range_y", 1, 0, 32);

    public static final ModConfigSpec.IntValue HOPPER_RANGE_Z = BUILDER_SERVER
            .comment("How many blocks the artisan hopper reaches on the Z axis in each direction")
            .translation("artisan_machines.configuration.hopper_range_z")
            .defineInRange("hopper_range_z", 4, 0, 32);

    public static final ModConfigSpec.IntValue MINI_HOPPER_RANGE_X = BUILDER_SERVER
            .comment("How many blocks the mini artisan hopper reaches on the X axis in each direction")
            .translation("artisan_machines.configuration.mini_hopper_range_x")
            .defineInRange("mini_hopper_range_x", 2, 0, 32);

    public static final ModConfigSpec.IntValue MINI_HOPPER_RANGE_Y = BUILDER_SERVER
            .comment("How many blocks the mini artisan hopper reaches on the Y axis in each direction")
            .translation("artisan_machines.configuration.mini_hopper_range_y")
            .defineInRange("mini_hopper_range_y", 1, 0, 32);

    public static final ModConfigSpec.IntValue MINI_HOPPER_RANGE_Z = BUILDER_SERVER
            .comment("How many blocks the mini artisan hopper reaches on the Z axis in each direction")
            .translation("artisan_machines.configuration.mini_hopper_range_z")
            .defineInRange("mini_hopper_range_z", 2, 0, 32);

    public static final ModConfigSpec.IntValue MUSHROOM_LOG_HOURS = BUILDER_SERVER
            .comment("How many hours the mushroom log waits between each attempt at growing mushrooms")
            .translation("artisan_machines.configuration.mushroom_log_hours")
            .defineInRange("mushroom_log_hours", 24, 1, 9999);

    public static final ModConfigSpec.IntValue MUSHROOM_LOG_RANGE_X = BUILDER_SERVER
            .comment("How many blocks the mushroom log scans on the X axis in each direction")
            .translation("artisan_machines.configuration.mushroom_log_range_x")
            .defineInRange("mushroom_log_range_x", 3, 0, 32);

    public static final ModConfigSpec.IntValue MUSHROOM_LOG_RANGE_Y = BUILDER_SERVER
            .comment("How many blocks tall the mushroom log scans, starting at the log's level")
            .translation("artisan_machines.configuration.mushroom_log_range_y")
            .defineInRange("mushroom_log_range_y", 9, 1, 64);

    public static final ModConfigSpec.IntValue MUSHROOM_LOG_RANGE_Z = BUILDER_SERVER
            .comment("How many blocks the mushroom log scans on the Z axis in each direction")
            .translation("artisan_machines.configuration.mushroom_log_range_z")
            .defineInRange("mushroom_log_range_z", 3, 0, 32);

    static final ModConfigSpec SPEC_SERVER = BUILDER_SERVER.build();

}
