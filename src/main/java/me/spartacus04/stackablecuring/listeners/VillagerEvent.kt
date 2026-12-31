package me.spartacus04.stackablecuring.listeners

import de.tr7zw.nbtapi.NBT
import de.tr7zw.nbtapi.NBTCompoundList
import me.spartacus04.colosseum.ColosseumPlugin
import me.spartacus04.colosseum.listeners.ColosseumListener
import me.spartacus04.stackablecuring.StackableCuring.Companion.CONFIG
import me.spartacus04.stackablecuring.villager.getMajorPositiveGossip
import me.spartacus04.stackablecuring.villager.getProfessionKey
import me.spartacus04.stackablecuring.villager.increaseMajorPositiveGossip
import me.spartacus04.stackablecuring.villager.resetGossips
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Entity
import org.bukkit.entity.Villager
import org.bukkit.entity.ZombieVillager
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityTransformEvent
import org.bukkit.event.player.PlayerInteractAtEntityEvent

internal class VillagerEvent(val plugin: ColosseumPlugin) : ColosseumListener(plugin) {
    @EventHandler
    fun onPlayerInteractAtEntityEvent(e: PlayerInteractAtEntityEvent) {
        when (e.rightClicked) {
            is Villager -> {
                val villager = e.rightClicked as Villager
                if(!CONFIG.UNINSTALL_MODE) return
                
                if(CONFIG.DISABLE_PRICE_PENALTY) villager.recipes.forEach { it.demand = 0 }
                villager.resetGossips()
            }
            is ZombieVillager -> {
                val zombieVillager = e.rightClicked as ZombieVillager
                if(!CONFIG.UNINSTALL_MODE) return
                
                zombieVillager.resetGossips()
            }
        }
    }

    @EventHandler
    fun onVillagerTransformEvent(e: EntityTransformEvent) {
        if(CONFIG.UNINSTALL_MODE) return
        
        if(e.transformReason != EntityTransformEvent.TransformReason.CURED) return

        val zombieVillager = e.entity as? ZombieVillager ?: return
        val curedVillager = e.transformedEntity as? Villager ?: return
        val player = zombieVillager.conversionPlayer ?: return

        if(zombieVillager.getProfessionKey().uppercase() in CONFIG.VILLAGER_BLACKLIST) return

        val lastMajorGossipValue = zombieVillager.getMajorPositiveGossip(player)

        // If the last major gossip value is 0, we don't need to do anything as the villager was never cured before
        if(lastMajorGossipValue == 0) return

        plugin.scheduler.runTaskLater(curedVillager, {
            curedVillager.increaseMajorPositiveGossip(player, 20)
        }, 1)
    }
}
