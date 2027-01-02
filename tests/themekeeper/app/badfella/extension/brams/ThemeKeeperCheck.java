package app.badfella.extension.brams;

import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/**
 * javac -cp "json.jar;android.jar" ThemeKeeper.java ThemeKeeperCheck.java, then run with json.jar first
 * on the classpath (android.jar only has org.json stubs).
 */
public class ThemeKeeperCheck {
    static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        JSONObject history = new JSONObject("{\"themes\":{},\"collections\":{}}");
        String first = "{\"formato\":1,\"colecoes\":[{\"id\":\"ny\"}],\"itens\":["
                + "{\"tipo\":\"tema\",\"id\":\"a\",\"colecao\":\"ny\"},{\"tipo\":\"tema\",\"id\":\"b\"}]}";
        ThemeKeeper.merge(bytes(first), history);

        String later = "{\"formato\":1,\"itens\":[{\"tipo\":\"tema\",\"id\":\"c\"}]}";
        JSONObject merged = new JSONObject(new String(ThemeKeeper.merge(bytes(later), history), StandardCharsets.UTF_8));
        require(merged.getJSONArray("itens").length() == 3, "removed themes are appended once");
        require(merged.getJSONArray("colecoes").length() == 1, "their collection comes back");

        require(ThemeKeeper.merge(bytes("{\"formato\":1,\"itens\":[{\"tipo\":\"adesivo\",\"id\":\"s\"}]}"), history) == null,
                "other catalogues are untouched");
        require(new String(ThemeKeeper.merge(bytes("{\"formato\":1,\"itens\":[]}"), history), StandardCharsets.UTF_8)
                .contains("\"b\""), "an emptied theme catalogue is refilled");

        String owned = ThemeKeeper.claim("x,a", history.getJSONObject("themes"));
        require(owned.startsWith("x,a,") && owned.split(",").length == 4, "claim keeps old ids, no repeats: " + owned);
        JSONObject restored = new JSONObject("{\"themes\":{\"a\":{\"id\":\"a\",\"tipo\":\"tema\",\"nome\":\"mine\"}},\"collections\":{}}");
        ThemeKeeper.seed(restored, history);
        require(restored.getJSONObject("themes").length() == 3, "seed adds missing themes");
        require("mine".equals(restored.getJSONObject("themes").getJSONObject("a").getString("nome")), "phone record wins");
        require(restored.getJSONObject("collections").has("ny"), "seed adds collections");
        System.out.println("PASS: ThemeKeeper");
    }
}
