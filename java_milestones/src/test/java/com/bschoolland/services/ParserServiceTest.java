package com.bschoolland.services;

import com.bschoolland.models.SalableProduct;
import com.bschoolland.models.Weapon;
import com.bschoolland.models.Armor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ParserService}.
 * Uses Mockito to mock {@link InventoryManager} and {@link FileService}
 * dependencies, isolating the parser logic under test.
 */
@ExtendWith(MockitoExtension.class)
class ParserServiceTest {

    @Mock
    private InventoryManager mockInventoryManager;

    @Mock
    private FileService mockFileService;

    private ParserService parserService;

    @BeforeEach
    void setUp() {
        parserService = new ParserService(mockInventoryManager, mockFileService);
    }

    // ===== ALL command =====

    @Test
    void allCommand_shouldReturnAllProductsAsJson() {
        List<SalableProduct> products = List.of(
                new Weapon("Sword", "A sword", 100.0, 5, 25)
        );
        when(mockInventoryManager.getInventory()).thenReturn(products);
        when(mockFileService.toJson(products)).thenReturn("[{\"name\":\"Sword\"}]");

        String result = parserService.parseCommand("ALL");

        assertEquals("[{\"name\":\"Sword\"}]", result);
        verify(mockInventoryManager).getInventory();
        verify(mockFileService).toJson(products);
    }

    // ===== GET command =====

    @Test
    void getCommand_validId_shouldReturnProduct() {
        Weapon sword = new Weapon("Sword", "A sword", 100.0, 5, 25);
        sword.setId(1);
        when(mockInventoryManager.findProductById(1)).thenReturn(sword);
        when(mockFileService.toJson(anyList())).thenReturn("[{\"name\":\"Sword\"}]");

        String result = parserService.parseCommand("GET 1");

        assertFalse(result.contains("error"));
        verify(mockInventoryManager).findProductById(1);
    }

    @Test
    void getCommand_invalidId_shouldReturnError() {
        when(mockInventoryManager.findProductById(999)).thenReturn(null);

        String result = parserService.parseCommand("GET 999");

        assertTrue(result.contains("error"));
        assertTrue(result.contains("not found"));
    }

    @Test
    void getCommand_noArgument_shouldReturnError() {
        String result = parserService.parseCommand("GET");

        assertTrue(result.contains("error"));
        assertTrue(result.contains("requires"));
    }

    // ===== FIND command =====

    @Test
    void findCommand_matchingName_shouldReturnProducts() {
        List<SalableProduct> results = List.of(
                new Weapon("Flame Sword", "Blazing", 150.0, 5, 35)
        );
        when(mockInventoryManager.searchProductsByName("Flame")).thenReturn(results);
        when(mockFileService.toJson(results)).thenReturn("[{\"name\":\"Flame Sword\"}]");

        String result = parserService.parseCommand("FIND Flame");

        assertFalse(result.contains("error"));
        verify(mockInventoryManager).searchProductsByName("Flame");
    }

    @Test
    void findCommand_noMatch_shouldReturnError() {
        when(mockInventoryManager.searchProductsByName("xyz")).thenReturn(new ArrayList<>());

        String result = parserService.parseCommand("FIND xyz");

        assertTrue(result.contains("error"));
        assertTrue(result.contains("No products found"));
    }

    // ===== ADD command =====

    @Test
    void addCommand_validJson_shouldAddProductsAndReturnUpdatedInventory() {
        String json = "[{\"type\":\"Weapon\",\"name\":\"Dagger\",\"description\":\"Sharp\",\"price\":50.0,\"quantity\":10,\"damage\":15}]";
        Weapon dagger = new Weapon("Dagger", "Sharp", 50.0, 10, 15);
        List<SalableProduct> parsed = List.of(dagger);
        List<SalableProduct> updatedInventory = List.of(dagger);

        when(mockFileService.fromJson(json)).thenReturn(new ArrayList<>(parsed));
        when(mockInventoryManager.getInventory()).thenReturn(updatedInventory);
        when(mockFileService.toJson(updatedInventory)).thenReturn("[{\"name\":\"Dagger\"}]");

        String result = parserService.parseCommand("ADD " + json);

        assertFalse(result.contains("error"));
        verify(mockInventoryManager).addProduct(any(SalableProduct.class));
        verify(mockInventoryManager, atLeastOnce()).getInventory();
    }

    @Test
    void addCommand_noPayload_shouldReturnError() {
        String result = parserService.parseCommand("ADD");

        assertTrue(result.contains("error"));
        assertTrue(result.contains("requires"));
    }

    // ===== DELETE command =====

    @Test
    void deleteCommand_existingId_shouldRemoveAndReturnUpdatedInventory() {
        when(mockInventoryManager.removeProduct(3)).thenReturn(true);
        List<SalableProduct> remaining = List.of(
                new Weapon("Sword", "A sword", 100.0, 5, 25)
        );
        when(mockInventoryManager.getInventory()).thenReturn(remaining);
        when(mockFileService.toJson(remaining)).thenReturn("[{\"name\":\"Sword\"}]");

        String result = parserService.parseCommand("DELETE 3");

        assertFalse(result.contains("error"));
        verify(mockInventoryManager).removeProduct(3);
    }

    @Test
    void deleteCommand_nonExistingId_shouldReturnError() {
        when(mockInventoryManager.removeProduct(999)).thenReturn(false);

        String result = parserService.parseCommand("DELETE 999");

        assertTrue(result.contains("error"));
        assertTrue(result.contains("not found"));
    }

    // ===== SORT commands =====

    @Test
    void sortCommand_shouldSortAscendingAndReturnInventory() {
        List<SalableProduct> sorted = List.of(
                new Armor("Alpha Shield", "First", 80.0, 4, 20),
                new Weapon("Beta Sword", "Second", 100.0, 5, 25)
        );
        when(mockInventoryManager.getInventory()).thenReturn(sorted);
        when(mockFileService.toJson(sorted)).thenReturn("[{\"name\":\"Alpha Shield\"},{\"name\":\"Beta Sword\"}]");

        String result = parserService.parseCommand("SORT");

        assertFalse(result.contains("error"));
        verify(mockInventoryManager).sortInventory(SalableProduct.COMPARE_BY_NAME);
    }

    @Test
    void sortDescCommand_shouldSortDescendingAndReturnInventory() {
        List<SalableProduct> sorted = List.of(
                new Weapon("Zeta Blade", "Last", 200.0, 2, 40),
                new Armor("Alpha Shield", "First", 80.0, 4, 20)
        );
        when(mockInventoryManager.getInventory()).thenReturn(sorted);
        when(mockFileService.toJson(sorted)).thenReturn("[{\"name\":\"Zeta Blade\"},{\"name\":\"Alpha Shield\"}]");

        String result = parserService.parseCommand("SORTDESC");

        assertFalse(result.contains("error"));
        verify(mockInventoryManager).sortInventory(any());
    }

    // ===== Edge cases =====

    @Test
    void unknownCommand_shouldReturnError() {
        String result = parserService.parseCommand("INVALID");

        assertTrue(result.contains("error"));
        assertTrue(result.contains("Unknown command"));
    }

    @Test
    void nullCommand_shouldReturnError() {
        String result = parserService.parseCommand(null);

        assertTrue(result.contains("error"));
    }

    @Test
    void emptyCommand_shouldReturnError() {
        String result = parserService.parseCommand("");

        assertTrue(result.contains("error"));
    }

    @Test
    void commandIsCaseInsensitive() {
        List<SalableProduct> products = List.of();
        when(mockInventoryManager.getInventory()).thenReturn(products);
        when(mockFileService.toJson(products)).thenReturn("[]");

        parserService.parseCommand("all");

        verify(mockInventoryManager).getInventory();
    }
}
