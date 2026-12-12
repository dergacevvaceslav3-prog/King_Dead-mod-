package ru.rpmrp.assistant;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RpEditorScreen extends Screen {
    private final RpEntry editing;
    private EditBox titleBox, categoryBox;
    private MultiLineEditor linesBox;
    public RpEditorScreen(RpEntry editing) { super(Component.literal("Редактор отыгровки")); this.editing=editing; }
    @Override protected void init() {
        int x=width/2-220,y=height/2-170;
        titleBox=new EditBox(font,x+12,y+42,416,20,Component.literal("Название"));
        titleBox.setMaxLength(100);
        categoryBox=new EditBox(font,x+12,y+82,416,20,Component.literal("Категория"));
        categoryBox.setMaxLength(40);
        if(editing!=null){titleBox.setValue(editing.title);categoryBox.setValue(editing.category);}
        linesBox=new MultiLineEditor(x+12,y+125,416,170,editing==null?"":String.join("\n",editing.lines));
        addRenderableWidget(titleBox); addRenderableWidget(categoryBox); addRenderableWidget(linesBox);
        addRenderableWidget(Button.builder(Component.literal("Сохранить"),b->save()).bounds(x+248,y+310,90,22).build());
        addRenderableWidget(Button.builder(Component.literal("Отмена"),b->minecraft.setScreen(editing==null?new RpMenuScreen():new RpDetailScreen(editing))).bounds(x+344,y+310,84,22).build());
    }
    private void save() {
        String name=titleBox.getValue().trim(); if(name.isEmpty()) name="Новая отыгровка";
        String cat=categoryBox.getValue().trim(); if(cat.isEmpty()) cat="Общее";
        java.util.List<String> lines=java.util.Arrays.stream(linesBox.getValue().split("\\R")).map(String::trim).filter(s->!s.isEmpty()).collect(java.util.stream.Collectors.toList());
        if(editing==null) RpData.add(new RpEntry(name,cat,lines));
        else {editing.title=name;editing.category=cat;editing.lines=lines;RpData.save();}
        minecraft.setScreen(new RpMenuScreen());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g);int x=width/2-220,y=height/2-170;
        g.fill(x,y,x+440,y+350,0xF011151D);g.fill(x,y,x+440,y+3,0xFF7C8DFF);
        g.drawString(font,"Редактор отыгровки",x+12,y+14,0xFFFFFFFF,false);
        g.drawString(font,"Название",x+12,y+31,0xFF9BA7BC,false);
        g.drawString(font,"Категория",x+12,y+71,0xFF9BA7BC,false);
        g.drawString(font,"Текст отыгровки — каждая строка отправляется отдельно",x+12,y+108,0xFF9BA7BC,false);
        super.render(g,mx,my,partial);
    }
    @Override public boolean isPauseScreen(){return false;}
}
