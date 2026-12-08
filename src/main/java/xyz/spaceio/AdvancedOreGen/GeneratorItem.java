/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.annotations.SerializedName
 *  org.bukkit.configuration.serialization.ConfigurationSerializable
 */
package xyz.spaceio.AdvancedOreGen;

import com.google.gson.annotations.SerializedName;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import xyz.spaceio.AdvancedOreGen.Main;

public class GeneratorItem
implements ConfigurationSerializable {
    @SerializedName(value="name")
    private String name;
    @SerializedName(value="damage")
    private Byte damage = 0;
    @SerializedName(value="chance")
    private double chance = 0.0;
    @SerializedName(value="CustomItemName")
    private String customItemName;
    private static NumberFormat formatter = DecimalFormat.getInstance(Locale.US);

    public GeneratorItem(String string, byte by, double d) {
        this.name = string;
        this.damage = by;
        this.chance = d;
    }

    @Deprecated
    public GeneratorItem(String string) {
        Matcher matcher = Pattern.compile("(?<=#)([a-z_]+)").matcher(string);
        if (matcher.find()) {
            this.setCustomItemName("itemsadder:" + matcher.group());
        }
        if ((matcher = Pattern.compile("(?<=!)([0-9]+)").matcher(string)).find()) {
            this.setDamage(Byte.parseByte(matcher.group()));
        }
        if (string.contains(":")) {
            String[] stringArray = string.split(":");
            this.chance = Double.parseDouble(stringArray[stringArray.length - 1].replace(",", "."));
        }
        if (string.contains("#")) {
            this.setName(string.split("#")[0]);
        } else if (string.contains("!")) {
            this.setName(string.split("!")[0]);
        } else {
            this.setName(string.split(":")[0]);
        }
    }

    public String getName() {
        return this.name;
    }

    public void setName(String string) {
        this.name = string;
    }

    public Byte getDamage() {
        return this.damage;
    }

    public void setDamage(Byte by) {
        this.damage = by;
    }

    public double getChance() {
        return this.chance;
    }

    public void setChance(double d) {
        this.chance = d;
        Main.saveGeneratorsToYMLOnDisk();
    }

    @Deprecated
    public String getString() {
        String string = this.getName();
        if (this.getCustomItemName() != null) {
            string = string + "#" + this.getCustomItemName().replace("itemsadder:", "");
        }
        if (this.getDamage() != 0) {
            string = string + "!" + this.getDamage();
        }
        string = string + ":" + formatter.format(this.getChance());
        return string;
    }

    public String getCustomItemName() {
        return this.customItemName;
    }

    public void setCustomItemName(String string) {
        this.customItemName = string;
    }

    public static GeneratorItem deserialize(Map<String, Object> map) {
        GeneratorItem generatorItem = new GeneratorItem((String)map.get("material"), (byte)((Integer)map.getOrDefault("damage", 0)).intValue(), (Double)map.get("chance"));
        generatorItem.customItemName = (String)map.get("customItemName");
        return generatorItem;
    }

    public static GeneratorItem valueOf(Map<String, Object> map) {
        return GeneratorItem.deserialize(map);
    }

    public Map<String, Object> serialize() {
        TreeMap<String, Object> treeMap = new TreeMap<String, Object>();
        if (this.damage != 0) {
            treeMap.put("damage", this.damage);
        }
        treeMap.put("chance", this.chance);
        if (this.customItemName != null) {
            treeMap.put("customItemName", this.customItemName);
        }
        treeMap.put("material", this.name);
        return treeMap;
    }
}

