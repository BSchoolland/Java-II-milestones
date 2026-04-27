package com.bschoolland.services;

import com.bschoolland.models.Armor;
import com.bschoolland.models.Health;
import com.bschoolland.models.SalableProduct;
import com.bschoolland.models.Weapon;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link FileService}.
 * Tests JSON serialization, deserialization, and file I/O
 * for polymorphic SalableProduct types.
 */
class FileServiceTest {

    private final FileService fileService = new FileService();

    // ===== JSON serialization/deserialization =====

    @Test
    void toJson_andFromJson_shouldRoundTripWeapon() {
        Weapon weapon = new Weapon("Flame Sword", "A blazing sword", 150.0, 5, 35);
        weapon.setId(1);

        List<SalableProduct> products = List.of(weapon);
        String json = fileService.toJson(products);
        List<SalableProduct> result = fileService.fromJson(json);

        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof Weapon);
        Weapon restored = (Weapon) result.get(0);
        assertEquals("Flame Sword", restored.getName());
        assertEquals(150.0, restored.getPrice());
        assertEquals(35, restored.getDamage());
        assertEquals(1, restored.getId());
    }

    @Test
    void toJson_andFromJson_shouldRoundTripArmor() {
        Armor armor = new Armor("Iron Shield", "A sturdy shield", 120.0, 4, 30);
        armor.setId(2);

        List<SalableProduct> products = List.of(armor);
        String json = fileService.toJson(products);
        List<SalableProduct> result = fileService.fromJson(json);

        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof Armor);
        Armor restored = (Armor) result.get(0);
        assertEquals("Iron Shield", restored.getName());
        assertEquals(30, restored.getDefense());
    }

    @Test
    void toJson_andFromJson_shouldRoundTripHealth() {
        Health health = new Health("Healing Potion", "Restores HP", 25.0, 15, 50);
        health.setId(3);

        List<SalableProduct> products = List.of(health);
        String json = fileService.toJson(products);
        List<SalableProduct> result = fileService.fromJson(json);

        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof Health);
        Health restored = (Health) result.get(0);
        assertEquals("Healing Potion", restored.getName());
        assertEquals(50, restored.getHealAmount());
    }

    @Test
    void toJson_andFromJson_shouldHandleMixedTypes() {
        Weapon weapon = new Weapon("Dagger", "A sharp dagger", 50.0, 10, 15);
        weapon.setId(1);
        Armor armor = new Armor("Helmet", "Protects your head", 80.0, 6, 20);
        armor.setId(2);
        Health health = new Health("Elixir", "Full restore", 75.0, 5, 100);
        health.setId(3);

        List<SalableProduct> products = List.of(weapon, armor, health);
        String json = fileService.toJson(products);
        List<SalableProduct> result = fileService.fromJson(json);

        assertEquals(3, result.size());
        assertTrue(result.get(0) instanceof Weapon);
        assertTrue(result.get(1) instanceof Armor);
        assertTrue(result.get(2) instanceof Health);
    }

    @Test
    void fromJson_emptyArray_returnsEmptyList() {
        List<SalableProduct> result = fileService.fromJson("[]");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void toJson_emptyList_returnsEmptyArray() {
        String json = fileService.toJson(new ArrayList<>());
        assertEquals("[]", json);
    }

    // ===== File I/O =====

    @Test
    void saveToFile_andLoadFromFile_shouldRoundTrip(@TempDir Path tempDir) throws IOException {
        String filePath = tempDir.resolve("test_inventory.json").toString();

        Weapon weapon = new Weapon("Test Sword", "A test weapon", 100.0, 3, 25);
        weapon.setId(1);
        Armor armor = new Armor("Test Shield", "A test armor", 90.0, 2, 15);
        armor.setId(2);

        List<SalableProduct> products = List.of(weapon, armor);
        fileService.saveToFile(products, filePath);
        List<SalableProduct> loaded = fileService.loadFromFile(filePath);

        assertEquals(2, loaded.size());
        assertTrue(loaded.get(0) instanceof Weapon);
        assertTrue(loaded.get(1) instanceof Armor);
        assertEquals("Test Sword", loaded.get(0).getName());
        assertEquals("Test Shield", loaded.get(1).getName());
    }

    @Test
    void loadFromFile_nonExistentFile_throwsIOException() {
        assertThrows(IOException.class, () -> {
            fileService.loadFromFile("nonexistent_file.json");
        });
    }
}
