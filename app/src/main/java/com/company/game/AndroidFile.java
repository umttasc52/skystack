package com.company.game;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Date;

import android.content.res.AssetManager;
import android.util.Log;

public class AndroidFile extends File {
    private static final long serialVersionUID = 1L;

    private final String LOGTAG = "AndroidFile";
    private String __path = "";
    private AssetManager __am = null;

    public AndroidFile(AndroidFile dir, String name) {
        super(dir, name);
        __path = this.getPath();
        __am = dir.getAssetManager();
    }

    public AndroidFile(String path) {
        super(path);
        __path = path;
    }

    public AndroidFile(String dirPath, String name) {
        super(dirPath, name);
        __path = this.getPath();
    }

    public AndroidFile(URI uri) {
        super(uri);
        __path = uri.getRawPath();
    }

    public void setAssetManager(AssetManager am) {
        __am = am;
    }

    public AssetManager getAssetManager() {
        return __am;
    }

    public boolean isAsset() {
        return (__am != null) && (!__path.startsWith("/"));
    }

    @Override
    public boolean isDirectory() {
        if (isAsset()) {
            try {
                String[] files = __am.list(__path);
                return files != null && files.length > 0;
            } catch (IOException e) {
                return false;
            }
        }
        return super.isDirectory();
    }

    @Override
    public boolean isFile() {
        if (isAsset()) {
            try (InputStream input = __am.open(__path)) {
                return true;
            } catch (IOException e) {
                return false;
            }
        }
        return super.isFile();
    }

    @Override
    public boolean exists() {
        if (isAsset()) {
            return isFile() || isDirectory();
        }
        return super.exists();
    }

    @Override
    public boolean canRead() {
        if (isAsset()) {
            return isFile() || isDirectory();
        }
        return super.canRead();
    }

    @Override
    public String[] list() {
        if (isAsset()) {
            try {
                String[] files = __am.list(__path);
                return files != null ? files : new String[0];
            } catch (IOException e) {
                return new String[0];
            }
        }
        return super.list();
    }

    @Override
    public String getCanonicalPath() throws IOException {
        return isAsset() ? __path : super.getCanonicalPath();
    }

    @Override
    public String getAbsolutePath() {
        return isAsset() ? __path : super.getAbsolutePath();
    }

    @Override
    public long lastModified() {
        if (isAsset()) {
            return new Date().getTime() - 1000L * 3600L * 24L;
        }
        return super.lastModified();
    }

    @Override
    public long length() {
        if (isAsset()) {
            long length = 0;
            byte[] buffer = new byte[8192];
            try (InputStream input = __am.open(__path)) {
                int bytesRead;
                while ((bytesRead = input.read(buffer)) != -1) {
                    length += bytesRead;
                }
            } catch (IOException e) {
                Log.w(LOGTAG, "Unable to read asset length: " + e.getMessage());
            }
            return length;
        }
        return super.length();
    }

    public InputStream getInputStream() throws IOException {
        if (isAsset()) {
            return __am.open(__path);
        }
        return new FileInputStream(this);
    }
}
