package com.bschoolland.services;

import com.bschoolland.models.SalableProduct;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link InventoryManager}.
 * All tests inject their own inventory data to ensure full control over test state.
 */
class InventoryManagerTest {

    // ===== A) Constructor behavior with injected data =====

    @Test
    void constructor_shouldCopyInitialInventory() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);
        SalableProduct p2 = new SalableProduct("Shield", "A sturdy shield", 80.0, 3);
        p2.setId(2);

        InventoryManager manager = new InventoryManager(List.of(p1, p2));
        List<SalableProduct> inv = manager.getInventory();

        assertEquals(2, inv.size());
        assertNotNull(manager.findProductById(1));
        assertNotNull(manager.findProductById(2));
    }

    @Test
    void constructor_shouldNotUseCallerListReference() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);

        ArrayList<SalableProduct> seed = new ArrayList<>(List.of(p1));
        InventoryManager manager = new InventoryManager(seed);

        seed.clear();

        List<SalableProduct> inv = manager.getInventory();
        assertEquals(1, inv.size());
        assertNotNull(manager.findProductById(1));
    }

    // ===== B) getInventory() defensive copy =====

    @Test
    void getInventory_shouldReturnCopyNotLiveList() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);
        SalableProduct p2 = new SalableProduct("Shield", "A sturdy shield", 80.0, 3);
        p2.setId(2);

        InventoryManager manager = new InventoryManager(List.of(p1, p2));
        List<SalableProduct> copy = manager.getInventory();
        copy.clear();

        assertEquals(2, manager.getInventory().size());
    }

    // ===== C) findProductById =====

    @Test
    void findProductById_existingId_returnsProduct() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(10);

        InventoryManager manager = new InventoryManager(List.of(p1));

        SalableProduct found = manager.findProductById(10);
        assertNotNull(found);
        assertEquals(10, found.getId());
    }

    @Test
    void findProductById_missingId_returnsNull() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(10);

        InventoryManager manager = new InventoryManager(List.of(p1));

        assertNull(manager.findProductById(999));
    }

    // ===== D) searchProductsByName =====

    @Test
    void searchProductsByName_shouldBeCaseInsensitive() {
        SalableProduct p1 = new SalableProduct("Shield", "A sturdy shield", 80.0, 3);
        p1.setId(1);

        InventoryManager manager = new InventoryManager(List.of(p1));

        List<SalableProduct> results = manager.searchProductsByName("SHIELD");
        assertEquals(1, results.size());
        assertEquals("Shield", results.get(0).getName());
    }

    @Test
    void searchProductsByName_shouldMatchSubstring() {
        SalableProduct p1 = new SalableProduct("Healing Potion", "Restores health", 25.0, 10);
        p1.setId(1);

        InventoryManager manager = new InventoryManager(List.of(p1));

        List<SalableProduct> results = manager.searchProductsByName("poti");
        assertEquals(1, results.size());
        assertEquals("Healing Potion", results.get(0).getName());
    }

    @Test
    void searchProductsByName_noMatches_returnsEmpty() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);

        InventoryManager manager = new InventoryManager(List.of(p1));

        List<SalableProduct> results = manager.searchProductsByName("zzzz");
        assertTrue(results.isEmpty());
    }

    // ===== E) addProduct assigns IDs correctly =====

    @Test
    void addProduct_whenIdIsZero_assignsNextId() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(10);
        SalableProduct p2 = new SalableProduct("Shield", "A sturdy shield", 80.0, 3);
        p2.setId(11);

        InventoryManager manager = new InventoryManager(List.of(p1, p2));

        SalableProduct newProduct = new SalableProduct("Potion", "Heals you", 25.0, 10);
        // id defaults to 0
        manager.addProduct(newProduct);

        assertEquals(12, newProduct.getId());
    }

    @Test
    void addProduct_whenIdIsDuplicate_reassignsNewUniqueId() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(7);

        InventoryManager manager = new InventoryManager(List.of(p1));

        SalableProduct duplicate = new SalableProduct("Shield", "A sturdy shield", 80.0, 3);
        duplicate.setId(7);
        manager.addProduct(duplicate);

        assertEquals(8, duplicate.getId());
    }

    @Test
    void addProduct_whenIdIsHighUnused_keepsIdAndAdvancesNextId() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);
        SalableProduct p2 = new SalableProduct("Shield", "A sturdy shield", 80.0, 3);
        p2.setId(2);

        InventoryManager manager = new InventoryManager(List.of(p1, p2));

        SalableProduct highId = new SalableProduct("Armor", "Heavy armor", 200.0, 2);
        highId.setId(99);
        manager.addProduct(highId);

        assertEquals(99, highId.getId());

        SalableProduct autoId = new SalableProduct("Potion", "Heals you", 25.0, 10);
        // id defaults to 0
        manager.addProduct(autoId);

        assertEquals(100, autoId.getId());
    }

    // ===== F) removeProduct =====

    @Test
    void removeProduct_existingId_returnsTrueAndRemoves() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);

        InventoryManager manager = new InventoryManager(List.of(p1));

        assertTrue(manager.removeProduct(1));
        assertNull(manager.findProductById(1));
    }

    @Test
    void removeProduct_missingId_returnsFalse() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);

        InventoryManager manager = new InventoryManager(List.of(p1));

        assertFalse(manager.removeProduct(999));
        assertEquals(1, manager.getInventory().size());
    }

    // ===== G) updateProduct partial updates =====

    @Test
    void updateProduct_shouldUpdateOnlyProvidedFields() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);

        InventoryManager manager = new InventoryManager(List.of(p1));

        manager.updateProduct(1, "New Sword", "A new description", -1, -1);

        SalableProduct updated = manager.findProductById(1);
        assertEquals("New Sword", updated.getName());
        assertEquals("A new description", updated.getDescription());
        assertEquals(100.0, updated.getPrice());
        assertEquals(5, updated.getQuantity());
    }

    @Test
    void updateProduct_shouldIgnoreNegativePriceAndQuantity() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);

        InventoryManager manager = new InventoryManager(List.of(p1));

        manager.updateProduct(1, null, null, -5, -10);

        SalableProduct updated = manager.findProductById(1);
        assertEquals("Sword", updated.getName());
        assertEquals("A sharp sword", updated.getDescription());
        assertEquals(100.0, updated.getPrice());
        assertEquals(5, updated.getQuantity());
    }

    @Test
    void updateProduct_missingId_shouldHaveNoEffect() {
        SalableProduct p1 = new SalableProduct("Sword", "A sharp sword", 100.0, 5);
        p1.setId(1);

        InventoryManager manager = new InventoryManager(List.of(p1));

        manager.updateProduct(999, "Changed", "Changed desc", 50.0, 10);

        SalableProduct unchanged = manager.findProductById(1);
        assertEquals("Sword", unchanged.getName());
        assertEquals("A sharp sword", unchanged.getDescription());
        assertEquals(100.0, unchanged.getPrice());
        assertEquals(5, unchanged.getQuantity());
    }

    // ===== H) Empty manager tests =====

    @Test
    void emptyManager_searchReturnsEmpty() {
        InventoryManager manager = new InventoryManager(List.of());

        List<SalableProduct> results = manager.searchProductsByName("anything");
        assertTrue(results.isEmpty());
    }

    @Test
    void emptyManager_removeReturnsFalse() {
        InventoryManager manager = new InventoryManager(List.of());

        assertFalse(manager.removeProduct(1));
    }
}
