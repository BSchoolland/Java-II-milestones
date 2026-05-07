package com.bschoolland.services;

import java.io.*;
import java.net.Socket;

/**
 * Handles a single client connection on its own thread.
 * Reads a command from the client, delegates processing to the
 * injected {@link ParserService}, and sends back the JSON response.
 * <p>
 * This class implements the thread-per-client pattern: the {@link Server}
 * spawns a new {@code ServerWorker} for each accepted socket so that
 * multiple clients can be served simultaneously.
 *
 * @author Benjamin Schoolland
 * @version 1.0
 */
public class ServerWorker implements Runnable {

    /** The connected client socket. */
    private final Socket clientSocket;

    /** The parser service for processing commands (shared across workers). */
    private final ParserService parserService;

    /** A label identifying the client for console logging. */
    private final String clientLabel;

    /**
     * Constructs a new ServerWorker for the given client socket.
     *
     * @param clientSocket  the connected client socket
     * @param parserService the shared {@link ParserService} for command processing
     * @param clientLabel   a label for this client (e.g., thread name or address)
     */
    public ServerWorker(Socket clientSocket, ParserService parserService, String clientLabel) {
        this.clientSocket = clientSocket;
        this.parserService = parserService;
        this.clientLabel = clientLabel;
    }

    /**
     * Reads the client's command, processes it via the {@link ParserService},
     * and writes the JSON result back to the client. All activity is logged
     * to the server console with the roster name.
     */
    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            String commandLine = in.readLine();
            if (commandLine == null || commandLine.isEmpty()) {
                out.println("{\"error\": \"No command received\"}");
                System.out.println("[Benjamin Schoolland Server] " + clientLabel + " -> (empty command)");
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

            System.out.println("[Benjamin Schoolland Server] " + clientLabel + " -> " + commandLine);

            String result = parserService.parseCommand(commandLine);
            out.println(result);

            System.out.println("[Benjamin Schoolland Server] " + clientLabel + " <- response sent ("
                    + result.length() + " chars)");

        } catch (IOException e) {
            System.err.println("[Benjamin Schoolland Server] Error handling " + clientLabel + ": " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("[Benjamin Schoolland Server] Error closing " + clientLabel + ": " + e.getMessage());
            }
        }
    }
}
