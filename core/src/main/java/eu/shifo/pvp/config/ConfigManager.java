package eu.shifo.pvp.config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

/**
 * Reads and writes the plugin configuration through
 * {@code org.spongepowered.configurate}.
 *
 * <p>Reading uses configurate end to end. Writing does not: configurate's YAML
 * loader parses comments but its dumper never emits them (verified in 4.1.x and
 * 4.2.x), and the whole point of this file is documentation. So the file is
 * rendered from {@link ConfigSchema} and then re-read through configurate to
 * confirm it parses. Comments therefore always reflect the schema and cannot go
 * stale, and every key is written with its current value.
 */
public final class ConfigManager {
   private static final Charset UTF8 = Charset.forName("UTF-8");

   private static final String LANGUAGE_KEY = "language";
   private static final String LANGUAGE_COMMENT_ZH =
         "【配置文件语言】\n"
               + "决定这个文件里的说明文字用哪种语言书写。\n"
               + "可以填写：auto（跟随机器系统语言）、zh_cn（简体中文）或者 en_us（英文）。\n"
               + "默认是 auto：如果服务器所在机器的系统语言是中文，就写中文说明；\n"
               + "其他任何系统语言（英文、日文、德文等）都会写成英文说明，因为本插件目前只提供中英两种文字。\n"
               + "想固定成某种语言，就直接写 zh_cn 或 en_us，不再受系统语言影响。\n"
               + "修改之后，请重启服务器（或执行 /randomkb reload），插件会重写整个文件。\n"
               + "注意：重新生成文件时，会保留你已经改过的所有数值，只替换说明文字和语言。";
   private static final String LANGUAGE_COMMENT_EN =
         "[Configuration file language]\n"
               + "Chooses which language the explanatory text in this file is written in.\n"
               + "Allowed values: auto (follow the machine's system language), zh_cn (Simplified Chinese) or en_us (English).\n"
               + "The default is auto: on a Chinese-language machine the comments are written in Chinese;\n"
               + "every other system language (English, Japanese, German, ...) gets English comments,\n"
               + "because this plugin currently ships only those two languages.\n"
               + "To pin one language regardless of the system, write zh_cn or en_us instead.\n"
               + "After changing this, restart the server (or run /randomkb reload) to regenerate the file.\n"
               + "Note: regenerating keeps every value you have already changed; only the comments and language are replaced.";

   private final File file;
   private final YamlConfigurationLoader loader;
   private final Map<String, Object> values = new LinkedHashMap<String, Object>();
   private final Map<String, Object> unknownKeys = new LinkedHashMap<String, Object>();
   private CommentedConfigurationNode root;

   public ConfigManager(File dataFolder) {
      this.file = new File(dataFolder, "config.yml");
      this.loader = YamlConfigurationLoader.builder()
            .path(this.file.toPath())
            .indent(2)
            .nodeStyle(NodeStyle.BLOCK)
            .build();
   }

   /**
    * Ensures the file exists, applies the configured language, and loads it.
    *
    * <p>On a fresh install the language is taken from the machine's system
    * locale. Existing values are preserved: only comments and the language line
    * are rewritten.
    */
   public void load() {
      this.rewrite(this.configuredLanguage());
      this.root = this.read();
   }

   /** Re-reads the file, rewriting comments in its configured language. Used by reload. */
   public void reload() {
      this.rewrite(this.configuredLanguage());
      this.root = this.read();
   }

   /**
    * The language the file asks for, before falling back to the system locale.
    *
    * <p>A missing file has no preference, so it follows the machine. A file whose
    * {@code language} is {@code auto} (the shipped default) does the same;
    * {@code zh_cn} / {@code en_us} pin it regardless of the system.
    */
   private Language configuredLanguage() {
      if (!this.file.isFile()) {
         return Language.systemDefault();
      }
      String raw = this.rawLanguageValue();
      return Language.resolve(raw);
   }

   private String rawLanguageValue() {
      try {
         CommentedConfigurationNode node = this.loader.load().node(LANGUAGE_KEY);
         // configurate's getString(null) throws; read the raw value instead.
         Object raw = node.raw();
         return raw == null ? null : String.valueOf(raw);
      } catch (Exception failure) {
         return null;
      }
   }

   /**
    * Rewrites the file in {@code language}, keeping every current value.
    *
    * <p>Values already held in memory win, so a command that has just changed a
    * setting is not undone by regenerating the file. The old file on disk fills
    * in anything this manager has not seen yet; missing keys use schema defaults.
    */
   public void rewrite(Language language) {
      Map<String, Object> merged = new LinkedHashMap<String, Object>();
      Map<String, Object> unknown = new LinkedHashMap<String, Object>();

      if (this.file.isFile()) {
         try {
            CommentedConfigurationNode old = this.loader.load();
            for (ConfigSchema.Entry entry : ConfigSchema.entries()) {
               CommentedConfigurationNode node = nodeAt(old, entry.key());
               if (node != null && !node.empty()) {
                  merged.put(entry.key(), entry.isBoolean() ? node.getBoolean() : entry.isText()
                        ? node.getString() : node.getDouble());
               } else {
                  merged.put(entry.key(), entry.defaultValue());
               }
            }
            collectUnknown(old, "", unknown);
         } catch (Exception readFailure) {
            // A corrupt file must not stop the plugin from starting: fall back to defaults.
            merged.clear();
            unknown.clear();
         }
      }

      for (ConfigSchema.Entry entry : ConfigSchema.entries()) {
         if (this.values.containsKey(entry.key())) {
            merged.put(entry.key(), this.values.get(entry.key()));
         } else if (!merged.containsKey(entry.key())) {
            merged.put(entry.key(), entry.defaultValue());
         }
      }

      // Unknown keys carried over from the file, minus anything this class owns.
      // `language` must be excluded too: it is managed here, not by ConfigSchema,
      // and forgetting it made every restart append another copy of itself.
      removeOwned(unknown);
      removeOwned(this.unknownKeys);
      unknown.putAll(this.unknownKeys);

      this.values.clear();
      this.values.putAll(merged);
      this.unknownKeys.clear();
      this.unknownKeys.putAll(unknown);

      this.writeFile(language, this.values, this.unknownKeys);
   }

   /** Updates one value in memory and persists the whole file, comments included. */
   public void set(String key, Object value) {
      this.values.put(key, value);
      // `set` must not change the language choice: an `auto` file stays `auto`.
      this.rewrite(this.configuredLanguage());
      this.root = this.read();
   }

   /** The parsed tree, never {@code null} after {@link #load()}. */
   public CommentedConfigurationNode root() {
      return this.root;
   }

   /** The language actually used for the loaded file, after resolving {@code auto}. */
   public Language language() {
      if (this.root == null) {
         return Language.systemDefault();
      }
      return Language.resolve(this.root.node(LANGUAGE_KEY).getString(Language.AUTO));
   }

   // ---- reading helpers ----

   public double getDouble(String key) {
      ConfigSchema.Entry entry = ConfigSchema.find(key);
      double fallback = entry == null ? 0.0 : ((Number) entry.defaultValue()).doubleValue();
      return nodeAt(this.root, key).getDouble(fallback);
   }

   public boolean getBoolean(String key) {
      ConfigSchema.Entry entry = ConfigSchema.find(key);
      boolean fallback = entry != null && Boolean.TRUE.equals(entry.defaultValue());
      return nodeAt(this.root, key).getBoolean(fallback);
   }

   private CommentedConfigurationNode read() {
      try {
         return this.loader.load();
      } catch (Exception failure) {
         // Cannot happen for a file we just wrote and re-verified; keep a usable node.
         return this.loader.createNode();
      }
   }

   /**
    * Drops keys this class is responsible for from an unknown-key map.
    *
    * <p>Covers every schema key plus {@code language}. Also drops
    * {@code <section>.language}: earlier releases wrote the unknown-key block
    * indented under the last section, so broken files contain the plugin's own
    * {@code language} key nested as {@code experimental.language} and similar.
    * Cleaning those up makes a corrupted file repair itself instead of growing
    * another entry on every restart.
    */
   private static void removeOwned(Map<String, Object> unknown) {
      for (String key : ConfigSchema.keys()) {
         unknown.remove(key);
      }
      unknown.remove(LANGUAGE_KEY);
      List<String> stale = new ArrayList<String>();
      for (String key : unknown.keySet()) {
         if (key.endsWith("." + LANGUAGE_KEY)) {
            stale.add(key);
         }
      }
      for (String key : stale) {
         unknown.remove(key);
      }
   }

   private static CommentedConfigurationNode nodeAt(CommentedConfigurationNode root, String dottedKey) {
      String[] parts = dottedKey.split("\\.");
      CommentedConfigurationNode current = root;
      for (String part : parts) {
         current = current.node(part);
      }
      return current;
   }

   private static void collectUnknown(CommentedConfigurationNode node, String prefix, Map<String, Object> out) {
      for (Map.Entry<Object, ? extends CommentedConfigurationNode> child : node.childrenMap().entrySet()) {
         String key = String.valueOf(child.getKey());
         String path = prefix.isEmpty() ? key : prefix + "." + key;
         CommentedConfigurationNode value = child.getValue();
         if (value.isMap()) {
            collectUnknown(value, path, out);
         } else {
            out.put(path, value.raw());
         }
      }
   }

   // ---- writing ----

   private void writeFile(Language language, Map<String, Object> values, Map<String, Object> unknownKeys) {
      // Keep `auto` as `auto` so the file keeps following the system language;
      // an explicit zh_cn / en_us is preserved as written. A fresh file (or one
      // with no language key) gets `auto`, making "follow the system" the default.
      String raw = this.rawLanguageValue();
      String languageValue;
      if (raw == null || raw.trim().isEmpty() || Language.AUTO.equalsIgnoreCase(raw.trim())) {
         languageValue = Language.AUTO;
      } else {
         languageValue = language.code();
      }
      StringBuilder out = new StringBuilder();
      out.append("# ============================================================\n");
      out.append("# RandomKB ").append(language == Language.CHINESE ? "配置文件" : "configuration").append('\n');
      out.append("# ============================================================\n");
      out.append("# ").append(language == Language.CHINESE
            ? "每一行以 # 开头的都是说明文字，删掉也不会影响运行。"
            : "Lines starting with # are only explanations; deleting them does not break anything.").append('\n');
      out.append("# ").append(language == Language.CHINESE
            ? "改完数值后，执行 /randomkb reload 或者重启服务器才会生效。"
            : "After editing a value, run /randomkb reload or restart the server to apply it.").append('\n');
      out.append("# ").append(language == Language.CHINESE
            ? "想切换这个文件的说明语言？把下面 language 改成 auto（跟随系统）、zh_cn 或 en_us，然后重载。"
            : "To switch the language of these comments, set language below to auto (follow the system), zh_cn or en_us, then reload.").append('\n');
      out.append('\n');

      String comment = language == Language.CHINESE ? LANGUAGE_COMMENT_ZH : LANGUAGE_COMMENT_EN;
      appendComments(out, comment, "");
      out.append(LANGUAGE_KEY).append(": ").append(quote(languageValue)).append('\n').append('\n');

      String currentSection = null;
      for (ConfigSchema.Entry entry : ConfigSchema.entries()) {
         int dot = entry.key().indexOf('.');
         String section = dot < 0 ? null : entry.key().substring(0, dot);
         String leaf = dot < 0 ? entry.key() : entry.key().substring(dot + 1);

         if (section != null && !section.equals(currentSection)) {
            currentSection = section;
            out.append(section).append(":\n");
         }

         appendComments(out, entry.comment(language), "  ");
         out.append(section != null ? "  " : "").append(leaf).append(": ")
               .append(format(values.get(entry.key()))).append('\n');
      }

      if (!unknownKeys.isEmpty()) {
         out.append('\n');
         appendComments(out, language == Language.CHINESE
               ? "【保留的未知设置】\n下面是原文件里存在、但插件当前不识别的设置，已经连同它们的值原样保留，不会被使用。\n如果你不需要，可以放心删除。"
               : "[Preserved unknown settings]\nThese keys existed in your file but are not recognised by this version.\nTheir values are preserved verbatim and they are ignored. It is safe to delete them.",
               "");
         // Written unindented at the END of the file on purpose. Indenting these
         // lines under the last section (e.g. `experimental:`) made YAML parse
         // them as `experimental.language`, which then looked like a new unknown
         // key on the next start and got appended again.
         for (Map.Entry<String, Object> entry : unknownKeys.entrySet()) {
            out.append("# ").append(language == Language.CHINESE
                  ? "未识别，原样保留。" : "Unknown key, preserved as-is.").append('\n');
            out.append(entry.getKey()).append(": ").append(format(entry.getValue())).append('\n');
         }
      }

      try {
         Path parent = this.file.getParentFile().toPath();
         Files.createDirectories(parent);
         Files.write(this.file.toPath(), out.toString().getBytes(UTF8));
      } catch (IOException failure) {
         throw new IllegalStateException("Could not write " + this.file, failure);
      }

      // Prove the generated file is valid YAML before it is used.
      try {
         this.loader.load();
      } catch (Exception broken) {
         throw new IllegalStateException("Generated config is not valid YAML: " + this.file, broken);
      }
   }

   private static void appendComments(StringBuilder out, String comment, String indent) {
      for (String line : comment.split("\n", -1)) {
         out.append(indent).append("# ");
         out.append(line);
         out.append('\n');
      }
   }

   private static String format(Object value) {
      if (value instanceof Boolean) {
         return value.toString();
      }
      if (value instanceof Number) {
         return trimNumber(((Number) value).doubleValue());
      }
      return quote(String.valueOf(value));
   }

   /** Keeps 0.39 as 0.39 and 1.0 as 1.0, instead of 0.39000000000000001. */
   private static String trimNumber(double value) {
      if (value == Math.rint(value) && !Double.isInfinite(value)) {
         return String.format(Locale.ROOT, "%.1f", value);
      }
      String text = String.format(Locale.ROOT, "%.6f", value);
      while (text.endsWith("0")) {
         text = text.substring(0, text.length() - 1);
      }
      if (text.endsWith(".")) {
         text = text + "0";
      }
      return text;
   }

   private static String quote(String value) {
      return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
   }

   /** Schema entries, exposed so commands can list them. */
   public static List<String> documentedKeys() {
      return new ArrayList<String>(ConfigSchema.keys());
   }
}
