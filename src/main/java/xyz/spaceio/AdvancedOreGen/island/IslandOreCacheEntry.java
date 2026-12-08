package xyz.spaceio.AdvancedOreGen.island;

import java.util.Set;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IslandOreCacheEntry {
    private UUID islandId;
    private String generatorName;
    private UUID sourceMemberUuid;
    private String sourceMemberName;
    private String matchedPermission;
    private long updatedAt;
    private long earliestExpiryAt;
    private Set<UUID> memberUuids;
    private transient volatile boolean refreshing;

    public boolean hasTemporaryExpiry() {
        return this.earliestExpiryAt > 0L && this.earliestExpiryAt < Long.MAX_VALUE;
    }

    public boolean isTempExpired(long nowMillis) {
        return hasTemporaryExpiry() && nowMillis >= this.earliestExpiryAt;
    }
}
