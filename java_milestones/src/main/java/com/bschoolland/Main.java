package com.bschoolland;

import com.bschoolland.services.FileService;
import com.bschoolland.services.ParserService;
import com.bschoolland.services.Server;
import com.bschoolland.services.StoreFront;

/**
 * This class is the main class for the store front application.
 * It initializes the store front, starts the Server in the background
 * with a {@link ParserService} for command processing, and launches
 * the store front UI.
 *
 * @author Benjamin Schoolland
 * @version 3.0
 */
public class Main {
    /**
     * Main method to start the application.
     * Starts the Server as a background daemon thread with a ParserService,
     * then launches the Store Front user interface.
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        StoreFront store = new StoreFront();

        // Start the Server in the background with ParserService
        FileService fileService = new FileService();
        ParserService parserService = new ParserService(store.getInventoryManager(), fileService);
        Server server = new Server(parserService);
        server.start();

        StartingActions startingActions = new StartingActions();
        startingActions.start(store);
    }
}
