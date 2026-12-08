/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 */
package net.wesjd.anvilgui.version;

import net.wesjd.anvilgui.version.VersionWrapper;
import org.bukkit.Bukkit;

public class VersionMatcher {
    public VersionWrapper match() {
        String string = Bukkit.getServer().getClass().getPackage().getName();
        String string2 = !string.contains(".v") ? "Paper" : string.split("\\.")[3].substring(1);
        try {
            return (VersionWrapper)Class.forName(this.getClass().getPackage().getName() + ".Wrapper" + string2).getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
        }
        catch (ClassNotFoundException classNotFoundException) {
            throw new IllegalStateException("AnvilGUI does not support server version \"" + string2 + "\"", classNotFoundException);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            throw new IllegalStateException("Failed to instantiate version wrapper for version " + string2, reflectiveOperationException);
        }
    }
}

