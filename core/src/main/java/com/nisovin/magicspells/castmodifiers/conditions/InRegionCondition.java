package com.nisovin.magicspells.castmodifiers.conditions;

import org.bukkit.World;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import com.sneakyplots.api.SneakyPlotsApi;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.castmodifiers.conditions.util.DependsOn;

/**
 * {@code inregion <world>:<id>}: inside the SneakyPlots area (plot or zone) with this id, or on a plot of the district
 * with it. SneakyPlots owns the city's districts and plots; WorldGuard's regions of the same names are out of date, and
 * are only asked for an id SneakyPlots has no area for.
 */
@DependsOn(plugin = "WorldGuard")
public class InRegionCondition extends Condition {

	private String worldName;
	private String regionName;

	@Override
	public boolean initialize(String var) {
		if (var == null || var.isEmpty()) return false;
		String[] split = var.split(":");
		if (split.length == 2) {
			worldName = split[0];
			regionName = split[1];
			return true;
		}
		return false;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return checkRegion(caster.getLocation());
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkRegion(target.getLocation());
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return checkRegion(location);
	}

	private boolean checkRegion(Location location) {
		if (location == null) return false;
		World locationWorld = location.getWorld();
		if (locationWorld == null) return false;

		World world = Bukkit.getWorld(worldName);
		if (world == null) return false;
		if (world != locationWorld) return false;

		if (Bukkit.getPluginManager().isPluginEnabled("SneakyPlots")) {
			Boolean inside = Plots.isIn(location, regionName);
			if (inside != null) return inside;
		}

		RegionManager regionManager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
		if (regionManager == null) return false;

		ProtectedRegion region = regionManager.getRegion(regionName);
		return region != null && region.contains(location.getBlockX(), location.getBlockY(), location.getBlockZ());
	}

	/** Touches SneakyPlots' classes; only loaded once it's known to be on. */
	private static final class Plots {

		/** Null when SneakyPlots has no area with this id, or hasn't loaded its areas yet. */
		private static Boolean isIn(Location location, String id) {
			SneakyPlotsApi api = Bukkit.getServicesManager().load(SneakyPlotsApi.class);
			if (api == null || api.area(id) == null) return null;
			return api.isIn(location, id);
		}

	}

}
