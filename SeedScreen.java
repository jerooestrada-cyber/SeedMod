package seedmod;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SeedScreen extends Screen {
    private String mostrada;

    public SeedScreen() {
        super(Component.literal("SeedMod"));
    }

    @Override
    protected void init() {
        mostrada = SeedMod.semilla();
        int x = width / 2 - 100;
        int y = height / 2 - 60;

        texto("SeedMod", y);
        texto(mostrada != null ? "Semilla: " + mostrada : "Semilla desconocida (necesitas OP)", y + 16);

        addRenderableWidget(Button.builder(estado(), b -> {
            SeedMod.activado = !SeedMod.activado;
            b.setMessage(estado());
        }).bounds(x, y + 34, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Pedir semilla al servidor"), b -> {
            if (minecraft.player != null) minecraft.player.connection.sendCommand("seed");
        }).bounds(x, y + 58, 200, 20).build()).active = minecraft.getSingleplayerServer() == null;

        addRenderableWidget(Button.builder(Component.literal("Copiar semilla"), b ->
                minecraft.keyboardHandler.setClipboard(mostrada)
        ).bounds(x, y + 82, 200, 20).build()).active = mostrada != null;

        addRenderableWidget(Button.builder(Component.literal("Cerrar"), b -> onClose())
                .bounds(x, y + 106, 200, 20).build());
    }

    private void texto(String contenido, int y) {
        Component c = Component.literal(contenido);
        int ancho = font.width(c);
        addRenderableWidget(new StringWidget(width / 2 - ancho / 2, y, ancho, 9, c, font));
    }

    private Component estado() {
        return Component.literal("Mostrar en pantalla: " + (SeedMod.activado ? "SÍ" : "NO"));
    }

    @Override
    public void tick() {
        String actual = SeedMod.semilla();
        if (actual != null && !actual.equals(mostrada)) rebuildWidgets();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
