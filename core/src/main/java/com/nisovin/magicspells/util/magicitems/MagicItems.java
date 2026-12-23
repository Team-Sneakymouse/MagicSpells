package com.nisovin.magicspells.util.magicitems;

import org.bukkit.inventory.ItemStack;

import com.sneakyitems.util.magicitems.MagicItem;

/**
 * The magic items live in SneakyItems. Older plugins (SneakyVendingMachines, SneakyToaster, SneakyDragonBands,
 * SneakyRansomNotes, SneakyTowerOfUltimateWizardy, SneakyDangerRoom) still look them up here by name through
 * reflection, so these two lookups are passed on. New code uses SneakyItemsAPI.
 */
@Deprecated
public final class MagicItems {

	private MagicItems() {}

	public static MagicItem getMagicItemByInternalName(String internalName) {
		return com.sneakyitems.util.magicitems.MagicItems.getMagicItemByInternalName(internalName);
	}

	public static ItemStack getItemByInternalName(String internalName) {
		return com.sneakyitems.util.magicitems.MagicItems.getItemByInternalName(internalName);
	}

}
