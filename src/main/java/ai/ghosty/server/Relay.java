package ai.ghosty.server;

import java.io.IOException;
import java.net.Socket;

public class Relay {
    private final Socket source;
    private final Socket destination;
    private final byte[] buffer;

    public Relay(Socket source, Socket destination) {
        this.source = source;
        this.destination = destination;
        this.buffer = new byte[16384];
    }

    public void handle() {
        try {
            while (true) {
                int bRead = source.getInputStream().read(this.buffer);
                if (bRead == -1) break;

                destination.getOutputStream().write(this.buffer, 0, bRead);
                destination.getOutputStream().flush();
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
