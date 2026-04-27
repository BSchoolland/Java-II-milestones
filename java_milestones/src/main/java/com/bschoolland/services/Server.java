package com.bschoolland.services;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * A socket-based server that listens for inventory commands over the network.
 * Delegates command parsing and execution to the {@link ParserService}.
 * Can be run as a standalone JAR application or started as a background
 * daemon thread within the Store Front Application.
 * <p>
 * The server accepts one connection at a time. Each client sends a single
 * command line, receives the JSON response, and disconnects.
 *
 * @author Benjamin Schoolland
 * @version 1.0
 */
public class Server implements Runnable {

    /** The default port the server listens on. */
    public static final int DEFAULT_PORT = 9876;

    /** The parser service that handles command processing. */
    private final ParserService parserService;

    /** The port to listen on. */
    private final int port;

    /** The server socket accepting incoming connections. */
    private ServerSocket serverSocket;

    /** Flag indicating whether the server is running. */
    private volatile boolean running;

    /**
     * Constructs a new Server with the specified parser service and default port.
     *
     * @param parserService the {@link ParserService} for processing commands
     */
    public Server(ParserService parserService) {
        this(parserService, DEFAULT_PORT);
    }

    /**
     * Constructs a new Server with the specified parser service and port.
     *
     * @param parserService the {@link ParserService} for processing commands
     * @param port          the port number to listen on
     */
    public Server(ParserService parserService, int port) {
        this.parserService = parserService;
        this.port = port;
        this.running = false;
    }

    /**
     * Starts the server in a background daemon thread.
     * The daemon thread will be automatically terminated when the main
     * application exits.
     */
    public void start() {
        Thread thread = new Thread(this, "InventoryServer");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Stops the server by closing the server socket.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }

    /**
     * Returns whether the server is currently running.
     *
     * @return {@code true} if the server is running
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * The main run loop for the server.
     * Opens a server socket and accepts client connections,
     * delegating each to {@link #handleClient(Socket)}.
     */
    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            System.out.println("Server started on port " + port);

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    handleClient(clientSocket);
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not start server on port " + port + ": " + e.getMessage());
        } finally {
            running = false;
        }
    }

    /**
     * Handles a single client connection. Reads the command line,
     * delegates to the {@link ParserService}, and sends back the result.
     *
     * @param clientSocket the connected client socket
     */
    private void handleClient(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            String commandLine = in.readLine();
            if (commandLine == null || commandLine.isEmpty()) {
                out.println("{\"error\": \"No command received\"}");
                return;
            }

            // For ADD command, the JSON payload may follow on subsequent lines
            if (commandLine.toUpperCase().startsWith("ADD")) {
                StringBuilder fullCommand = new StringBuilder(commandLine);
                String additionalLine;
                while ((additionalLine = in.readLine()) != null) {
                    fullCommand.append(additionalLine);
                }
                commandLine = fullCommand.toString();
            }

            String result = parserService.parseCommand(commandLine);
            out.println(result);

        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing client socket: " + e.getMessage());
            }
        }
    }

    /**
     * Main entry point for running the server as a standalone JAR application.
     * Creates an {@link InventoryManager} with default sample data,
     * a {@link FileService}, and a {@link ParserService}, then starts
     * the server on the default port.
     *
     * @param args command line arguments (optional: port number)
     */
    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length >= 1) {
            port = Integer.parseInt(args[0]);
        }

        InventoryManager inventoryManager = new InventoryManager();
        FileService fileService = new FileService();
        ParserService parserService = new ParserService(inventoryManager, fileService);
        Server server = new Server(parserService, port);

        // Run on the main thread (blocking) when run as standalone JAR
        System.out.println("Starting Inventory Server...");
        server.run();
    }
}
