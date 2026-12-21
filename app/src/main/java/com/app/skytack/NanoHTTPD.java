package com.app.skytack;

import android.net.Uri;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Small loopback-only HTTP asset server for the application's WebView.
 * It intentionally supports only GET and HEAD and never exposes directory listings.
 */
public class NanoHTTPD {
    private static final String LOGTAG = "NanoHTTPD";
    private static final int MAX_REQUEST_LINE = 4096;
    private static final int MAX_HEADER_BYTES = 8192;
    private static final int SOCKET_TIMEOUT_MS = 5000;
    private static final int MAX_CLIENTS = 4;

    public static final String HTTP_OK = "200 OK";
    public static final String HTTP_NOTFOUND = "404 Not Found";
    public static final String HTTP_FORBIDDEN = "403 Forbidden";
    public static final String HTTP_BADREQUEST = "400 Bad Request";
    public static final String HTTP_METHOD_NOT_ALLOWED = "405 Method Not Allowed";
    public static final String HTTP_INTERNALERROR = "500 Internal Server Error";

    public class Response {
        public String status;
        public String mimeType;
        public InputStream data;
        public Properties header = new Properties();

        public Response(String status, String mimeType, InputStream data) {
            this.status = status;
            this.mimeType = mimeType;
            this.data = data;
        }

        public Response(String status, String mimeType, String text) {
            this(status, mimeType, new ByteArrayInputStream(
                    text.getBytes(Charset.forName("UTF-8"))));
        }

        public void addHeader(String name, String value) {
            header.setProperty(name, value);
        }
    }

    private final ServerSocket serverSocket;
    private final AndroidFile rootDir;
    private final ThreadPoolExecutor clients;
    private final Thread acceptThread;
    private volatile boolean running = true;
    private final int tcpPort;

    public NanoHTTPD(InetSocketAddress address, AndroidFile wwwroot) throws IOException {
        if (address == null || address.getAddress() == null
                || !address.getAddress().isLoopbackAddress()) {
            throw new IOException("The asset server must bind to a loopback address.");
        }
        if (wwwroot == null || !wwwroot.isDirectory()
                || wwwroot.getAssetManager() == null) {
            throw new IOException("A valid Android assets directory is required.");
        }

        rootDir = wwwroot;
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(false);
        serverSocket.bind(address, MAX_CLIENTS);
        tcpPort = serverSocket.getLocalPort();

        clients = new ThreadPoolExecutor(
                MAX_CLIENTS, MAX_CLIENTS, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<Runnable>(16),
                new ThreadPoolExecutor.AbortPolicy());

        acceptThread = new Thread(new Runnable() {
            @Override
            public void run() {
                acceptClients();
            }
        }, "SkyStack-AssetServer");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    public NanoHTTPD(int port, AndroidFile wwwroot) throws IOException {
        this(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), wwwroot);
    }

    int getLocalPort() {
        return tcpPort;
    }

    private void acceptClients() {
        while (running) {
            Socket socket = null;
            try {
                socket = serverSocket.accept();
                socket.setSoTimeout(SOCKET_TIMEOUT_MS);
                socket.setTcpNoDelay(true);
                final Socket accepted = socket;
                clients.execute(new Runnable() {
                    @Override
                    public void run() {
                        handleClient(accepted);
                    }
                });
            } catch (IOException error) {
                if (running) Log.w(LOGTAG, "Local asset server accept failed", error);
                closeQuietly(socket);
                break;
            } catch (java.util.concurrent.RejectedExecutionException overloaded) {
                closeQuietly(socket);
            }
        }
    }

    private void handleClient(Socket socket) {
        Response response = null;
        boolean headOnly = false;
        try {
            InputStream input = new BufferedInputStream(socket.getInputStream());
            OutputStream output = new BufferedOutputStream(socket.getOutputStream());

            String requestLine = readLine(input, MAX_REQUEST_LINE);
            if (requestLine == null) return;

            String[] request = requestLine.trim().split("\\s+");
            if (request.length != 3 || !request[2].startsWith("HTTP/1.")) {
                response = error(HTTP_BADREQUEST, "Malformed request.");
            } else {
                String method = request[0].toUpperCase(Locale.US);
                headOnly = "HEAD".equals(method);
                if (!"GET".equals(method) && !headOnly) {
                    response = error(HTTP_METHOD_NOT_ALLOWED, "Only GET and HEAD are supported.");
                    response.addHeader("Allow", "GET, HEAD");
                } else {
                    Properties headers = readHeaders(input);
                    if (headers == null) {
                        response = error(HTTP_BADREQUEST, "Invalid or oversized headers.");
                    } else if (headers.getProperty("transfer-encoding") != null
                            || hasRequestBody(headers)) {
                        response = error(HTTP_BADREQUEST, "Request bodies are not supported.");
                    } else {
                        response = serve(request[1], method, headers);
                    }
                }
            }
            sendResponse(output, response, headOnly);
        } catch (IOException error) {
            Log.d(LOGTAG, "Local WebView client disconnected.");
        } finally {
            if (response != null && response.data != null) {
                try { response.data.close(); } catch (IOException ignored) { }
            }
            closeQuietly(socket);
        }
    }

    private boolean hasRequestBody(Properties headers) {
        String length = headers.getProperty("content-length");
        if (length == null) return false;
        try {
            return Long.parseLong(length) != 0L;
        } catch (NumberFormatException invalid) {
            return true;
        }
    }

    private Properties readHeaders(InputStream input) throws IOException {
        Properties headers = new Properties();
        int total = 0;
        while (true) {
            String line = readLine(input, MAX_HEADER_BYTES);
            if (line == null) return null;
            total += line.length() + 2;
            if (total > MAX_HEADER_BYTES) return null;
            if (line.length() == 0) return headers;
            int separator = line.indexOf(':');
            if (separator <= 0) return null;
            String name = line.substring(0, separator).trim().toLowerCase(Locale.US);
            String value = line.substring(separator + 1).trim();
            if (name.length() == 0 || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
                return null;
            }
            headers.setProperty(name, value);
        }
    }

    private String readLine(InputStream input, int maxLength) throws IOException {
        StringBuilder line = new StringBuilder();
        int value;
        boolean carriageReturn = false;
        while ((value = input.read()) != -1) {
            if (value == '\n') return line.toString();
            if (carriageReturn) {
                line.append('\r');
                carriageReturn = false;
            }
            if (value == '\r') {
                carriageReturn = true;
            } else {
                line.append((char) value);
            }
            if (line.length() > maxLength) throw new IOException("HTTP line too long");
        }
        return line.length() == 0 ? null : line.toString();
    }

    public Response serve(String target, String method, Properties headers) {
        return serveFile(target, headers, rootDir, false);
    }

    public Response serveFile(String target, Properties headers, AndroidFile homeDir,
                              boolean allowDirectoryListing) {
        if (target == null || homeDir == null || homeDir.getAssetManager() == null) {
            return error(HTTP_BADREQUEST, "Invalid request path.");
        }

        try {
            java.net.URI parsed = new java.net.URI(target);
            String rawPath = parsed.getRawPath();
            if (rawPath == null || !rawPath.startsWith("/") || rawPath.startsWith("//")) {
                return error(HTTP_BADREQUEST, "Invalid request path.");
            }

            String decoded = Uri.decode(rawPath);
            if (decoded == null || decoded.indexOf('\0') >= 0
                    || decoded.indexOf('\\') >= 0 || decoded.startsWith("//")) {
                return error(HTTP_FORBIDDEN, "Forbidden path.");
            }

            StringBuilder relative = new StringBuilder();
            String[] segments = decoded.split("/");
            for (String segment : segments) {
                if (segment.length() == 0 || ".".equals(segment)) continue;
                if ("..".equals(segment) || segment.indexOf(':') >= 0) {
                    return error(HTTP_FORBIDDEN, "Forbidden path.");
                }
                if (relative.length() > 0) relative.append('/');
                relative.append(segment);
            }

            String assetPath = relative.toString();
            if (assetPath.length() == 0 || decoded.endsWith("/")) {
                if (assetPath.length() > 0) assetPath += "/";
                assetPath += "index.html";
            }

            AndroidFile asset = new AndroidFile(homeDir, assetPath);
            if (!asset.isFile()) {
                return error(HTTP_NOTFOUND, "Asset not found.");
            }

            Response response = new Response(HTTP_OK, mimeType(assetPath), asset.getInputStream());
            response.addHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.addHeader("Pragma", "no-cache");
            response.addHeader("X-Content-Type-Options", "nosniff");
            return response;
        } catch (java.net.URISyntaxException invalid) {
            return error(HTTP_BADREQUEST, "Invalid request path.");
        } catch (IOException failure) {
            return error(HTTP_NOTFOUND, "Asset not found.");
        } catch (IllegalArgumentException invalidEncoding) {
            return error(HTTP_BADREQUEST, "Invalid request path.");
        }
    }

    private Response error(String status, String message) {
        Response response = new Response(status, "text/plain; charset=utf-8", message);
        response.addHeader("Cache-Control", "no-store");
        response.addHeader("X-Content-Type-Options", "nosniff");
        return response;
    }

    private String mimeType(String path) {
        String lower = path.toLowerCase(Locale.US);
        if (lower.endsWith(".html") || lower.endsWith(".htm")) return "text/html; charset=utf-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (lower.endsWith(".css")) return "text/css; charset=utf-8";
        if (lower.endsWith(".json")) return "application/json; charset=utf-8";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".mp3")) return "audio/mpeg";
        if (lower.endsWith(".ogg")) return "audio/ogg";
        if (lower.endsWith(".wav")) return "audio/wav";
        if (lower.endsWith(".mp4")) return "video/mp4";
        if (lower.endsWith(".woff")) return "font/woff";
        if (lower.endsWith(".woff2")) return "font/woff2";
        if (lower.endsWith(".ttf")) return "font/ttf";
        if (lower.endsWith(".otf")) return "font/otf";
        if (lower.endsWith(".xml")) return "application/xml";
        return "application/octet-stream";
    }

    private void sendResponse(OutputStream output, Response response, boolean headOnly)
            throws IOException {
        if (response == null) response = error(HTTP_INTERNALERROR, "Internal server error.");
        StringBuilder header = new StringBuilder();
        header.append("HTTP/1.1 ").append(response.status).append("\r\n");
        if (response.mimeType != null) {
            header.append("Content-Type: ").append(response.mimeType).append("\r\n");
        }
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat(
                "EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US);
        dateFormat.setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
        header.append("Date: ").append(dateFormat.format(new Date())).append("\r\n");
        header.append("Connection: close\r\n");
        Enumeration<?> names = response.header.propertyNames();
        while (names.hasMoreElements()) {
            String name = (String) names.nextElement();
            String value = response.header.getProperty(name);
            if (name != null && value != null && value.indexOf('\r') < 0
                    && value.indexOf('\n') < 0) {
                header.append(name).append(": ").append(value).append("\r\n");
            }
        }
        header.append("\r\n");
        output.write(header.toString().getBytes(Charset.forName("ISO-8859-1")));

        if (!headOnly && response.data != null && response.status.startsWith("200")) {
            byte[] buffer = new byte[16 * 1024];
            int count;
            while ((count = response.data.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
        } else if (!headOnly && response.data != null) {
            byte[] buffer = new byte[1024];
            int count;
            while ((count = response.data.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
        }
        output.flush();
    }

    private void closeQuietly(Socket socket) {
        if (socket != null) {
            try { socket.close(); } catch (IOException ignored) { }
        }
    }

    public void stop() {
        running = false;
        try { serverSocket.close(); } catch (IOException ignored) { }
        clients.shutdownNow();
        try {
            acceptThread.join(1000L);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
