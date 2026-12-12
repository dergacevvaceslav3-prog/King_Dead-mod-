package ru.rpmrp.assistant;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class MultiLineEditor extends AbstractWidget {
    private String value;
    private int cursor;
    private boolean focused;
    private int scroll;

    public MultiLineEditor(int x, int y, int width, int height, String initial) {
        super(x, y, width, height, Component.empty());
        value = initial == null ? "" : initial;
        cursor = value.length();
    }
    public String getValue() { return value; }
    @Override public void setFocused(boolean value) { focused = value; super.setFocused(value); }
    @Override public boolean isFocused() { return focused; }
    @Override public void renderWidget(GuiGraphics g, int mx, int my, float partial) {
        g.fill(getX(), getY(), getX()+width, getY()+height, 0xFF171B24);
        g.fill(getX(), getY(), getX()+width, getY()+1, 0xFF454D60);
        String[] lines = value.split("\\n", -1);
        int y = getY()+8-scroll;
        for (String line : lines) {
            if (y > getY()-12 && y < getY()+height) g.drawString(Minecraft.getInstance().font, line, getX()+8, y, 0xFFE6EAF2, false);
            y += 12;
        }
        if (focused) {
            String before = value.substring(0, Math.min(cursor, value.length()));
            int row = (int) before.chars().filter(c -> c == '\\n').count();
            int col = before.length() - before.lastIndexOf('\\n') - 1;
            int cx = getX()+8+Minecraft.getInstance().font.width(before.substring(Math.max(0, before.lastIndexOf('\\n')+1)));
            int cy = getY()+8+row*12-scroll;
            if ((System.currentTimeMillis()/500)%2==0) g.fill(cx, cy-1, cx+1, cy+10, 0xFFFFFFFF);
        }
    }
    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (isMouseOver(mx,my)) { setFocused(true); return true; }
        setFocused(false); return false;
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (!focused) return false;
        if (key == GLFW.GLFW_KEY_BACKSPACE && cursor > 0) { value = value.substring(0,cursor-1)+value.substring(cursor); cursor--; return true; }
        if (key == GLFW.GLFW_KEY_DELETE && cursor < value.length()) { value = value.substring(0,cursor)+value.substring(cursor+1); return true; }
        if (key == GLFW.GLFW_KEY_LEFT) { cursor=Math.max(0,cursor-1); return true; }
        if (key == GLFW.GLFW_KEY_RIGHT) { cursor=Math.min(value.length(),cursor+1); return true; }
        if (key == GLFW.GLFW_KEY_HOME) { int p=value.lastIndexOf('\\n',Math.max(0,cursor-1)); cursor=p+1; return true; }
        if (key == GLFW.GLFW_KEY_END) { int p=value.indexOf('\\n',cursor); cursor=p<0?value.length():p; return true; }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { insert("\\n"); return true; }
        if (key == GLFW.GLFW_KEY_A && (mods & GLFW.GLFW_MOD_CONTROL)!=0) { cursor=value.length(); return true; }
        return false;
    }
    @Override public boolean charTyped(char c, int mods) {
        if (!focused || Character.isISOControl(c)) return false;
        insert(String.valueOf(c)); return true;
    }
    private void insert(String s) { value=value.substring(0,cursor)+s+value.substring(cursor); cursor+=s.length(); }
    @Override public void onClick(double x, double y) {}
    @Override protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput out) {}
}
