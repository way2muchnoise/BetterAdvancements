package betteradvancements.common.gui;

import betteradvancements.common.reference.Resources;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;


public class BetterAdvancementsScreenButton extends AbstractButton {
    public static boolean addToInventory = false;

    public BetterAdvancementsScreenButton(int x, int y, Component buttonText) {
        super(x - 28, y - 28, 28, 28, buttonText);
    }

    @Override
    protected void extractContents(@NotNull GuiGraphicsExtractor guiGraphics) {
        if (this.visible)
        {
            int mouseX = guiGraphics.mouseX();
            int mouseY = guiGraphics.mouseY();
            Minecraft mc  = Minecraft.getInstance();
            this.isHovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.getWidth() && mouseY < this.getY() + this.getHeight();
            guiGraphics.blit(GuiPipeline.TEXTURED, Resources.Gui.TABS, this.getX(), this.getY(), 56, 0, 28, 32, 256, 256);
            if (this.isHovered) {
                guiGraphics.setTooltipForNextFrame(mc.font, Component.translatable("gui.advancements"), mouseX, mouseY);
            }
            guiGraphics.fakeItem(new ItemStack(Items.BOOK), this.getX() + 6, this.getY() + 10);
        }
    }

    @Override
    public void onPress(InputWithModifiers input) {
        assert Minecraft.getInstance().player != null;
        Minecraft.getInstance().setScreenAndShow(new BetterAdvancementsScreen(Minecraft.getInstance().player.connection.getAdvancements()));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {

    }
}
