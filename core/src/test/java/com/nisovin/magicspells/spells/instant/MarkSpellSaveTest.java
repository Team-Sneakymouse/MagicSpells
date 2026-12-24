package com.nisovin.magicspells.spells.instant;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.util.MagicLocation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MarkSpellSaveTest {

	@TempDir
	Path folder;
	MagicSpells oldPlugin;

	@BeforeEach
	void setup() {
		oldPlugin = MagicSpells.plugin;
		MagicSpells.plugin = mock(MagicSpells.class);
		File dataFolder = folder.toFile();
		when(MagicSpells.plugin.getDataFolder()).thenReturn(dataFolder);
	}

	@AfterEach
	void restore() {
		MagicSpells.plugin = oldPlugin;
	}

	@Test
	void savingKeepsTheMarksOfOfflinePlayers() throws Exception {
		UUID online = new UUID(0, 1);
		UUID offline = new UUID(0, 2);
		UUID mob = new UUID(0, 3);
		Map<UUID, MagicLocation> marks = new HashMap<>();
		marks.put(online, new MagicLocation("world", 1, 2, 3, 4f, 5f));
		marks.put(offline, new MagicLocation("world", 6, 7, 8, 9f, 10f));
		marks.put(mob, new MagicLocation("world", 0, 0, 0, 0f, 0f));

		MarkSpell spell = mock(MarkSpell.class, CALLS_REAL_METHODS);
		set(Spell.class, spell, "internalName", "mark");
		set(MarkSpell.class, spell, "permanentMarks", true);

		Player player = mock(Player.class);
		Entity zombie = mock(Entity.class);
		try (var bukkit = mockStatic(Bukkit.class)) {
			bukkit.when(() -> Bukkit.getEntity(online)).thenReturn(player);
			bukkit.when(() -> Bukkit.getEntity(mob)).thenReturn(zombie);
			spell.setMarks(marks);
		}

		List<String> lines = Files.readAllLines(folder.resolve("marks-mark.txt"));
		assertEquals(2, lines.size());
		assertTrue(lines.contains(online + ":world:1.0:2.0:3.0:4.0:5.0"));
		assertTrue(lines.contains(offline + ":world:6.0:7.0:8.0:9.0:10.0"));
	}

	private static void set(Class<?> type, Object owner, String name, Object value) throws Exception {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		field.set(owner, value);
	}

}
