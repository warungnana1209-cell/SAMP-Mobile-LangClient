package com.aresana.engine;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class FixedDataHelper {
    public static final String PREFS = "aresana_fixed_prefs";
    public static final String LABEL = "Versi Tetap Data";
    public static final String PRIMARY_DIR = "/sdcard/com.aresanasamp.id";
    public static final String FALLBACK_DIR = "/sdcard/com.orange.samp";

    public static String resolveDataDir() {
        File primary = new File(PRIMARY_DIR);
        if (hasCoreData(primary)) return PRIMARY_DIR;
        File fallback = new File(FALLBACK_DIR);
        if (hasCoreData(fallback)) return FALLBACK_DIR;
        return PRIMARY_DIR;
    }

    public static boolean hasCoreData(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return false;
        return new File(dir, "texdb").exists()
                || new File(dir, "models").exists()
                || new File(dir, "SAMP").exists();
    }

    public static void syncServerConfig(Context context, String nick, String host, int port) {
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit()
                .putString("mode", LABEL)
                .putString("nick", nick)
                .putString("host", host)
                .putInt("port", port)
                .apply();

        String dir = resolveDataDir();
        writeConfigToDir(dir, nick, host, port);
        if (!FALLBACK_DIR.equals(dir) && new File(FALLBACK_DIR).exists()) {
            writeConfigToDir(FALLBACK_DIR, nick, host, port);
        }
    }

    private static void writeConfigToDir(String dataDir, String nick, String host, int port) {
        try {
            File sampDir = new File(dataDir, "SAMP");
            if (!sampDir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                sampDir.mkdirs();
            }

            File iniFile = new File(sampDir, "settings.ini");
            String ini = readSafe(iniFile);
            if (ini.isEmpty()) {
                ini = "[client]\nhost = " + host + "\nport = " + port + "\nname = " + nick + "\n";
            } else {
                ini = upsertIni(ini, "host", host);
                ini = upsertIni(ini, "port", String.valueOf(port));
                ini = upsertIni(ini, "name", nick);
            }
            writeSafe(iniFile, ini);

            File jsonFile = new File(sampDir, "clientData.json");
            String json = readSafe(jsonFile);
            if (!json.isEmpty()) {
                json = json.replaceAll("\"host\"\\s*:\\s*\"[^\"]*\"", "\"host\": \"" + host + "\"");
                json = json.replaceAll("\"port\"\\s*:\\s*\\d+", "\"port\": " + port);
                json = json.replaceAll("\"nick_name\"\\s*:\\s*\"[^\"]*\"", "\"nick_name\": \"" + nick + "\"");
                json = json.replaceAll("\"fast_connect\"\\s*:\\s*(true|false)", "\"fast_connect\": true");
                writeSafe(jsonFile, json);
            }
        } catch (Exception ignored) {
        }
    }

    private static String upsertIni(String ini, String key, String value) {
        String[] lines = ini.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        boolean replaced = false;
        String prefix = key.toLowerCase();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String low = line.trim().toLowerCase();
            if (low.startsWith(prefix + "=") || low.startsWith(prefix + " ")) {
                sb.append(key).append(" = ").append(value);
                replaced = true;
            } else {
                sb.append(line);
            }
            if (i < lines.length - 1) sb.append("\n");
        }
        if (!replaced) {
            sb.append("\n").append(key).append(" = ").append(value).append("\n");
        }
        return sb.toString();
    }

    private static String readSafe(File f) {
        if (!f.exists()) return "";
        try (FileInputStream fis = new FileInputStream(f)) {
            byte[] buf = new byte[(int) f.length()];
            int n = fis.read(buf);
            return n > 0 ? new String(buf, 0, n, StandardCharsets.UTF_8) : "";
        } catch (Exception e) {
            return "";
        }
    }

    private static void writeSafe(File f, String content) {
        try (FileOutputStream fos = new FileOutputStream(f, false)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
    }
}
