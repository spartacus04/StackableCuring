package me.spartacus04.stackablecuring.villager

import de.tr7zw.nbtapi.NBT
import de.tr7zw.nbtapi.NBTCompoundList
import org.bukkit.OfflinePlayer
import org.bukkit.entity.AbstractVillager
import org.bukkit.entity.Entity
import org.bukkit.entity.ZombieVillager

/**
* In API versions 1.20.6 and earlier, Villager.Profession is a class.
* In versions 1.21 and later, it is an interface.
* This method uses reflection to get the profession.key.key field of the villager.
* 
* @return The profession name of the villager.
*/
fun ZombieVillager.getProfessionKey(): String {
    val profession = this::class.java.getMethod("getVillagerProfession").invoke(this)
    val key = profession::class.java.getMethod("getKey").invoke(profession)
    val keyKey = key::class.java.getMethod("getKey").invoke(key)
    return keyKey.toString()
}

/**
 * Gets the major positive gossip value of the villager for the given offline player.
 * 
 * @param offlinePlayer The offline player to get the gossip value for.
 * @return The major positive gossip value of the villager for the given offline player.    
 */
fun ZombieVillager.getMajorPositiveGossip(offlinePlayer: OfflinePlayer): Int =
    NBT.get<Int>(this) { nbt ->
        val zombieGossips = nbt.getCompoundList("Gossips") as NBTCompoundList

        val majorGossip = zombieGossips.find {
            it.getString("Type") == "major_positive" &&
                    it.getUUID("Target") == offlinePlayer.uniqueId
        }

        return@get majorGossip?.getInteger("Value") ?: 0
    }

/**
 * Increases the major positive gossip value of the villager for the given offline player by the given amount.
 * 
 * @param offlinePlayer The offline player to increase the gossip value for.
 * @param amount The amount to increase the gossip value by.
 */
fun AbstractVillager.increaseMajorPositiveGossip(offlinePlayer: OfflinePlayer, amount: Int) {
    NBT.modify(this) { nbt ->
        val gossips = nbt.getCompoundList("Gossips") as NBTCompoundList

        for(element in gossips) {
            if(element.getString("Type") == "major_positive" && element.getUUID("Target") == offlinePlayer.uniqueId) {
                element.setInteger("Value", element.getInteger("Value") + amount)
            }
        }
    }
}

private fun resetGossips(villagerLike: Entity) {
    NBT.modify(villagerLike) {
        val gossips = it.getCompoundList("Gossips")

        gossips.forEach { gossip ->
            if(gossip.getString("Type") != "major_positive") return@forEach
            if(gossip.getInteger("Value") > 20) gossip.setInteger("Value", 20)
        }
    }
}

/**
 * Resets the major positive gossip values of the villager to a maximum of 20.
 */
fun AbstractVillager.resetGossips() = resetGossips(this)

/**
 * Resets the major positive gossip values of the zombie villager to a maximum of 20.
 */
fun ZombieVillager.resetGossips() = resetGossips(this)