package lib.net.jafama;

public final class NumbersUtils {
    public static final double DOUBLE_MIN_NORMAL = Double.longBitsToDouble(4503599627370496L);
    public static final float FLOAT_MIN_NORMAL = Float.intBitsToFloat(8388608);
    static final double NO_CSN_MIN_BOUND_INCL = 0.001;
    static final double NO_CSN_MAX_BOUND_EXCL = 1.0E7;
    private static final int MIN_DOUBLE_EXPONENT = -1074;
    private static final int MAX_DOUBLE_EXPONENT = 1023;
    private static final char[] CHAR_BY_DIGIT = new char[36];
    private static final int[] DIV_SHIFT_BY_RADIX;
    private static final int[] MAX_NBR_OF_NEG_INT_DIGITS_BY_RADIX;
    private static final int[] MAX_NBR_OF_NEG_LONG_DIGITS_BY_RADIX;
    private static final double PIO2_HI;
    private static final double PIO2_LO;
    private static final double PI_HI;
    private static final double PI_LO;
    private static final double TWOPI_HI;
    private static final double TWOPI_LO;

    static {
        char minDecimal = (char) 48;
        char maxDecimal = '9';
        int n1 = 10;
        char minLetter = 'A';
        char maxLetter = 'Z';
        int n2 = 26;
        int i = 0;
        char c = '0';

        while (c <= '9') {
            CHAR_BY_DIGIT[i++] = c++;
        }

        c = 'A';

        while (c <= 'Z') {
            CHAR_BY_DIGIT[i++] = c++;
        }

        DIV_SHIFT_BY_RADIX = new int[33];
        minDecimal = (char) 1;

        for (int radix = 2; radix <= 32; radix *= 2) {
            DIV_SHIFT_BY_RADIX[radix] = minDecimal++;
        }

        MAX_NBR_OF_NEG_INT_DIGITS_BY_RADIX = new int[37];
        MAX_NBR_OF_NEG_LONG_DIGITS_BY_RADIX = new int[37];

        for (int radix = 2; radix <= 36; radix++) {
            MAX_NBR_OF_NEG_INT_DIGITS_BY_RADIX[radix] = Integer.toString(Integer.MIN_VALUE, radix).length() - 1;
            MAX_NBR_OF_NEG_LONG_DIGITS_BY_RADIX[radix] = Long.toString(Long.MIN_VALUE, radix).length() - 1;
        }

        PIO2_HI = Double.longBitsToDouble(4609753056924401664L);
        PIO2_LO = Double.longBitsToDouble(4454258360616903473L);
        PI_HI = 2.0 * PIO2_HI;
        PI_LO = 2.0 * PIO2_LO;
        TWOPI_HI = 4.0 * PIO2_HI;
        TWOPI_LO = 4.0 * PIO2_LO;
    }

    private NumbersUtils() {
    }

    public static boolean equal(float a, float b) {
        return a == b ? true : a != a && b != b;
    }

    public static boolean equal(double a, double b) {
        return a == b ? true : a != a && b != b;
    }

    public static boolean isMathematicalInteger(float value) {
        value = Math.abs(value);
        return value >= 8388608.0F && value != Float.POSITIVE_INFINITY || value == (int) value;
    }

    public static boolean isMathematicalInteger(double value) {
        value = Math.abs(value);
        return value >= 4.5035996E15F && value != Double.POSITIVE_INFINITY || value == (long) value;
    }

    public static boolean isEquidistant(float value) {
        float valueAbs = Math.abs(value);
        if (!(valueAbs < 8388608.0F)) {
            return false;
        }

        float twice = valueAbs + valueAbs;
        return twice == (int) twice && value != (int) value;
    }

    public static boolean isEquidistant(double value) {
        double valueAbs = Math.abs(value);
        if (!(valueAbs < 4.5035996E15F)) {
            return false;
        }

        double twice = valueAbs + valueAbs;
        return twice == (long) twice && value != (long) value;
    }

    public static boolean isNaNOrInfinite(float value) {
        return value - value != 0.0F;
    }

    public static boolean isNaNOrInfinite(double value) {
        return value - value != 0.0;
    }

    public static int signFromBit(float value) {
        return Float.floatToRawIntBits(value) >> 30 | 1;
    }

    public static long signFromBit(double value) {
        return Double.doubleToRawLongBits(value) >> 62 | 1L;
    }

    public static boolean isInRange(int min, int max, int a) {
        return min <= a && a <= max;
    }

    public static boolean isInRange(long min, long max, long a) {
        return min <= a && a <= max;
    }

    public static boolean isInRange(float min, float max, float a) {
        return min <= a && a <= max;
    }

    public static boolean isInRange(double min, double max, double a) {
        return min <= a && a <= max;
    }

    public static boolean checkIsInRange(int min, int max, int a) {
        if (!isInRange(min, max, a)) {
            throw new IllegalArgumentException(a + " not in [" + min + "," + max + "]");
        } else {
            return true;
        }
    }

    public static boolean checkIsInRange(long min, long max, long a) {
        if (!isInRange(min, max, a)) {
            throw new IllegalArgumentException(a + " not in [" + min + "," + max + "]");
        } else {
            return true;
        }
    }

    public static boolean checkIsInRange(float min, float max, float a) {
        if (!isInRange(min, max, a)) {
            throw new IllegalArgumentException(a + " not in [" + min + "," + max + "]");
        } else {
            return true;
        }
    }

    public static boolean checkIsInRange(double min, double max, double a) {
        if (!isInRange(min, max, a)) {
            throw new IllegalArgumentException(a + " not in [" + min + "," + max + "]");
        } else {
            return true;
        }
    }

    public static int toRange(int min, int max, int a) {
        if (a <= min) {
            return min;
        } else {
            return a >= max ? max : a;
        }
    }

    public static long toRange(long min, long max, long a) {
        if (a <= min) {
            return min;
        } else {
            return a >= max ? max : a;
        }
    }

    public static float toRange(float min, float max, float a) {
        if (a <= min) {
            return min;
        } else {
            return a >= max ? max : a;
        }
    }

    public static double toRange(double min, double max, double a) {
        if (a <= min) {
            return min;
        } else {
            return a >= max ? max : a;
        }
    }

    public static boolean isInRangeSigned(int a, int bitSize) {
        checkBitSizeForSignedInt(bitSize);
        return minSignedIntForBitSize_noCheck(bitSize) <= a && a <= maxSignedIntForBitSize_noCheck(bitSize);
    }

    public static boolean isInRangeSigned(long a, int bitSize) {
        checkBitSizeForSignedLong(bitSize);
        return minSignedLongForBitSize_noCheck(bitSize) <= a && a <= maxSignedLongForBitSize_noCheck(bitSize);
    }

    public static boolean isInRangeUnsigned(int a, int bitSize) {
        return isInRange(0, maxUnsignedIntForBitSize(bitSize), a);
    }

    public static boolean isInRangeUnsigned(long a, int bitSize) {
        return isInRange(0L, maxUnsignedLongForBitSize(bitSize), a);
    }

    public static boolean checkIsInRangeSigned(int a, int bitSize) {
        if (!isInRangeSigned(a, bitSize)) {
            throw new IllegalArgumentException(a + " does not fit as a signed value over " + bitSize + " bits");
        } else {
            return true;
        }
    }

    public static boolean checkIsInRangeSigned(long a, int bitSize) {
        if (!isInRangeSigned(a, bitSize)) {
            throw new IllegalArgumentException(a + " does not fit as a signed value over " + bitSize + " bits");
        } else {
            return true;
        }
    }

    public static boolean checkIsInRangeUnsigned(int a, int bitSize) {
        if (!isInRangeUnsigned(a, bitSize)) {
            throw new IllegalArgumentException(a + " does not fit as an unsigned value over " + bitSize + " bits");
        } else {
            return true;
        }
    }

    public static boolean checkIsInRangeUnsigned(long a, int bitSize) {
        if (!isInRangeUnsigned(a, bitSize)) {
            throw new IllegalArgumentException(a + " does not fit as an unsigned value over " + bitSize + " bits");
        } else {
            return true;
        }
    }

    public static int intMaskMSBits0(int bitSize) {
        checkIsInRange(0, 32, bitSize);
        int halfish = bitSize >> 1;
        return -1 >>> halfish >>> bitSize - halfish;
    }

    public static int intMaskMSBits1(int bitSize) {
        return ~intMaskMSBits0(bitSize);
    }

    public static int intMaskLSBits0(int bitSize) {
        return ~intMaskMSBits0(32 - bitSize);
    }

    public static int intMaskLSBits1(int bitSize) {
        return intMaskMSBits0(32 - bitSize);
    }

    public static long longMaskMSBits0(int bitSize) {
        checkIsInRange(0, 64, bitSize);
        int halfish = bitSize >> 1;
        return -1L >>> halfish >>> bitSize - halfish;
    }

    public static long longMaskMSBits1(int bitSize) {
        return ~longMaskMSBits0(bitSize);
    }

    public static long longMaskLSBits0(int bitSize) {
        return ~longMaskMSBits0(64 - bitSize);
    }

    public static long longMaskLSBits1(int bitSize) {
        return longMaskMSBits0(64 - bitSize);
    }

    public static short byteAsUnsigned(byte value) {
        return (short) (value & 0xFF);
    }

    public static int shortAsUnsigned(short value) {
        return value & 65535;
    }

    public static long intAsUnsigned(int value) {
        return value & -1L;
    }

    public static boolean isValidBitSizeForSignedInt(int bitSize) {
        return bitSize > 0 && bitSize <= 32;
    }

    public static boolean isValidBitSizeForSignedLong(int bitSize) {
        return bitSize > 0 && bitSize <= 64;
    }

    public static boolean isValidBitSizeForUnsignedInt(int bitSize) {
        return bitSize > 0 && bitSize < 32;
    }

    public static boolean isValidBitSizeForUnsignedLong(int bitSize) {
        return bitSize > 0 && bitSize < 64;
    }

    public static boolean checkBitSizeForSignedInt(int bitSize) {
        if (!isValidBitSizeForSignedInt(bitSize)) {
            throw new IllegalArgumentException("bit size [" + bitSize + "] must be in [1,32] for signed int values");
        } else {
            return true;
        }
    }

    public static boolean checkBitSizeForSignedLong(int bitSize) {
        if (!isValidBitSizeForSignedLong(bitSize)) {
            throw new IllegalArgumentException("bit size [" + bitSize + "] must be in [1,64] for signed long values");
        } else {
            return true;
        }
    }

    public static boolean checkBitSizeForUnsignedInt(int bitSize) {
        if (!isValidBitSizeForUnsignedInt(bitSize)) {
            throw new IllegalArgumentException("bit size [" + bitSize + "] must be in [1,31] for unsigned int values");
        } else {
            return true;
        }
    }

    public static boolean checkBitSizeForUnsignedLong(int bitSize) {
        if (!isValidBitSizeForUnsignedLong(bitSize)) {
            throw new IllegalArgumentException("bit size [" + bitSize + "] must be in [1,63] for unsigned long values");
        } else {
            return true;
        }
    }

    public static int minSignedIntForBitSize(int bitSize) {
        checkBitSizeForSignedInt(bitSize);
        return minSignedIntForBitSize_noCheck(bitSize);
    }

    public static long minSignedLongForBitSize(int bitSize) {
        checkBitSizeForSignedLong(bitSize);
        return minSignedLongForBitSize_noCheck(bitSize);
    }

    public static int maxSignedIntForBitSize(int bitSize) {
        checkBitSizeForSignedInt(bitSize);
        return maxSignedIntForBitSize_noCheck(bitSize);
    }

    public static long maxSignedLongForBitSize(int bitSize) {
        checkBitSizeForSignedLong(bitSize);
        return maxSignedLongForBitSize_noCheck(bitSize);
    }

    public static int maxUnsignedIntForBitSize(int bitSize) {
        checkBitSizeForUnsignedInt(bitSize);
        return Integer.MAX_VALUE >> 31 - bitSize;
    }

    public static long maxUnsignedLongForBitSize(int bitSize) {
        checkBitSizeForUnsignedLong(bitSize);
        return Long.MAX_VALUE >> 63 - bitSize;
    }

    public static int bitSizeForSignedValue(int value) {
        if (value > 0) {
            return 33 - Integer.numberOfLeadingZeros(value);
        } else {
            return value == 0 ? 1 : 33 - Integer.numberOfLeadingZeros(-value - 1);
        }
    }

    public static int bitSizeForSignedValue(long value) {
        if (value > 0L) {
            return 65 - Long.numberOfLeadingZeros(value);
        } else {
            return value == 0L ? 1 : 65 - Long.numberOfLeadingZeros(-value - 1L);
        }
    }

    public static int bitSizeForUnsignedValue(int value) {
        if (value > 0) {
            return 32 - Integer.numberOfLeadingZeros(value);
        } else if (value == 0) {
            return 1;
        } else {
            throw new IllegalArgumentException("unsigned value [" + value + "] must be >= 0");
        }
    }

    public static int bitSizeForUnsignedValue(long value) {
        if (value > 0L) {
            return 64 - Long.numberOfLeadingZeros(value);
        } else if (value == 0L) {
            return 1;
        } else {
            throw new IllegalArgumentException("unsigned value [" + value + "] must be >= 0");
        }
    }

    public static int signum(int a) {
        return a < 0 ? -1 : (a == 0 ? 0 : 1);
    }

    public static int signum(long a) {
        return a < 0L ? -1 : (a == 0L ? 0 : 1);
    }

    public static boolean isEven(int a) {
        return (a & 1) == 0;
    }

    public static boolean isEven(long a) {
        return isEven((int) a);
    }

    public static boolean isOdd(int a) {
        return (a & 1) != 0;
    }

    public static boolean isOdd(long a) {
        return isOdd((int) a);
    }

    public static boolean haveSameEvenness(int a, int b) {
        return ((a ^ b) & 1) == 0;
    }

    public static boolean haveSameEvenness(long a, long b) {
        return haveSameEvenness((int) a, (int) b);
    }

    public static boolean haveSameSign(int a, int b) {
        return (a ^ b) >= 0;
    }

    public static boolean haveSameSign(long a, long b) {
        return (a ^ b) >= 0L;
    }

    public static boolean isPowerOfTwo(int a) {
        return a <= 0 ? false : (a & a - 1) == 0;
    }

    public static boolean isPowerOfTwo(long a) {
        return a <= 0L ? false : (a & a - 1L) == 0L;
    }

    public static boolean isSignedPowerOfTwo(int a) {
        if (a > 0) {
            return (a & a - 1) == 0;
        } else {
            return a == -a ? a != 0 : (-a & -a - 1) == 0;
        }
    }

    public static boolean isSignedPowerOfTwo(long a) {
        if (a > 0L) {
            return (a & a - 1L) == 0L;
        } else {
            return a == -a ? a != 0L : (-a & -a - 1L) == 0L;
        }
    }

    public static int floorPowerOfTwo(int a) {
        if (a <= 0) {
            throw new IllegalArgumentException("a [" + a + "] must be > 0");
        } else {
            return Integer.highestOneBit(a);
        }
    }

    public static long floorPowerOfTwo(long a) {
        if (a <= 0L) {
            throw new IllegalArgumentException("a [" + a + "] must be > 0");
        } else {
            return 1L << 63 - Long.numberOfLeadingZeros(a);
        }
    }

    public static int ceilingPowerOfTwo(int a) {
        checkIsInRange(0, 1073741824, a);
        return a >= 2 ? Integer.highestOneBit(a - 1 << 1) : 1;
    }

    public static long ceilingPowerOfTwo(long a) {
        checkIsInRange(0L, 4611686018427387904L, a);
        return 1L << 64 - Long.numberOfLeadingZeros(a - 1L);
    }

    public static int meanLow(int a, int b) {
        return (a & b) + ((a ^ b) >> 1);
    }

    public static long meanLow(long a, long b) {
        return (a & b) + ((a ^ b) >> 1);
    }

    public static int meanSml(int a, int b) {
        int result = meanLow(a, b);
        if (!haveSameEvenness(a, b) && ((a & b) < 0 || (a | b) < 0 && a + b < 0)) {
            result++;
        }

        return result;
    }

    public static long meanSml(long a, long b) {
        long result = meanLow(a, b);
        if (!haveSameEvenness(a, b) && ((a & b) < 0L || (a | b) < 0L && a + b < 0L)) {
            result++;
        }

        return result;
    }

    public static int negHalfWidth(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("min [" + min + "] must be <= max [" + max + "]");
        }

        int mean = meanLow(min, max);
        return min - mean - ((min ^ max) & 1);
    }

    public static long negHalfWidth(long min, long max) {
        if (min > max) {
            throw new IllegalArgumentException("min [" + min + "] must be <= max [" + max + "]");
        }

        long mean = meanLow(min, max);
        return min - mean - ((min ^ max) & 1L);
    }

    public static int moduloSignedPowerOfTwo(int value, int spot) {
        if (spot == Integer.MIN_VALUE) {
            return value != Integer.MIN_VALUE ? value : 0;
        }

        int s = value >> 31;
        return ((value + s ^ s) & abs(spot) - 1) + s ^ s;
    }

    public static long moduloSignedPowerOfTwo(long value, long spot) {
        if (spot == Long.MIN_VALUE) {
            return value != Long.MIN_VALUE ? value : 0L;
        }

        long s = value >> 63;
        return ((value + s ^ s) & abs(spot) - 1L) + s ^ s;
    }

    public static int log2(int value) {
        if (value <= 0) {
            throw new IllegalArgumentException("value [" + value + "] must be > 0");
        } else {
            return 31 - Integer.numberOfLeadingZeros(value);
        }
    }

    public static int log2(long value) {
        if (value <= 0L) {
            throw new IllegalArgumentException("value [" + value + "] must be > 0");
        } else {
            return 63 - Long.numberOfLeadingZeros(value);
        }
    }

    public static int abs(int a) {
        return (a ^ a >> 31) - (a >> 31);
    }

    public static long abs(long a) {
        return (a ^ a >> 63) - (a >> 63);
    }

    public static int absNeg(int a) {
        return (a >> 31) - (a ^ a >> 31);
    }

    public static long absNeg(long a) {
        return (a >> 63) - (a ^ a >> 63);
    }

    public static int intHash(long a) {
        int hash = (int) (a >> 32) + (int) a;
        if (a < 0L) {
            hash++;
        }

        return hash;
    }

    public static byte asByte(int a) {
        if (a != (byte) a) {
            throw new ArithmeticException("overflow: " + a);
        } else {
            return (byte) a;
        }
    }

    public static int asInt(long a) {
        if (a != (int) a) {
            throw new ArithmeticException("overflow: " + a);
        } else {
            return (int) a;
        }
    }

    public static int toInt(long a) {
        if (a != (int) a) {
            return a < 0L ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        } else {
            return (int) a;
        }
    }

    public static int plusExact(int a, int b) {
        int sum = a + b;
        if (((a ^ sum) & (b ^ sum)) < 0) {
            throw new ArithmeticException("overflow: " + a + "+" + b);
        } else {
            return sum;
        }
    }

    public static long plusExact(long a, long b) {
        long sum = a + b;
        if (((a ^ sum) & (b ^ sum)) < 0L) {
            throw new ArithmeticException("overflow: " + a + "+" + b);
        } else {
            return sum;
        }
    }

    public static int plusBounded(int a, int b) {
        return toInt((long) a + b);
    }

    public static long plusBounded(long a, long b) {
        long sum = a + b;
        if (((a ^ sum) & (b ^ sum)) < 0L) {
            return sum >= 0L ? Long.MIN_VALUE : Long.MAX_VALUE;
        } else {
            return sum;
        }
    }

    public static int minusExact(int a, int b) {
        int diff = a - b;
        if (((a ^ b) & (a ^ diff)) < 0) {
            throw new ArithmeticException("integer overflow");
        } else {
            return diff;
        }
    }

    public static long minusExact(long a, long b) {
        long diff = a - b;
        if (((a ^ b) & (a ^ diff)) < 0L) {
            throw new ArithmeticException("integer overflow");
        } else {
            return diff;
        }
    }

    public static int minusBounded(int a, int b) {
        return toInt((long) a - b);
    }

    public static long minusBounded(long a, long b) {
        long diff = a - b;
        if (((a ^ b) & (a ^ diff)) < 0L) {
            return diff >= 0L ? Long.MIN_VALUE : Long.MAX_VALUE;
        } else {
            return diff;
        }
    }

    public static int timesExact(int a, int b) {
        long prod = (long) a * b;
        if (prod != (int) prod) {
            throw new ArithmeticException("overflow: " + a + "*" + b);
        } else {
            return (int) prod;
        }
    }

    public static long timesExact(long a, long b) {
        long prod = a * b;
        long absA = abs(a);
        long absB = abs(b);
        if ((absA | absB) >>> 31 == 0L || (b == 0L || prod / b == a) && (a != Long.MIN_VALUE || b != -1L)) {
            return prod;
        } else {
            throw new ArithmeticException("overflow: " + a + "*" + b);
        }
    }

    public static int timesBounded(int a, int b) {
        return (int) ((double) a * b);
    }

    public static long timesBounded(long a, long b) {
        long prod = a * b;
        long absA = abs(a);
        long absB = abs(b);
        if ((absA | absB) >>> 31 != 0L && (b != 0L && prod / b != a || a == Long.MIN_VALUE && b == -1L)) {
            return (a ^ b) >= 0L ? Long.MAX_VALUE : Long.MIN_VALUE;
        } else {
            return prod;
        }
    }

    public static double twoPow(int power) {
        if (power <= -1023) {
            return power >= -1074 ? Double.longBitsToDouble(2251799813685248L >> -(power + 1023)) : 0.0;
        } else {
            return power > 1023 ? Double.POSITIVE_INFINITY : Double.longBitsToDouble((long) (power + 1023) << 52);
        }
    }

    public static int twoPowAsIntExact(int power) {
        if (power >= 0 && power <= 30) {
            return 1 << power;
        } else {
            throw new ArithmeticException("integer overflow");
        }
    }

    public static int twoPowAsIntBounded(int power) {
        power = toRange(0, 30, power);
        return 1 << power;
    }

    public static long twoPowAsLongExact(int power) {
        if (power >= 0 && power <= 62) {
            return 1L << power;
        } else {
            throw new ArithmeticException("long overflow");
        }
    }

    public static long twoPowAsLongBounded(int power) {
        power = toRange(0, 62, power);
        return 1L << power;
    }

    public static int pow2(int a) {
        return a * a;
    }

    public static long pow2(long a) {
        return a * a;
    }

    public static float pow2(float a) {
        return a * a;
    }

    public static strictfp float pow2_strict(float a) {
        return a * a;
    }

    public static double pow2(double a) {
        return a * a;
    }

    public static strictfp double pow2_strict(double a) {
        return a * a;
    }

    public static int pow3(int a) {
        return a * a * a;
    }

    public static long pow3(long a) {
        return a * a * a;
    }

    public static float pow3(float a) {
        return a * a * a;
    }

    public static strictfp float pow3_strict(float a) {
        return a * a * a;
    }

    public static double pow3(double a) {
        return a * a * a;
    }

    public static strictfp double pow3_strict(double a) {
        return a * a * a;
    }

    public static double plus2PI(double angRad) {
        return angRad > -Math.PI ? angRad + TWOPI_LO + TWOPI_HI : angRad + TWOPI_HI + TWOPI_LO;
    }

    public static strictfp double plus2PI_strict(double angRad) {
        return angRad > -Math.PI ? angRad + TWOPI_LO + TWOPI_HI : angRad + TWOPI_HI + TWOPI_LO;
    }

    public static double minus2PI(double angRad) {
        return angRad < Math.PI ? angRad - TWOPI_LO - TWOPI_HI : angRad - TWOPI_HI - TWOPI_LO;
    }

    public static strictfp double minus2PI_strict(double angRad) {
        return angRad < Math.PI ? angRad - TWOPI_LO - TWOPI_HI : angRad - TWOPI_HI - TWOPI_LO;
    }

    public static double plusPI(double angRad) {
        return angRad > -Math.PI / 2 ? angRad + PI_LO + PI_HI : angRad + PI_HI + PI_LO;
    }

    public static strictfp double plusPI_strict(double angRad) {
        return angRad > -Math.PI / 2 ? angRad + PI_LO + PI_HI : angRad + PI_HI + PI_LO;
    }

    public static double minusPI(double angRad) {
        return angRad < Math.PI / 2 ? angRad - PI_LO - PI_HI : angRad - PI_HI - PI_LO;
    }

    public static strictfp double minusPI_strict(double angRad) {
        return angRad < Math.PI / 2 ? angRad - PI_LO - PI_HI : angRad - PI_HI - PI_LO;
    }

    public static double plusPIO2(double angRad) {
        return angRad > -Math.PI / 4 ? angRad + PIO2_LO + PIO2_HI : angRad + PIO2_HI + PIO2_LO;
    }

    public static strictfp double plusPIO2_strict(double angRad) {
        return angRad > -Math.PI / 4 ? angRad + PIO2_LO + PIO2_HI : angRad + PIO2_HI + PIO2_LO;
    }

    public static double minusPIO2(double angRad) {
        return angRad < Math.PI / 4 ? angRad - PIO2_LO - PIO2_HI : angRad - PIO2_HI - PIO2_LO;
    }

    public static strictfp double minusPIO2_strict(double angRad) {
        return angRad < Math.PI / 4 ? angRad - PIO2_LO - PIO2_HI : angRad - PIO2_HI - PIO2_LO;
    }

    public static boolean checkRadix(int radix) {
        if (!isInRange(2, 36, radix)) {
            throw new IllegalArgumentException("radix [" + radix + "] must be in [" + 2 + "," + 36 + "]");
        } else {
            return true;
        }
    }

    public static int computeNbrOfChars(int value, int radix) {
        return value < 0 ? 1 + computeNbrOfDigits_negValue(value, radix) : computeNbrOfDigits_negValue(-value, radix);
    }

    public static int computeNbrOfChars(long value, int radix) {
        return value < 0L ? 1 + computeNbrOfDigits_negValue(value, radix) : computeNbrOfDigits_negValue(-value, radix);
    }

    public static int computeNbrOfChars(int value, int radix, int paddingUpTo) {
        return value < 0
                ? 1 + Math.max(paddingUpTo, computeNbrOfDigits_negValue(value, radix))
                : Math.max(paddingUpTo, computeNbrOfDigits_negValue(-value, radix));
    }

    public static int computeNbrOfChars(long value, int radix, int paddingUpTo) {
        return value < 0L
                ? 1 + Math.max(paddingUpTo, computeNbrOfDigits_negValue(value, radix))
                : Math.max(paddingUpTo, computeNbrOfDigits_negValue(-value, radix));
    }

    public static int computeNbrOfDigits(int value, int radix) {
        return computeNbrOfDigits_negValue(-abs(value), radix);
    }

    public static int computeNbrOfDigits(long value, int radix) {
        return computeNbrOfDigits_negValue(-abs(value), radix);
    }

    public static int computeNbrOfDigits(int value, int radix, int paddingUpTo) {
        return Math.max(paddingUpTo, computeNbrOfDigits(value, radix));
    }

    public static int computeNbrOfDigits(long value, int radix, int paddingUpTo) {
        return Math.max(paddingUpTo, computeNbrOfDigits(value, radix));
    }

    public static String toString(int value) {
        return Integer.toString(value);
    }

    public static String toString(long value) {
        return Long.toString(value);
    }

    public static String toString(int value, int radix) {
        return toString(value, radix, 0);
    }

    public static String toString(long value, int radix) {
        return toString(value, radix, 0);
    }

    public static String toString(int value, int radix, int paddingUpTo) {
        if (radix + paddingUpTo == 10 && paddingUpTo == 0) {
            return Integer.toString(value);
        }

        boolean negative = value < 0;
        int negValue;
        int signSize;
        if (negative) {
            negValue = value;
            signSize = 1;
        } else {
            negValue = -value;
            signSize = 0;
        }

        int nbrOfChars = signSize + Math.max(paddingUpTo, computeNbrOfDigits_negValue(negValue, radix));
        char[] chars = new char[nbrOfChars];
        int charPos = nbrOfChars;
        boolean radixIsPowerOfTwo = (radix & radix - 1) == 0;
        if (radixIsPowerOfTwo && negValue != Integer.MIN_VALUE) {
            int mask = radix - 1;

            for (int divShift = DIV_SHIFT_BY_RADIX[radix]; negValue <= -radix; negValue = -(-negValue >> divShift)) {
                chars[--charPos] = CHAR_BY_DIGIT[-negValue & mask];
            }
        } else {
            while (negValue <= -radix) {
                chars[--charPos] = CHAR_BY_DIGIT[-(negValue % radix)];
                negValue /= radix;
            }
        }

        chars[--charPos] = CHAR_BY_DIGIT[-negValue];

        while (charPos > signSize) {
            chars[--charPos] = '0';
        }

        if (negative) {
            chars[0] = '-';
        }

        return new String(chars);
    }

    public static String toString(long value, int radix, int paddingUpTo) {
        if (radix + paddingUpTo == 10 && paddingUpTo == 0) {
            return Long.toString(value);
        }

        boolean negative = value < 0L;
        long negValue;
        int signSize;
        if (negative) {
            negValue = value;
            signSize = 1;
        } else {
            negValue = -value;
            signSize = 0;
        }

        int nbrOfChars = signSize + Math.max(paddingUpTo, computeNbrOfDigits_negValue(negValue, radix));
        char[] chars = new char[nbrOfChars];
        int charPos = nbrOfChars;
        boolean radixIsPowerOfTwo = (radix & radix - 1) == 0;
        if (radixIsPowerOfTwo && negValue != Long.MIN_VALUE) {
            int mask = radix - 1;

            for (int divShift = DIV_SHIFT_BY_RADIX[radix]; negValue <= -radix; negValue = -(-negValue >> divShift)) {
                chars[--charPos] = CHAR_BY_DIGIT[(int) (-negValue & mask)];
            }
        } else {
            while (negValue <= -radix) {
                chars[--charPos] = CHAR_BY_DIGIT[(int) (-(negValue % radix))];
                negValue /= radix;
            }
        }

        chars[--charPos] = CHAR_BY_DIGIT[(int) (-negValue)];

        while (charPos > signSize) {
            chars[--charPos] = '0';
        }

        if (negative) {
            chars[0] = '-';
        }

        return new String(chars);
    }

    public static boolean checkBitPositionsByte(int firstBitPos, int lastBitPosExcl) {
        return checkBitPositions(firstBitPos, lastBitPosExcl, 8);
    }

    public static boolean checkBitPositionsShort(int firstBitPos, int lastBitPosExcl) {
        return checkBitPositions(firstBitPos, lastBitPosExcl, 16);
    }

    public static boolean checkBitPositionsInt(int firstBitPos, int lastBitPosExcl) {
        return checkBitPositions(firstBitPos, lastBitPosExcl, 32);
    }

    public static boolean checkBitPositionsLong(int firstBitPos, int lastBitPosExcl) {
        return checkBitPositions(firstBitPos, lastBitPosExcl, 64);
    }

    public static String toStringBits(byte bits) {
        char[] chars = new char[8];
        int bitIndex = 8;

        while (--bitIndex >= 0) {
            chars[7 - bitIndex] = (char) (48 + (bits >> bitIndex & 1));
        }

        return new String(chars);
    }

    public static String toStringBits(short bits) {
        char[] chars = new char[16];
        int bitIndex = 16;

        while (--bitIndex >= 0) {
            chars[15 - bitIndex] = (char) (48 + (bits >> bitIndex & 1));
        }

        return new String(chars);
    }

    public static String toStringBits(int bits) {
        char[] chars = new char[32];
        int bitIndex = 32;

        while (--bitIndex >= 0) {
            chars[31 - bitIndex] = (char) (48 + (bits >> bitIndex & 1));
        }

        return new String(chars);
    }

    public static String toStringBits(long bits) {
        char[] chars = new char[64];
        int bitIndex = 64;

        while (--bitIndex >= 0) {
            chars[63 - bitIndex] = (char) (48L + (bits >> bitIndex & 1L));
        }

        return new String(chars);
    }

    public static String toStringBits(byte bits, int firstBitPos, int lastBitPosExcl, boolean bigEndian, boolean padding) {
        checkBitPositionsByte(firstBitPos, lastBitPosExcl);
        return toStringBits_0_32_bitPosAlreadyChecked(8, bits, firstBitPos, lastBitPosExcl, bigEndian, padding);
    }

    public static String toStringBits(short bits, int firstBitPos, int lastBitPosExcl, boolean bigEndian, boolean padding) {
        checkBitPositionsShort(firstBitPos, lastBitPosExcl);
        return toStringBits_0_32_bitPosAlreadyChecked(16, bits, firstBitPos, lastBitPosExcl, bigEndian, padding);
    }

    public static String toStringBits(int bits, int firstBitPos, int lastBitPosExcl, boolean bigEndian, boolean padding) {
        checkBitPositionsInt(firstBitPos, lastBitPosExcl);
        return toStringBits_0_32_bitPosAlreadyChecked(32, bits, firstBitPos, lastBitPosExcl, bigEndian, padding);
    }

    public static String toStringBits(long bits, int firstBitPos, int lastBitPosExcl, boolean bigEndian, boolean padding) {
        checkBitPositionsLong(firstBitPos, lastBitPosExcl);
        int bitSize = 64;
        int bitSizeM1 = 63;
        int lastBitPos = lastBitPosExcl - 1;
        if (padding) {
            int nbrOfChars = 64;
            char[] chars = new char[64];
            int bitIndex = 63;
            if (bigEndian) {
                int firstBitIndex = 63 - lastBitPos;

                for (int lastBitIndex = 63 - firstBitPos; bitIndex > lastBitIndex; bitIndex--) {
                    chars[63 - bitIndex] = '_';
                }

                while (bitIndex >= firstBitIndex) {
                    chars[63 - bitIndex] = (char) (48L + (bits >> bitIndex & 1L));
                    bitIndex--;
                }

                while (bitIndex >= 0) {
                    chars[63 - bitIndex] = '_';
                    bitIndex--;
                }
            } else {
                while (bitIndex > lastBitPos) {
                    chars[bitIndex] = '_';
                    bitIndex--;
                }

                while (bitIndex >= firstBitPos) {
                    chars[bitIndex] = (char) (48L + (bits >> bitIndex & 1L));
                    bitIndex--;
                }

                while (bitIndex >= 0) {
                    chars[bitIndex] = '_';
                    bitIndex--;
                }
            }

            return new String(chars);
        } else {
            int nbrOfChars = lastBitPosExcl - firstBitPos;
            char[] chars = new char[nbrOfChars];
            if (bigEndian) {
                int firstBitIndex = 63 - lastBitPos;
                int lastBitIndex = 63 - firstBitPos;

                for (int bitIndex = lastBitIndex; bitIndex >= firstBitIndex; bitIndex--) {
                    chars[lastBitIndex - bitIndex] = (char) (48L + (bits >> bitIndex & 1L));
                }
            } else {
                for (int bitIndex = lastBitPos; bitIndex >= firstBitPos; bitIndex--) {
                    chars[bitIndex - firstBitPos] = (char) (48L + (bits >> bitIndex & 1L));
                }
            }

            return new String(chars);
        }
    }

    public static String toStringCSN(double value) {
        if (value == 0.0) {
            return Double.doubleToRawLongBits(value) < 0L ? "-0.0E0" : "0.0E0";
        }

        double abs = Math.abs(value);
        if (abs >= 0.001 && abs < 1.0E7) {
            boolean neg = value < 0.0;
            String rawAbs = Double.toString(abs);
            if (abs >= 1.0) {
                int dotIndex = rawAbs.indexOf(46);
                int powerOfTen = dotIndex - 1;
                StringBuilder sb = new StringBuilder();
                if (neg) {
                    sb.append('-');
                }

                sb.append(rawAbs.charAt(0));
                sb.append('.');
                sb.append(rawAbs, 1, dotIndex);
                if (value != (int) value || abs < 10.0) {
                    sb.append(rawAbs, dotIndex + 1, rawAbs.length());
                }

                sb.append('E');
                sb.append(CHAR_BY_DIGIT[powerOfTen]);
                return sb.toString();
            } else {
                int nonZeroIndex = 1;

                while (rawAbs.charAt(++nonZeroIndex) == '0') {
                }

                int powerOfTen = 1 - nonZeroIndex;
                int nbrOfSignificantDigitsPastDot = rawAbs.length() - (nonZeroIndex + 1);
                StringBuilder sb = new StringBuilder();
                if (neg) {
                    sb.append('-');
                }

                sb.append(rawAbs.charAt(nonZeroIndex));
                sb.append('.');
                if (nbrOfSignificantDigitsPastDot > 0) {
                    sb.append(rawAbs, nonZeroIndex + 1, rawAbs.length());
                } else {
                    sb.append('0');
                }

                sb.append("E-");
                sb.append(CHAR_BY_DIGIT[-powerOfTen]);
                return sb.toString();
            }
        } else {
            return Double.toString(value);
        }
    }

    public static String toStringNoCSN(double value) {
        int intValue = (int) value;
        if (value == intValue) {
            if (value == 0.0) {
                return Double.doubleToRawLongBits(value) < 0L ? "-0.0" : "0.0";
            } else {
                return Integer.toString(intValue) + ".0";
            }
        } else {
            String raw = Double.toString(value);
            double abs = Math.abs(value);
            if (abs >= 1.0E7) {
                if (abs == Double.POSITIVE_INFINITY) {
                    return raw;
                }

                int dotIndex = raw.indexOf(46);
                int eIndex = raw.lastIndexOf(69);
                int powerOfTen = Integer.parseInt(raw.substring(eIndex + 1));
                int nbrOfSignificantLoDigits = eIndex - dotIndex - 1;
                int nbrOfZerosToAddBeforeDot = powerOfTen - nbrOfSignificantLoDigits;
                StringBuilder sb = new StringBuilder();
                sb.append(raw, 0, dotIndex);
                if (nbrOfZerosToAddBeforeDot >= 0) {
                    sb.append(raw, dotIndex + 1, eIndex);

                    for (int i = 0; i < nbrOfZerosToAddBeforeDot; i++) {
                        sb.append('0');
                    }

                    sb.append(".0");
                } else {
                    int start = dotIndex + 1;
                    int end;
                    sb.append(raw, start, end = start + powerOfTen);
                    sb.append('.');
                    start = end;
                    sb.append(raw, start, eIndex);
                }

                return sb.toString();
            } else {
                if (!(abs < 0.001)) {
                    return abs < 1.0 && raw.charAt(raw.length() - 1) == '0' ? raw.substring(0, raw.length() - 1) : raw;
                }

                int dotIndex = raw.indexOf(46);
                int eIndex = raw.lastIndexOf(69);
                int powerOfTen = Integer.parseInt(raw.substring(eIndex + 1));
                int nbrOfZerosToAddAfterDot = -powerOfTen - 1;
                StringBuilder sb = new StringBuilder();
                if (value < 0.0) {
                    sb.append("-0.");
                } else {
                    sb.append("0.");
                }

                for (int i = 0; i < nbrOfZerosToAddAfterDot; i++) {
                    sb.append('0');
                }

                sb.append(raw, dotIndex - 1, dotIndex);
                if (eIndex != dotIndex + 2 || raw.charAt(dotIndex + 1) != '0') {
                    sb.append(raw, dotIndex + 1, eIndex);
                }

                return sb.toString();
            }
        }
    }

    private static boolean dontUseMe_isInNonEmptyRange_(int min, int max, int a) {
        return Integer.MIN_VALUE + (a - min) <= Integer.MIN_VALUE + (max - min);
    }

    private static int minSignedIntForBitSize_noCheck(int bitSize) {
        return Integer.MIN_VALUE >> 32 - bitSize;
    }

    private static long minSignedLongForBitSize_noCheck(int bitSize) {
        return Long.MIN_VALUE >> 64 - bitSize;
    }

    private static int maxSignedIntForBitSize_noCheck(int bitSize) {
        return Integer.MAX_VALUE >> 32 - bitSize;
    }

    private static long maxSignedLongForBitSize_noCheck(int bitSize) {
        return Long.MAX_VALUE >> 64 - bitSize;
    }

    private static int computeNbrOfDigits_negValue(int negValue, int radix) {
        checkRadix(radix);
        int maxNbrOfDigits = MAX_NBR_OF_NEG_INT_DIGITS_BY_RADIX[radix];
        int p = radix;

        for (int i = 1; i < maxNbrOfDigits; i++) {
            if (negValue > -p) {
                return i;
            }

            p *= radix;
        }

        return maxNbrOfDigits;
    }

    private static int computeNbrOfDigits_negValue(long negValue, int radix) {
        checkRadix(radix);
        int maxNbrOfDigits = MAX_NBR_OF_NEG_LONG_DIGITS_BY_RADIX[radix];
        long p = radix;

        for (int i = 1; i < maxNbrOfDigits; i++) {
            if (negValue > -p) {
                return i;
            }

            p *= radix;
        }

        return maxNbrOfDigits;
    }

    private static boolean checkBitPositions(int firstBitPos, int lastBitPosExcl, int bitSize) {
        if (firstBitPos >= 0 && firstBitPos <= lastBitPosExcl && lastBitPosExcl <= bitSize) {
            return true;
        } else {
            throw new IllegalArgumentException(
                    "bit positions (first=" + firstBitPos + ",lastExcl=" + lastBitPosExcl + ") must verify 0 <= first <= lastExcl <= " + bitSize
            );
        }
    }

    private static String toStringBits_0_32_bitPosAlreadyChecked(int bitSize, int bits, int firstBitPos, int lastBitPosExcl, boolean bigEndian, boolean padding) {
        int bitSizeM1 = bitSize - 1;
        int lastBitPos = lastBitPosExcl - 1;
        if (padding) {
            int nbrOfChars = bitSize;
            char[] chars = new char[nbrOfChars];
            int bitIndex = bitSizeM1;
            if (bigEndian) {
                int firstBitIndex = bitSizeM1 - lastBitPos;

                for (int lastBitIndex = bitSizeM1 - firstBitPos; bitIndex > lastBitIndex; bitIndex--) {
                    chars[bitSizeM1 - bitIndex] = '_';
                }

                while (bitIndex >= firstBitIndex) {
                    chars[bitSizeM1 - bitIndex] = (char) (48 + (bits >> bitIndex & 1));
                    bitIndex--;
                }

                while (bitIndex >= 0) {
                    chars[bitSizeM1 - bitIndex] = '_';
                    bitIndex--;
                }
            } else {
                while (bitIndex > lastBitPos) {
                    chars[bitIndex] = '_';
                    bitIndex--;
                }

                while (bitIndex >= firstBitPos) {
                    chars[bitIndex] = (char) (48 + (bits >> bitIndex & 1));
                    bitIndex--;
                }

                while (bitIndex >= 0) {
                    chars[bitIndex] = '_';
                    bitIndex--;
                }
            }

            return new String(chars);
        } else {
            int nbrOfChars = lastBitPosExcl - firstBitPos;
            char[] chars = new char[nbrOfChars];
            if (bigEndian) {
                int firstBitIndex = bitSizeM1 - lastBitPos;
                int lastBitIndex = bitSizeM1 - firstBitPos;

                for (int bitIndex = lastBitIndex; bitIndex >= firstBitIndex; bitIndex--) {
                    chars[lastBitIndex - bitIndex] = (char) (48 + (bits >> bitIndex & 1));
                }
            } else {
                for (int bitIndex = lastBitPos; bitIndex >= firstBitPos; bitIndex--) {
                    chars[bitIndex - firstBitPos] = (char) (48 + (bits >> bitIndex & 1));
                }
            }

            return new String(chars);
        }
    }
}
