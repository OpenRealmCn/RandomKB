package eu.shifo.pvp.config;

import java.util.Locale;

/** Languages the configuration file can be written in. */
public enum Language {
   /** Simplified Chinese. */
   CHINESE("zh_cn", "简体中文"),
   /** English. */
   ENGLISH("en_us", "English");

   /** Written in {@code config.yml} to mean "whichever language the machine uses". */
   public static final String AUTO = "auto";

   private final String code;
   private final String displayName;

   Language(String code, String displayName) {
      this.code = code;
      this.displayName = displayName;
   }

   public String code() {
      return this.code;
   }

   public String displayName() {
      return this.displayName;
   }

   /**
    * Resolves a configured or requested language name.
    *
    * <p>Accepts the short code ({@code zh_cn}, {@code en_us}) and also the bare
    * forms people tend to type ({@code zh}, {@code chinese}, {@code en}, {@code english}).
    * Unknown values fall back to {@link #ENGLISH} so a typo can never break the
    * plugin.
    */
   public static Language parse(String value) {
      if (value == null) {
         return ENGLISH;
      }
      String normalized = value.trim().toLowerCase(Locale.ROOT).replace('-', '_');
      if (normalized.startsWith("zh") || normalized.equals("chinese") || normalized.equals("cn")) {
         return CHINESE;
      }
      return ENGLISH;
   }

   /**
    * Resolves a value from {@code config.yml}, honouring {@link #AUTO}.
    *
    * <p>{@code auto}, an empty value and a missing key all mean "use the
    * machine's own language" via {@link #systemDefault()}. Anything else is
    * parsed as an explicit language, so an operator who chose {@code en_us} on a
    * Chinese server keeps English.
    */
   public static Language resolve(String value) {
      if (value == null) {
         return systemDefault();
      }
      String normalized = value.trim().toLowerCase(Locale.ROOT);
      if (normalized.isEmpty() || normalized.equals(AUTO) || normalized.equals("system")
            || normalized.equals("default")) {
         return systemDefault();
      }
      return parse(normalized);
   }

   /**
    * The language matching the machine's default locale.
    *
    * <p>Reads {@link Locale#getDefault()}, which the JVM derives from the
    * operating system (or from {@code -Duser.language}). Any Chinese locale,
    * including Traditional Chinese, maps to {@link #CHINESE} because that is the
    * only Chinese text this plugin ships. Everything else maps to
    * {@link #ENGLISH}.
    */
   public static Language systemDefault() {
      Locale locale = Locale.getDefault();
      if (locale != null && "zh".equalsIgnoreCase(locale.getLanguage())) {
         return CHINESE;
      }
      return ENGLISH;
   }
}
