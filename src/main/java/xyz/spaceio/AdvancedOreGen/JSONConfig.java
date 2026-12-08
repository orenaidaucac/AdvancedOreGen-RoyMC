/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  org.bukkit.plugin.Plugin
 */
package xyz.spaceio.AdvancedOreGen;

import com.google.gson.Gson;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Type;
import org.bukkit.plugin.Plugin;

public class JSONConfig {
    File data;
    Type type;
    Object obj;

    public JSONConfig(Object object, Class<?> clazz, Plugin plugin) {
        this.data = new File(plugin.getDataFolder().getPath() + "/" + clazz.getSimpleName() + ".json");
        this.type = clazz;
    }

    public String getJson(Object object) {
        Gson gson = new Gson();
        return gson.toJson(object, this.type);
    }

    public long saveToDisk(Object object) {
        Gson gson = new Gson();
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(this.data);
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);
            objectOutputStream.writeObject(gson.toJson(object, this.type));
            fileOutputStream.close();
            objectOutputStream.close();
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
        return this.data.length();
    }

    public Object get() {
        Object object = null;
        if (this.data.exists()) {
            try {
                FileInputStream fileInputStream = new FileInputStream(this.data);
                ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
                Gson gson = new Gson();
                object = gson.fromJson((String)objectInputStream.readObject(), this.type);
                objectInputStream.close();
                fileInputStream.close();
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
            return object;
        }
        return null;
    }
}

