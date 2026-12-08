/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.milkbowl.vault.economy.Economy
 *  net.milkbowl.vault.economy.EconomyResponse
 *  net.milkbowl.vault.permission.Permission
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.RegisteredServiceProvider
 */
package xyz.spaceio.AdvancedOreGen;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyManager {
    private Economy economy;
    private Permission permission;
    private boolean economyEnabled = false;
    private boolean permissionEnabled = false;

    public EconomyManager() {
        this.setupEconomy();
        this.setupPermission();
    }

    private boolean setupEconomy() {
        if (!Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            return false;
        }
        RegisteredServiceProvider registeredServiceProvider = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (registeredServiceProvider == null) {
            return false;
        }
        this.economy = (Economy)registeredServiceProvider.getProvider();
        this.economyEnabled = this.economy != null;
        return this.economyEnabled;
    }

    private boolean setupPermission() {
        if (!Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            return false;
        }
        RegisteredServiceProvider registeredServiceProvider = Bukkit.getServicesManager().getRegistration(Permission.class);
        if (registeredServiceProvider == null) {
            return false;
        }
        this.permission = (Permission)registeredServiceProvider.getProvider();
        this.permissionEnabled = this.permission != null;
        return this.permissionEnabled;
    }

    public boolean isEconomyEnabled() {
        return this.economyEnabled && this.economy != null;
    }

    public boolean isPermissionEnabled() {
        return this.permissionEnabled && this.permission != null;
    }

    public boolean hasEnough(Player player, double d) {
        if (!this.isEconomyEnabled()) {
            return false;
        }
        return this.economy.has((OfflinePlayer)player, d);
    }

    public double getBalance(Player player) {
        if (!this.isEconomyEnabled()) {
            return 0.0;
        }
        return this.economy.getBalance((OfflinePlayer)player);
    }

    public boolean withdraw(Player player, double d) {
        if (!this.isEconomyEnabled()) {
            return false;
        }
        EconomyResponse economyResponse = this.economy.withdrawPlayer((OfflinePlayer)player, d);
        return economyResponse.transactionSuccess();
    }

    public boolean grantPermission(Player player, String string) {
        if (!this.isPermissionEnabled()) {
            return false;
        }
        return this.permission.playerAdd(player, string);
    }

    public String formatCurrency(double d) {
        if (!this.isEconomyEnabled()) {
            return String.format("%.2f", d);
        }
        return this.economy.format(d);
    }
}

