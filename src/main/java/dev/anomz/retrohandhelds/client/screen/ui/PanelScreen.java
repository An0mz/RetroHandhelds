package dev.anomz.retrohandhelds.client.screen.ui;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * A Retro Handhelds screen: one panel in the middle with a header (title, an optional second line, and
 * a back arrow to the screen it came from, or a close button when it has none). Subclasses set the
 * panel size and add their content below the header.
 */
public abstract class PanelScreen extends Screen {
    @Nullable
    protected final Screen parent;
    protected int panelX;
    protected int panelY;
    protected int panelW;
    protected int panelH;
    /** Grey line under the title. */
    protected Component subtitle = Component.empty();

    protected PanelScreen(Component title, @Nullable Screen parent) {
        super(title);
        this.parent = parent;
    }

    protected abstract int panelWidth();

    protected abstract int panelHeight();

    /** Adds the widgets below the header; {@link #contentTop()} is where they start. */
    protected abstract void initContent();

    @Override
    protected final void init() {
        panelW = Math.min(panelWidth(), width - 16);
        panelH = Math.min(panelHeight(), height - 16);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        int iconSize = 18;
        int iconY = panelY + (Ui.HEADER - iconSize) / 2;
        if (parent != null) {
            addRenderableWidget(new IconButton(panelX + Ui.PAD - 4, iconY, iconSize, Icon.ARROW_BACK,
                    Component.translatable("gui.back"), IconButton.Style.GHOST, this::onClose));
        } else {
            addRenderableWidget(new IconButton(panelX + panelW - Ui.PAD - iconSize + 4, iconY, iconSize, Icon.CLOSE,
                    Component.translatable("screen.retrohandhelds.close"), IconButton.Style.GHOST, this::onClose));
        }
        initContent();
    }

    protected int contentTop() {
        return panelY + Ui.HEADER + Ui.PAD;
    }

    protected int contentBottom() {
        return panelY + panelH - Ui.PAD;
    }

    protected int contentLeft() {
        return panelX + Ui.PAD + 2;
    }

    protected int contentWidth() {
        return panelW - 2 * (Ui.PAD + 2);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        renderPanelBackdrop(g, mouseX, mouseY, partialTick);
        Ui.panel(g, panelX, panelY, panelW, panelH);
        g.fill(panelX + 1, panelY + Ui.HEADER, panelX + panelW - 1, panelY + Ui.HEADER + 1, Ui.DIVIDER);
    }

    /** What shows around the panel: Minecraft's dimmed, blurred background unless a subclass knows better. */
    protected void renderPanelBackdrop(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int titleX = panelX + Ui.PAD + (parent != null ? 20 : 2);
        boolean twoLines = !subtitle.getString().isEmpty();
        int titleY = panelY + (twoLines ? 8 : (Ui.HEADER - font.lineHeight) / 2 + 1);
        int maxW = panelW - (titleX - panelX) - 34;
        g.text(font, font.plainSubstrByWidth(title.getString(), maxW), titleX, titleY, Ui.TEXT, false);
        if (twoLines) {
            g.text(font, font.plainSubstrByWidth(subtitle.getString(), maxW), titleX, titleY + font.lineHeight + 3, Ui.TEXT_DIM, false);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
