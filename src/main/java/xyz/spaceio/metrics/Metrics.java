/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  io.papermc.paper.threadedregions.scheduler.AsyncScheduler
 *  io.papermc.paper.threadedregions.scheduler.ScheduledTask
 *  org.bukkit.plugin.Plugin
 */
package xyz.spaceio.metrics;

import com.google.gson.Gson;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.HttpsURLConnection;
import org.bukkit.plugin.Plugin;
import xyz.spaceio.metrics.Data;

public class Metrics {
    private Plugin plugin;
    private final Gson gson = new Gson();
    private String URL = "https://metrics.spaceio.xyz/update/%s";
    private final String VERSION = "1.0";
    private int REFRESH_INTERVAL = 600000;

    public Metrics(Plugin plugin) {
        Object object;
        this.plugin = plugin;
        try {
            object = Files.list(plugin.getDataFolder().getParentFile().toPath());
            try {
                boolean bl = object.filter(path -> Files.isRegularFile(path, new LinkOption[0])).anyMatch(path -> path.getFileName().toString().equalsIgnoreCase("disablemetrics"));
                if (bl) {
                    return;
                }
            }
            finally {
                if (object != null) {
                    object.close();
                }
            }
        }
        catch (IOException iOException) {
            return;
        }
        this.URL = String.format(this.URL, plugin.getName());
        object = () -> {
            String string = this.collectData();
            try {
                this.REFRESH_INTERVAL = this.sendData(string);
            }
            catch (Exception exception) {
                // empty catch block
            }
        };
        Runnable runnable = () -> {
            String string = this.collectData();
            try {
                this.sendData(string);
            }
            catch (Exception exception) {
                // empty catch block
            }
        };
        if (Metrics.isFolia()) {
            AsyncScheduler asyncScheduler = plugin.getServer().getAsyncScheduler();
            asyncScheduler.runDelayed(plugin, arg_0 -> Metrics.lambda$new$4((Runnable)object, arg_0), 5L, TimeUnit.SECONDS);
            asyncScheduler.runAtFixedRate(plugin, scheduledTask -> runnable.run(), (long)(this.REFRESH_INTERVAL / 1000), (long)(this.REFRESH_INTERVAL / 1000), TimeUnit.SECONDS);
        } else {
            plugin.getServer().getScheduler().runTaskLaterAsynchronously(plugin, (Runnable)object, 100L);
            plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, runnable, 20L * (long)(this.REFRESH_INTERVAL / 1000), 20L * (long)(this.REFRESH_INTERVAL / 1000));
        }
    }

    private String collectData() {
        Data data = new Data();
        for (Plugin plugin : this.plugin.getServer().getPluginManager().getPlugins()) {
            data.plugs.put(plugin.getName(), plugin.getDescription().getVersion());
        }
        data.onlinePlayers = this.plugin.getServer().getOnlinePlayers().size();
        data.serverVersion = this.getVersion();
        data.pluginVersion = this.plugin.getDescription().getVersion();
        data.pluginAuthors = this.plugin.getDescription().getAuthors();
        data.coreCnt = Runtime.getRuntime().availableProcessors();
        data.javaRuntime = System.getProperty("java.runtime.version");
        data.onlineMode = this.plugin.getServer().getOnlineMode();
        data.osName = System.getProperty("os.name");
        data.osArch = System.getProperty("os.arch");
        data.osVersion = System.getProperty("os.version");
        data.executableName = new File(Metrics.class.getProtectionDomain().getCodeSource().getLocation().getPath()).getName();
        if (data.osName.equals("Linux")) {
            data.linuxDistro = this.getDistro();
        }
        return this.gson.toJson((Object)data);
    }

    private int sendData(String string) {
        URL uRL = new URL(this.URL);
        HttpsURLConnection httpsURLConnection = (HttpsURLConnection)uRL.openConnection();
        httpsURLConnection.setRequestMethod("POST");
        httpsURLConnection.setRequestProperty("User-Agent", "Java/Bukkit");
        httpsURLConnection.setRequestProperty("Metrics-Version", this.VERSION);
        httpsURLConnection.setDoOutput(true);
        DataOutputStream dataOutputStream = new DataOutputStream(httpsURLConnection.getOutputStream());
        dataOutputStream.writeBytes(string);
        dataOutputStream.flush();
        dataOutputStream.close();
        return Integer.parseInt(httpsURLConnection.getHeaderField("interval-millis"));
    }

    private String getVersion() {
        try {
            return this.plugin.getServer().getMinecraftVersion();
        }
        catch (Exception exception) {
            String string = this.plugin.getServer().getClass().getPackage().getName();
            return string.substring(string.lastIndexOf(46) + 1);
        }
    }

    private String getDistro() {
        File file2 = new File("/etc/");
        File[] fileArray = new File[]{};
        if (file2.exists()) {
            fileArray = file2.listFiles((file, string) -> string.endsWith("-release"));
        }
        try {
            if (fileArray == null) {
                return "unknown";
            }
            File file3 = new File("/proc/version");
            if (file3.exists() && fileArray.length > 0) {
                fileArray = Arrays.copyOf(fileArray, fileArray.length + 1);
                fileArray[fileArray.length - 1] = file3;
            }
            for (File file4 : fileArray) {
                BufferedReader bufferedReader = new BufferedReader(new FileReader(file4));
                String string2 = null;
                string2 = bufferedReader.readLine();
                if (string2 != null) {
                    return string2;
                }
                bufferedReader.close();
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return "unknown";
    }

    private static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        }
        catch (ClassNotFoundException classNotFoundException) {
            return false;
        }
    }

    private static /* synthetic */ void lambda$new$4(Runnable runnable, ScheduledTask scheduledTask) {
        runnable.run();
    }
}

