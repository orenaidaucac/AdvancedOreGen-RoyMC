package xyz.spaceio.AdvancedOreGen;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import xyz.spaceio.AdvancedOreGen.GeneratorItem;
import xyz.spaceio.AdvancedOreGen.Main;

public class GeneratorConfig {
    @SerializedName(value="id")
    private int id = 0;
    @SerializedName(value="name")
    private String name;
    @SerializedName(value="permission")
    private String permission = ";";
    @SerializedName(value="iconItem")
    private Material iconItem;
    @SerializedName(value="unlock_islandLevel")
    private int unlock_islandLevel = 0;
    @SerializedName(value="replace_cobblestone")
    private boolean replaceCobblestone = true;
    @SerializedName(value="replace_basalt")
    private boolean replaceBasalt = true;
    @SerializedName(value="itemList")
    private List<GeneratorItem> itemList = new ArrayList<GeneratorItem>();
    @SerializedName(value="price")
    private double price = 0.0;

    public GeneratorConfig(String string, String string2, int n) {
        this.name = string;
        this.unlock_islandLevel = n;
        this.permission = string2;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int n) {
        this.id = n;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String string) {
        this.name = string;
    }

    public String getPermission() {
        return this.permission;
    }

    public void setPermission(String string) {
        this.permission = string;
        Main.saveGeneratorsToYMLOnDisk();
    }

    public int getUnlock_islandLevel() {
        return this.unlock_islandLevel;
    }

    public void setUnlock_islandLevel(int n) {
        this.unlock_islandLevel = n;
        Main.saveGeneratorsToYMLOnDisk();
    }

    public List<GeneratorItem> getItemList() {
        return this.itemList;
    }

    public void setItemList(List<GeneratorItem> list) {
        this.itemList = list;
        Main.saveGeneratorsToYMLOnDisk();
    }

    public GeneratorItem getItem(Material material, byte by, String string) {
        for (GeneratorItem generatorItem : this.itemList) {
            if (!generatorItem.getName().equals(material.name()) || generatorItem.getDamage() != by || generatorItem.getCustomItemName() != null && !generatorItem.getCustomItemName().equals(string)) continue;
            return generatorItem;
        }
        return null;
    }

    public void removeItem(Material material, byte by) {
        GeneratorItem generatorItem = null;
        for (GeneratorItem generatorItem2 : this.itemList) {
            if (!generatorItem2.getName().equals(material.name()) || generatorItem2.getDamage() != by) continue;
            generatorItem = generatorItem2;
        }
        if (generatorItem != null) {
            this.itemList.remove(generatorItem);
        }
    }

    public GeneratorItem addItem(Material material, byte by, double d) {
        GeneratorItem generatorItem = new GeneratorItem(material.name(), by, d);
        this.itemList.add(generatorItem);
        Main.saveGeneratorsToYMLOnDisk();
        return generatorItem;
    }

    public void changeChance(GeneratorItem generatorItem, double d) {
        generatorItem.setChance(d);
        Main.saveGeneratorsToYMLOnDisk();
    }

    public Material getIconItem() {
        return this.iconItem;
    }

    public void setIconItem(Material material) {
        this.iconItem = material;
    }

    public boolean isReplaceCobblestone() {
        return this.replaceCobblestone;
    }

    public void setReplaceCobblestone(boolean bl) {
        this.replaceCobblestone = bl;
    }

    public boolean isReplaceBasalt() {
        return this.replaceBasalt;
    }

    public void setReplaceBasalt(boolean bl) {
        this.replaceBasalt = bl;
    }

    public double getPrice() {
        return this.price;
    }

    public void setPrice(double d) {
        this.price = d;
        Main.saveGeneratorsToYMLOnDisk();
    }

    public void setPriceNoSave(double d) {
        this.price = d;
    }

    public GeneratorItem getRandom() {
        double d = ThreadLocalRandom.current().nextDouble() * 100.0;
        for (GeneratorItem generatorItem : this.getItemList()) {
            d -= generatorItem.getChance();
            if (d < 0.0) {
                return generatorItem;
            }
        }
        return !this.itemList.isEmpty() ? this.itemList.get(0) : new GeneratorItem("COBBLESTONE", (byte) 0, 0.0);
    }
}
