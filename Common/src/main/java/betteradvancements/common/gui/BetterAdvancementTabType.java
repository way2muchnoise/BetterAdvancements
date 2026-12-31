package betteradvancements.common.gui;

import betteradvancements.common.reference.Resources;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.advancements.AdvancementTabType;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class BetterAdvancementTabType {
    public static final BetterAdvancementTabType ABOVE = new BetterAdvancementTabType(0, 0, 28, 32, AdvancementTabType.ABOVE);
    public static final BetterAdvancementTabType BELOW = new BetterAdvancementTabType(84, 0, 28, 32, AdvancementTabType.BELOW);
    public static final BetterAdvancementTabType LEFT = new BetterAdvancementTabType(0, 64, 32, 28, AdvancementTabType.LEFT);
    public static final BetterAdvancementTabType RIGHT = new BetterAdvancementTabType(96, 64, 32, 28, AdvancementTabType.RIGHT);
    // Below is not included in all as we will not be using it to leave space for pagination
    public static final List<BetterAdvancementTabType> ALL = List.of(ABOVE, RIGHT, LEFT);

    public static boolean onlyUseAbove = false;

    public static BetterAdvancementTabType getTabType(int width, int height, int index) {
        int maxTabs = getMaxTabs(width, height);
        if (maxTabs <= 0) {
            return null;
        }

        int indexOnPage = index % maxTabs;

        int tabsAbove = ABOVE.getMax(width, height);
        int tabsRight = RIGHT.getMax(width, height);
        int tabsLeft = LEFT.getMax(width, height);

        if (indexOnPage < tabsAbove) {
            return ABOVE;
        } else if (indexOnPage < tabsAbove + tabsRight) {
            return RIGHT;
        } else if (indexOnPage < tabsAbove + tabsRight + tabsLeft) {
            return LEFT;
        }

        return null;
    }

    private final int textureX;
    private final int textureY;
    private final int width;
    private final int height;
    private final AdvancementTabType tabType;

    private BetterAdvancementTabType(int textureX, int textureY, int width, int height, AdvancementTabType tabType) {
        this.textureX = textureX;
        this.textureY = textureY;
        this.width = width;
        this.height = height;
        this.tabType = tabType;
    }

    public void draw(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, boolean selected, int index) {
        int max = getMax(width, height);
        if (max <= 0) {
            return;
        }

        int i = this.textureX;
        index %= max;

        if (index > 0) {
            i += this.width;
        }

        if (x + this.width == width) {
            i += this.width;
        }

        int j = selected ? this.textureY + this.height : this.textureY;
        guiGraphics.blit(GuiPipeline.TEXTURED, Resources.Gui.TABS, x + this.getX(index, width, height), y + this.getY(index, width, height), i, j, this.width, this.height, 256, 256);
    }

    public void drawIcon(GuiGraphicsExtractor guiGraphics, int left, int top, int width, int height, int index, ItemStack stack) {
        if (getMax(width, height) <= 0) {
            return;
        }

        int i = left + this.getX(index, width, height);
        int j = top + this.getY(index, width, height);

        switch (tabType) {
            case ABOVE -> {
                i += 6;
                j += 9;
            }
            case BELOW -> {
                i += 6;
                j += 6;
            }
            case LEFT -> {
                i += 10;
                j += 5;
            }
            case RIGHT -> {
                i += 6;
                j += 5;
            }
        }

        guiGraphics.fakeItem(stack, i, j);
    }

    public int getX(int index, int width, int height) {
        int max = getMax(width, height);
        index = max > 0 ? index % max : 0;
        return switch (tabType) {
            case ABOVE, BELOW -> (this.width + 4) * index;
            case LEFT -> -this.width + 4;
            case RIGHT -> width - 4;
        };
    }

    public int getY(int index, int width, int height) {
        int max = getMax(width, height);
        index = max > 0 ? index % max : 0;
        return switch (tabType) {
            case ABOVE -> -this.height + 4;
            case BELOW -> height - 4;
            case LEFT, RIGHT -> this.height * index;
        };
    }

    public boolean isMouseOver(int left, int top, int width, int height, int index, double mouseX, double mouseY) {
        if (getMax(width, height) <= 0) {
            return false;
        }
        int i = left + this.getX(index, width, height);
        int j = top + this.getY(index, width, height);
        return mouseX > i && mouseX < i + this.width && mouseY > j && mouseY < j + this.height;
    }

    private int getMax(int width, int height) {
        return switch (tabType) {
            case LEFT, RIGHT -> Math.max(0, height / 32);
            case ABOVE, BELOW -> Math.max(0, width / 32);
            default -> tabType.getMax();
        };
    }

    public static int getMaxTabs(int width, int height) {
        if (onlyUseAbove) {
            return ABOVE.getMax(width, height);
        }

        return ALL.stream().mapToInt(tab -> tab.getMax(width, height)).sum();
    }
}
