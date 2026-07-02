import ai.ghosty.server.Server;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) throws IOException {
        InetAddress address = InetAddress.getByAddress(new byte[]{58, 96, 100, 75});
        Server.start();
    }
}
