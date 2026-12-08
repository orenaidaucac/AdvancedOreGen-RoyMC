/*
 * Decompiled with CFR 0.152.
 */
package xyz.spaceio.AdvancedOreGen;

public class Utils {

    public static enum Material113 {
        STATIONARY_LAVA(10),
        STATIONARY_WATER(9),
        WATER(8),
        LAVA(11),
        AIR(0);

        int id;

        private Material113(int n2) {
            this.id = n2;
        }

        int getID() {
            return this.id;
        }
    }
}

