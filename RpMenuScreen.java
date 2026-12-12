package ru.rpmrp.assistant;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.stream.Collectors;

public class RpMenuScreen extends Screen {
    private String category = "Все";
    private int page = 0;
    private int dragIndex = -1;
    private final int pageSize = 6;
    private List<RpEntry> shown = new ArrayList<>();
    private static final String[] CATEGORIES = {"Все","Общее","Общение","Работа","Медицина","Полиция","FIB","Транспорт","Другое"};
    public RpMenuScreen() { super(Component.literal("RPM RP Assistant")); }
    @Override protected void init() {
        int left = width/2-300, top=height/2-190;
        searchBox = new net.minecraft.client.gui.components.EditBox(font, left+165, top+8, 160, 24, Component.literal("Поиск"));
        searchBox.setHint(Component.literal("Поиск по названию..."));
        searchBox.setResponder(value -> { searchText = value == null ? "" : value.toLowerCase(java.util.Locale.ROOT); page = 0; refresh(); });
        addRenderableWidget(searchBox);
        addRenderableWidget(Button.builder(Component.literal("+ Новая отыгровка"), b -> minecraft.setScreen(new RpEditorScreen(null))).bounds(left+420,top+8,170,24).build());
        addRenderableWidget(Button.builder(Component.literal("Избранное"), b -> { category="★ Избранное"; page=0; refresh(); }).bounds(left+240,top+8,100,24).build());
        addRenderableWidget(Button.builder(Component.literal("Экспорт"), b -> export()).bounds(left+345,top+8,70,24).build());
        addRenderableWidget(Button.builder(Component.literal("Импорт"), b -> importFile()).bounds(left+345,top+36,70,24).build());
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> {page=Math.max(0,page-1); refresh();}).bounds(left+420,top+346,35,22).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> {page++; refresh();}).bounds(left+555,top+346,35,22).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose()).bounds(left+480,top+346,70,22).build());
        for (int i=0;i<CATEGORIES.length;i++) {
            final String c=CATEGORIES[i];
            addRenderableWidget(Button.builder(Component.literal((c.equals(category) ? "» " : "") + c), b -> {category=c;page=0;refresh();})
                .bounds(left+10,top+48+i*31,145,26).build());
        }
        refresh();
    }
    private void refresh() {
        shown = RpData.all().stream()
            .filter(e -> category.equals("Все") || (category.equals("★ Избранное") ? e.favorite : category.equals(e.category)))
            .filter(e -> searchText.isBlank() || (e.title != null && e.title.toLowerCase(java.util.Locale.ROOT).contains(searchText))
                || (e.category != null && e.category.toLowerCase(java.util.Locale.ROOT).contains(searchText))
                || e.lines.stream().anyMatch(line -> line != null && line.toLowerCase(java.util.Locale.ROOT).contains(searchText)))
            .collect(Collectors.toList());
        int max=Math.max(0,(shown.size()-1)/pageSize); page=Math.min(page,max);
    }
    private void export() { try { RpData.exportTo(minecraft.gameDirectory.toPath().resolve("config/rpmrpassistant-export.json")); } catch(Exception e){e.printStackTrace();} }
    private void importFile() { try { RpData.importFrom(minecraft.gameDirectory.toPath().resolve("config/rpmrpassistant-export.json")); refresh(); } catch(Exception e){e.printStackTrace();} }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g);
        int x=width/2-300,y=height/2-190;
        g.fill(x,y,x+600,y+380,0xF011151D);
        g.fill(x,y,x+600,y+3,0xFF7C8DFF);
        g.drawString(font,"RPM RP ASSISTANT",x+16,y+15,0xFFFFFFFF,false);
        g.drawString(font,"Библиотека RP-отыгровок",x+16,y+29,0xFF9BA7BC,false);
        g.fill(x+165,y+48,x+590,y+335,0xFF1B202B);
        g.drawString(font,"Категории",x+15,y+48,0xFFB8C2D8,false);
        g.drawString(font,category,x+180,y+58,0xFFFFFFFF,false);
        int start=page*pageSize;
        for(int i=0;i<pageSize && start+i<shown.size();i++){
            RpEntry e=shown.get(start+i); int ry=y+83+i*40;
            g.fill(x+176,ry,x+580,ry+34,0xFF252C39);
            if(i==dragIndex) g.fill(x+176,ry,x+580,ry+2,0xFF91A4FF);
            g.drawString(font,(e.favorite?"★ ":"")+e.title,x+187,ry+6,0xFFF0F2F7,false);
            g.drawString(font,e.category+"  ·  "+e.lines.size()+" строк",x+187,ry+19,0xFF9BA7BC,false);
            g.drawString(font,"Открыть",x+520,ry+11,0xFFB6C5FF,false);
        }
        g.drawString(font, shown.isEmpty() ? "Ничего не найдено. Измени запрос или категорию." : "Перетаскивай записи, чтобы менять порядок",x+176,y+324,0xFF8994A8,false);
        g.drawString(font,"Найдено: "+shown.size(),x+176,y+353,0xFFB8C2D8,false);
        g.drawString(font,"Страница "+(page+1)+" / "+Math.max(1,(shown.size()+pageSize-1)/pageSize),x+455,y+353,0xFFB8C2D8,false);
        super.render(g,mx,my,partial);
    }
    @Override public boolean mouseClicked(double mx,double my,int button) {
        int x=width/2-300,y=height/2-190;
        if(mx>=x+176 && mx<=x+580 && my>=y+83 && my<y+323) {
            int idx=(int)((my-(y+83))/40)+page*pageSize;
            if(idx>=0 && idx<shown.size() && button==0) { dragIndex=idx; didDrag=false; return true; }
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy) {
        if(dragIndex>=0 && mx>=width/2-124 && mx<=width/2+280 && my>=height/2-107 && my<=height/2+133) {
            int local=(int)((my-(height/2-107))/40); int target=page*pageSize+Math.max(0,Math.min(pageSize-1,local));
            if(target>=0 && target<shown.size() && target!=dragIndex) {
                RpEntry e=shown.get(dragIndex); RpData.all().remove(e); RpData.all().add(Math.min(target,RpData.all().size()),e); RpData.save(); refresh(); dragIndex=target; didDrag=true;
            }
            return true;
        }
        return super.mouseDragged(mx,my,button,dx,dy);
    }
    @Override public boolean mouseReleased(double mx,double my,int button) {
        if(dragIndex>=0 && !didDrag && dragIndex<shown.size()) {
            RpEntry selected=shown.get(dragIndex);
            dragIndex=-1;
            minecraft.setScreen(new RpDetailScreen(selected));
            return true;
        }
        dragIndex=-1; didDrag=false;
        return super.mouseReleased(mx,my,button);
    }
    @Override public boolean isPauseScreen() { return false; }
}
