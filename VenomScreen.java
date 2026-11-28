package dev.venom.client.gui;

import dev.venom.client.module.Feature;
import dev.venom.client.module.FeatureRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class VenomScreen extends Screen {
    private Feature.Category selected = Feature.Category.HUD;
    private final List<ButtonWidget> featureButtons = new ArrayList<>();

    public VenomScreen() { super(Text.literal("VENOM DLC")); }

    @Override
    protected void init() {
        clearChildren();
        featureButtons.clear();
        int panelLeft = width / 2 - 190;
        int panelTop = height / 2 - 135;
        int tabY = panelTop + 54;
        int tabW = 105;
        int tabGap = 7;
        Feature.Category[] categories = Feature.Category.values();
        for (int i = 0; i < categories.length; i++) {
            Feature.Category category = categories[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(category.title()), b -> {
                selected = category;
                init();
            }).dimensions(panelLeft + 18 + i * (tabW + tabGap), tabY, tabW, 22).build());
        }
        int rowY = panelTop + 88;
        for (Feature feature : FeatureRegistry.all()) {
            if (feature.category() != selected) continue;
            ButtonWidget button = ButtonWidget.builder(label(feature), b -> {
                feature.toggle();
                FeatureRegistry.save();
                b.setMessage(label(feature));
            }).dimensions(panelLeft + 18, rowY, 330, 23).build();
            addDrawableChild(button);
            featureButtons.add(button);
            rowY += 29;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("LICENSE"), b -> client.setScreen(new LicenseScreen(this)))
                .dimensions(panelLeft + 18, panelTop + 238, 105, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), b -> close())
                .dimensions(panelLeft + 243, panelTop + 238, 105, 22).build());
    }

    private Text label(Feature feature) {
        return Text.literal((feature.enabled() ? "●  ON   " : "○  OFF  ") + feature.name());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = width / 2 - 190;
        int top = height / 2 - 135;
        context.fill(left, top, left + 380, top + 275, 0xF0101213);
        context.fill(left, top, left + 380, top + 3, 0xFFB7F36B);
        context.fill(left + 1, top + 1, left + 379, top + 42, 0xFF1A1F1A);
        context.drawText(textRenderer, "VENOM", left + 18, top + 14, 0xFFB7F36B, true);
        context.drawText(textRenderer, "DLC  /  VISUAL CLIENT", left + 78, top + 15, 0xFFE8ECE5, false);
        context.drawText(textRenderer, "RIGHT SHIFT  •  1.21.11", left + 248, top + 16, 0xFF8A9386, false);
        context.drawText(textRenderer, "MODULES", left + 18, top + 44, 0xFF879080, false);
        super.render(context, mouseX, mouseY, delta);
    }
}
