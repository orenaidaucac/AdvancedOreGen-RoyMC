/*
 * Decompiled with CFR 0.152.
 */
package xyz.spaceio.spacegui.helpers;

import java.util.ArrayList;
import java.util.List;
import xyz.spaceio.spacegui.SpaceGUI;
import xyz.spaceio.spacegui.helpers.Helper;
import xyz.spaceio.spaceitem.SpaceItem;

public class Row
implements Helper {
    private List<SpaceItem> itemList = new ArrayList<SpaceItem>();
    private int rowNum = 0;
    private Align align;
    final int[] PATTERN = new int[]{15, 55, 73, 23, 170, 23, 73, 55, 15};

    public Row(int n, Align align) {
        this.rowNum = n;
        this.align = align;
    }

    public Row addItem(SpaceItem spaceItem) {
        if (this.itemList.size() > 8) {
            return this;
        }
        this.itemList.add(spaceItem);
        return this;
    }

    @Override
    public void apply(SpaceGUI spaceGUI) {
        if (this.itemList.size() == 9 || this.itemList.size() == 0) {
            this.align = Align.LEFT;
        }
        switch (this.align) {
            case LEFT: {
                int n = 0;
                for (SpaceItem spaceItem : this.itemList) {
                    spaceGUI.addItem(spaceItem, this.rowNum * 9 + n);
                    ++n;
                }
                break;
            }
            case RIGHT: {
                int n = 9 - this.itemList.size();
                for (SpaceItem spaceItem : this.itemList) {
                    spaceGUI.addItem(spaceItem, this.rowNum * 9 + n);
                    ++n;
                }
                break;
            }
            case SPACE_BETWEEN: {
                int n = 0;
                for (int i = 0; i < 9; ++i) {
                    if ((this.PATTERN[i] >> 8 - this.itemList.size() & 1) == 0) continue;
                    spaceGUI.addItem(this.itemList.get(n), i + this.rowNum * 9);
                    ++n;
                }
                break;
            }
        }
    }

    public void clear() {
        this.itemList.clear();
    }

    public List<SpaceItem> getItems() {
        return this.itemList;
    }

    public static enum Align {
        SPACE_BETWEEN,
        LEFT,
        RIGHT;

    }
}

