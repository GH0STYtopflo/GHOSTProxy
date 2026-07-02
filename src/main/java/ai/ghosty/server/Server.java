package ai.ghosty.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private static final String LISTEN_ADDR = "127.0.0.1";
    private static final int PORT = 10888;

    public static void start() {
        try (ServerSocket listener = new ServerSocket())  {
            listener.bind(new InetSocketAddress(LISTEN_ADDR, PORT));
            System.out.println("Listening on localhost:" + listener.getLocalPort());
            listen(listener);
        }
        catch (Exception e) {
            System.err.println("Could not bind " + LISTEN_ADDR + ":" + PORT + " to server socket" + e.getMessage());
        }
    }

    private static void listen(ServerSocket listener) {
        if (listener == null) {
            System.err.println("Listener is null!!!");
            return;
        }

        while (true) {
            if (listener.isClosed() || !listener.isBound()) {
                System.err.println("Listener is not bound or closed. Shutting down...");
            }
            try {
                Socket clientSocket = listener.accept();

                System.out.println("Accepted tcp connection from " + clientSocket.getRemoteSocketAddress() + " on " + clientSocket.getLocalSocketAddress());
                if (!clientSocket.isBound()) continue;

                Thread.startVirtualThread(() -> {
                    try (Socket finalClientSocket = clientSocket) {
                        handler(finalClientSocket);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static void handler(Socket clientSocket) throws Exception {
        if (clientSocket == null) {throw new Exception("Client socket is null");}
        Negotiation.handshake(clientSocket.getInputStream(), clientSocket.getOutputStream());

        SocksRequest req = new SocksRequest(clientSocket.getInputStream());
        String destination = req.getDestination();
        int port = req.getPort();

        if (destination == null) throw new Exception("Hostname is null");
        if (port == -1) throw new Exception("Port is null");

        System.out.println("Address: " + destination + ":" + port);


        try (Socket serverSocket = new Socket(destination, port)) {
            byte[] success = {0x5, 0x0, 0x0, 0x1, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0};
            clientSocket.getOutputStream().write(success);
            clientSocket.getOutputStream().flush();

            Relay downToUp = new Relay(clientSocket, serverSocket);
            Relay upToDown = new Relay(serverSocket, clientSocket);

            Thread thread = Thread.startVirtualThread(downToUp::relay);

            upToDown.relay();
            thread.join();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}