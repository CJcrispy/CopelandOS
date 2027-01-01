package com.copelandos.recipes.service;

import com.copelandos.recipes.dto.RecipeImportResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads a recipe from a web page the user links to. The server runs inside the home network, so only
 * public addresses are allowed: otherwise a link could be used to reach the router or other machines.
 */
@Service
public class RecipeImportService {

    private static final int MAX_REDIRECTS = 5;
    private static final int MAX_PAGE_BYTES = 5 * 1024 * 1024;
    private static final int TIMEOUT_SECONDS = 10;
    private static final Pattern CHARSET = Pattern.compile("charset=\"?([\\w-]+)", Pattern.CASE_INSENSITIVE);
    private static final String UNREADABLE =
            "That site wouldn't let us read the page. You can still add the recipe by hand.";

    private final RecipePageParser parser;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER)
            .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
            .build();

    public RecipeImportService(RecipePageParser parser) {
        this.parser = parser;
    }

    public RecipeImportResponse importFrom(String url) {
        URI page = toUri(url.trim());
        try {
            for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
                assertPublic(page);
                HttpRequest request = HttpRequest.newBuilder(page)
                        .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                        .header("User-Agent", "Mozilla/5.0 (compatible; RecipeImport/1.0)")
                        .header("Accept", "text/html,application/xhtml+xml")
                        .header("Accept-Language", "en")
                        .build();
                HttpResponse<InputStream> response =
                        httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
                try (InputStream body = response.body()) {
                    int status = response.statusCode();
                    String location = response.headers().firstValue("Location").orElse(null);
                    if (status >= 300 && status < 400 && location != null) {
                        page = toUri(page.resolve(location).toString());
                        continue;
                    }
                    if (status != 200) {
                        throw new IllegalArgumentException(UNREADABLE);
                    }
                    return parser.parse(read(body, charsetOf(response)), page);
                }
            }
            throw new IllegalArgumentException(UNREADABLE);
        } catch (UnknownHostException ex) {
            throw new IllegalArgumentException("We couldn't find that website. Check the link.");
        } catch (IOException ex) {
            throw new IllegalArgumentException(UNREADABLE);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalArgumentException(UNREADABLE);
        }
    }

    private static URI toUri(String url) {
        try {
            URI uri = URI.create(url);
            boolean isWeb = "https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme());
            boolean isUsualPort = uri.getPort() == -1 || uri.getPort() == 80 || uri.getPort() == 443;
            if (isWeb && isUsualPort && uri.getHost() != null && uri.getUserInfo() == null) {
                return uri;
            }
        } catch (IllegalArgumentException ex) {
            // Reported below.
        }
        throw new IllegalArgumentException("Enter a full link, starting with https://");
    }

    /** The JVM caches this lookup for 30 seconds, so the request that follows uses the same address. */
    private static void assertPublic(URI uri) throws UnknownHostException {
        for (InetAddress address : InetAddress.getAllByName(uri.getHost())) {
            if (!isPublic(address)) {
                throw new IllegalArgumentException("That link isn't a public website");
            }
        }
    }

    static boolean isPublic(InetAddress address) {
        if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
                || address.isSiteLocalAddress() || address.isMulticastAddress()) {
            return false;
        }
        byte[] bytes = address.getAddress();
        int first = bytes[0] & 0xFF;
        int second = bytes[1] & 0xFF;
        if (address instanceof Inet4Address) {
            return first != 0
                    && first < 240
                    && !(first == 100 && second >= 64 && second < 128) // Carrier NAT, used by Tailscale
                    && !(first == 192 && second == 0 && bytes[2] == 0)
                    && !(first == 198 && (second == 18 || second == 19));
        }
        boolean isGlobal = (first & 0xE0) == 0x20;
        boolean isTeredo = first == 0x20 && second == 0x01 && bytes[2] == 0 && bytes[3] == 0;
        boolean is6to4 = first == 0x20 && second == 0x02;
        return isGlobal && !isTeredo && !is6to4;
    }

    private static String read(InputStream body, Charset charset) throws IOException {
        // The request timeout stops at the headers, so a page that trickles in is cut off here.
        CompletableFuture<Void> cutOff = CompletableFuture.runAsync(() -> {
            try {
                body.close();
            } catch (IOException ex) {
                // Already closed.
            }
        }, CompletableFuture.delayedExecutor(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        try {
            return new String(body.readNBytes(MAX_PAGE_BYTES), charset);
        } finally {
            cutOff.cancel(false);
        }
    }

    private static Charset charsetOf(HttpResponse<?> response) {
        Matcher matcher = CHARSET.matcher(response.headers().firstValue("Content-Type").orElse(""));
        try {
            return matcher.find() ? Charset.forName(matcher.group(1)) : StandardCharsets.UTF_8;
        } catch (IllegalArgumentException ex) {
            return StandardCharsets.UTF_8;
        }
    }
}
