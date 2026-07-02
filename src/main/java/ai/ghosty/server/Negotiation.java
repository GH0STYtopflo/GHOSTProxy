package ai.ghosty.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class Negotiation {
    private static final int METHOD = 0x02;
    private static final String USERNAME = "GHOSTY";
    private static final String PASSWORD = "ghostywontmiss";

    public static void handshake(InputStream in, OutputStream out) {
       try {
           int version = in.read(), nMethods = in.read();
           byte[] methods = in.readNBytes(nMethods);

           if (methods.length != nMethods) return;

           if (version != 5) throw new RuntimeException("expected version 5. received " + version);
           if (nMethods < 1) throw new RuntimeException("no methods were provided by client");

           int selectedMethod = methodSelector(methods);

           // ok with ver 5, and I selected method x from the ones you offered
           out.write(new byte[]{(byte) 0x05, (byte) selectedMethod});
           if (selectedMethod == (byte) 0xFF) {
               System.err.println("handshake failed. no preferable methods have been offered");
           }
           else if (selectedMethod == 0x00) {
               System.out.println("handshake successful.");
           }
           else {
               if (UPSubNeg(in, out)) {
                   System.out.println("handshake successful");
               }
               else System.err.println("handshake failed. auth unsuccessful");
           }

       }
       catch (IOException e) {
           System.err.println("failed to to read client hello");
       }
       catch (RuntimeException e) {
           System.err.println("failed to initiate handshake: " + e.getMessage());
       }
    }

    private static byte methodSelector(byte[] methods) {
        byte selectedMethod = (byte) 0xFF;
        for (byte m : methods) {
            if (m == METHOD) {
                selectedMethod = m;
                break;
            }
        }
        return selectedMethod;
    }

    private static boolean UPSubNeg(InputStream in, OutputStream out) {
        try {
            int ver = in.read();
            if (ver != 0x01) return false;

            int uLength = in.read();
            String uName = new String(in.readNBytes(uLength), StandardCharsets.UTF_8);
            int pLength = in.read();
            String pWord = new String(in.readNBytes(pLength), StandardCharsets.UTF_8);

            if (uName.length() != uLength || pWord.length() != pLength) return false;

            if (uName.equals(USERNAME) && pWord.equals(PASSWORD)) {
                out.write(new byte[]{(byte) ver, (byte) 0x00});
                return true;
            }
            else {
                out.write(new byte[]{(byte) 0x01, (byte) 0x01});
                return false;
            }

        } catch (IOException e) {
            return false;
        }
    }

}
