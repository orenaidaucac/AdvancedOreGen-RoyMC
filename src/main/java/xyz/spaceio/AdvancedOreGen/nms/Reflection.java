/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 */
package xyz.spaceio.AdvancedOreGen.nms;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;

public final class Reflection {
    private static String OBC_PREFIX = Bukkit.getServer().getClass().getPackage().getName();
    private static String NMS_PREFIX = OBC_PREFIX.replace("org.bukkit.craftbukkit", "net.minecraft.server");
    private static String VERSION = OBC_PREFIX.replace("org.bukkit.craftbukkit", "").replace(".", "");
    private static Pattern MATCH_VARIABLE = Pattern.compile("\\{([^\\}]+)\\}");

    private Reflection() {
    }

    public static <T> FieldAccessor<T> getField(Class<?> clazz, String string, Class<T> clazz2) {
        return Reflection.getField(clazz, string, clazz2, 0);
    }

    public static <T> FieldAccessor<T> getField(String string, String string2, Class<T> clazz) {
        return Reflection.getField(Reflection.getClass(string), string2, clazz, 0);
    }

    public static <T> FieldAccessor<T> getField(Class<?> clazz, Class<T> clazz2, int n) {
        return Reflection.getField(clazz, null, clazz2, n);
    }

    public static <T> FieldAccessor<T> getField(String string, Class<T> clazz, int n) {
        return Reflection.getField(Reflection.getClass(string), clazz, n);
    }

    private static <T> FieldAccessor<T> getField(Class<?> clazz, String string, Class<T> clazz2, int n) {
        for (final Field field : clazz.getDeclaredFields()) {
            if (string != null && !field.getName().equals(string) || !clazz2.isAssignableFrom(field.getType()) || n-- > 0) continue;
            field.setAccessible(true);
            return new FieldAccessor<T>(){

                @Override
                public T get(Object object) {
                    try {
                        return field.get(object);
                    }
                    catch (IllegalAccessException illegalAccessException) {
                        throw new RuntimeException("Cannot access reflection.", illegalAccessException);
                    }
                }

                @Override
                public void set(Object object, Object object2) {
                    try {
                        field.set(object, object2);
                    }
                    catch (IllegalAccessException illegalAccessException) {
                        throw new RuntimeException("Cannot access reflection.", illegalAccessException);
                    }
                }

                @Override
                public boolean hasField(Object object) {
                    return field.getDeclaringClass().isAssignableFrom(object.getClass());
                }
            };
        }
        if (clazz.getSuperclass() != null) {
            return Reflection.getField(clazz.getSuperclass(), string, clazz2, n);
        }
        throw new IllegalArgumentException("Cannot find field with type " + clazz2);
    }

    public static MethodInvoker getMethod(String string, String string2, Class<?> ... classArray) {
        return Reflection.getTypedMethod(Reflection.getClass(string), string2, null, classArray);
    }

    public static MethodInvoker getMethod(Class<?> clazz, String string, Class<?> ... classArray) {
        return Reflection.getTypedMethod(clazz, string, null, classArray);
    }

    public static MethodInvoker getTypedMethod(Class<?> clazz, String string, Class<?> clazz2, Class<?> ... classArray) {
        for (final Method method : clazz.getDeclaredMethods()) {
            if (string != null && !method.getName().equals(string) || clazz2 != null && !method.getReturnType().equals(clazz2) || !Arrays.equals(method.getParameterTypes(), classArray)) continue;
            method.setAccessible(true);
            return new MethodInvoker(){

                @Override
                public Object invoke(Object object, Object ... objectArray) {
                    try {
                        return method.invoke(object, objectArray);
                    }
                    catch (Exception exception) {
                        throw new RuntimeException("Cannot invoke method " + method, exception);
                    }
                }
            };
        }
        if (clazz.getSuperclass() != null) {
            return Reflection.getMethod(clazz.getSuperclass(), string, classArray);
        }
        throw new IllegalStateException(String.format("Unable to find method %s (%s).", string, Arrays.asList(classArray)));
    }

    public static ConstructorInvoker getConstructor(String string, Class<?> ... classArray) {
        return Reflection.getConstructor(Reflection.getClass(string), classArray);
    }

    public static ConstructorInvoker getConstructor(Class<?> clazz, Class<?> ... classArray) {
        for (final Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            if (!Arrays.equals(constructor.getParameterTypes(), classArray)) continue;
            constructor.setAccessible(true);
            return new ConstructorInvoker(){

                @Override
                public Object invoke(Object ... objectArray) {
                    try {
                        return constructor.newInstance(objectArray);
                    }
                    catch (Exception exception) {
                        throw new RuntimeException("Cannot invoke constructor " + constructor, exception);
                    }
                }
            };
        }
        throw new IllegalStateException(String.format("Unable to find constructor for %s (%s).", clazz, Arrays.asList(classArray)));
    }

    public static Class<Object> getUntypedClass(String string) {
        Class<Object> clazz = Reflection.getClass(string);
        return clazz;
    }

    public static Class<?> getClass(String string) {
        return Reflection.getCanonicalClass(Reflection.expandVariables(string));
    }

    public static Class<?> getMinecraftClass(String string) {
        return Reflection.getCanonicalClass(NMS_PREFIX + "." + string);
    }

    public static Class<?> getCraftBukkitClass(String string) {
        return Reflection.getCanonicalClass(OBC_PREFIX + "." + string);
    }

    private static Class<?> getCanonicalClass(String string) {
        try {
            return Class.forName(string);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new IllegalArgumentException("Cannot find " + string, classNotFoundException);
        }
    }

    private static String expandVariables(String string) {
        StringBuffer stringBuffer = new StringBuffer();
        Matcher matcher = MATCH_VARIABLE.matcher(string);
        while (matcher.find()) {
            String string2 = matcher.group(1);
            String string3 = "";
            if ("nms".equalsIgnoreCase(string2)) {
                string3 = NMS_PREFIX;
            } else if ("obc".equalsIgnoreCase(string2)) {
                string3 = OBC_PREFIX;
            } else if ("version".equalsIgnoreCase(string2)) {
                string3 = VERSION;
            } else {
                throw new IllegalArgumentException("Unknown variable: " + string2);
            }
            if (string3.length() > 0 && matcher.end() < string.length() && string.charAt(matcher.end()) != '.') {
                string3 = string3 + ".";
            }
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(string3));
        }
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    public static interface FieldAccessor<T> {
        public T get(Object var1);

        public void set(Object var1, Object var2);

        public boolean hasField(Object var1);
    }

    public static interface MethodInvoker {
        public Object invoke(Object var1, Object ... var2);
    }

    public static interface ConstructorInvoker {
        public Object invoke(Object ... var1);
    }
}

