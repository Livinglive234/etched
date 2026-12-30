package gg.moonflower.etched.client;

import com.google.common.collect.ImmutableSet;
import gg.moonflower.etched.api.sound.download.SoundDownloadSource;
import gg.moonflower.etched.api.util.NetworkPolicy;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Checks that an address a player typed into the etching table serves audio.
 * <p>
 * The player's own game makes this request and tells the server what it found. The server never connects to the addresses players give
 * it, since a player could use that to make the server send requests to services that are only reachable from the server.
 */
public final class EtchingUrlCheck {

    private static final Pattern CONTENT_TYPE_PATTERN = Pattern.compile("\\s*;\\s*");
    private static final Set<String> VALID_FORMATS = ImmutableSet.of("audio/wav", "audio/x-wav", "audio/opus", "application/ogg", "audio/ogg", "audio/mpeg", "audio/mp3", "application/octet-stream", "application/binary");

    private EtchingUrlCheck() {
    }

    /**
     * Makes a request to the address to see whether it serves audio.
     *
     * @param url   The address to check
     * @param proxy The connection proxy
     * @throws IOException        If the address cannot be reached or does not serve audio
     * @throws URISyntaxException If the address is not valid
     */
    public static void check(String url, Proxy proxy) throws IOException, URISyntaxException {
        URL uri = new URI(url).toURL();
        // Hack for dropbox returning the wrong content type for head requests
        HttpURLConnection connection = NetworkPolicy.connect(uri, proxy, uri.getHost().equals("www.dropbox.com") ? "GET" : "HEAD", SoundDownloadSource.getDownloadHeaders());
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException(connection.getResponseCode() + " " + connection.getResponseMessage());
            }

            String contentType = connection.getContentType();
            if (contentType == null || !VALID_FORMATS.contains(CONTENT_TYPE_PATTERN.split(contentType.toLowerCase(Locale.ROOT))[0])) {
                throw new IOException("Unsupported Content-Type: " + contentType);
            }
        } finally {
            connection.disconnect();
        }
    }
}
