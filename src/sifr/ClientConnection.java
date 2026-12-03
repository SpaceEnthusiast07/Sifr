package sifr;

import java.net.Socket;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;

public class ClientConnection implements Runnable {
    private Socket clientSocket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Server mainServer;

    public ClientConnection(Socket clientSocket, Server mainServer) {
        this.clientSocket = clientSocket;
        this.mainServer = mainServer;
    }

    @Override
    public void run() {
        Message message = null;
        //int messageID = 0;
        Message response = null;

        try {
            // Initialise object streams
            this.out = new ObjectOutputStream(this.clientSocket.getOutputStream());
            this.out.flush();  // Remove default header from buffer
            this.in = new ObjectInputStream(this.clientSocket.getInputStream());

            while (true) {
                // Read the received message
                message = (Message) in.readObject();

                // Check if the client terminated the connection
                if (message.getType() == MessageType.TERMINATE || message == null) {
                    break;
                }

                /* REMOVED TO AVOID CONFUSING MESSAGE OUTPUTS WITH MULTIPLE CLIENTS
                // Mark a new message
                messageID++;
                System.out.printf("--- Message %d ---\n", messageID);

                // Log the received message
                System.out.printf("Received: %s\n", message);
                */

                // Construct the response
                response = new Message(message.getBody());
                // System.out.printf("Sent back: %s\n\n", response);

                // Echo the message back to the client
                out.writeObject(response);
            }

            // Log connection termination and close the socket
            System.out.println("\n\n - CLIENT CONNECTION TERMINATED -");
            System.out.printf("Socket address: '%s'.\n\n", clientSocket.getRemoteSocketAddress());
            clientSocket.close();
            mainServer.markTerminatedConnection(this, Thread.currentThread());
        } catch (InvalidClassException e) {
            System.out.println("ERROR: Incoming message class has a different version than expected.");
        } catch (ClassNotFoundException e) {
            System.out.println("ERROR: Incoming class doesn't match any known class.");
        } catch (IOException e) {
            System.out.println("ERROR: IOException was thrown.\n\n" + e.getMessage());
        }
    }
}
