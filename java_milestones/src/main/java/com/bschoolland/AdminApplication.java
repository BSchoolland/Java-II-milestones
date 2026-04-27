package com.bschoolland;

import com.bschoolland.services.Server;
import com.bschoolland.util.InputUtilities;

import java.io.*;
import java.net.Socket;

/**
 * A console-based client application that sends inventory commands
 * to the {@link Server} over the local network.
 * <p>
 * Supports the following commands:
 * <ul>
 *   <li><b>ALL</b> - Retrieve all products from inventory</li>
 *   <li><b>GET</b> - Retrieve a single product by ID</li>
 *   <li><b>FIND</b> - Find a product by name</li>
 *   <li><b>ADD</b> - Add new products via JSON payload</li>
 *   <li><b>DELETE</b> - Remove a product by ID</li>
 *   <li><b>SORT</b> - Sort inventory ascending by name</li>
 *   <li><b>SORTDESC</b> - Sort inventory descending by name</li>
 * </ul>
 *
 * @author Benjamin Schoolland
 * @version 2.0
 */
public class AdminApplication {

    /** The hostname to connect to. */
    private final String host;

    /** The port to connect to. */
    private final int port;

    /** The input utilities for reading console input. */
    private final InputUtilities inputUtilities;

    /**
     * Constructs a new AdminApplication that connects to localhost
     * on the default server port.
     */
    public AdminApplication() {
        this("localhost", Server.DEFAULT_PORT);
    }

    /**
     * Constructs a new AdminApplication that connects to the specified
     * host and port.
     *
     * @param host the hostname or IP address of the Server
     * @param port the port number the Server is listening on
     */
    public AdminApplication(String host, int port) {
        this.host = host;
        this.port = port;
        this.inputUtilities = new InputUtilities();
    }

    /**
     * Runs the main client application loop.
     * Displays a menu and processes the admin user's commands
     * until they choose to exit.
     */
    public void run() {
        System.out.println("==========================================");
        System.out.println("   Inventory Client Application");
        System.out.println("   Connecting to " + host + ":" + port);
        System.out.println("==========================================");

        boolean exitRequested = false;
        while (!exitRequested) {
            System.out.println("\n--- Client Menu ---");
            System.out.println("1. ALL    - Get all products");
            System.out.println("2. GET    - Get product by ID");
            System.out.println("3. FIND   - Find product by name");
            System.out.println("4. ADD    - Add new product(s)");
            System.out.println("5. DELETE - Remove a product by ID");
            System.out.println("6. SORT   - Sort ascending by name");
            System.out.println("7. SORTDESC - Sort descending by name");
            System.out.println("0. Exit");
            int choice = inputUtilities.readInt("Enter your choice: ", 0, 7);

            switch (choice) {
                case 1:
                    sendAndPrint("ALL");
                    break;
                case 2:
                    handleGet();
                    break;
                case 3:
                    handleFind();
                    break;
                case 4:
                    handleAdd();
                    break;
                case 5:
                    handleDelete();
                    break;
                case 6:
                    sendAndPrint("SORT");
                    break;
                case 7:
                    sendAndPrint("SORTDESC");
                    break;
                case 0:
                    exitRequested = true;
                    break;
            }
        }
        System.out.println("Client closed.");
    }

    /**
     * Handles the GET command by prompting for a product ID.
     */
    private void handleGet() {
        int id = inputUtilities.readInt("Enter product ID: ", 1, Integer.MAX_VALUE);
        sendAndPrint("GET " + id);
    }

    /**
     * Handles the FIND command by prompting for a product name.
     */
    private void handleFind() {
        String name = inputUtilities.readString("Enter product name to search: ");
        sendAndPrint("FIND " + name);
    }

    /**
     * Handles the ADD command by prompting for a JSON string of products.
     */
    private void handleAdd() {
        System.out.println("Enter JSON array of products to add (single line):");
        String json = inputUtilities.readString("> ");
        sendAndPrint("ADD " + json);
    }

    /**
     * Handles the DELETE command by prompting for a product ID.
     */
    private void handleDelete() {
        int id = inputUtilities.readInt("Enter product ID to delete: ", 1, Integer.MAX_VALUE);
        sendAndPrint("DELETE " + id);
    }

    /**
     * Sends a command to the server and prints the response.
     *
     * @param command the full command string to send
     */
    private void sendAndPrint(String command) {
        String response = sendCommand(command);
        System.out.println("\nServer Response:");
        System.out.println(response);
    }

    /**
     * Sends a command to the server over a socket connection
     * and returns the response.
     *
     * @param command the full command string to send
     * @return the server's response string
     */
    private String sendCommand(String command) {
        try (Socket socket = new Socket(host, port);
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
        } catch (IOException e) {
            return "{\"error\": \"Could not connect to server at " + host + ":" + port + " - " + e.getMessage() + "\"}";
        }
    }

    /**
     * Main entry point for the Client Application.
     *
     * @param args command line arguments (optional: host port)
     */
    public static void main(String[] args) {
        AdminApplication app;
        if (args.length >= 2) {
            String host = args[0];
            int port = Integer.parseInt(args[1]);
            app = new AdminApplication(host, port);
        } else {
            app = new AdminApplication();
        }
        app.run();
    }
}
