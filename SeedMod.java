package seedmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;

public class SeedMod implements ClientModInitializer {
    public static boolean activado = true;
    private static String semillaServidor = null;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category categoria = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("seedmod", "general"));
        KeyMapping abrirMenu = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.seedmod.menu", InputConstants.KEY_J, categoria));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (abrirMenu.consumeClick()) {
                if (client.player != null) client.gui.setScreen(new SeedScreen());
            }
        });

        // Lee la respuesta del comando /seed
        ClientReceiveMessageEvents.GAME.register((mensaje, overlay) -> leer(mensaje));

        // Olvida la semilla al cambiar de mundo o servidor
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> semillaServidor = null);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> semillaServidor = null);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("seedmod", "hud"), (graphics, delta) -> {
            Minecraft client = Minecraft.getInstance();
            String semilla = semilla();
            if (activado && semilla != null) {
                graphics.text(client.font, "Semilla: " + semilla, 5, 5, 0xFFFFFFFF);
            }
        });
    }

    private static void leer(Component mensaje) {
        if (mensaje.getContents() instanceof TranslatableContents t
                && t.getKey().equals("commands.seed.success")
                && t.getArgs().length > 0) {
            Object arg = t.getArgs()[0];
            String texto = arg instanceof Component c ? c.getString() : String.valueOf(arg);
            semillaServidor = texto.replace("[", "").replace("]", "");
        }
    }

    public static String semilla() {
        Minecraft client = Minecraft.getInstance();
        if (client.getSingleplayerServer() != null) {
            return String.valueOf(client.getSingleplayerServer().overworld().getSeed());
        }
        return semillaServidor;
    }
}
