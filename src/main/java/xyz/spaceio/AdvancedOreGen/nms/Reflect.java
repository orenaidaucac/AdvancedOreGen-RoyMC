/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 */
package xyz.spaceio.AdvancedOreGen.nms;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class Reflect {
    public static final Class<?> NBTTagCompound = Reflect.getNMSClass("NBTTagCompound");
    public static final Class<?> CraftItemStack = Reflect.getCBClass("inventory", "CraftItemStack");
    public static final Class<?> ItemStack = Reflect.getNMSClass("ItemStack");

    public static Version getServerVersion() {
        return Version.fromString(Reflect.getVersion());
    }

    public static Version getProtocolVersion(Player player) {
        return Version.UNKNOWN;
    }

    public static Constructor<?> getConstructor(Class<?> clazz, Class<?>[] classArray) {
        try {
            return clazz.getConstructor(classArray);
        }
        catch (NoSuchMethodException noSuchMethodException) {
            return null;
        }
    }

    public static boolean isCastable(Object object, Class<?> clazz) {
        try {
            clazz.cast(object);
            return true;
        }
        catch (ClassCastException classCastException) {
            return false;
        }
    }

    public static Object getNMSPlayer(Player player) {
        try {
            Method method = player.getClass().getMethod("getHandle", new Class[0]);
            return method.invoke(player, new Object[0]);
        }
        catch (Exception exception) {
            return null;
        }
    }

    public static Method getMethod(Method method) {
        method.setAccessible(true);
        return method;
    }

    public static void sendPacket(Player player, Object object) {
        try {
            Method method = player.getClass().getMethod("getHandle", new Class[0]);
            Object object2 = method.invoke(player, new Object[0]);
            Field field = object2.getClass().getField("playerConnection");
            Object object3 = field.get(object2);
            Method method2 = object3.getClass().getMethod("sendPacket", Reflect.getNMSClass("Packet"));
            method2.invoke(object3, object);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static Field getField(Field field) {
        field.setAccessible(true);
        return field;
    }

    public static String getVersion() {
        return Bukkit.getServer().getClass().getPackage().getName().substring(23) + ".";
    }

    public static Class<?> getNMSClass(String string) {
        String string2 = "net.minecraft.server." + Reflect.getVersion() + string;
        try {
            return Class.forName(string2);
        }
        catch (ClassNotFoundException classNotFoundException) {
            return null;
        }
    }

    public static Class<?> getCBClass(String string, String string2) {
        String string3 = "org.bukkit.craftbukkit." + Reflect.getVersion() + string + "." + string2;
        try {
            return Class.forName(string3);
        }
        catch (ClassNotFoundException classNotFoundException) {
            return null;
        }
    }

    public static enum Version {
        UNKNOWN,
        v1_12,
        v1_11,
        v1_10,
        v1_9,
        v1_8,
        v1_7,
        v1_6,
        v1_5,
        v1_4,
        v1_3,
        v1_2,
        v1_1;


        public static Version fromString(String string) {
            String string2 = string.replace("v", "");
            if (string2.startsWith("1_1")) {
                return v1_1;
            }
            if (string2.startsWith("1_2")) {
                return v1_2;
            }
            if (string2.startsWith("1_3")) {
                return v1_3;
            }
            if (string2.startsWith("1_4")) {
                return v1_4;
            }
            if (string2.startsWith("1_5")) {
                return v1_5;
            }
            if (string2.startsWith("1_6")) {
                return v1_6;
            }
            if (string2.startsWith("1_7")) {
                return v1_7;
            }
            if (string2.startsWith("1_8")) {
                return v1_8;
            }
            if (string2.startsWith("1_9")) {
                return v1_9;
            }
            if (string2.startsWith("1_10")) {
                return v1_10;
            }
            if (string2.startsWith("1_11")) {
                return v1_11;
            }
            if (string2.startsWith("1_11")) {
                return v1_11;
            }
            if (string2.startsWith("1_12")) {
                return v1_12;
            }
            return UNKNOWN;
        }
    }
}

