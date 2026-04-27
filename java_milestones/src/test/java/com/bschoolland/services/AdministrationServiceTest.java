package com.bschoolland.services;

import com.bschoolland.models.SalableProduct;
import com.bschoolland.models.Weapon;
import com.bschoolland.models.Health;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.Socket;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link Server} with {@link ParserService}.
 * Tests the full socket-based command processing pipeline for all
 * supported commands.
 */
class AdministrationServiceTest {

    private static final int TEST_PORT = 9877;

    private InventoryManager inventoryManager;
    private Server server;
    private FileService fileService;

    @BeforeEach
    void setUp() throws InterruptedException {
        Weapon weapon = new Weapon("Test Sword", "A test sword", 100.0, 5, 25);
        weapon.setId(1);
        Health potion = new Health("Test Potion", "A test potion", 25.0, 10, 50);
        potion.setId(2);
        inventoryManager = new InventoryManager(List.of(weapon, potion));
        fileService = new FileService();
        ParserService parserService = new ParserService(inventoryManager, fileService);
        server = new Server(parserService, TEST_PORT);
        server.start();

        int retries = 40;
        while (!server.isRunning() && retries > 0) {
            Thread.sleep(100);
            retries--;
        }
        assertTrue(server.isRunning(), "Server did not start in time");
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        server.stop();
        // Allow time for the port to be released before the next test
        Thread.sleep(200);
        new File("inventory.json").delete();
    }

    @Test
    void allCommand_shouldReturnAllProducts() throws IOException {
        String response = sendCommand("ALL");

        assertTrue(response.contains("Test Sword"));
        assertTrue(response.contains("Test Potion"));
    }

    @Test
    void getCommand_shouldReturnSingleProduct() throws IOException {
        String response = sendCommand("GET 1");

        assertTrue(response.contains("Test Sword"));
        assertFalse(response.contains("Test Potion"));
    }

    @Test
    void getCommand_invalidId_shouldReturnError() throws IOException {
        String response = sendCommand("GET 999");

        assertTrue(response.contains("error"));
    }

    @Test
    void findCommand_shouldReturnMatchingProducts() throws IOException {
        String response = sendCommand("FIND Sword");

        assertTrue(response.contains("Test Sword"));
        assertFalse(response.contains("Test Potion"));
    }

    @Test
    void addCommand_shouldAddAndReturnUpdatedInventory() throws IOException {
        String json = "[{\"type\":\"Weapon\",\"name\":\"Dragon Blade\",\"description\":\"Legendary\",\"price\":500.0,\"quantity\":1,\"damage\":99,\"id\":0}]";
        String response = sendCommand("ADD " + json);

        assertTrue(response.contains("Dragon Blade"));
        assertTrue(response.contains("Test Sword"));
        assertEquals(3, inventoryManager.getInventorySize());
    }

    @Test
    void deleteCommand_shouldRemoveAndReturnUpdatedInventory() throws IOException {
        String response = sendCommand("DELETE 2");

        assertFalse(response.contains("Test Potion"));
        assertTrue(response.contains("Test Sword"));
        assertEquals(1, inventoryManager.getInventorySize());
    }

    @Test
    void sortCommand_shouldReturnSortedAscending() throws IOException {
        String response = sendCommand("SORT");

        int swordPos = response.indexOf("Test Sword");
        int potionPos = response.indexOf("Test Potion");
        assertTrue(potionPos < swordPos, "Potion should come before Sword alphabetically");
    }

    @Test
    void sortDescCommand_shouldReturnSortedDescending() throws IOException {
        String response = sendCommand("SORTDESC");

        int swordPos = response.indexOf("Test Sword");
        int potionPos = response.indexOf("Test Potion");
        assertTrue(swordPos < potionPos, "Sword should come before Potion in descending order");
    }

    @Test
    void unknownCommand_shouldReturnError() throws IOException {
        String response = sendCommand("INVALID");

        assertTrue(response.contains("error"));
    }

    /**
     * Helper method to send a command to the running Server.
     */
    private String sendCommand(String command) throws IOException {
        try (Socket socket = new Socket("localhost", TEST_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.println(command);
            socket.shutdownOutput();

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                if (response.length() > 0) {
                    response.append("\n");
                }
                response.append(line);
            }
            return response.toString();
        }
    }
}
