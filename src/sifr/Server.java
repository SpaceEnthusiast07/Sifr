package sifr;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.ArrayList;

public class Server {
    private int numOfConnectedClients;
    private ArrayList<ClientConnection> clientConnections;
    private ArrayList<Thread> clientConnectionThreads;

    public Server() {
        this.clientConnections = new ArrayList<ClientConnection>();
        this.clientConnectionThreads = new ArrayList<Thread>();
    }

	public static void main(String[] args) {
        Server server = new Server();
        server.run();
	}

    public void run() {
        printAppTitle();

		// Set up a new TCP connection listener on port 5000
        try (ServerSocket server = new ServerSocket(5000)) {
            // Ouptut successful TCP connection and available IP addresses
            System.out.printf("\nLOG: Server listening for new TCP connection on local port '%s'.\n", server.getLocalPort());
            printLocalIPv4Addresses();

            Socket client = null;
            ClientConnection newClientConnection;
            Thread newClientConnectionThread;
            String newClientConnectionName;
            this.numOfConnectedClients = 0;

            // While loop allows for multiple clients to connect
            while (true) {
                try {
                    // Server waits here until a new TCP connection request arrives
                    client = server.accept();

                    // Ouptut successful TCP connection
                    System.out.println("\n\n\n- NEW CLIENT CONNECTED -");
                    System.out.printf("\nLOG: Client connected to local address '%s' from remote address '%s'.\n\n", 
                        client.getLocalSocketAddress(), client.getRemoteSocketAddress());
                    
                    // Setup new client connection and offload to a separate thread
                    newClientConnection = new ClientConnection(client, this);
                    this.clientConnections.add(newClientConnection);
                    newClientConnectionName = String.format("clientConnection%d", this.numOfConnectedClients);
                    newClientConnectionThread = new Thread(newClientConnection, newClientConnectionName);
                    this.clientConnectionThreads.add(newClientConnectionThread);
                    newClientConnectionThread.start();

                    this.numOfConnectedClients++;
                } catch (IOException e) {
                    System.out.println("ERROR: Couldn't create new client Socket.");
                }
            }
        } catch (IOException e) {
            System.out.println("ERROR: Couldn't create new ServerSocket.");
        }
    }

    /**
     * Clears the terminal screen, then outputs the app title.
     */
    private void printAppTitle() {
        // Clear the screen and output the app title
        System.out.print("\033[H\033[2J");
        System.out.flush();
        System.out.println("=== Basic Java Networking Application - SERVER ===");
    }

    /**
     * Ouputs a list of local IPv4 addresses that clients on the same network can use to connect to the server.
     * @throws SocketException if an I/O error occurs, or if the platform does not have at least one configured network interface.
     */
    private static void printLocalIPv4Addresses() throws SocketException {
        System.out.println("\nCONNECTION INFO: Available IP addresses:");

        // Retrieve all the network interfaces on this machine
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

        // Loop through each interface
        while (interfaces != null && interfaces.hasMoreElements()) {
            // Inspect a single interface
            NetworkInterface networkInterface = interfaces.nextElement();

            // Ignore inactive and loopback interfaces
            if ((!networkInterface.isUp()) || networkInterface.isLoopback()) {
                continue;
            }

            // Retrieve the IP addresses associated with this interface
            Enumeration<InetAddress> ipAddresses = networkInterface.getInetAddresses();

            // Loop through the addresses and only choose ones that can be externally connected to
            while (ipAddresses.hasMoreElements()) {
                // Only output this IP address that
                // - Are IPv4 addresses
                // - Are not loopback addresses
                // - Are not linklocal addresses
                InetAddress ipAddress = ipAddresses.nextElement();
                if (ipAddress instanceof Inet4Address &&
                    !ipAddress.isLoopbackAddress() &&
                    !ipAddress.isLinkLocalAddress())
                {
                    System.out.printf(" - %s (%s)\n", ipAddress.getHostAddress(), ipAddress.getHostName());
                }
            }
        }
    }

    /**
     * Notifies the main server thread that a connection has terminated.
     * Synchronisation is used to unsure only one thread can say it has terminated at a time.
     * @param connection The ClientConnection which has terminated.
     * @param thread The Thread the connection was running on.
     */
    synchronized void markTerminatedConnection(ClientConnection connection, Thread thread) {
        this.clientConnections.remove(connection);
        this.clientConnectionThreads.remove(thread);
        this.numOfConnectedClients--;
    }
}
