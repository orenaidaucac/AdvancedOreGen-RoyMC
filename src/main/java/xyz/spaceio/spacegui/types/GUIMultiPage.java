/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package xyz.spaceio.spacegui.types;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.bukkit.entity.Player;
import xyz.spaceio.spacegui.SpaceGUI;
import xyz.spaceio.spacegui.helpers.CustomHeads;
import xyz.spaceio.spacegui.helpers.StackBuilder;
import xyz.spaceio.spaceitem.DecorationMaterial;
import xyz.spaceio.spaceitem.SpaceItem;

public class GUIMultiPage {
    private List<SpaceGUI> pages = new ArrayList<SpaceGUI>();
    private List<SpaceItem> itemList = new ArrayList<SpaceItem>();
    private SpaceItem itemPreviousPage = new SpaceItem().setStack(new StackBuilder(CustomHeads.CustomHead.ARROW_LEFT).setDisplayname("&e<-"));
    private int slotItemPreviousPage = 45;
    private SpaceItem itemNextPage = new SpaceItem().setStack(new StackBuilder(CustomHeads.CustomHead.ARROW_RIGHT).setDisplayname("&e->"));
    private int slotItemNextPage = 53;
    private SpaceItem itemBackground = new SpaceItem().setStack(DecorationMaterial.LIGHT_BLUE_STAINED_GLASS_PANE.get());
    private HashMap<Integer, SpaceItem> fixedOptionItems = new HashMap();
    private String titleFormat;

    public GUIMultiPage(String string) {
        this.titleFormat = string;
    }

    public SpaceItem getItemBackground() {
        return this.itemBackground;
    }

    public void setItemBackground(SpaceItem spaceItem) {
        this.itemBackground = spaceItem;
    }

    public void addItem(SpaceItem spaceItem) {
        this.itemList.add(spaceItem);
    }

    public void build() {
        int n = this.itemList.size();
        int n2 = (int)Math.ceil((double)n / 45.0);
        Iterator<SpaceItem> iterator = this.itemList.iterator();
        for (int i = 0; i < n2; ++i) {
            SpaceGUI spaceGUI = new SpaceGUI().size(54).title(String.format(this.titleFormat, i + 1, n2));
            this.pages.add(spaceGUI);
            this.addNavigationItems(spaceGUI, i == 0, i == n2 - 1);
            for (int j = 0; j < 45 && iterator.hasNext(); ++j) {
                SpaceItem spaceItem = iterator.next();
                iterator.remove();
                spaceGUI.addItem(spaceItem, j);
            }
        }
    }

    private void addNavigationItems(SpaceGUI spaceGUI, boolean bl, boolean bl2) {
        spaceGUI.fillBackground(this.itemBackground);
        SpaceItem spaceItem2 = this.itemPreviousPage.addAction((player, clickAction) -> this.getPage(this.getPageNum(clickAction.view.spaceGUI) - 1).ifPresent(spaceGUI -> spaceGUI.open((Player)player)));
        if (!bl) {
            spaceGUI.addItem(spaceItem2, this.slotItemPreviousPage);
        }
        SpaceItem spaceItem3 = this.itemNextPage.addAction((player, clickAction) -> this.getPage(this.getPageNum(clickAction.view.spaceGUI) + 1).ifPresent(spaceGUI -> spaceGUI.open((Player)player)));
        if (!bl2) {
            spaceGUI.addItem(spaceItem3, this.slotItemNextPage);
        }
        this.fixedOptionItems.forEach((n, spaceItem) -> spaceGUI.addItem((SpaceItem)spaceItem, n + 45));
    }

    public void addOptionItem(SpaceItem spaceItem, int n) {
        this.fixedOptionItems.put(n, spaceItem);
    }

    private int getPageNum(SpaceGUI spaceGUI) {
        return this.pages.indexOf(spaceGUI);
    }

    public Optional<SpaceGUI> getPage(int n) {
        if (this.pages.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(this.pages.get(n));
    }

    public Optional<SpaceGUI> getFirstPage() {
        return this.getPage(0);
    }

    public List<SpaceGUI> getPages() {
        return this.pages;
    }

    public SpaceItem getItemPreviousPage() {
        return this.itemPreviousPage;
    }

    public void setItemPreviousPage(SpaceItem spaceItem) {
        this.itemPreviousPage = spaceItem;
    }

    public SpaceItem getItemNextPage() {
        return this.itemNextPage;
    }

    public void setItemNextPage(SpaceItem spaceItem) {
        this.itemNextPage = spaceItem;
    }

    public int getSlotItemPreviousPage() {
        return this.slotItemPreviousPage;
    }

    public void setSlotItemPreviousPage(int n) {
        this.slotItemPreviousPage = n;
    }

    public int getSlotItemNextPage() {
        return this.slotItemNextPage;
    }

    public void setSlotItemNextPage(int n) {
        this.slotItemNextPage = n;
    }
}

