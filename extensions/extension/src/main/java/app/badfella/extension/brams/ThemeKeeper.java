package app.badfella.extension.brams;

import android.app.Application;
import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Remembers every theme the server has ever listed on this phone, keeps them in the catalogue after the
 * server drops them, and marks them as owned.
 *
 * Themes are only kept from the first start of the patched app, plus any in the optional {@code SEED} asset,
 * which another patch may add so they survive a reinstall. Their colours are inline in the catalogue;
 * a future theme that needs downloaded files and was never applied would still lose those files.
 */
@SuppressWarnings("unused")
public final class ThemeKeeper {
    private static final String TAG = "BadFellaThemes";
    private static final String FILE = "badfella_themes.json";
    /** Same shape as the history file. */
    private static final String SEED = "badfella_themes_seed.json";
    private static final String TYPE = "tema";

    private static JSONObject history;

    private ThemeKeeper() {
    }

    /** Called with the raw catalogue before the app parses it. Returns it unchanged on any problem. */
    public static synchronized byte[] keep(byte[] catalogue) {
        try {
            byte[] merged = merge(catalogue, history());
            if (merged != null) save();
            return merged == null ? catalogue : merged;
        } catch (Exception e) {
            Log.w(TAG, "Could not keep themes", e);
            return catalogue;
        }
    }

    /** Called with the app's comma separated list of owned content ids. */
    public static synchronized String claim(String owned) {
        try {
            return claim(owned, history().getJSONObject("themes"));
        } catch (Exception e) {
            Log.w(TAG, "Could not claim themes", e);
            return owned;
        }
    }

    public static synchronized boolean isTheme(String id) {
        try {
            return history().getJSONObject("themes").has(id);
        } catch (Exception e) {
            return false;
        }
    }

    static String claim(String owned, JSONObject themes) {
        Set<String> ids = new LinkedHashSet<>();
        if (owned != null) {
            for (String id : owned.split(",")) {
                if (!id.trim().isEmpty()) ids.add(id.trim());
            }
        }
        for (Iterator<String> it = themes.keys(); it.hasNext(); ) ids.add(it.next());
        return String.join(",", ids);
    }

    /**
     * Records the themes and collections of a theme catalogue into history and appends the ones it no
     * longer lists. Returns null when this is not a theme catalogue.
     */
    static byte[] merge(byte[] catalogue, JSONObject history) throws Exception {
        JSONObject root = new JSONObject(new String(catalogue, StandardCharsets.UTF_8));
        JSONArray items = root.optJSONArray("itens");
        if (items == null || root.optInt("formato") != 1) return null;

        JSONObject themes = history.getJSONObject("themes");
        Set<String> listed = new HashSet<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            if (!TYPE.equals(item.optString("tipo"))) continue;
            listed.add(item.getString("id"));
            themes.put(item.getString("id"), item);
        }
        // Sticker, sound and banner catalogues are left alone. An empty one means every theme was removed.
        if (listed.isEmpty() && items.length() > 0) return null;

        JSONObject collections = history.getJSONObject("collections");
        JSONArray current = root.optJSONArray("colecoes");
        if (current == null) current = new JSONArray();
        Set<String> listedCollections = new HashSet<>();
        for (int i = 0; i < current.length(); i++) {
            JSONObject collection = current.getJSONObject(i);
            listedCollections.add(collection.optString("id"));
            collections.put(collection.optString("id"), collection);
        }

        for (Iterator<String> it = themes.keys(); it.hasNext(); ) {
            String id = it.next();
            if (listed.contains(id)) continue;
            JSONObject item = themes.getJSONObject(id);
            items.put(item);
            String collection = item.optString("colecao");
            if (collections.has(collection) && listedCollections.add(collection)) {
                current.put(collections.getJSONObject(collection));
            }
        }
        root.put("colecoes", current);
        return root.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Adds what the phone has not recorded itself. What it has recorded wins. */
    static void seed(JSONObject history, JSONObject seed) throws Exception {
        for (String section : new String[]{"themes", "collections"}) {
            JSONObject from = seed.getJSONObject(section);
            JSONObject to = history.getJSONObject(section);
            for (Iterator<String> it = from.keys(); it.hasNext(); ) {
                String id = it.next();
                if (!to.has(id)) to.put(id, from.getJSONObject(id));
            }
        }
    }

    private static synchronized JSONObject history() throws Exception {
        if (history != null) return history;
        AtomicFile file = file();
        // A damaged file throws here and is left on disk rather than replaced by an empty history.
        history = file.getBaseFile().exists()
                ? new JSONObject(new String(file.readFully(), StandardCharsets.UTF_8))
                : new JSONObject().put("themes", new JSONObject()).put("collections", new JSONObject());
        try (InputStream in = context().getAssets().open(SEED)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int read; (read = in.read(buffer)) != -1; ) bytes.write(buffer, 0, read);
            seed(history, new JSONObject(new String(bytes.toByteArray(), StandardCharsets.UTF_8)));
        } catch (FileNotFoundException e) {
            // Built without a seed.
        } catch (Exception e) {
            Log.w(TAG, "Could not read the theme seed", e);
        }
        return history;
    }

    private static synchronized void save() throws Exception {
        AtomicFile file = file();
        FileOutputStream out = file.startWrite();
        try {
            out.write(history().toString().getBytes(StandardCharsets.UTF_8));
            file.finishWrite(out);
        } catch (Exception e) {
            file.failWrite(out);
            throw e;
        }
    }

    private static AtomicFile file() throws Exception {
        return new AtomicFile(new File(context().getFilesDir(), FILE));
    }

    private static Context context() throws Exception {
        return (Application) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
    }
}
