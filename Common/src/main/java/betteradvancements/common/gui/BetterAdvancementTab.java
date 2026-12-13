package betteradvancements.common.gui;

import betteradvancements.common.advancements.BetterDisplayInfo;
import betteradvancements.common.advancements.BetterDisplayInfoRegistry;
import com.google.common.collect.Maps;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.Optional;

public class BetterAdvancementTab {
    public static boolean doFade = true;
    private static final int SCROLL_MARGIN = 16;
    public static final Map<AdvancementHolder, ScrollPosition> scrollHistory = Maps.newLinkedHashMap();

    public record ScrollPosition(double x, double y, float zoom) {}

    private final Minecraft minecraft;
    private final BetterAdvancementsScreen screen;
    private final BetterAdvancementTabType type;
    private final int index;
    private final AdvancementNode rootNode;
    private final DisplayInfo display;
    private final ItemStack icon;
    private final Component title;
    private final BetterAdvancementWidget root;
    protected final Map<AdvancementHolder, BetterAdvancementWidget> widgets = Maps.newLinkedHashMap();
    private final BetterDisplayInfoRegistry betterDisplayInfos;

    protected int scrollX, scrollY;
    private double exactScrollX, exactScrollY;
    private int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
    private int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
    private float fade;
    private boolean centered;

    public BetterAdvancementTab(Minecraft mc, BetterAdvancementsScreen betterAdvancementsScreen, BetterAdvancementTabType type, int index, AdvancementNode advancementNode, DisplayInfo displayInfo) {
        this.minecraft = mc;
        this.screen = betterAdvancementsScreen;
        this.type = type;
        this.index = index;
        this.rootNode = advancementNode;
        this.display = displayInfo;
        this.icon = displayInfo.icon().create();
        this.title = displayInfo.title();
        this.betterDisplayInfos = new BetterDisplayInfoRegistry(advancementNode);
        this.root = new BetterAdvancementWidget(this, mc, advancementNode, displayInfo);
        this.addWidget(this.root, advancementNode.holder());
    }

    public AdvancementNode getRootNode() {
        return this.rootNode;
    }

    public AdvancementHolder getRootHolder() {
        return this.rootNode.holder();
    }

    public Component getTitle() {
        return this.title;
    }

    public void drawTab(GuiGraphicsExtractor guiGraphics, int left, int top, int width, int height, boolean selected) {
        this.type.draw(guiGraphics, left, top, width, height, selected, this.index);
    }

    public void drawIcon(GuiGraphicsExtractor guiGraphics, int left, int top,int width, int height) {
        this.type.drawIcon(guiGraphics, left, top, width, height, this.index, this.icon);
    }

    public void drawContents(GuiGraphicsExtractor guiGraphics, int left, int top, int width, int height, float zoom) {
        if (!this.centered) {
            this.setScroll((width / zoom - (this.maxX + this.minX)) / 2.0, (height / zoom - (this.maxY + this.minY)) / 2.0);
            this.centered = true;
        }

        guiGraphics.enableScissor(left, top, left + width, top + height);
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(left, top);
        Identifier resourcelocation = this.display.background().map(ClientAsset.ResourceTexture::texturePath).orElse(MissingTextureAtlasSprite.getLocation());

        int i = this.scrollX % 16;
        int j = this.scrollY % 16;

        int k = -1;
        for (; k <= 1 + width / 16; k++) {
            int l = -1;
            for (;l <= height / 16; l++) {
                guiGraphics.blit(GuiPipeline.TEXTURED, resourcelocation, i + 16 * k, j + 16 * l, 0.0F, 0.0F, 16, 16, 16, 16);
            }
            guiGraphics.blit(GuiPipeline.TEXTURED, resourcelocation, i + 16 * k, j + 16 * l, 0.0F, 0.0F, 16, height % 16, 16, 16);
        }

        guiGraphics.pose().scale(zoom, zoom);
        this.root.drawConnectivity(guiGraphics, this.scrollX, this.scrollY, true);
        this.root.drawConnectivity(guiGraphics, this.scrollX, this.scrollY, false);
        this.root.draw(guiGraphics, this.scrollX, this.scrollY);
        guiGraphics.pose().popMatrix();
        guiGraphics.disableScissor();
    }

    public void drawToolTips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, int left, int top, int width, int height, float zoom) {
        guiGraphics.fill(0, 0, width, height, Mth.floor(this.fade * 255.0F) << 24);
        boolean flag = false;

        if (mouseX > 0 && mouseX < width && mouseY > 0 && mouseY < height) {
            for (BetterAdvancementWidget betterAdvancementWidget : this.widgets.values()) {
                if (betterAdvancementWidget.isMouseOver(this.scrollX, this.scrollY, mouseX, mouseY, zoom)) {
                    flag = true;
                    betterAdvancementWidget.drawHover(guiGraphics, this.scrollX, this.scrollY, this.fade, left, top, zoom);
                    break;
                }
            }
        }

        if (doFade && flag) {
            this.fade = Math.clamp(this.fade + 0.02F, 0.0F, 0.3F);
        } else {
            this.fade = Math.clamp(this.fade - 0.04F, 0.0F, 1.0F);
        }
    }

    public boolean isMouseOver(int left, int top, int width, int height, double mouseX, double mouseY) {
        return this.type.isMouseOver(left, top, width, height, this.index, mouseX, mouseY);
    }

    public static BetterAdvancementTab create(Minecraft mc, BetterAdvancementsScreen betterAdvancementsScreen, int index, AdvancementNode advancementNode, int width, int height) {
        Optional<DisplayInfo> optional = advancementNode.advancement().display();
        if (optional.isEmpty()) {
            return null;
        } else {
            BetterAdvancementTabType advancementTabType = BetterAdvancementTabType.getTabType(width, height, index);
            if (advancementTabType == null) {
                return null;
            } else {
                return new BetterAdvancementTab(mc, betterAdvancementsScreen, advancementTabType, index, advancementNode, optional.get());
            }

        }
    }

    public void scroll(double scrollX, double scrollY, int width, int height, float zoom) {
        this.setScroll(this.exactScrollX + scrollX / zoom, this.exactScrollY + scrollY / zoom);
        this.clampScroll(width, height, zoom);
    }

    public void zoom(float oldZoom, float newZoom, int width, int height) {
        double factor = 1.0 / newZoom - 1.0 / oldZoom;
        this.setScroll(this.exactScrollX + width / 2.0 * factor, this.exactScrollY + height / 2.0 * factor);
        this.clampScroll(width, height, newZoom);
    }

    private void setScroll(double scrollX, double scrollY) {
        this.exactScrollX = scrollX;
        this.exactScrollY = scrollY;
        this.scrollX = (int) Math.round(scrollX);
        this.scrollY = (int) Math.round(scrollY);
    }

    private void clampScroll(int width, int height, float zoom) {
        this.setScroll(clampAxis(this.exactScrollX, width / zoom, this.minX, this.maxX), clampAxis(this.exactScrollY, height / zoom, this.minY, this.maxY));
    }

    private static double clampAxis(double scroll, double viewSize, int min, int max) {
        double fromEnd = viewSize - max - SCROLL_MARGIN;
        double fromStart = -min + SCROLL_MARGIN;
        return Math.clamp(scroll, Math.min(fromEnd, fromStart), Math.max(fromEnd, fromStart));
    }

    public void addAdvancement(AdvancementNode advancementNode) {
        Optional<DisplayInfo> optional = advancementNode.advancement().display();
        if (optional.isPresent()) {
            BetterAdvancementWidget betterAdvancementEntryScreen = new BetterAdvancementWidget(this, this.minecraft, advancementNode, optional.get());
            this.addWidget(betterAdvancementEntryScreen, advancementNode.holder());
        }
    }

    private void addWidget(BetterAdvancementWidget betterAdvancementEntryScreen, AdvancementHolder advancementHolder) {
        this.widgets.put(advancementHolder, betterAdvancementEntryScreen);
        int left = betterAdvancementEntryScreen.getX();
        int right = left + 28;
        int top = betterAdvancementEntryScreen.getY();
        int bottom = top + 27;
        this.minX = Math.min(this.minX, left);
        this.maxX = Math.max(this.maxX, right);
        this.minY = Math.min(this.minY, top);
        this.maxY = Math.max(this.maxY, bottom);

        for (BetterAdvancementWidget gui : this.widgets.values()) {
            gui.attachToParent();
        }
    }

    public BetterAdvancementWidget getWidget(AdvancementHolder advancementHolder) {
        return this.widgets.get(advancementHolder);
    }

    public BetterAdvancementsScreen getScreen() {
        return this.screen;
    }

    public BetterDisplayInfo getBetterDisplayInfo(AdvancementNode advancementNode) {
        return betterDisplayInfos.get(advancementNode.holder());
    }

    public void storeScroll(float zoom) {
        if (!this.centered) {
            return;
        }
        scrollHistory.put(this.rootNode.holder(), new ScrollPosition(this.exactScrollX, this.exactScrollY, zoom));
    }

    public void loadScroll(int width, int height, float zoom) {
        ScrollPosition scroll = scrollHistory.get(this.rootNode.holder());
        if (scroll != null) {
            this.centered = true;
            this.setScroll(scroll.x(), scroll.y());
            this.zoom(scroll.zoom(), zoom, width, height);
        }
    }

    public void copyPosition(final BetterAdvancementTab source) {
        this.setScroll(source.exactScrollX, source.exactScrollY);
        this.minX = source.minX;
        this.minY = source.minY;
        this.maxX = source.maxX;
        this.maxY = source.maxY;
        this.centered = source.centered;
    }
}
