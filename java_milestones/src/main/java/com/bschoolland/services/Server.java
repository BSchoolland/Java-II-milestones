package com.bschoolland.services;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A multi-threaded socket-based server that listens for inventory commands
 * over the network. Each accepted client connection is handed off to a
 * {@link ServerWorker} running on its own thread (thread-per-client pattern).
 * <p>
 * All workers share a single {@link ParserService} (and therefore a single
 * {@link InventoryManager}), so thread safety of the underlying inventory
 * is ensured via synchronization in {@code InventoryManager}.
 * <p>
 * Can be run as a standalone JAR application or started as a background
 * daemon thread within the Store Front Application.
 *
 * @author Benjamin Schoolland
 * @version 2.0
 */
public class Server implements Runnable {

    /** The default port the server listens on. */
    public static final int DEFAULT_PORT = 9876;

    /** The parser service that handles command processing (shared across all workers). */
    private final ParserService parserService;

    /** The port to listen on. */
    private final int port;

    /** The server socket accepting incoming connections. */
    private ServerSocket serverSocket;

    /** Flag indicating whether the server is running. */
    private volatile boolean running;

    /** Counter for assigning unique client IDs. */
    private final AtomicInteger clientCounter = new AtomicInteger(0);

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
            System.err.println("[Benjamin Schoolland Server] Error stopping server: " + e.getMessage());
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
     * Opens a server socket and accepts client connections. Each accepted
     * connection is handed off to a new {@link ServerWorker} thread so
     * that multiple clients can be served concurrently.
     */
    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            System.out.println("[Benjamin Schoolland Server] Server started on port " + port);

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    int clientId = clientCounter.incrementAndGet();
                    String clientLabel = "Client-" + clientId
                            + " (" + clientSocket.getInetAddress().getHostAddress() + ")";

                    System.out.println("[Benjamin Schoolland Server] " + clientLabel + " connected");

                    ServerWorker worker = new ServerWorker(clientSocket, parserService, clientLabel);
                    Thread workerThread = new Thread(worker, "Worker-" + clientId);
                    workerThread.setDaemon(true);
                    workerThread.start();
                } catch (IOException e) {
                    if (running) {
                        System.err.println("[Benjamin Schoolland Server] Error accepting connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[Benjamin Schoolland Server] Could not start on port " + port + ": " + e.getMessage());
        } finally {
            running = false;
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
        System.out.println("[Benjamin Schoolland Server] Starting Inventory Server...");
        server.run();
    }
}
