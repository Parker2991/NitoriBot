package land.chipmunk.parker2991.nitoribot.nightofnights.boot;

import org.geysermc.mcprotocollib.network.ProxyInfo;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

public final class GetProxiesList {
    public static ProxyInfo randomProxyIp () throws IOException {
        String chosen = null;
        int valid = 0;
        try (Stream<String> lines = Files.lines(Paths.get("proxies.txt"))) {
            for (Iterator<String> it = lines.iterator(); it.hasNext(); ) {
                String line = it
                    .next()
                    .trim();
                if (line.isEmpty()) {
                    continue;
                }
                valid++;
                if (ThreadLocalRandom
                    .current()
                    .nextInt(valid) == 0) {
                    chosen = line;
                }
            }
        }
        if (chosen == null) {
            throw new IOException("no proxies?");
        }
        return new ProxyInfo(
            ProxyInfo.Type.SOCKS5,
            toAddress(chosen)
        );
    }

    private static InetSocketAddress toAddress (String addrPort) throws IllegalArgumentException {
        int colon = addrPort.lastIndexOf(':');
        if (colon == -1) {
            throw new IllegalArgumentException("invalid addr " + addrPort);
        }
        String host = addrPort.substring(
            0,
            colon
        );
        int port = Integer.parseInt(addrPort.substring(colon + 1));
        return new InetSocketAddress(
            host,
            port
        );
    }
}
