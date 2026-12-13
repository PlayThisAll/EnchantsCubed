package me.athlaeos.enchantssquared.managers;

import org.bukkit.scheduler.BukkitRunnable;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;

import me.athlaeos.enchantssquared.EnchantsSquared;
import me.athlaeos.enchantssquared.statuses.on_attacked.*;
import me.athlaeos.enchantssquared.statuses.on_damaged.*;
import me.athlaeos.enchantssquared.statuses.CustomStatus;

import java.util.function.Predicate;
import java.util.Collection;
import java.util.stream.Collectors;
import java.util.Comparator;

public class CustomStatusManager {
    private static CustomStatusManager manager;
    private final BiMap<Integer, CustomStatus> allStatuses;
    private Long tickCount = 0L;

    //I am basically ripping custom enchant manager because uh... yes. if it works there, it should work here?

    private CustomStatusManager() {
        new BukkitRunnable() {
            @Override
            public void run() {
                tickCount++;
            }
        }.runTaskTimer(EnchantsSquared.getPlugin(), 0L, 1L);

        allStatuses = HashBiMap.create();
        registerStatuses();
    }

    public Collection<CustomStatus> getStatusesMatchingFilter(Predicate<CustomStatus> filter){
        return allStatuses.values().stream().filter(filter).distinct()
                .sorted(Comparator.comparingInt(c -> c.getPriority().getPriority())).collect(Collectors.toList());
    }

    private void registerStatuses() {
        registerStatus(new VoidTouchedStatus(1, "void_touched"));
        registerStatus(new VoidStruckStatus(2, "void_struck"));
    }

    private void registerStatus(CustomStatus status) {
        allStatuses.put(status.getId(), status);
    }

    public Long getTickCount() {
        return this.tickCount;
    }

    public CustomStatus getStatusFromType(String status) {
        for (CustomStatus s : allStatuses.values()){
            if (s.getType().equals(status.toUpperCase())){
                return s;
            }
        }
        return null;
    }

    public static CustomStatusManager getInstance(){
        if (manager == null) manager = new CustomStatusManager();
        return manager;
    }
}