package com.nisovin.magicspells.spells.targeted;

import java.lang.reflect.Field;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellPreImpactEvent;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.SpellData;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.nisovin.magicspells.zones.NoMagicZoneManager;

import sun.misc.Unsafe;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Real missile tick; the tracker is allocated without the cast graph and only its fields are set. */
class HomingMissileTrackerTest {

	HomingMissileSpell spell;
	Runnable tracker;
	World world;
	LivingEntity shooter, target;
	MockedStatic<MagicSpells> plugin;
	MockedStatic<BlockUtils> blocks;
	MockedStatic<EventUtil> events;

	@BeforeEach
	void setup() throws Exception {
		plugin = mockStatic(MagicSpells.class);
		blocks = mockStatic(BlockUtils.class);
		events = mockStatic(EventUtil.class);

		world = mock(World.class);
		when(world.getBlockAt(any(Location.class))).thenReturn(mock(Block.class));
		shooter = entityAt(0);
		target = entityAt(10);

		spell = mock(HomingMissileSpell.class);
		set(spell, "zoneManager", mock(NoMagicZoneManager.class));
		set(spell, "targetRelativeOffset", new Vector());

		Class<?> type = Class.forName(HomingMissileSpell.class.getName() + "$MissileTracker");
		Field unsafe = Unsafe.class.getDeclaredField("theUnsafe");
		unsafe.setAccessible(true);
		tracker = (Runnable) ((Unsafe) unsafe.get(null)).allocateInstance(type);
		for (Field field : type.getDeclaredFields())
			if (field.getType() == HomingMissileSpell.class) {
				field.setAccessible(true);
				field.set(tracker, spell);
			}
		set(tracker, "caster", shooter);
		set(tracker, "target", target);
		set(tracker, "power", 1f);
		set(tracker, "data", new SpellData(shooter, target, 1f, null));
		set(tracker, "currentLocation", new Location(world, 5, 64, 0));
		set(tracker, "currentVelocity", new Vector(1, 0, 0));
		set(tracker, "velocityPerTick", 1f);
		set(tracker, "projectileInertia", 1f);
		set(tracker, "hitBox", new BoundingBox(new Location(world, 5, 64, 0), 1, 1));
	}

	@AfterEach
	void close() {
		events.close();
		blocks.close();
		plugin.close();
	}

	@Test
	void groundSpellIsCastWhereTheMissileHitNotAtItsTarget() throws Exception {
		Subspell ground = mock(Subspell.class);
		set(spell, "groundSpell", ground);
		set(spell, "hitGround", true);
		set(spell, "stopOnHitGround", true);

		tracker.run();

		ArgumentCaptor<SpellData> cast = ArgumentCaptor.forClass(SpellData.class);
		verify(ground).subcast(cast.capture());
		assertSame(shooter, cast.getValue().caster());
		assertNull(cast.getValue().target(), "a target here makes the sub-spell go off at the target");
		assertEquals(new Location(world, 6, 64, 0), cast.getValue().location());
	}

	@Test
	void reflectedMissileHitsTheShooterWithTheNewPower() throws Exception {
		Subspell hit = mock(Subspell.class);
		set(spell, "hitSpell", hit);
		set(spell, "stopOnHitTarget", true);
		set(tracker, "currentLocation", new Location(world, 9, 64, 0));

		events.when(() -> EventUtil.call(any(SpellPreImpactEvent.class))).thenAnswer(call -> {
			SpellPreImpactEvent event = call.getArgument(0);
			event.setRedirected(true);
			event.setPower(3f);
			return null;
		});
		tracker.run();
		verify(hit, never()).subcast(any(SpellData.class));

		events.when(() -> EventUtil.call(any(SpellPreImpactEvent.class))).thenAnswer(call -> null);
		set(tracker, "currentLocation", new Location(world, 1, 64, 0));
		set(tracker, "currentVelocity", new Vector(-1, 0, 0));
		tracker.run();

		ArgumentCaptor<SpellData> cast = ArgumentCaptor.forClass(SpellData.class);
		verify(hit).subcast(cast.capture());
		assertSame(target, cast.getValue().caster());
		assertSame(shooter, cast.getValue().target());
		assertEquals(3f, cast.getValue().power());
	}

	private LivingEntity entityAt(double x) {
		LivingEntity entity = mock(LivingEntity.class);
		when(entity.isValid()).thenReturn(true);
		when(entity.getWorld()).thenReturn(world);
		when(entity.getLocation()).thenAnswer(call -> new Location(world, x, 64, 0));
		return entity;
	}

	private static void set(Object object, String name, Object value) throws Exception {
		for (Class<?> type = object.getClass(); type != null; type = type.getSuperclass()) {
			try {
				Field field = type.getDeclaredField(name);
				field.setAccessible(true);
				field.set(object, value);
				return;
			} catch (NoSuchFieldException ignored) {
			}
		}
		throw new NoSuchFieldException(name);
	}

}
