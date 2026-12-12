package me.moonscenty.createmekanic.foundation.gui;

import me.moonscenty.createmekanic.CreateMekanic;

import net.createmod.catnip.gui.TextureSheetSegment;
import net.createmod.catnip.gui.element.ScreenElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * 이 모드의 GUI 스프라이트. Create의 {@code AllGuiTextures} 형태를 따른다.
 *
 * <p>Create의 화살표는 모두 Mechanical Compressor JEI 화면의 슬롯 사이 간격보다 길어서 짧은 화살표를
 * 따로 둔다. 항목마다 파일 하나씩이다.</p>
 */
public enum CMGuiTextures implements ScreenElement, TextureSheetSegment {

    SHORT_RIGHT_ARROW("jei/short_right_arrow", 24, 9),
    ;

    public final ResourceLocation location;
    private final int width;
    private final int height;
    private final int startX;
    private final int startY;

    CMGuiTextures(String file, int width, int height) {
        this(file, 0, 0, width, height);
    }

    CMGuiTextures(String file, int startX, int startY, int width, int height) {
        this.location = CreateMekanic.asResource("textures/gui/" + file + ".png");
        this.startX = startX;
        this.startY = startY;
        this.width = width;
        this.height = height;
    }

    @Override
    public ResourceLocation getLocation() {
        return location;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void render(GuiGraphics graphics, int x, int y) {
        graphics.blit(location, x, y, startX, startY, width, height, width, height);
    }

    @Override
    public int getStartX() {
        return startX;
    }

    @Override
    public int getStartY() {
        return startY;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }
}
