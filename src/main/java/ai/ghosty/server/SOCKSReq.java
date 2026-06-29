package ai.ghosty.server;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;

public class SOCKSReq {
    private InetAddress hostname;
    private int port = -1;

    public SOCKSReq(InputStream inputStream) {
        try {
            int ver = inputStream.read();
            int cmd = inputStream.read();
            int reserved = inputStream.read();
            int aType = inputStream.read();

            if (ver != 5) return;
            if (cmd != 1) return;

            switch (aType) {
                case 1: {
                    hostname = InetAddress.getByAddress(inputStream.readNBytes(4));
                    System.out.println("Dest type: IPv4");
                    break;
                }
                case 4: {
                    hostname = InetAddress.getByAddress(inputStream.readNBytes(16));
                    System.out.println("Dest type: IPv6");
                    break;
                }
                case 3: {
                    int len = inputStream.read();
                    hostname = InetAddress.getByName(new String(inputStream.readNBytes(len)));
                    System.out.println("Dest type: Domain");
                }
            }

            port = inputStream.read() << 8 | inputStream.read();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public InetAddress getHostname() {
        return hostname;
    }

    public int getPort() {return port;}
}
