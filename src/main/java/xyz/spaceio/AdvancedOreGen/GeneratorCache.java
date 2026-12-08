/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.annotations.SerializedName
 */
package xyz.spaceio.AdvancedOreGen;

import com.google.gson.annotations.SerializedName;
import java.util.HashMap;
import java.util.UUID;

public class GeneratorCache {
    @SerializedName(value="cachedGenerators")
    private HashMap<UUID, String> cachedGenerators = new HashMap();

    public void addGenerator(UUID uUID, String string) {
        this.cachedGenerators.put(uUID, string);
    }

    public String getGenerator(UUID uUID) {
        return this.cachedGenerators.get(uUID);
    }

    public boolean isCached(UUID uUID) {
        return this.cachedGenerators.containsKey(uUID);
    }
}

