package ai.ghosty.server;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class SocksRequest {
    private String destination;
    private int port = -1;


    public SocksRequest(InputStream in) {
        try {
            int ver = in.read();
            int cmd = in.read();
            in.read();
            int aType =  in.read();

            if (ver != 0x05) return;
            if (cmd != 0x01) return;

            switch (aType) {
                case 0x01: {
                    destination = InetAddress.getByAddress(in.readNBytes(4)).getHostAddress();
                    break;
                }
                case 0x04: {
                    destination = InetAddress.getByAddress(in.readNBytes(16)).getHostAddress();
                    break;
                }
                case 0x03:{
                    int domainNameLength = in.read();
                    destination = new String(in.readNBytes(domainNameLength), StandardCharsets.UTF_8);
                }
            }

            port = in.read() << 8 | in.read();


        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getDestination() {return destination;}
    public int getPort() {return port;}
}
