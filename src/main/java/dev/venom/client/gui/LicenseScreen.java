package dev.venom.client.gui;

import dev.venom.client.license.LicenseClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class LicenseScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget keyField;
    private String status = "Enter a key issued by the VENOM server";
    private boolean checking;

    public LicenseScreen(Screen parent) {
        super(Text.literal("VENOM DLC — License"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 145;
        keyField = new TextFieldWidget(textRenderer, left, height / 2 - 12, 290, 22, Text.literal("License key"));
        keyField.setMaxLength(96);
        addDrawableChild(keyField);
        addDrawableChild(ButtonWidget.builder(Text.literal("ACTIVATE"), button -> activate()).dimensions(left, height / 2 + 20, 140, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("BACK"), button -> close()).dimensions(left + 150, height / 2 + 20, 140, 22).build());
    }

    private void activate() {
        if (checking || keyField.getText().isBlank()) return;
        checking = true;
        status = "Checking key...";
        LicenseClient.verify(keyField.getText()).thenAccept(result -> MinecraftClient.getInstance().execute(() -> {
            checking = false;
            status = result.valid() ? "ACTIVE — " + result.expiresAt() : result.message();
        }));
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = width / 2 - 165;
        int top = height / 2 - 90;
        context.fill(left, top, left + 330, top + 190, 0xF0141718);
        context.fill(left, top, left + 330, top + 2, 0xFFB7F36B);
        context.drawText(textRenderer, "VENOM DLC / LICENSE", left + 20, top + 18, 0xFFB7F36B, false);
        context.drawText(textRenderer, "The key is verified by your configured server.", left + 20, top + 42, 0xFFB9C0B2, false);
        context.drawText(textRenderer, status, left + 20, top + 80, 0xFFE5E9E1, false);
        super.render(context, mouseX, mouseY, delta);
    }
}
