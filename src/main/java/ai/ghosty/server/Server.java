package ai.ghosty.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private static final String HOSTNAME = "127.0.0.1";
    private static final int PORT = 10888;

    public static void start() {
        try (ServerSocket listener = new ServerSocket())  {
            listener.bind(new InetSocketAddress(HOSTNAME, PORT));
            System.out.println("Listening on port " + listener.getLocalPort());
            listen(listener);
        }
        catch (Exception e) {
            System.err.println("Could not bind " + HOSTNAME + ":" + PORT + " to server socket" + e.getMessage());
        }
    }

    private static void listen(ServerSocket listener) {
        if (listener == null || listener.isClosed() || !listener.isBound())  return;

        while (true) {
            try {
                Socket clientSocket = listener.accept();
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
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void handler(Socket clientSocket) throws Exception {
        if (clientSocket == null) {throw new Exception("Client socket is null");}
        socksHandShake(clientSocket);

        SOCKSReq req = new SOCKSReq(clientSocket.getInputStream());
        InetAddress hostname = req.getHostname();
        int port = req.getPort();
        if (hostname == null) throw new Exception("Hostname is null");
        System.out.println("Address: " + hostname.getHostName() + ":" + port);

        if (hostname == null) throw new Exception("Hostname is null");

        try (Socket serverSocket = new Socket(hostname, port)) {
            byte[] success = {0x5, 0x0, 0x0, 0x1, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0};
            clientSocket.getOutputStream().write(success);
            clientSocket.getOutputStream().flush();

            Relay downToUp = new Relay(clientSocket, serverSocket);
            Relay upToDown = new Relay(serverSocket, clientSocket);

            Thread thread = Thread.startVirtualThread(downToUp::handle);

            upToDown.handle();
            thread.join();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void socksHandShake(Socket socket) {
        try {
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();
            if (in.read() != 5) {return;}
            else {
                int nMethods = in.read();
                byte[] methods = in.readNBytes(nMethods);

                out.write(new byte[]{0x05, 0x00});
                out.flush();
                System.out.println("SOCKS5 handshake successful");
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}