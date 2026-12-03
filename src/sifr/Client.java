package sifr;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
	public static void main(String[] args) {
        Client client = new Client();

        // Allow for terminal input of server's IP address
        String serverIPAddress = "localhost";
        int serverPort = 5000;
        if (args.length > 2 && args[0].equals("-sip")) {
            serverIPAddress = args[1];
        }

        client.run(serverIPAddress, serverPort);
	}

    public void run(String serverIPAddress, int serverPort) {
        // Flag used if user wants to reconnect to server in event of disconnection or failer to connect
        boolean reconnectToServer = true;

        // Create scanner for user input
        Scanner userIn = new Scanner(System.in);
        
        // While loop allows user to disconnect and reconnect as many times as they want
        while (reconnectToServer) {
            printAppTitle();

            try {
                // Explicitly ask the user for the IP address and port
                System.out.println("\n\nCONNECTION SETUP:");
                System.out.print("Server IP Address: ");
                String tempIP = userIn.nextLine();
                if (!(tempIP.isEmpty() || tempIP.isBlank())) {
                    serverIPAddress = tempIP;
                }
                System.out.print("Server Port: ");
                String tempPort = userIn.nextLine();
                if (!(tempPort.isEmpty() || tempPort.isBlank())) {
                    serverPort = Integer.parseInt(tempPort);
                }
            } catch (NumberFormatException e) {
                System.out.println("ERROR: The port number must be an integer.");
            }

            // Log a new connection
            System.out.println("\n\n- NEW CONNECTION -\n\nLOG: Attempting connection with server...");

            // Create a new TCP connection with default remote socket address "localhost:5000"
            try (Socket server = new Socket(serverIPAddress, serverPort)) {
                // Ouptut successful TCP connection
                System.out.printf("\nLOG: Successfully connected to server with remote address '%s'.\n\n", server.getRemoteSocketAddress());

                // Initialise object output stream - send data
                ObjectOutputStream out = new ObjectOutputStream(server.getOutputStream());
                // Flush the output stream before initialising the input stream
                // This removes the default header ObjectOutputStream() inserts
                out.flush();
                
                // Initialise object input stream - receive data
                ObjectInputStream in = new ObjectInputStream(server.getInputStream());

                // Ask the user to input a message to send to the server
                String userInput = "default";
                int messageID = 0;
                Message userMessage;
                while (true) {
                    // Mark a new message
                    messageID++;
                    System.out.printf("--- Message %d ---\n", messageID);

                    // Input the user's message
                    System.out.print("Message: ");
                    userInput = userIn.nextLine();

                    // Terminate connection if user wants to
                    if (userInput.equals("\\q")) {
                        Message terminationMessage = new Message(MessageType.TERMINATE, null, null, null);
                        out.writeObject(terminationMessage);
                        out.flush();
                        break;
                    }

                    // Construct a new message
                    userMessage = new Message(userInput);

                    // Send the message
                    out.writeObject(userMessage);
                    out.flush();

                    // Wait for the server's response
                    Message serverResponse = (Message) in.readObject();
                    System.out.printf("Server response: %s\n\n", serverResponse);
                }

                // Log terminated connection
                System.out.printf("\nLOG: Connection terminated with server at remote address '%s'.\n", server.getRemoteSocketAddress());
            } catch (IOException e) {
                System.out.printf("\nERROR: Couldn't connect to server at remote address '%s:%d'.\n", serverIPAddress, serverPort);
            } catch (ClassNotFoundException e) {
                System.out.println("\nERROR: Message classes don't match in deserialisation process.\n");
            }

            // Check if the user wishes to reconnect
            if (!askUserToReconnect(String.format("%s:%d", serverIPAddress, serverPort), userIn)) {
                reconnectToServer = false;
            }
        }

        userIn.close();
    }

    /**
     * Clears the terminal screen, then outputs the app title.
     */
    private void printAppTitle() {
        // Clear the screen and output the app title
        System.out.print("\033[H\033[2J");
        System.out.flush();
        System.out.println("=== Basic Java Networking Application - CLIENT ===\n\nInfo: Input '\\q' as the message to terminate the connection.");
    }

    /**
     * Asks the user whether they want to reconnect to the server either after a failed connection attempt or after terminating a connection.
     * @param serverAddress The socket address of the server they were just connected to; format: 'IP:port'.
     * @param in The Scanner input stream for retrieving the user's response.
     * @return True if the user wishes to reconnect to the same server, otherwise false.
     */
    private static boolean askUserToReconnect(String serverAddress, Scanner in) {
        System.out.printf("\nWould you like to reconnect to the server at remote address '%s'? Y/N: ", serverAddress);
        String userInput = in.nextLine().toLowerCase();
        return userInput.equals("y") || userInput.equals("yes");
    }
}
