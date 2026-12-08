/*
 * Decompiled with CFR 0.152.
 */
package xyz.spaceio.spaceitem;

import java.util.function.Function;
import xyz.spaceio.spaceitem.SpaceItem;

public class ConditionalSpaceItemBuilder {
    private Function<Object, SpaceItem> itemPredicate;

    public void setBuilder(Function<Object, SpaceItem> function) {
        this.itemPredicate = function;
    }

    public SpaceItem apply(Object object) {
        SpaceItem spaceItem = this.itemPredicate.apply(object);
        return spaceItem;
    }
}

