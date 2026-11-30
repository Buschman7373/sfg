package dev.duelanalyzer.ui;

import dev.duelanalyzer.License;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Shown when the menu key is pressed without a license: paste the key here. */
public class LicenseScreen extends Screen {
    private EditBox box;
    private String status = "";
    private int statusColor = 0xFFFF7B7B;
    private int bx, by, bw, bh;

    public LicenseScreen() {
        super(Component.literal("Clutch license"));
    }

    @Override
    protected void init() {
        bw = 340;
        bh = 150;
        bx = (width - bw) / 2;
        by = (height - bh) / 2;
        box = new EditBox(font, bx + 20, by + 62, bw - 40, 20, Component.literal("License key"));
        box.setMaxLength(300);
        box.setHint(Component.literal("Paste your license key here"));
        addRenderableWidget(box);
        setInitialFocus(box);
        addRenderableWidget(Button.builder(Component.literal("Activate"), b -> activate())
                .bounds(bx + 20, by + 96, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Copy my ID"), b -> copyId())
                .bounds(bx + 150, by + 96, 90, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(bx + 250, by + 96, 70, 20).build());
    }

    private void activate() {
        if (License.activate(box.getValue())) {
            Minecraft.getInstance().setScreen(null);
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(
                        Component.literal("Clutch: license activated. Press K to open the menu."), true);
            }
        } else {
            status = "This key is not valid for this account.";
            statusColor = 0xFFFF7B7B;
        }
    }

    private void copyId() {
        try {
            Minecraft.getInstance().keyboardHandler.setClipboard(License.playerId());
            status = "Account ID copied. Send it to the owner.";
            statusColor = 0xFF6FE3A0;
        } catch (Throwable t) {
            status = "Could not copy. Your ID: " + License.playerId();
            statusColor = 0xFFFFD36A;
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xAA000000);
        g.fill(bx, by, bx + bw, by + bh, 0xF0101A30);
        g.fill(bx, by, bx + bw, by + 1, 0xFF5AD1FF);
        g.fill(bx, by + bh - 1, bx + bw, by + bh, 0xFF5AD1FF);
        g.fill(bx, by, bx + 1, by + bh, 0xFF5AD1FF);
        g.fill(bx + bw - 1, by, bx + bw, by + bh, 0xFF5AD1FF);
        g.drawString(font, "Clutch - enter your license key", bx + 20, by + 14, 0xFFFFFFFF, true);
        String id = License.playerId();
        String shown = id.length() > 12 ? id.substring(0, 6) + "..." + id.substring(id.length() - 4) : id;
        g.drawString(font, "Your account ID: " + shown, bx + 20, by + 34, 0xFFB8C8E8, true);
        g.drawString(font, "Send the ID to the owner to get your key.", bx + 20, by + 46, 0xFF8FA3C8, true);
        if (!status.isEmpty()) g.drawString(font, status, bx + 20, by + 128, statusColor, true);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
