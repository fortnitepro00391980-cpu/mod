package shadow.client;

import java.util.ArrayList;
import java.util.List;

/** One on/off switch. Commands are separated by | and run on your own world. */
public class Feature {
    public final String tab, name, onCommands, offCommands, repeatCommands;
    public final int every;
    public boolean on;
    public String off; // offCommands with your old spot and game mode filled in

    private Feature(String tab, String name, String onCommands, String offCommands, int every, String repeat) {
        this.tab = tab;
        this.name = name;
        this.onCommands = onCommands;
        this.offCommands = offCommands;
        this.every = every;
        this.repeatCommands = repeat;
    }

    public static final String[] TABS = {"Combat", "Movement", "Player", "World", "Visual"};
    public static final List<Feature> ALL = new ArrayList<>();

    private static void add(String tab, String name, String on, String off) {
        ALL.add(new Feature(tab, name, on, off, 0, ""));
    }

    private static void repeat(String tab, String name, int every, String commands) {
        ALL.add(new Feature(tab, name, "", "", every, commands));
    }

    private static void effect(String tab, String name, String id, int level) {
        add(tab, name, "effect give @s minecraft:" + id + " infinite " + level + " true",
                "effect clear @s minecraft:" + id);
    }

    private static void attribute(String tab, String name, String id, String value) {
        add(tab, name, "attribute @s minecraft:" + id + " base set " + value,
                "attribute @s minecraft:" + id + " base reset");
    }

    static {
        repeat("Combat", "Auto Totem", 2, "execute unless items entity @s weapon.offhand * if items entity @s container.* minecraft:totem_of_undying run function_totem");
        repeat("Combat", "Auto Crystal", 4, "execute as @e[type=minecraft:end_crystal,distance=..8] run damage @s 1 minecraft:player_attack by {me}");
        repeat("Combat", "Kill Aura", 12, "execute as @e[type=minecraft:{mob},distance=..6] run damage @s 6 minecraft:player_attack by {me}");
        attribute("Combat", "Reach", "entity_interaction_range", "8");
        attribute("Combat", "Strong Hits", "attack_damage", "20");
        attribute("Combat", "No Cooldown", "attack_speed", "100");
        attribute("Combat", "Big Knockback", "attack_knockback", "4");
        attribute("Combat", "Anti Knockback", "knockback_resistance", "1");
        attribute("Combat", "Wide Sweep", "sweeping_damage_ratio", "1");
        attribute("Combat", "Max Armor", "armor", "30");
        attribute("Combat", "Toughness", "armor_toughness", "20");
        effect("Combat", "Resistance", "resistance", 3);
        effect("Combat", "Regen", "regeneration", 2);

        attribute("Movement", "Speed", "movement_speed", "0.25");
        attribute("Movement", "Step Up", "step_height", "1.5");
        attribute("Movement", "High Jump", "jump_strength", "0.9");
        attribute("Movement", "Low Gravity", "gravity", "0.03");
        attribute("Movement", "No Fall", "fall_damage_multiplier", "0");
        attribute("Movement", "Fast Swim", "water_movement_efficiency", "1");
        attribute("Movement", "Fast Sneak", "sneaking_speed", "1");
        attribute("Movement", "No Slow Blocks", "movement_efficiency", "1");
        effect("Movement", "Slow Falling", "slow_falling", 0);
        effect("Movement", "Levitate", "levitation", 1);
        effect("Movement", "Dolphin Swim", "dolphins_grace", 0);
        add("Movement", "Flight", "gamemode creative @s", "gamemode {mode} @s");

        attribute("Player", "Block Reach", "block_interaction_range", "12");
        attribute("Player", "Fast Break", "block_break_speed", "10");
        attribute("Player", "Fast Mining", "mining_efficiency", "100");
        attribute("Player", "Water Mining", "submerged_mining_speed", "1");
        attribute("Player", "Double Health", "max_health", "40");
        attribute("Player", "Tiny", "scale", "0.4");
        effect("Player", "Water Breathing", "water_breathing", 0);
        effect("Player", "Fire Proof", "fire_resistance", 0);
        effect("Player", "No Hunger", "saturation", 0);
        effect("Player", "Haste", "haste", 2);
        effect("Player", "Golden Hearts", "absorption", 4);
        effect("Player", "Lucky", "luck", 4);
        repeat("Player", "Auto Heal", 20, "effect give @s minecraft:instant_health 1 1 true");
        attribute("Player", "Anti Fire", "burning_time", "0");

        repeat("World", "Item Magnet", 5, "tp @e[type=minecraft:item,distance=..12] @s");
        repeat("World", "XP Magnet", 5, "tp @e[type=minecraft:experience_orb,distance=..16] @s");
        repeat("World", "Always Day", 100, "time set noon");
        repeat("World", "Always Night", 100, "time set midnight");
        repeat("World", "Clear Sky", 100, "weather clear");
        repeat("World", "Always Rain", 100, "weather rain");
        repeat("World", "Freeze Mobs", 5, "effect give @e[type=minecraft:{mob},distance=..24] minecraft:slowness 2 255 true");
        repeat("World", "Weak Mobs", 20, "effect give @e[type=minecraft:{mob},distance=..24] minecraft:weakness 3 4 true");
        repeat("World", "No Arrows", 2, "kill @e[type=minecraft:arrow,distance=..8]");
        repeat("World", "No TNT", 2, "kill @e[type=minecraft:tnt,distance=..24]");
        repeat("World", "Ice Walker", 2, "fill ~-2 ~-1 ~-2 ~2 ~-1 ~2 minecraft:frosted_ice replace minecraft:water");

        add("Visual", "X-Ray", "", "kill @e[tag=shadow_xray]");
        add("Visual", "Freecam", "gamemode spectator @s", "tp @s {home}|gamemode {mode} @s");
        effect("Visual", "Fullbright", "night_vision", 0);
        effect("Visual", "Invisible", "invisibility", 0);
        repeat("Visual", "Mob ESP", 20, "effect give @e[type=minecraft:{mob},distance=..48] minecraft:glowing 2 0 true");
        repeat("Visual", "Item ESP", 20, "execute as @e[type=minecraft:item,distance=..48] run data merge entity @s {Glowing:1b}");
        repeat("Visual", "Coordinates", 10, "title @s actionbar [\"XYZ \",{\"nbt\":\"Pos\",\"entity\":\"@s\"}]");
        repeat("Visual", "Snow Trail", 2, "particle minecraft:snowflake ~ ~0.2 ~ 0.3 0.1 0.3 0 4");
    }
}
