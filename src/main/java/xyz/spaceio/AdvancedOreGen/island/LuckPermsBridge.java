package xyz.spaceio.AdvancedOreGen.island;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.context.DefaultContextKeys;
import net.luckperms.api.context.ImmutableContextSet;
import net.luckperms.api.event.EventBus;
import net.luckperms.api.event.EventSubscription;
import net.luckperms.api.event.node.NodeMutateEvent;
import net.luckperms.api.event.user.UserDataRecalculateEvent;
import net.luckperms.api.model.PermissionHolder;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.luckperms.api.query.QueryOptions;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * Isolated LuckPerms API bridge. Only loaded when LuckPerms is enabled.
 */
public class LuckPermsBridge {

    private final LuckPerms luckPerms;
    private final List<EventSubscription<?>> subscriptions = new ArrayList<>();

    public LuckPermsBridge() {
        RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if (provider == null) {
            throw new IllegalStateException("LuckPerms service provider not found");
        }
        this.luckPerms = provider.getProvider();
    }

    public void registerListeners(Consumer<UUID> onUserChange, Runnable onGroupChange) {
        EventBus eventBus = this.luckPerms.getEventBus();
        this.subscriptions.add(eventBus.subscribe(NodeMutateEvent.class, event -> {
            PermissionHolder target = event.getTarget();
            if (event.isUser() && target instanceof User) {
                onUserChange.accept(((User) target).getUniqueId());
            } else if (event.isGroup()) {
                onGroupChange.run();
            }
        }));
        this.subscriptions.add(eventBus.subscribe(UserDataRecalculateEvent.class, event -> {
            if (event.getUser() != null) {
                onUserChange.accept(event.getUser().getUniqueId());
            }
        }));
    }

    public void unregisterListeners() {
        for (EventSubscription<?> sub : this.subscriptions) {
            try {
                sub.close();
            } catch (Throwable ignored) {
            }
        }
        this.subscriptions.clear();
    }

    public CompletableFuture<User> loadUserAsync(UUID uuid) {
        User loaded = this.luckPerms.getUserManager().getUser(uuid);
        if (loaded != null) {
            return CompletableFuture.completedFuture(loaded);
        }
        return this.luckPerms.getUserManager().loadUser(uuid);
    }

    public QueryOptions buildQueryOptions(String worldName) {
        ImmutableContextSet staticCtx = this.luckPerms.getContextManager().getStaticContext();
        ImmutableContextSet.Builder builder = ImmutableContextSet.builder().addAll(staticCtx);
        if (worldName != null && !worldName.isEmpty()) {
            builder.add(DefaultContextKeys.WORLD_KEY, worldName);
        }
        return QueryOptions.contextual(builder.build());
    }

    public boolean hasPermission(User user, QueryOptions queryOptions, String permission) {
        if (user == null || permission == null || permission.isEmpty()) {
            return false;
        }
        return user.getCachedData().getPermissionData(queryOptions).checkPermission(permission).asBoolean();
    }

    public long findEarliestExpiryMillis(User user, QueryOptions queryOptions) {
        if (user == null) {
            return Long.MAX_VALUE;
        }
        long earliest = Long.MAX_VALUE;
        try {
            for (Node node : user.resolveInheritedNodes(queryOptions)) {
                if (node.hasExpiry() && !node.hasExpired()) {
                    Instant expiry = node.getExpiry();
                    if (expiry != null) {
                        long ms = expiry.toEpochMilli();
                        if (ms < earliest) {
                            earliest = ms;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return earliest;
    }
}
