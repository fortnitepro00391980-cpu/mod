package shadow.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.registry.Registries;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public class ShadowClient implements ClientModInitializer {
    private static final String[] MOBS = {"zombie", "husk", "drowned", "skeleton", "stray", "creeper",
            "spider", "cave_spider", "enderman", "witch", "slime", "pillager", "vindicator", "phantom",
            "blaze", "ghast", "piglin_brute", "wither_skeleton", "zombified_piglin", "magma_cube"};
    private int ticks;

    @Override
    public void onInitializeClient() {
        KeyBinding open = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.shadowclient.menu", GLFW.GLFW_KEY_C, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) {
                if (client.player == null) continue;
                if (allowed(client)) client.setScreen(new MenuScreen());
                else client.player.sendMessage(Text.literal("Shadow Client only works in single-player"), true);
            }
            if (client.player == null || !allowed(client)) return;
            ticks++;
            for (Feature f : Feature.ALL) {
                if (!f.on) continue;
                if (f.every > 0 && ticks % f.every == 0) run(client, f.repeatCommands);
                if (f.name.equals("X-Ray") && ticks % 60 == 0) xray(client);
            }
        });
    }

    /** True only in your own world that is not opened to LAN. */
    static boolean allowed(MinecraftClient client) {
        IntegratedServer server = client.getServer();
        return server != null && !server.isRemote();
    }

    static void toggle(Feature f) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.interactionManager == null || !allowed(client)) return;
        f.on = !f.on;
        if (f.on) {
            String home = client.player.getX() + " " + client.player.getY() + " " + client.player.getZ();
            String mode = client.interactionManager.getCurrentGameMode().asString();
            f.off = f.offCommands.replace("{home}", home).replace("{mode}", mode);
            run(client, f.onCommands);
            if (f.name.equals("X-Ray")) xray(client);
        } else {
            run(client, f.off);
        }
    }

    private static void run(MinecraftClient client, String commands) {
        if (commands.isEmpty() || client.player == null || !allowed(client)) return;
        IntegratedServer server = client.getServer();
        String me = client.player.getUuidAsString();
        for (String command : commands.split("\\|")) {
            if (command.endsWith("run function_totem")) {
                // put a totem in the empty off hand and take one from the inventory
                String check = command.replace("run function_totem", "run ");
                execute(server, me, check + "clear @s minecraft:totem_of_undying 1");
                execute(server, me, "item replace entity @s weapon.offhand with minecraft:totem_of_undying");
            } else if (command.contains("{mob}")) {
                for (String mob : MOBS) execute(server, me, command.replace("{mob}", mob));
            } else {
                execute(server, me, command);
            }
        }
    }

    private static void execute(IntegratedServer server, String me, String command) {
        String full = "execute as " + me + " at @s run " + command.replace("{me}", me);
        server.execute(() -> server.getCommandManager()
                .parseAndExecute(server.getCommandSource().withSilent(), full));
    }

    /** Puts a glowing copy on each nearby ore. The glow shows through walls. */
    private static void xray(MinecraftClient client) {
        if (client.world == null || client.player == null) return;
        run(client, "kill @e[tag=shadow_xray]");
        BlockPos middle = client.player.getBlockPos();
        int found = 0;
        for (BlockPos pos : BlockPos.iterate(middle.add(-12, -12, -12), middle.add(12, 12, 12))) {
            String id = Registries.BLOCK.getId(client.world.getBlockState(pos).getBlock()).getPath();
            if (!id.endsWith("_ore") && !id.equals("ancient_debris")) continue;
            run(client, "summon minecraft:block_display " + pos.getX() + " " + pos.getY() + " " + pos.getZ()
                    + " {Glowing:1b,Tags:[\"shadow_xray\"],block_state:{Name:\"minecraft:" + id + "\"}}");
            if (++found >= 150) break;
        }
    }
}
