package ru.rpmrp.assistant;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RpDetailScreen extends Screen {
    private final RpEntry entry;
    private net.minecraft.client.gui.components.EditBox delayBox;
    public RpDetailScreen(RpEntry entry) { super(Component.literal(entry.title)); this.entry=entry; }
    @Override protected void init() {
        int x=width/2-180,y=height/2-120;
        addRenderableWidget(Button.builder(Component.literal(entry.favorite?"★ Убрать из избранного":"☆ В избранное"),b->{entry.favorite=!entry.favorite;RpData.save();minecraft.setScreen(new RpDetailScreen(entry));}).bounds(x,y+165,150,22).build());
        addRenderableWidget(Button.builder(Component.literal("Отправить первую строку"),b->{if(!entry.lines.isEmpty())SequenceRunner.send(entry.lines.get(0));}).bounds(x+158,y+165,160,22).build());
        delayBox = new net.minecraft.client.gui.components.EditBox(font,x+238,y+135,80,20,Component.literal("Тики"));
        delayBox.setValue("30");
        delayBox.setMaxLength(4);
        delayBox.setFilter(v -> v.isEmpty() || v.matches("\\d{1,4}"));
        addRenderableWidget(delayBox);
        addRenderableWidget(Button.builder(Component.literal("Запустить цепочку"),b->{
            int ticks=30; try { ticks=Integer.parseInt(delayBox.getValue()); } catch(Exception ignored) {}
            SequenceRunner.start(entry,Math.max(1,Math.min(1200,ticks)));
        }).bounds(x,y+135,150,22).build());
        addRenderableWidget(Button.builder(Component.literal("Стоп"),b->SequenceRunner.stop()).bounds(x+158,y+135,70,22).build());
        addRenderableWidget(Button.builder(Component.literal("Изменить"),b->minecraft.setScreen(new RpEditorScreen(entry))).bounds(x+238,y+165,80,22).build());
        addRenderableWidget(Button.builder(Component.literal("Удалить"),b->{RpData.remove(entry);minecraft.setScreen(new RpMenuScreen());}).bounds(x,y+195,90,22).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"),b->minecraft.setScreen(new RpMenuScreen())).bounds(x+228,y+195,90,22).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g); int x=width/2-180,y=height/2-120;
        g.fill(x,y,x+360,y+230,0xF011151D); g.fill(x,y,x+360,y+3,0xFF7C8DFF);
        g.drawString(font,entry.title,x+14,y+14,0xFFFFFFFF,false);
        g.drawString(font,"Категория: "+entry.category+"   •   Строк: "+entry.lines.size(),x+14,y+32,0xFF9BA7BC,false);
        g.drawString(font,"Задержка между строками (тики, 20 = 1 сек.)",x+14,y+145,0xFF9BA7BC,false);
        int yy=y+55;
        for(int i=0;i<entry.lines.size() && i<6;i++) {
            String line=entry.lines.get(i);
            g.drawString(font,(i+1)+". "+(line.length()>48?line.substring(0,45)+"...":line),x+14,yy,0xFFE4E8F0,false); yy+=13;
        }
        if(entry.lines.size()>6)g.drawString(font,"И ещё "+(entry.lines.size()-6)+" строк...",x+14,yy,0xFF9BA7BC,false);
        super.render(g,mx,my,partial);
    }
    @Override public boolean isPauseScreen(){return false;}
}
