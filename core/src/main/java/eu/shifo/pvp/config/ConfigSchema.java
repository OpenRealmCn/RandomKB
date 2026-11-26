package eu.shifo.pvp.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The single source of truth for every configuration key.
 *
 * <p>Each entry carries the key path, its default value and a comment in every
 * supported language. {@link ConfigManager} writes the comments into the YAML
 * file and also uses the defaults, so a key can never be read without also
 * being documented.
 *
 * <p>Comments are intentionally written for someone who has never configured a
 * server before: they say what the number does, which direction makes the
 * knockback stronger, and what the safe range is.
 */
public final class ConfigSchema {
   private static final List<Entry> ENTRIES = new ArrayList<Entry>();

   private ConfigSchema() {
   }

   /** A single documented setting. */
   public static final class Entry {
      private final String key;
      private final Object defaultValue;
      private final String commentZh;
      private final String commentEn;

      Entry(String key, Object defaultValue, String commentZh, String commentEn) {
         this.key = key;
         this.defaultValue = defaultValue;
         this.commentZh = commentZh;
         this.commentEn = commentEn;
      }

      /** Dotted path, e.g. {@code knockback-horizontal.HorizontalMin}. */
      public String key() {
         return this.key;
      }

      public Object defaultValue() {
         return this.defaultValue;
      }

      public boolean isBoolean() {
         return this.defaultValue instanceof Boolean;
      }

      public boolean isText() {
         return this.defaultValue instanceof String;
      }

      /** The comment for the requested language, falling back to English. */
      public String comment(Language language) {
         return language == Language.CHINESE ? this.commentZh : this.commentEn;
      }
   }

   static {
      // ---- knockback-horizontal ----
      add("knockback-horizontal.HorizontalMin", 0.39,
            "【横向敲退的最小力度】\n"
                  + "玩家被攻击后向后飞出去的水平距离，这里写的是这个距离的最小值。\n"
                  + "数字越大，被打飞得越远；数字越小，被打飞得越近。\n"
                  + "每次攻击时，插件会在这个最小值和下面的最大值之间随机挑一个数，所以每次击退距离都会有一点点不同。\n"
                  + "建议不要小于 0.1，也不要大于 1.0，否则会出现“打不动”或者“飞很远”的奇怪手感。\n"
                  + "默认 0.39 是贴近原版 Minecraft 的手感。",
            "[Horizontal knockback minimum]\n"
                  + "The smallest horizontal distance a player can be knocked back.\n"
                  + "Bigger number = flies farther. Smaller number = flies less far.\n"
                  + "On every hit the plugin picks a random number between this minimum and the maximum below,\n"
                  + "which is why knockback distance varies slightly from hit to hit.\n"
                  + "Keep it between 0.1 and 1.0; outside that range knockback feels broken (no push, or a huge launch).\n"
                  + "The default 0.39 closely matches vanilla Minecraft.");

      add("knockback-horizontal.HorizontalMax", 0.41,
            "【横向敲退的最大力度】\n"
                  + "和上面的“最小力度”是一对。这里写的是随机范围的上限。\n"
                  + "必须“大于等于”上面的最小力度。如果写成一个比最小值还小的数，\n"
                  + "插件会一直使用最小值，两次设置的随机效果就消失了。\n"
                  + "最小值和最大值相差越大，击退距离的随机波动越明显。\n"
                  + "默认 0.41，也就是在 0.39 到 0.41 之间随机，差距很小，手感稳定。",
            "[Horizontal knockback maximum]\n"
                  + "The largest horizontal distance a player can be knocked back. Together with the minimum above it forms a range.\n"
                  + "Must be greater than or equal to the minimum. If you set it lower than the minimum,\n"
                  + "the plugin always uses the minimum and the randomization stops having any effect.\n"
                  + "The wider the gap between minimum and maximum, the more the distance varies between hits.\n"
                  + "The default 0.41 means random between 0.39 and 0.41, a tiny spread that feels consistent.");

      add("knockback-horizontal.ExtraHorizontalMin", 0.48,
            "【附魔横向敲退的最小力度】\n"
                  + "当攻击者手里的武器带有“击退（Knockback）”附魔，或者攻击者正在冲刺时，\n"
                  + "会额外附加一段横向击退，这里写的是这段额外击退的最小值。\n"
                  + "附魔等级越高、攻击者越多层数，额外击退会按倍数放大。\n"
                  + "如果你不使用击退附魔，这一项平时不会生效，改不改都不影响普通攻击。\n"
                  + "默认 0.48，比普通击退稍大一些。",
            "[Extra horizontal knockback minimum]\n"
                  + "Used only when the attacker's weapon has the Knockback enchantment, or the attacker is sprinting.\n"
                  + "It is the smallest amount of the extra sideways knockback added on top of the normal hit.\n"
                  + "Higher enchantment levels multiply this value, so a Knockback II sword pushes further than Knockback I.\n"
                  + "If nobody uses the Knockback enchantment, this setting never applies and changing it has no effect.\n"
                  + "The default 0.48 is slightly stronger than normal knockback.");

      add("knockback-horizontal.ExtraHorizontalMax", 0.52,
            "【附魔横向敲退的最大力度】\n"
                  + "和上面的“附魔横向最小力度”是一对，这里写的是随机范围的上限。\n"
                  + "每次带击退附魔的攻击，都会在 0.48 到 0.52 之间随机取一个值。\n"
                  + "必须大于等于最小值，否则随机效果会失效。\n"
                  + "默认 0.52。",
            "[Extra horizontal knockback maximum]\n"
                  + "The upper end of the random range used together with the extra horizontal minimum above.\n"
                  + "Every hit with a Knockback-enchanted weapon picks a random value between 0.48 and 0.52.\n"
                  + "Must be greater than or equal to the minimum, otherwise randomization stops working.\n"
                  + "The default is 0.52.");

      add("knockback-horizontal.KnockbackReduction", 0.6,
            "【冲刺击退的减速比例（横向）】\n"
                  + "原版 Minecraft 有一个规则：冲刺时打人，自己也会被“弹回来”减速。\n"
                  + "这里控制的是：攻击者冲刺时，横向（前后左右）移动速度要乘以多少。\n"
                  + "0.6 表示只剩下 60% 的速度，也就是被减速了 40%。\n"
                  + "数字越小，减速越狠；写 1.0 表示完全不会被减速。\n"
                  + "如果你希望冲刺打人没有任何惩罚，把它和下面的竖向比例都设成 1.0。\n"
                  + "默认 0.6。",
            "[Sprint knockback reduction, horizontal]\n"
                  + "Vanilla Minecraft slows an attacker down when they hit while sprinting.\n"
                  + "This controls how much of the attacker's horizontal (forward/back/left/right) speed is kept.\n"
                  + "0.6 means the attacker keeps 60% of their speed, i.e. loses 40%.\n"
                  + "Smaller number = stronger slowdown. Set it to 1.0 to remove the slowdown entirely.\n"
                  + "To remove all sprint penalties, set both this and the vertical reduction to 1.0.\n"
                  + "The default is 0.6.");

      // ---- knockback-vertical ----
      add("knockback-vertical.VerticalMin", 0.39,
            "【向上抬起的最小力度】\n"
                  + "被打的人会向上被“抬”一下，这里写的是抬起的最大和最小力度中的最小值。\n"
                  + "数字越大，被打的人被抬得越高，越容易连击；数字越小，越贴地。\n"
                  + "默认 0.39，和原版手感接近。\n"
                  + "注意：这一项和下面的“最大力度”配合，每次攻击都会随机取一个数。",
            "[Vertical knockback minimum]\n"
                  + "How high the victim is lifted into the air. This is the smallest value of the random range.\n"
                  + "Bigger number = victim pops up higher, which makes combos easier. Smaller number = stays lower.\n"
                  + "The default 0.39 roughly matches vanilla Minecraft.\n"
                  + "Together with the maximum below, a random value is picked on every hit.");

      add("knockback-vertical.VerticalMax", 0.41,
            "【向上抬起的最大力度】\n"
                  + "和上面的“向上最小力度”是一对，这里写的是随机范围的上限。\n"
                  + "必须大于等于最小值，否则随机不会生效。\n"
                  + "如果希望“每次击飞高度完全一样”，把最小值和最大值写成同一个数即可。\n"
                  + "默认 0.41。",
            "[Vertical knockback maximum]\n"
                  + "The upper end of the random range used with the vertical minimum above.\n"
                  + "Must be greater than or equal to the minimum, otherwise randomization is disabled.\n"
                  + "To make every hit launch the victim to exactly the same height, set both values to the same number.\n"
                  + "The default is 0.41.");

      add("knockback-vertical.AirVerticalMin", 0.0,
            "【空中击退的最小力度】\n"
                  + "只有当下面 knockback-vertical.AirKnockback 打开（设为 true）时才会用到这一项。\n"
                  + "作用是：被打的人如果正在空中，就改用这一对数值来决定抬起的高度，而不是用上面的 VerticalMin。\n"
                  + "适合做一些“空中连击”类玩法。\n"
                  + "关闭 AirKnockback 时，这一项写什么都完全没有影响。\n"
                  + "默认 0.0，表示空中被打时完全不往上抬（会更贴地）。",
            "[Air knockback minimum]\n"
                  + "Only used when knockback-vertical.AirKnockback (below) is set to true.\n"
                  + "It changes the upward launch for victims who are already in the air, instead of using VerticalMin.\n"
                  + "Useful for air-combo style gameplay.\n"
                  + "While AirKnockback is false this value is ignored completely.\n"
                  + "The default 0.0 means air hits lift the victim not at all (they stay low).");

      add("knockback-vertical.AirVerticalMax", 0.0,
            "【空中击退的最大力度】\n"
                  + "和上面的空中最小力度是一对，必须大于等于最小值。\n"
                  + "同样只有在 Knockback 的 AirKnockback 打开时才生效。\n"
                  + "默认 0.0，和最小值相同，表示空中被击退时高度固定为 0。",
            "[Air knockback maximum]\n"
                  + "The upper end of the air knockback range, used with the air minimum above.\n"
                  + "Must be greater than or equal to the minimum. Only active when AirKnockback is true.\n"
                  + "The default 0.0 equals the minimum, so air hits lift the victim by a fixed 0.");

      add("knockback-vertical.ExtraVerticalMin", 0.095,
            "【附魔向上抬起的最小力度】\n"
                  + "带击退附魔的武器打人时，额外往上抬的那一段高度，这里写最小值。\n"
                  + "和横向的附魔力度一样，附魔等级越高抬得越高。\n"
                  + "默认 0.095。不用击退附魔的话，这一项不会生效。",
            "[Extra vertical knockback minimum]\n"
                  + "The extra upward lift added by a Knockback-enchanted weapon. This is the minimum of its random range.\n"
                  + "As with the extra horizontal values, higher enchantment levels lift the victim more.\n"
                  + "The default is 0.095. Has no effect if Knockback is not used.");

      add("knockback-vertical.ExtraVerticalMax", 0.105,
            "【附魔向上抬起的最大力度】\n"
                  + "和上面的附魔向上最小力度是一对，必须大于等于最小值。\n"
                  + "每次附魔击退都会在这个范围里随机取数。\n"
                  + "默认 0.105。",
            "[Extra vertical knockback maximum]\n"
                  + "The upper end of the extra vertical range, used with the minimum above.\n"
                  + "Must be greater than or equal to the minimum. A random value from this range is used on each enchanted hit.\n"
                  + "The default is 0.105.");

      add("knockback-vertical.KnockbackReduction", 1.0,
            "【冲刺击退的减速比例（竖向）】\n"
                  + "和横向的同名设置一起工作：攻击者冲刺时，向上/向下的速度要乘以多少。\n"
                  + "默认 1.0，表示竖向完全不受影响、不会被减速。\n"
                  + "如果你希望冲刺打人时连跳跃高度都受影响，可以改成比 1.0 小的数。",
            "[Sprint knockback reduction, vertical]\n"
                  + "Works alongside the horizontal reduction: how much of the attacker's vertical speed is kept when sprinting.\n"
                  + "The default 1.0 means vertical speed is not reduced at all.\n"
                  + "Lower it below 1.0 if you also want sprint-hits to reduce jump height.");

      add("knockback-vertical.VerticalLimit", 0.4,
            "【向上速度的总上限】\n"
                  + "不管怎么计算，被打的人向上飞的速度都不会超过这个数。\n"
                  + "可以理解为“击飞高度封顶”，防止数值配置过大导致玩家直接被弹上天摔死。\n"
                  + "数字越大，允许的击飞越高；默认 0.4，约等于原版的跳跃力度上限。\n"
                  + "如果你发现玩家被打之后飞得特别高、容易摔伤，就把这个数调小。",
            "[Vertical speed cap]\n"
                  + "The maximum upward speed a victim can receive, applied after all other calculations.\n"
                  + "Think of it as a ceiling on launch height, which prevents a misconfigured value from rocketing players into the sky.\n"
                  + "Bigger number = higher launch allowed. The default 0.4 roughly equals vanilla's jump velocity cap.\n"
                  + "If players are being launched too high and taking fall damage, lower this value.");

      add("knockback-vertical.DistanceKBFrictionMin", 3.5,
            "【距离击退摩擦力的最小值】\n"
                  + "这是一个进阶功能，只有在 EnableDistanceKB（下面）打开时才有用。\n"
                  + "它让“攻击者和被打者之间的距离”影响击退力度：贴得越近，击退越弱；隔得越远，击退越强。\n"
                  + "这个数字越大，距离造成的影响越不明显（越接近普通击退）。\n"
                  + "默认 3.5。看不懂的话可以完全不用管它，保持关闭即可。",
            "[Distance knockback friction minimum]\n"
                  + "An advanced feature, used only when EnableDistanceKB (below) is true.\n"
                  + "It makes the distance between attacker and victim influence knockback strength: closer = weaker, farther = stronger.\n"
                  + "The bigger this number, the weaker the distance effect (closer to normal knockback).\n"
                  + "The default is 3.5. If that sounds confusing, ignore it and leave the feature off.");

      add("knockback-vertical.DistanceKBFrictionMax", 4.0,
            "【距离击退摩擦力的最大值】\n"
                  + "和上面的距离击退摩擦力最小值是一对，必须大于等于最小值。\n"
                  + "同样只在 EnableDistanceKB 打开时生效。\n"
                  + "默认 4.0。",
            "[Distance knockback friction maximum]\n"
                  + "The upper end of the range used with the distance friction minimum above.\n"
                  + "Must be greater than or equal to the minimum, and is only used when EnableDistanceKB is true.\n"
                  + "The default is 4.0.");

      add("knockback-vertical.AirKnockback", false,
            "【是否启用“空中击退”】\n"
                  + "false（关闭，默认）：无论被打的人在地上还是空中，都用同一套高度参数。\n"
                  + "true（开启）：如果被打的人正在空中，就改用 AirVerticalMin / AirVerticalMax 这两个数。\n"
                  + "关闭时，AirVerticalMin 和 AirVerticalMax 完全不会生效。\n"
                  + "不开的话保持 false 就好，这是最稳妥的选择。",
            "[Enable air knockback]\n"
                  + "false (off, default): everyone uses the same vertical values whether on the ground or in the air.\n"
                  + "true (on): a victim who is already airborne uses AirVerticalMin / AirVerticalMax instead.\n"
                  + "While this is false, AirVerticalMin and AirVerticalMax do nothing at all.\n"
                  + "Leave it false unless you specifically want air-combo gameplay.");

      add("knockback-vertical.EnableDistanceKB", false,
            "【是否启用“距离击退”】\n"
                  + "false（关闭，默认）：所有人受到的击退只和上面这些参数有关。\n"
                  + "true（开启）：攻击者和被打者隔得越远，击退力度会有一点不同。\n"
                  + "这是一个进阶/实验性玩法，建议先保持 false，确认没人抱怨再考虑打开。\n"
                  + "打开后，上面两个 DistanceKBFriction 参数才会起作用。",
            "[Enable distance knockback]\n"
                  + "false (off, default): knockback strength depends only on the values above.\n"
                  + "true (on): the gap between attacker and victim slightly changes the knockback strength.\n"
                  + "This is an advanced / experimental mode. Keep it false initially.\n"
                  + "Turning it on makes the two DistanceKBFriction values take effect.");

      // ---- other ----
      add("other.FrictionMin", 1.9,
            "【摩擦力的最小值 —— 决定“会不会保留玩家原本的移动惯性”】\n"
                  + "计算方式：被打的人“原来的速度” ÷ 这个摩擦力 = 保留下来的旧速度。\n"
                  + "所以这个数字越大，保留下来的旧惯性越少（击退越“干净”）；\n"
                  + "数字越小，旧惯性保留得越多（玩家正在跑动时被打，会带着原来的冲势飞出去）。\n"
                  + "每次击退会在这个最小值和下面的最大值之间随机取一个数，所以每一下的手感略有不同。\n"
                  + "【如何关闭“保留原有移动惯性”】\n"
                  + "把最小值和最大值都设成一个很大的数，比如 100 或 1000，\n"
                  + "旧速度就会被除以 100 甚至 1000，几乎归零，相当于完全不保留惯性。\n"
                  + "⚠ 千万不要填 0 或负数：除以 0 会得到无限大（Infinity）或无效值（NaN），\n"
                  + "玩家会被瞬间弹飞、卡住或者出现位移异常。负数会让速度直接反向。\n"
                  + "【如何完全保留原有惯性（不做任何削减）】\n"
                  + "把最小值和最大值都设成 1.0，相当于“除以 1”，旧速度原样保留。\n"
                  + "默认 1.9，接近原版 Minecraft 的手感，建议不要随意大幅改动。",
            "[Friction minimum - controls whether the player's existing movement is kept]\n"
                  + "How it works: the victim's OLD velocity is DIVIDED by this friction value.\n"
                  + "So the bigger the number, the LESS of the old momentum is kept (cleaner knockback);\n"
                  + "the smaller the number, the MORE old momentum is carried over\n"
                  + "(a running player keeps flying in their running direction).\n"
                  + "Each hit picks a random value between this minimum and the maximum below.\n"
                  + "[How to turn OFF keeping the old movement]\n"
                  + "Set both the minimum and the maximum to a very large number, e.g. 100 or 1000.\n"
                  + "The old velocity is then divided by 100 or 1000, which is effectively zero -\n"
                  + "so no old momentum is kept at all.\n"
                  + "WARNING: never use 0 or a negative number. Dividing by 0 yields Infinity or NaN,\n"
                  + "which launches or freezes the player and causes movement glitches. Negative values reverse the direction.\n"
                  + "[How to keep ALL of the old movement (no reduction)]\n"
                  + "Set both the minimum and the maximum to 1.0, i.e. \"divide by 1\", leaving the old velocity intact.\n"
                  + "The default 1.9 is close to vanilla Minecraft; avoid large changes unless you are testing.");

      add("other.FrictionMax", 2.1,
            "【摩擦力的最大值】\n"
                  + "和上面的摩擦力最小值是一对，共同组成一个随机范围。\n"
                  + "必须大于等于最小值，否则随机效果会失效（插件会一直只用最小值）。\n"
                  + "默认 2.1，也就是每次击退在 1.9 到 2.1 之间随机取数。\n"
                  + "【如果你要“关闭保留原有惯性”或“完全保留原有惯性”】\n"
                  + "因为每次是随机取数，必须把最小值和最大值设成同一个数，效果才稳定、不随机：\n"
                  + "两个都写 100 或 1000 —— 关闭惯性保留（几乎不保留旧速度）；\n"
                  + "两个都写 1.0 —— 完全保留旧速度。\n"
                  + "只改其中一个的话，还是会在两个数之间随机，达不到完全关闭或完全保留的效果。\n"
                  + "⚠ 同样不要填 0 或负数。\n"
                  + "最小值和最大值差得越大，每一下被击退后的手感差异越明显。",
            "[Friction maximum]\n"
                  + "Forms a random range together with the friction minimum above.\n"
                  + "Must be greater than or equal to the minimum, otherwise randomization stops\n"
                  + "(the plugin then always uses the minimum).\n"
                  + "The default 2.1 means each hit picks a random value between 1.9 and 2.1.\n"
                  + "[To turn OFF keeping old momentum, or keep ALL of it]\n"
                  + "Because the value is random, you must set the minimum and maximum to the SAME number:\n"
                  + "both 100 or 1000 -> no old momentum kept (old velocity is divided into oblivion);\n"
                  + "both 1.0 -> all old momentum kept.\n"
                  + "Changing only one of them still leaves you with a random range,\n"
                  + "so it will not fully disable or fully keep the old movement.\n"
                  + "WARNING: do not use 0 or negative values here either.\n"
                  + "A wider gap makes the feel of each hit less consistent.");

      add("other.BetterSprint", false,
            "【是否启用“更准确的冲刺判断”】\n"
                  + "false（关闭，默认）：插件只在某一瞬间检查攻击者是否在冲刺，偶尔会把“刚松开冲刺键”的攻击判错。\n"
                  + "true（开启）：插件会额外记录攻击者更早一刻的冲刺状态，判断更准确，击退更稳定。\n"
                  + "对于竞技/PVP 服务器，建议设为 true；如果追求和原版完全一致，保持 false。\n"
                  + "请注意：开启后，下面两项 BetterSprint 相关的设置才有意义。",
            "[Better sprint detection]\n"
                  + "false (off, default): the plugin checks sprinting at a single moment, so a player who just released the sprint key can be judged wrong.\n"
                  + "true (on): the plugin remembers each player's sprint state a little earlier, which makes knockback more consistent.\n"
                  + "Competitive/PvP servers usually want true; keep false for exact vanilla behaviour.\n"
                  + "Note: the two BetterSprint settings below only matter when this is true.");

      add("other.BetterSprintStatusReset", true,
            "【是否在命中后清除被打者的冲刺状态】\n"
                  + "只有当 other.BetterSprint 打开（true）时才有意义。\n"
                  + "true（默认）：一个人被击中后，插件会把“他之前在冲刺”这个记录清掉，之后不会重复按冲刺扣减击退。\n"
                  + "false：不清除，同一段冲刺状态可能被多次使用。\n"
                  + "这个选项来源于配置文件里的旧注释，属于微调项，一般保持默认 true 即可。",
            "[Reset sprint status after a hit]\n"
                  + "Only meaningful when other.BetterSprint is true.\n"
                  + "true (default): after a player is hit, their recorded \"was sprinting\" state is cleared so it cannot be reused.\n"
                  + "false: the state is kept, so the same sprint status may influence several hits.\n"
                  + "This is a fine-tuning option inherited from the original config. Keeping the default true is recommended.");

      add("other.KnockbackResistance", true,
            "【是否让装备的抗性附魔降低击退】\n"
                  + "true（默认）：玩家穿了带有“击退抗性（Knockback Resistance）”属性的装备（通常是下界合金装备）时，被击退得更少。\n"
                  + "false：完全忽略装备抗性，所有玩家击退效果一样。\n"
                  + "重要：这个功能只在 Minecraft 1.16 及更高版本有效。\n"
                  + "如果服务器是 1.15 或更老的版本，这一项打开也不会有任何效果。",
            "[Knockback resistance]\n"
                  + "true (default): players wearing gear with the Knockback Resistance attribute (usually netherite) are knocked back less.\n"
                  + "false: gear resistance is ignored and everyone is knocked back the same amount.\n"
                  + "Important: this only works on Minecraft 1.16 and newer.\n"
                  + "On 1.15 or older this setting has no effect even when true.");

      add("other.DeltaKnockback", false,
            "【是否启用“增量击退”】\n"
                  + "false（关闭，默认）：击退速度直接覆盖玩家原来的速度，这是正常的原版行为。\n"
                  + "true（开启）：插件会把新速度和你原来的速度做“差值”叠加，让击退效果更平滑、更连续。\n"
                  + "属于实验性手感调整，默认关闭。\n"
                  + "如果你不确定，请保持 false。",
            "[Delta knockback]\n"
                  + "false (off, default): knockback directly replaces the player's old velocity, which is normal vanilla behaviour.\n"
                  + "true (on): the plugin adds the difference between new and old velocity instead, producing a smoother, more continuous push.\n"
                  + "This is an experimental feel tweak and is off by default.\n"
                  + "If you are unsure, leave it false.");

      add("other.UseTrigonometryOnAllKB", false,
            "【是否用“朝向角度”计算击退方向】\n"
                  + "false（关闭，默认）：按“攻击者和被打者的相对位置”决定往哪个方向击退，这是原版算法。\n"
                  + "true（开启）：按“攻击者面朝的方向”决定击退方向，不管你从哪个角度打，都朝正前方推。\n"
                  + "关闭时更贴近原版；开启后手感更统一，但可能不太自然。\n"
                  + "一般保持 false。",
            "[Use trigonometry for knockback direction]\n"
                  + "false (off, default): the direction is computed from the relative position of attacker and victim, as in vanilla.\n"
                  + "true (on): the direction follows the attacker's facing direction instead, so every hit pushes straight ahead.\n"
                  + "Off feels like vanilla. On feels more uniform but less natural.\n"
                  + "In most cases leave it false.");

      add("other.BetterSprintReductionOnAllKB", false,
            "【冲刺减速是否作用于所有击退】\n"
                  + "false（关闭，默认）：只有带击退附魔的那一下才应用冲刺减速。\n"
                  + "true（开启）：无论有没有附魔，只要攻击者冲刺，都会应用横向/竖向的减速比例。\n"
                  + "这个选项和上面的“冲刺击退减速比例”配合使用。\n"
                  + "不确定的话保持 false。",
            "[Apply sprint reduction to all knockback]\n"
                  + "false (off, default): the sprint slowdown only applies to hits from a Knockback-enchanted weapon.\n"
                  + "true (on): any sprinting attack gets the horizontal/vertical reduction, enchanted or not.\n"
                  + "This works together with the sprint knockback reduction values above.\n"
                  + "If unsure, leave it false.");

      // ---- experimental ----
      add("experimental.DoNotGoBackToOldVelocity", false,
            "【实验功能：不要退回原来的速度】\n"
                  + "false（关闭，默认）：击退计算完成后，插件会把“玩家原来还剩的速度”还原回去，这是较稳妥的做法。\n"
                  + "true（开启）：不还原，玩家的速度就完全按击退结果来。\n"
                  + "这个选项属于实验性质，可能和其他插件（比如反作弊、位移修正类插件）冲突。\n"
                  + "除非你知道自己在做什么，否则保持 false。",
            "[Experimental: do not return to old velocity]\n"
                  + "false (off, default): after knockback is computed, the player's remaining old velocity is restored, which is the safer behaviour.\n"
                  + "true (on): the old velocity is not restored, so the player's speed follows the knockback result exactly.\n"
                  + "This is experimental and may conflict with other plugins such as anti-cheat or movement correctors.\n"
                  + "Keep it false unless you know exactly why you need it.");
   }

   private static void add(String key, Object defaultValue, String commentZh, String commentEn) {
      ENTRIES.add(new Entry(key, defaultValue, commentZh, commentEn));
   }

   public static List<Entry> entries() {
      return Collections.unmodifiableList(ENTRIES);
   }

   /** All keys in schema order, used by the file writer. */
   public static List<String> keys() {
      List<String> keys = new ArrayList<String>();
      for (Entry entry : ENTRIES) {
         keys.add(entry.key());
      }
      return keys;
   }

   /** Looks up an entry by dotted key, or {@code null}. */
   public static Entry find(String key) {
      for (Entry entry : ENTRIES) {
         if (entry.key().equals(key)) {
            return entry;
         }
      }
      return null;
   }
}
