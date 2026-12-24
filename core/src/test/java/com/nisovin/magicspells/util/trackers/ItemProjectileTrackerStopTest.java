package com.nisovin.magicspells.util.trackers;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.instant.ItemProjectileSpell;
import com.nisovin.magicspells.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ItemProjectileTrackerStopTest {

	/** The remove-delay task and a late landing task both call stop() on a projectile that already ended. */
	@Test
	void endEffectPlaysOnceHoweverOftenItIsStopped() {
		ItemProjectileSpell spell = mock(ItemProjectileSpell.class);
		Item item = mock(Item.class);
		Location end = new Location(null, 1, 2, 3);
		when(item.getLocation()).thenReturn(end);

		ItemProjectileTracker tracker = new ItemProjectileTracker(mock(Entity.class), new Location(null, 0, 0, 0), 1f, null);
		tracker.setSpell(spell);
		tracker.setEntity(item);
		Set<ItemProjectileTracker> trackers = new HashSet<>(Set.of(tracker));

		try (MockedStatic<ItemProjectileSpell> spells = mockStatic(ItemProjectileSpell.class);
			 MockedStatic<MagicSpells> plugin = mockStatic(MagicSpells.class)) {
			spells.when(ItemProjectileSpell::getProjectileTrackers).thenReturn(trackers);
			tracker.stop();
			tracker.stop();
			tracker.stop();
		}

		verify(spell, times(1)).playEffects(eq(EffectPosition.DELAYED), eq(end), any(SpellData.class));
		verify(item).remove();
		assertTrue(trackers.isEmpty());
	}

}
