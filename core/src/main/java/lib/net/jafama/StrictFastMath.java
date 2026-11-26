package lib.net.jafama;

public final class StrictFastMath extends CmnFastMath {
    private static final boolean USE_JDK_MATH = SFM_USE_JDK_MATH;
    private static final boolean USE_REDEFINED_LOG = SFM_USE_REDEFINED_LOG;
    private static final boolean USE_REDEFINED_SQRT = SFM_USE_REDEFINED_SQRT;
    private static final boolean USE_POWTABS_FOR_ASIN = false;

    private StrictFastMath() {
    }

    public static strictfp double sin(double angle) {
        if (USE_JDK_MATH) {
            return StrictMath.sin(angle);
        }

        boolean negateResult = false;
        if (angle < 0.0) {
            angle = -angle;
            negateResult = true;
        }

        if (angle > SIN_COS_MAX_VALUE_FOR_INT_MODULO) {
            long remAndQuad = remainderPiO2(angle);
            angle = decodeRemainder(remAndQuad);
            int q = decodeQuadrant(remAndQuad);
            double sin;
            if (q == 0) {
                sin = sin(angle);
            } else if (q == 1) {
                sin = cos(angle);
            } else if (q == 2) {
                sin = -sin(angle);
            } else {
                sin = -cos(angle);
            }

            return negateResult ? -sin : sin;
        } else {
            int index = (int) (angle * SIN_COS_INDEXER + 0.5);
            double delta = angle - index * SIN_COS_DELTA_HI - index * SIN_COS_DELTA_LO;
            index &= SIN_COS_TABS_SIZE - 2;
            double indexSin = CmnFastMath.MyTSinCos.sinTab[index];
            double indexCos = CmnFastMath.MyTSinCos.cosTab[index];
            double result = indexSin
                    + delta * (indexCos + delta * (-indexSin * 0.5 + delta * (-indexCos * 0.16666666666666666 + delta * indexSin * 0.041666666666666664)));
            return negateResult ? -result : result;
        }
    }

    public static strictfp double sinQuick(double angle) {
        return USE_JDK_MATH
                ? StrictMath.sin(angle)
                : CmnFastMath.MyTSinCos.cosTab[(int) (Math.abs(angle - (Math.PI / 2)) * SIN_COS_INDEXER + 0.5) & SIN_COS_TABS_SIZE - 2];
    }

    public static strictfp double cos(double angle) {
        if (USE_JDK_MATH) {
            return StrictMath.cos(angle);
        }

        angle = Math.abs(angle);
        if (angle > SIN_COS_MAX_VALUE_FOR_INT_MODULO) {
            long remAndQuad = remainderPiO2(angle);
            angle = decodeRemainder(remAndQuad);
            int q = decodeQuadrant(remAndQuad);
            double cos;
            if (q == 0) {
                cos = cos(angle);
            } else if (q == 1) {
                cos = -sin(angle);
            } else if (q == 2) {
                cos = -cos(angle);
            } else {
                cos = sin(angle);
            }

            return cos;
        } else {
            int index = (int) (angle * SIN_COS_INDEXER + 0.5);
            double delta = angle - index * SIN_COS_DELTA_HI - index * SIN_COS_DELTA_LO;
            index &= SIN_COS_TABS_SIZE - 2;
            double indexCos = CmnFastMath.MyTSinCos.cosTab[index];
            double indexSin = CmnFastMath.MyTSinCos.sinTab[index];
            return indexCos + delta * (-indexSin + delta * (-indexCos * 0.5 + delta * (indexSin * 0.16666666666666666 + delta * indexCos * 0.041666666666666664)));
        }
    }

    public static strictfp double cosQuick(double angle) {
        return USE_JDK_MATH ? StrictMath.cos(angle) : CmnFastMath.MyTSinCos.cosTab[(int) (Math.abs(angle) * SIN_COS_INDEXER + 0.5) & SIN_COS_TABS_SIZE - 2];
    }

    public static strictfp double sinAndCos(double angle, DoubleWrapper cosine) {
        if (USE_JDK_MATH) {
            cosine.value = StrictMath.cos(angle);
            return StrictMath.sin(angle);
        }

        boolean negateResult = false;
        if (angle < 0.0) {
            angle = -angle;
            negateResult = true;
        }

        if (angle > SIN_COS_MAX_VALUE_FOR_INT_MODULO) {
            long remAndQuad = remainderPiO2(angle);
            angle = decodeRemainder(remAndQuad);
            int q = decodeQuadrant(remAndQuad);
            double sin;
            if (q == 0) {
                sin = sin(angle);
                cosine.value = cos(angle);
            } else if (q == 1) {
                sin = cos(angle);
                cosine.value = -sin(angle);
            } else if (q == 2) {
                sin = -sin(angle);
                cosine.value = -cos(angle);
            } else {
                sin = -cos(angle);
                cosine.value = sin(angle);
            }

            return negateResult ? -sin : sin;
        } else {
            int index = (int) (angle * SIN_COS_INDEXER + 0.5);
            double delta = angle - index * SIN_COS_DELTA_HI - index * SIN_COS_DELTA_LO;
            index &= SIN_COS_TABS_SIZE - 2;
            double indexSin = CmnFastMath.MyTSinCos.sinTab[index];
            double indexCos = CmnFastMath.MyTSinCos.cosTab[index];
            cosine.value = indexCos
                    + delta * (-indexSin + delta * (-indexCos * 0.5 + delta * (indexSin * 0.16666666666666666 + delta * indexCos * 0.041666666666666664)));
            double result = indexSin
                    + delta * (indexCos + delta * (-indexSin * 0.5 + delta * (-indexCos * 0.16666666666666666 + delta * indexSin * 0.041666666666666664)));
            return negateResult ? -result : result;
        }
    }

    public static strictfp double tan(double angle) {
        if (USE_JDK_MATH) {
            return StrictMath.tan(angle);
        }

        boolean negateResult = false;
        if (angle < 0.0) {
            angle = -angle;
            negateResult = true;
        }

        if (angle > TAN_MAX_VALUE_FOR_INT_MODULO) {
            angle = remainderPi(angle);
            if (angle < 0.0) {
                angle = -angle;
                negateResult = !negateResult;
            }
        }

        int index = (int) (angle * TAN_INDEXER + 0.5);
        double delta = angle - index * TAN_DELTA_HI - index * TAN_DELTA_LO;
        index &= 2 * (TAN_VIRTUAL_TABS_SIZE - 1) - 1;
        if (index > TAN_VIRTUAL_TABS_SIZE - 1) {
            index = 2 * (TAN_VIRTUAL_TABS_SIZE - 1) - index;
            delta = -delta;
            negateResult = !negateResult;
        }

        double result;
        if (index < TAN_TABS_SIZE) {
            result = CmnFastMath.MyTTan.tanTab[index]
                    + delta
                    * (
                    CmnFastMath.MyTTan.tanDer1DivF1Tab[index]
                            + delta
                            * (
                            CmnFastMath.MyTTan.tanDer2DivF2Tab[index]
                                    + delta * (CmnFastMath.MyTTan.tanDer3DivF3Tab[index] + delta * CmnFastMath.MyTTan.tanDer4DivF4Tab[index])
                    )
            );
        } else {
            index = TAN_VIRTUAL_TABS_SIZE - 1 - index;
            result = 1.0
                    / (
                    CmnFastMath.MyTTan.tanTab[index]
                            - delta
                            * (
                            CmnFastMath.MyTTan.tanDer1DivF1Tab[index]
                                    - delta
                                    * (
                                    CmnFastMath.MyTTan.tanDer2DivF2Tab[index]
                                            - delta * (CmnFastMath.MyTTan.tanDer3DivF3Tab[index] - delta * CmnFastMath.MyTTan.tanDer4DivF4Tab[index])
                            )
                    )
            );
        }

        return negateResult ? -result : result;
    }

    public static strictfp double asin(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.asin(value);
        }

        boolean negateResult = false;
        if (value < 0.0) {
            value = -value;
            negateResult = true;
        }

        if (value <= ASIN_MAX_VALUE_FOR_TABS) {
            int index = (int) (value * ASIN_INDEXER + 0.5);
            double delta = value - index * ASIN_DELTA;
            double result = CmnFastMath.MyTAsin.asinTab[index]
                    + delta
                    * (
                    CmnFastMath.MyTAsin.asinDer1DivF1Tab[index]
                            + delta
                            * (
                            CmnFastMath.MyTAsin.asinDer2DivF2Tab[index]
                                    + delta * (CmnFastMath.MyTAsin.asinDer3DivF3Tab[index] + delta * CmnFastMath.MyTAsin.asinDer4DivF4Tab[index])
                    )
            );
            return negateResult ? -result : result;
        } else if (value < 1.0) {
            double t = (1.0 - value) * 0.5;
            double p = t * (ASIN_PS0 + t * (ASIN_PS1 + t * (ASIN_PS2 + t * (ASIN_PS3 + t * (ASIN_PS4 + t * ASIN_PS5)))));
            double q = 1.0 + t * (ASIN_QS1 + t * (ASIN_QS2 + t * (ASIN_QS3 + t * ASIN_QS4)));
            double s = sqrt(t);
            double z = s + s * (p / q);
            double result = ASIN_PIO2_HI - (z + z - ASIN_PIO2_LO);
            return negateResult ? -result : result;
        } else if (value == 1.0) {
            return negateResult ? -Math.PI / 2 : Math.PI / 2;
        } else {
            return Double.NaN;
        }
    }

    public static strictfp double asinInRange(double value) {
        if (value <= -1.0) {
            return -Math.PI / 2;
        } else {
            return value >= 1.0 ? Math.PI / 2 : asin(value);
        }
    }

    public static strictfp double acos(double value) {
        return USE_JDK_MATH ? StrictMath.acos(value) : (Math.PI / 2) - asin(value);
    }

    public static strictfp double acosInRange(double value) {
        if (value <= -1.0) {
            return Math.PI;
        } else {
            return value >= 1.0 ? 0.0 : acos(value);
        }
    }

    public static strictfp double atan(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.atan(value);
        }

        boolean negateResult = false;
        if (value < 0.0) {
            value = -value;
            negateResult = true;
        }

        if (value == 1.0) {
            return negateResult ? -Math.PI / 4 : Math.PI / 4;
        } else if (value <= ATAN_MAX_VALUE_FOR_TABS) {
            int index = (int) (value * ATAN_INDEXER + 0.5);
            double delta = value - index * ATAN_DELTA;
            double result = CmnFastMath.MyTAtan.atanTab[index]
                    + delta
                    * (
                    CmnFastMath.MyTAtan.atanDer1DivF1Tab[index]
                            + delta
                            * (
                            CmnFastMath.MyTAtan.atanDer2DivF2Tab[index]
                                    + delta * (CmnFastMath.MyTAtan.atanDer3DivF3Tab[index] + delta * CmnFastMath.MyTAtan.atanDer4DivF4Tab[index])
                    )
            );
            return negateResult ? -result : result;
        } else if (value < TWO_POW_66) {
            double x = -1.0 / value;
            double x2 = x * x;
            double x4 = x2 * x2;
            double s1 = x2 * (ATAN_AT0 + x4 * (ATAN_AT2 + x4 * (ATAN_AT4 + x4 * (ATAN_AT6 + x4 * (ATAN_AT8 + x4 * ATAN_AT10)))));
            double s2 = x4 * (ATAN_AT1 + x4 * (ATAN_AT3 + x4 * (ATAN_AT5 + x4 * (ATAN_AT7 + x4 * ATAN_AT9))));
            double result = ATAN_HI3 - (x * (s1 + s2) - ATAN_LO3 - x);
            return negateResult ? -result : result;
        } else if (value != value) {
            return Double.NaN;
        } else {
            return negateResult ? -Math.PI / 2 : Math.PI / 2;
        }
    }

    public static strictfp double atan2(double y, double x) {
        if (USE_JDK_MATH) {
            return StrictMath.atan2(y, x);
        }

        if (x > 0.0) {
            if (y == 0.0) {
                return y;
            } else {
                return x == Double.POSITIVE_INFINITY ? atan2_pinf_yyy(y) : atan(y / x);
            }
        } else if (x < 0.0) {
            if (y == 0.0) {
                return signFromBit(y) * Math.PI;
            } else if (x == Double.NEGATIVE_INFINITY) {
                return atan2_ninf_yyy(y);
            } else if (y > 0.0) {
                return (Math.PI / 2) - atan(x / y);
            } else {
                return y < 0.0 ? (-Math.PI / 2) - atan(x / y) : Double.NaN;
            }
        } else {
            return atan2_yyy_zeroOrNaN(y, x);
        }
    }

    public static strictfp double toRadians(double angdeg) {
        return USE_JDK_MATH ? StrictMath.toRadians(angdeg) : angdeg * (Math.PI / 180.0);
    }

    public static strictfp double toDegrees(double angrad) {
        return USE_JDK_MATH ? StrictMath.toDegrees(angrad) : angrad * (180.0 / Math.PI);
    }

    public static strictfp double toRadians(boolean sign, int degrees, int minutes, double seconds) {
        return toRadians(toDegrees(sign, degrees, minutes, seconds));
    }

    public static strictfp double toDegrees(boolean sign, int degrees, int minutes, double seconds) {
        double signFactor = sign ? 1.0 : -1.0;
        return signFactor * (degrees + 0.016666666666666666 * (minutes + 0.016666666666666666 * seconds));
    }

    public static strictfp boolean toDMS(double angrad, IntWrapper degrees, IntWrapper minutes, DoubleWrapper seconds) {
        double tmp = toDegrees(normalizeMinusPiPi(angrad));
        boolean isNeg = tmp < 0.0;
        if (isNeg) {
            tmp = -tmp;
        }

        degrees.value = (int) tmp;
        tmp = (tmp - degrees.value) * 60.0;
        minutes.value = (int) tmp;
        seconds.value = Math.min((tmp - minutes.value) * 60.0, DOUBLE_BEFORE_60);
        return !isNeg;
    }

    public static strictfp boolean isInClockwiseDomain(double startAngRad, double angSpanRad, double angRad) {
        if (!(Math.abs(angRad) < 2.4492935982947064E-16)) {
            return normalizeZeroTwoPi(angRad - startAngRad) <= angSpanRad;
        }

        if (angSpanRad <= Math.PI * 2) {
            if (angSpanRad < 0.0) {
                return false;
            }

            startAngRad = normalizeMinusPiPi(startAngRad);
            double endAngRad = normalizeMinusPiPi(startAngRad + angSpanRad);
            return startAngRad <= endAngRad ? angRad >= startAngRad && angRad <= endAngRad : angRad >= startAngRad || angRad <= endAngRad;
        } else {
            return angSpanRad == angSpanRad;
        }
    }

    public static strictfp double sinh(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.sinh(value);
        }

        double h;
        if (value < 0.0) {
            value = -value;
            h = -0.5;
        } else {
            h = 0.5;
        }

        if (value < 22.0) {
            if (value < TWO_POW_N28) {
                return h < 0.0 ? -value : value;
            }

            double t = expm1(value);
            return h * (t + t / (t + 1.0));
        } else {
            if (value < LOG_DOUBLE_MAX_VALUE) {
                return h * exp(value);
            }

            double t = exp(value * 0.5);
            return h * t * t;
        }
    }

    public static strictfp double cosh(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.cosh(value);
        }

        if (value < 0.0) {
            value = -value;
        }

        if (value < LOG_TWO_POW_27) {
            if (value < TWO_POW_N27) {
                return 1.0;
            }

            double t = exp(value);
            return 0.5 * (t + 1.0 / t);
        } else {
            if (value < LOG_DOUBLE_MAX_VALUE) {
                return 0.5 * exp(value);
            }

            double t = exp(value * 0.5);
            return 0.5 * t * t;
        }
    }

    public static strictfp double coshm1(double value) {
        if (value < 0.0) {
            value = -value;
        }

        if (value < LOG_TWO_POW_27) {
            if (value < TWO_POW_N27) {
                return value == 0.0 ? value : 0.5 * value * value;
            } else {
                return 0.5 * (expm1(value) + expm1(-value));
            }
        } else {
            if (value < LOG_DOUBLE_MAX_VALUE) {
                return 0.5 * exp(value) - 1.0;
            }

            double t = exp(value * 0.5);
            return 0.5 * t * t;
        }
    }

    public static strictfp double sinhAndCosh(double value, DoubleWrapper hcosine) {
        if (USE_JDK_MATH) {
            hcosine.value = StrictMath.cosh(value);
            return StrictMath.sinh(value);
        }

        double h;
        if (value < 0.0) {
            value = -value;
            h = -0.5;
        } else {
            h = 0.5;
        }

        double hsine;
        if (value < LOG_TWO_POW_27) {
            if (value < TWO_POW_N28) {
                hsine = h < 0.0 ? -value : value;
            } else {
                double t = expm1(value);
                hsine = h * (t + t / (t + 1.0));
            }

            if (value < TWO_POW_N27) {
                hcosine.value = 1.0;
            } else {
                double t = exp(value);
                hcosine.value = 0.5 * (t + 1.0 / t);
            }
        } else if (value < 22.0) {
            double t = expm1(value);
            hsine = h * (t + t / (t + 1.0));
            hcosine.value = 0.5 * (t + 1.0);
        } else {
            if (value < LOG_DOUBLE_MAX_VALUE) {
                hsine = h * exp(value);
            } else {
                double t = exp(value * 0.5);
                hsine = h * t * t;
            }

            hcosine.value = Math.abs(hsine);
        }

        return hsine;
    }

    public static strictfp double tanh(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.tanh(value);
        }

        boolean negateResult = false;
        if (value < 0.0) {
            value = -value;
            negateResult = true;
        }

        double z;
        if (value < 19.061547465398498) {
            if (value < TWO_POW_N55) {
                return negateResult ? -value * (1.0 - value) : value * (1.0 + value);
            }

            if (value >= 1.0) {
                z = 1.0 - 2.0 / (expm1(value + value) + 2.0);
            } else {
                double t = expm1(-(value + value));
                z = -t / (t + 2.0);
            }
        } else {
            z = value != value ? Double.NaN : 1.0;
        }

        return negateResult ? -z : z;
    }

    public static strictfp double asinh(double value) {
        boolean negateResult = false;
        if (value < 0.0) {
            value = -value;
            negateResult = true;
        }

        double result;
        if (value < 0.04) {
            double x = value;
            double x2 = x * x;
            double argLog1p = x * (1.0 + 0.5 * x * (1.0 + -0.25 * x2 * (1.0 + -0.5 * x2 * (1.0 + -0.625 * x2 * (1.0 + -0.7 * x2)))));
            result = log1p(argLog1p);
        } else if (value < 1.6777216E7) {
            result = log(value + sqrt(value * value + 1.0));
        } else {
            result = LOG_2 + log(value);
        }

        return negateResult ? -result : result;
    }

    public static strictfp double acosh(double value) {
        if (!(value > 1.0)) {
            return value < 1.0 ? Double.NaN : value - 1.0;
        }

        double result;
        if (value < 1.6777216E7) {
            result = log(value + sqrt(value * value - 1.0));
        } else {
            result = LOG_2 + log(value);
        }

        return result;
    }

    public static strictfp double acosh1p(double value) {
        if (!(value > 0.0)) {
            return value < 0.0 ? Double.NaN : value;
        }

        double result;
        if (value < 1.6777215E7) {
            result = log1p(value + sqrt(value * (2.0 + value)));
        } else {
            result = LOG_2 + log(1.0 + value);
        }

        return result;
    }

    public static strictfp double atanh(double value) {
        boolean negateResult = false;
        if (value < 0.0) {
            value = -value;
            negateResult = true;
        }

        double result;
        if (!(value < 1.0)) {
            result = value > 1.0 ? Double.NaN : (Double.POSITIVE_INFINITY) + value;
        } else {
            result = 0.5 * log1p((value + value) / (1.0 - value));
        }

        return negateResult ? -result : result;
    }

    public static strictfp double exp(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.exp(value);
        }

        if (value > EXP_OVERFLOW_LIMIT) {
            return Double.POSITIVE_INFINITY;
        }

        if (!(value >= EXP_UNDERFLOW_LIMIT)) {
            return value != value ? Double.NaN : 0.0;
        }

        int indexes = (int) (value * EXP_LO_INDEXING);
        int valueInt;
        if (indexes >= 0) {
            valueInt = indexes >> EXP_LO_INDEXING_DIV_SHIFT;
        } else {
            valueInt = -(-indexes >> EXP_LO_INDEXING_DIV_SHIFT);
        }

        double hiTerm = CmnFastMath.MyTExp.expHiTab[valueInt - (int) EXP_UNDERFLOW_LIMIT];
        int zIndex = indexes - (valueInt << EXP_LO_INDEXING_DIV_SHIFT);
        double y = value - valueInt;
        double z = zIndex * (1.0 / EXP_LO_INDEXING);
        double eps = y - z;
        double expZ = CmnFastMath.MyTExp.expLoPosTab[zIndex + EXP_LO_TAB_MID_INDEX];
        double expEps = 1.0 + eps * (1.0 + eps * (0.5 + eps * (0.16666666666666666 + eps * 0.041666666666666664)));
        double loTerm = expZ * expEps;
        return hiTerm * loTerm;
    }

    public static strictfp double expQuick(double value) {
        return USE_JDK_MATH ? StrictMath.exp(value) : Double.longBitsToDouble((long) ((int) (1512775.3952 * value + 1.0726481222E9)) << 32);
    }

    public static strictfp double expm1(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.expm1(value);
        } else if (Math.abs(value) < 1.0) {
            int i = (int) (value * EXP_LO_INDEXING);
            double delta = value - i * (1.0 / EXP_LO_INDEXING);
            return CmnFastMath.MyTExp.expLoPosTab[i + EXP_LO_TAB_MID_INDEX]
                    * (
                    CmnFastMath.MyTExp.expLoNegTab[i + EXP_LO_TAB_MID_INDEX]
                            + delta * (1.0 + delta * (0.5 + delta * (0.16666666666666666 + delta * (0.041666666666666664 + delta * 0.008333333333333333))))
            );
        } else {
            return exp(value) - 1.0;
        }
    }

    public static strictfp double log(double value) {
        if (USE_JDK_MATH || !USE_REDEFINED_LOG) {
            return StrictMath.log(value);
        }

        if (value > 0.0) {
            if (value == Double.POSITIVE_INFINITY) {
                return Double.POSITIVE_INFINITY;
            }

            double h;
            if (value > 0.95) {
                if (value < 1.14) {
                    double z = (value - 1.0) / (value + 1.0);
                    double z2 = z * z;
                    return z * (2.0 + z2 * (0.6666666666666666 + z2 * (0.4 + z2 * (0.2857142857142857 + z2 * (0.2222222222222222 + z2 * 0.18181818181818182)))));
                }

                h = 0.0;
            } else if (value < DOUBLE_MIN_NORMAL) {
                value *= TWO_POW_52;
                h = -52.0 * LOG_2;
            } else {
                h = 0.0;
            }

            int valueBitsHi = (int) (Double.doubleToRawLongBits(value) >> 32);
            int valueExp = (valueBitsHi >> 20) - 1023;
            int xIndex = valueBitsHi << 12 >>> 32 - LOG_BITS;
            double z = value * twoPowNormalOrSubnormal(-valueExp) * CmnFastMath.MyTLog.logXInvTab[xIndex] - 1.0;
            z *= 1.0 - z * (0.5 - z * 0.3333333333333333);
            return h + valueExp * LOG_2 + (CmnFastMath.MyTLog.logXLogTab[xIndex] + z);
        } else {
            return value == 0.0 ? Double.NEGATIVE_INFINITY : Double.NaN;
        }
    }

    public static strictfp double logQuick(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.log(value);
        }

        double h;
        if (value > 0.87) {
            if (value < 1.16) {
                return 2.0 * (value - 1.0) / (value + 1.0);
            }

            h = 0.0;
        } else if (value < DOUBLE_MIN_NORMAL) {
            value *= TWO_POW_52;
            h = -52.0 * LOG_2;
        } else {
            h = 0.0;
        }

        int valueBitsHi = (int) (Double.doubleToRawLongBits(value) >> 32);
        int valueExp = (valueBitsHi >> 20) - 1023;
        int xIndex = valueBitsHi << 12 >>> 32 - LOG_BITS;
        return h + valueExp * LOG_2 + CmnFastMath.MyTLog.logXLogTab[xIndex];
    }

    public static strictfp double log10(double value) {
        return !USE_JDK_MATH && USE_REDEFINED_LOG ? log(value) * INV_LOG_10 : StrictMath.log10(value);
    }

    public static strictfp double log1p(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.log1p(value);
        }

        if (value > -1.0) {
            if (value == Double.POSITIVE_INFINITY) {
                return Double.POSITIVE_INFINITY;
            } else {
                double valuePlusOne = 1.0 + value;
                if (valuePlusOne == 1.0) {
                    return value;
                } else if (Math.abs(value) < 0.15) {
                    double z = value / (value + 2.0);
                    double z2 = z * z;
                    return z * (2.0 + z2 * (0.6666666666666666 + z2 * (0.4 + z2 * (0.2857142857142857 + z2 * (0.2222222222222222 + z2 * 0.18181818181818182)))));
                } else {
                    int valuePlusOneBitsHi = (int) (Double.doubleToRawLongBits(valuePlusOne) >> 32) & 2147483647;
                    int valuePlusOneExp = (valuePlusOneBitsHi >> 20) - 1023;
                    int xIndex = valuePlusOneBitsHi << 12 >>> 32 - LOG_BITS;
                    double z = valuePlusOne * twoPowNormalOrSubnormal(-valuePlusOneExp) * CmnFastMath.MyTLog.logXInvTab[xIndex] - 1.0;
                    z *= 1.0 - z * (0.5 - z * 0.3333333333333333);
                    return valuePlusOneExp * LOG_2 + CmnFastMath.MyTLog.logXLogTab[xIndex] + (z + (value - (valuePlusOne - 1.0)) / valuePlusOne);
                }
            }
        } else {
            return value == -1.0 ? Double.NEGATIVE_INFINITY : Double.NaN;
        }
    }

    public static strictfp double pow(double value, double power) {
        if (USE_JDK_MATH) {
            return StrictMath.pow(value, power);
        }

        if (power == 0.0) {
            return 1.0;
        }

        if (power == 1.0) {
            return value;
        }

        if (value <= 0.0) {
            int powerInfo;
            if (Math.abs(power) >= TWO_POW_52 * 2.0) {
                powerInfo = 1;
            } else if (Math.abs(power) <= 2.147483647E9) {
                int powerAsInt = (int) power;
                if (power == powerAsInt) {
                    powerInfo = (powerAsInt & 1) == 0 ? 1 : -1;
                } else {
                    powerInfo = 0;
                }
            } else {
                long powerAsLong = (long) power;
                if (power == powerAsLong) {
                    powerInfo = (powerAsLong & 1L) == 0L ? 1 : -1;
                } else {
                    if (power != power) {
                        return Double.NaN;
                    }

                    powerInfo = 0;
                }
            }

            if (value == 0.0) {
                if (power < 0.0) {
                    return powerInfo < 0 ? 1.0 / value : Double.POSITIVE_INFINITY;
                } else {
                    return powerInfo < 0 ? value : 0.0;
                }
            } else if (value == Double.NEGATIVE_INFINITY) {
                if (powerInfo < 0) {
                    return power < 0.0 ? -0.0 : Double.NEGATIVE_INFINITY;
                } else {
                    return power < 0.0 ? 0.0 : Double.POSITIVE_INFINITY;
                }
            } else {
                return powerInfo == 0 ? Double.NaN : powerInfo * exp(power * log(-value));
            }
        } else {
            return exp(power * log(value));
        }
    }

    public static strictfp double powQuick(double value, double power) {
        return USE_JDK_MATH ? StrictMath.pow(value, power) : exp(power * logQuick(value));
    }

    public static strictfp double powFast(double value, int power) {
        if (USE_JDK_MATH) {
            return StrictMath.pow(value, power);
        }

        if (power < 3) {
            if (power < 0) {
                return power == Integer.MIN_VALUE ? 1.0 / (powFast(value, Integer.MAX_VALUE) * value) : 1.0 / powFast(value, -power);
            } else if (power == 2) {
                return value * value;
            } else {
                return power == 0 ? 1.0 : value;
            }
        } else {
            double oddRemains = 1.0;

            while (power > 5) {
                if ((power & 1) != 0) {
                    oddRemains *= value;
                }

                value *= value;
                power >>= 1;
            }

            if (power == 3) {
                return oddRemains * value * value * value;
            }

            double v2 = value * value;
            return power == 4 ? oddRemains * v2 * v2 : oddRemains * v2 * v2 * value;
        }
    }

    public static strictfp float pow2(float value) {
        return value * value;
    }

    public static strictfp double pow2(double value) {
        return value * value;
    }

    public static strictfp float pow3(float value) {
        return value * value * value;
    }

    public static strictfp double pow3(double value) {
        return value * value * value;
    }

    public static strictfp double sqrt(double value) {
        if (USE_JDK_MATH || !USE_REDEFINED_SQRT) {
            return StrictMath.sqrt(value);
        }

        if (!(value > 0.0)) {
            return value < 0.0 ? Double.NaN : value;
        }

        if (value == Double.POSITIVE_INFINITY) {
            return Double.POSITIVE_INFINITY;
        }

        double h;
        if (value < DOUBLE_MIN_NORMAL) {
            value *= TWO_POW_52;
            h = 2.0 * TWO_POW_N26;
        } else {
            h = 2.0;
        }

        int valueBitsHi = (int) (Double.doubleToRawLongBits(value) >> 32);
        int valueExponentIndex = (valueBitsHi >> 20) + 51;
        int xIndex = valueBitsHi << 12 >>> 32 - SQRT_LO_BITS;
        double result = CmnFastMath.MyTSqrt.sqrtXSqrtHiTab[valueExponentIndex] * CmnFastMath.MyTSqrt.sqrtXSqrtLoTab[xIndex];
        double slope = CmnFastMath.MyTSqrt.sqrtSlopeHiTab[valueExponentIndex] * CmnFastMath.MyTSqrt.sqrtSlopeLoTab[xIndex];
        value *= 0.25;
        result += (value - result * result) * slope;
        result += (value - result * result) * slope;
        return h * (result + (value - result * result) * slope);
    }

    public static strictfp double sqrtQuick(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.sqrt(value);
        }

        long bits = Double.doubleToRawLongBits(value);
        return Double.longBitsToDouble(bits + 4606859074900000000L >>> 1);
    }

    public static strictfp double invSqrtQuick(double value) {
        return USE_JDK_MATH ? 1.0 / StrictMath.sqrt(value) : Double.longBitsToDouble(6910469410427058089L - (Double.doubleToRawLongBits(value) >> 1));
    }

    public static strictfp double cbrt(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.cbrt(value);
        }

        double h;
        if (value < 0.0) {
            if (value == Double.NEGATIVE_INFINITY) {
                return Double.NEGATIVE_INFINITY;
            }

            value = -value;
            if (value < DOUBLE_MIN_NORMAL) {
                value *= TWO_POW_52 * TWO_POW_26;
                h = -2.0 * TWO_POW_N26;
            } else {
                h = -2.0;
            }
        } else {
            if (!(value < Double.POSITIVE_INFINITY)) {
                return value;
            }

            if (value < DOUBLE_MIN_NORMAL) {
                if (value == 0.0) {
                    return value;
                }

                value *= TWO_POW_52 * TWO_POW_26;
                h = 2.0 * TWO_POW_N26;
            } else {
                h = 2.0;
            }
        }

        int valueBitsHi = (int) (Double.doubleToRawLongBits(value) >> 32);
        int valueExponentIndex = (valueBitsHi >> 20) + 51;
        int xIndex = valueBitsHi << 12 >>> 32 - CBRT_LO_BITS;
        double result = CmnFastMath.MyTCbrt.cbrtXCbrtHiTab[valueExponentIndex] * CmnFastMath.MyTCbrt.cbrtXCbrtLoTab[xIndex];
        double slope = CmnFastMath.MyTCbrt.cbrtSlopeHiTab[valueExponentIndex] * CmnFastMath.MyTCbrt.cbrtSlopeLoTab[xIndex];
        value *= 0.125;
        result += (value - result * result * result) * slope;
        result += (value - result * result * result) * slope;
        return h * (result + (value - result * result * result) * slope);
    }

    public static strictfp double hypot(double x, double y) {
        if (USE_JDK_MATH) {
            return StrictMath.hypot(x, y);
        }

        x = Math.abs(x);
        y = Math.abs(y);
        if (y < x) {
            double a = x;
            x = y;
            y = a;
        } else if (!(y >= x)) {
            return hypot_NaN(x, y);
        }

        if (y - x == y) {
            return y;
        }

        double factor;
        if (y > HYPOT_MAX_MAG) {
            x *= 1.0 / HYPOT_FACTOR;
            y *= 1.0 / HYPOT_FACTOR;
            factor = HYPOT_FACTOR;
        } else if (x < 1.0 / HYPOT_MAX_MAG) {
            x *= HYPOT_FACTOR;
            y *= HYPOT_FACTOR;
            factor = 1.0 / HYPOT_FACTOR;
        } else {
            factor = 1.0;
        }

        return factor * sqrt(x * x + y * y);
    }

    public static strictfp double hypot(double x, double y, double z) {
        if (USE_JDK_MATH) {
        }

        x = Math.abs(x);
        y = Math.abs(y);
        z = Math.abs(z);
        if (z > y) {
            double a = z;
            z = y;
            y = a;
        } else if (!(z <= y)) {
            return hypot_NaN(x, y, z);
        }

        if (z > x) {
            double oldZ = z;
            z = x;
            double oldY = y;
            y = oldZ;
            x = oldY;
        } else if (y > x) {
            double a = y;
            y = x;
            x = a;
        } else if (x != x) {
            return hypot_NaN(x, y, z);
        }

        if (x - y == x) {
            return x;
        }

        if (y - z == y) {
            double factor;
            if (x > HYPOT_MAX_MAG) {
                x *= 1.0 / HYPOT_FACTOR;
                y *= 1.0 / HYPOT_FACTOR;
                factor = HYPOT_FACTOR;
            } else if (y < 1.0 / HYPOT_MAX_MAG) {
                x *= HYPOT_FACTOR;
                y *= HYPOT_FACTOR;
                factor = 1.0 / HYPOT_FACTOR;
            } else {
                factor = 1.0;
            }

            return factor * sqrt(x * x + y * y);
        } else {
            double factor;
            if (x > HYPOT_MAX_MAG) {
                x *= 1.0 / HYPOT_FACTOR;
                y *= 1.0 / HYPOT_FACTOR;
                z *= 1.0 / HYPOT_FACTOR;
                factor = HYPOT_FACTOR;
            } else if (z < 1.0 / HYPOT_MAX_MAG) {
                x *= HYPOT_FACTOR;
                y *= HYPOT_FACTOR;
                z *= HYPOT_FACTOR;
                factor = 1.0 / HYPOT_FACTOR;
            } else {
                factor = 1.0;
            }

            return factor * sqrt(x * x + (y * y + z * z));
        }
    }

    public static strictfp float floor(float value) {
        int exponent = getExponent(value);
        if (exponent < 0) {
            return value < 0.0F ? -1.0F : 0.0F * value;
        } else if (exponent < 23) {
            int bits = Float.floatToRawIntBits(value);
            int anteCommaBits = bits & -8388608 >> exponent;
            return value < 0.0F && anteCommaBits != bits ? Float.intBitsToFloat(anteCommaBits) - 1.0F : Float.intBitsToFloat(anteCommaBits);
        } else {
            return value;
        }
    }

    public static strictfp double floor(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.floor(value);
        }

        double valueAbs = Math.abs(value);
        if (valueAbs <= 2.147483647E9) {
            if (value > 0.0) {
                return (int) value;
            } else if (value < 0.0) {
                double anteCommaDigits = (int) value;
                return value != anteCommaDigits ? anteCommaDigits - 1.0 : anteCommaDigits;
            } else {
                return value;
            }
        } else if (valueAbs < TWO_POW_52) {
            double highPart = (int) (value * TWO_POW_N26) * TWO_POW_26;
            if (value > 0.0) {
                return highPart + (int) (value - highPart);
            }

            double anteCommaDigits = highPart + (int) (value - highPart);
            return value != anteCommaDigits ? anteCommaDigits - 1.0 : anteCommaDigits;
        } else {
            return value;
        }
    }

    public static strictfp float ceil(float value) {
        return -floor(-value);
    }

    public static strictfp double ceil(double value) {
        return USE_JDK_MATH ? StrictMath.ceil(value) : -floor(-value);
    }

    public static strictfp int round(float value) {
        int bits = Float.floatToRawIntBits(value);
        int biasedExp = bits >> 23 & 0xFF;
        int shift = 149 - biasedExp;
        if ((shift & -32) == 0) {
            int bitsSignum = (bits >> 31 << 1) + 1;
            int extendedMantissa = (8388608 | bits & 8388607) * bitsSignum;
            return (extendedMantissa >> shift) + 1 >> 1;
        } else {
            return (int) value;
        }
    }

    public static strictfp long round(double value) {
        long bits = Double.doubleToRawLongBits(value);
        int biasedExp = (int) (bits >> 52) & 2047;
        int shift = 1074 - biasedExp;
        if ((shift & -64) == 0) {
            long bitsSignum = (bits >> 63 << 1) + 1L;
            long extendedMantissa = (4503599627370496L | bits & 4503599627370495L) * bitsSignum;
            return (extendedMantissa >> shift) + 1L >> 1;
        } else if (Math.abs(value) >= 9.223372E18F) {
            return value < 0.0 ? Long.MIN_VALUE : Long.MAX_VALUE;
        } else {
            return (long) value;
        }
    }

    public static strictfp int roundEven(float value) {
        int sign = signFromBit(value);
        value = Math.abs(value);
        if (value < TWO_POW_23_F) {
            value = value + TWO_POW_23_F - TWO_POW_23_F;
            return sign * (int) value;
        } else {
            return value < 2.1474836E9F ? sign * (int) value : (int) (sign * value);
        }
    }

    public static strictfp long roundEven(double value) {
        int sign = (int) signFromBit(value);
        value = Math.abs(value);
        if (value < TWO_POW_52) {
            value = value + TWO_POW_52 - TWO_POW_52;
        }

        return value <= 2.147483647E9 ? sign * (int) value : (long) (sign * value);
    }

    public static strictfp float rint(float value) {
        int sign = signFromBit(value);
        value = Math.abs(value);
        if (value < TWO_POW_23_F) {
            value = TWO_POW_23_F + value - TWO_POW_23_F;
        }

        return sign * value;
    }

    public static strictfp double rint(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.rint(value);
        }

        int sign = (int) signFromBit(value);
        value = Math.abs(value);
        if (value < TWO_POW_52) {
            value = TWO_POW_52 + value - TWO_POW_52;
        }

        return sign * value;
    }

    public static strictfp int floorToInt(double value) {
        int valueInt = (int) value;
        if (value < 0.0) {
            if (value == valueInt) {
                return valueInt;
            } else {
                return valueInt == Integer.MIN_VALUE ? valueInt : valueInt - 1;
            }
        } else {
            return valueInt;
        }
    }

    public static strictfp int ceilToInt(double value) {
        int valueInt = (int) value;
        if (value > 0.0) {
            if (value == valueInt) {
                return valueInt;
            } else {
                return valueInt == Integer.MAX_VALUE ? valueInt : valueInt + 1;
            }
        } else {
            return valueInt;
        }
    }

    public static strictfp int roundToInt(double value) {
        return NumbersUtils.toInt(round(value));
    }

    public static strictfp int roundEvenToInt(double value) {
        int sign = (int) signFromBit(value);
        value = Math.abs(value);
        value = value + TWO_POW_52 - TWO_POW_52;
        return (int) (sign * value);
    }

    public static strictfp float toRange(float min, float max, float value) {
        return NumbersUtils.toRange(min, max, value);
    }

    public static strictfp double toRange(double min, double max, double value) {
        return NumbersUtils.toRange(min, max, value);
    }

    public static strictfp double remainder(double dividend, double divisor) {
        if (Double.isInfinite(divisor)) {
            return Double.isInfinite(dividend) ? Double.NaN : dividend;
        }

        double value = dividend % divisor;
        return Math.abs(value + value) > Math.abs(divisor) ? value + (value > 0.0 ? -Math.abs(divisor) : Math.abs(divisor)) : value;
    }

    public static strictfp double normalizeMinusPiPi(double angle) {
        return angle >= -Math.PI && angle <= Math.PI ? angle : remainderTwoPi(angle);
    }

    public static strictfp double normalizeMinusPiPiFast(double angle) {
        return angle >= -Math.PI && angle <= Math.PI ? angle : remainderTwoPiFast(angle);
    }

    public static strictfp double normalizeZeroTwoPi(double angle) {
        if (angle >= 0.0 && angle <= Math.PI * 2) {
            return angle;
        }

        angle = remainderTwoPi(angle);
        return angle < 0.0 ? angle + TWOPI_LO + TWOPI_HI : angle;
    }

    public static strictfp double normalizeZeroTwoPiFast(double angle) {
        if (angle >= 0.0 && angle <= Math.PI * 2) {
            return angle;
        }

        angle = remainderTwoPiFast(angle);
        return angle < 0.0 ? angle + TWOPI_LO + TWOPI_HI : angle;
    }

    public static strictfp double normalizeMinusHalfPiHalfPi(double angle) {
        return angle >= -Math.PI / 2 && angle <= Math.PI / 2 ? angle : remainderPi(angle);
    }

    public static strictfp double normalizeMinusHalfPiHalfPiFast(double angle) {
        return angle >= -Math.PI / 2 && angle <= Math.PI / 2 ? angle : remainderPiFast(angle);
    }

    public static strictfp boolean isNaNOrInfinite(float value) {
        return NumbersUtils.isNaNOrInfinite(value);
    }

    public static strictfp boolean isNaNOrInfinite(double value) {
        return NumbersUtils.isNaNOrInfinite(value);
    }

    public static strictfp int getExponent(float value) {
        return (Float.floatToRawIntBits(value) >> 23 & 0xFF) - 127;
    }

    public static strictfp int getExponent(double value) {
        return ((int) (Double.doubleToRawLongBits(value) >> 52) & 2047) - 1023;
    }

    public static strictfp float signum(float value) {
        if (USE_JDK_MATH) {
            return StrictMath.signum(value);
        } else {
            return value != 0.0F && value == value ? signFromBit(value) : value;
        }
    }

    public static strictfp double signum(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.signum(value);
        } else {
            return value != 0.0 && value == value ? (int) signFromBit(value) : value;
        }
    }

    public static strictfp int signFromBit(float value) {
        return Float.floatToRawIntBits(value) >> 30 | 1;
    }

    public static strictfp long signFromBit(double value) {
        return Double.doubleToRawLongBits(value) >> 62 | 1L;
    }

    public static strictfp float copySign(float magnitude, float sign) {
        return Float.intBitsToFloat(Float.floatToRawIntBits(sign != sign ? 1.0F : sign) & -2147483648 | Float.floatToRawIntBits(magnitude) & 2147483647);
    }

    public static strictfp double copySign(double magnitude, double sign) {
        return Double.longBitsToDouble(
                Double.doubleToRawLongBits(sign != sign ? 1.0 : sign) & Long.MIN_VALUE | Double.doubleToRawLongBits(magnitude) & Long.MAX_VALUE
        );
    }

    public static strictfp float ulp(float value) {
        if (USE_JDK_MATH) {
            return StrictMath.ulp(value);
        } else {
            int exponent = getExponent(value);
            if (exponent >= -103) {
                return exponent == 128 ? Math.abs(value) : Float.intBitsToFloat(exponent + 104 << 23);
            } else {
                return exponent == -127 ? Float.MIN_VALUE : Float.intBitsToFloat(1 << exponent - -126);
            }
        }
    }

    public static strictfp double ulp(double value) {
        if (USE_JDK_MATH) {
            return StrictMath.ulp(value);
        } else {
            int exponent = getExponent(value);
            if (exponent >= -970) {
                return exponent == 1024 ? Math.abs(value) : Double.longBitsToDouble(exponent + 971L << 52);
            } else {
                return exponent == -1023 ? Double.MIN_VALUE : Double.longBitsToDouble(1L << exponent - -1022);
            }
        }
    }

    public static strictfp float nextAfter(float start, double direction) {
        if (direction < start) {
            if (start == 0.0F) {
                return -Float.MIN_VALUE;
            }

            int bits = Float.floatToRawIntBits(start);
            return Float.intBitsToFloat(bits + (bits > 0 ? -1 : 1));
        } else if (direction > start) {
            int bits = Float.floatToRawIntBits(start + 0.0F);
            return Float.intBitsToFloat(bits + (bits >= 0 ? 1 : -1));
        } else {
            return start == direction ? (float) direction : start + (float) direction;
        }
    }

    public static strictfp double nextAfter(double start, double direction) {
        if (direction < start) {
            if (start == 0.0) {
                return -Double.MIN_VALUE;
            }

            long bits = Double.doubleToRawLongBits(start);
            return Double.longBitsToDouble(bits + (bits > 0L ? -1 : 1));
        } else if (direction > start) {
            long bits = Double.doubleToRawLongBits(start + 0.0);
            return Double.longBitsToDouble(bits + (bits >= 0L ? 1 : -1));
        } else {
            return start == direction ? direction : start + direction;
        }
    }

    public static strictfp float nextDown(float start) {
        if (start > Float.NEGATIVE_INFINITY) {
            if (start == 0.0F) {
                return -Float.MIN_VALUE;
            }

            int bits = Float.floatToRawIntBits(start);
            return Float.intBitsToFloat(bits + (bits > 0 ? -1 : 1));
        } else {
            return start == Float.NEGATIVE_INFINITY ? Float.NEGATIVE_INFINITY : start;
        }
    }

    public static strictfp double nextDown(double start) {
        if (start > Double.NEGATIVE_INFINITY) {
            if (start == 0.0) {
                return -Double.MIN_VALUE;
            }

            long bits = Double.doubleToRawLongBits(start);
            return Double.longBitsToDouble(bits + (bits > 0L ? -1 : 1));
        } else {
            return start == Double.NEGATIVE_INFINITY ? Double.NEGATIVE_INFINITY : start;
        }
    }

    public static strictfp float nextUp(float start) {
        if (start < Float.POSITIVE_INFINITY) {
            int bits = Float.floatToRawIntBits(start + 0.0F);
            return Float.intBitsToFloat(bits + (bits >= 0 ? 1 : -1));
        } else {
            return start == Float.POSITIVE_INFINITY ? Float.POSITIVE_INFINITY : start;
        }
    }

    public static strictfp double nextUp(double start) {
        if (start < Double.POSITIVE_INFINITY) {
            long bits = Double.doubleToRawLongBits(start + 0.0);
            return Double.longBitsToDouble(bits + (bits >= 0L ? 1 : -1));
        } else {
            return start == Double.POSITIVE_INFINITY ? Double.POSITIVE_INFINITY : start;
        }
    }

    public static strictfp float scalb(float value, int scaleFactor) {
        int MAX_SCALE = 278;
        scaleFactor = Math.max(Math.min(scaleFactor, 278), -278);
        return (float) (value * twoPowNormal(scaleFactor));
    }

    public static strictfp double scalb(double value, int scaleFactor) {
        if (scaleFactor > -1023 && scaleFactor <= 1023) {
            return value * twoPowNormal(scaleFactor);
        }

        int MAX_SCALE = 2099;
        int scaleIncrement;
        double exponentDelta;
        if (scaleFactor < 0) {
            scaleFactor = Math.max(scaleFactor, -2099);
            scaleIncrement = -512;
            exponentDelta = TWO_POW_N512;
        } else {
            scaleFactor = Math.min(scaleFactor, 2099);
            scaleIncrement = 512;
            exponentDelta = TWO_POW_512;
        }

        int t = scaleFactor >> 8 >>> 23;
        int exponentAdjust = (scaleFactor + t & 511) - t;
        value *= twoPowNormal(exponentAdjust);

        for (int var11 = scaleFactor - exponentAdjust; var11 != 0; var11 -= scaleIncrement) {
            value *= exponentDelta;
        }

        return value;
    }

    public static strictfp float abs(float a) {
        return StrictMath.abs(a);
    }

    public static strictfp double abs(double a) {
        return StrictMath.abs(a);
    }

    public static strictfp float min(float a, float b) {
        return StrictMath.min(a, b);
    }

    public static strictfp double min(double a, double b) {
        return StrictMath.min(a, b);
    }

    public static strictfp float max(float a, float b) {
        return StrictMath.max(a, b);
    }

    public static strictfp double max(double a, double b) {
        return StrictMath.max(a, b);
    }

    public static strictfp double IEEEremainder(double f1, double f2) {
        return StrictMath.IEEEremainder(f1, f2);
    }

    public static strictfp double random() {
        return StrictMath.random();
    }

    private static strictfp double remainderTwoPi(double angle) {
        if (USE_JDK_MATH) {
            return jdkRemainderTwoPi(angle);
        }

        boolean negateResult = false;
        if (angle < 0.0) {
            angle = -angle;
            negateResult = true;
        }

        if (angle <= 4.0 * NORMALIZE_ANGLE_MAX_MEDIUM_DOUBLE_PIO2) {
            double fn = (int) (angle * TWOPI_INV + 0.5);
            angle = angle - fn * TWOPI_HI - fn * TWOPI_LO;
            if (angle < -Math.PI) {
                angle = angle + TWOPI_HI + TWOPI_LO;
            } else if (angle > Math.PI) {
                angle = angle - TWOPI_HI - TWOPI_LO;
            }

            return negateResult ? -angle : angle;
        } else if (angle < Double.POSITIVE_INFINITY) {
            angle = heavyRemainderTwoPi(angle);
            return negateResult ? -angle : angle;
        } else {
            return Double.NaN;
        }
    }

    private static strictfp double remainderPi(double angle) {
        if (USE_JDK_MATH) {
            return jdkRemainderPi(angle);
        }

        boolean negateResult = false;
        if (angle < 0.0) {
            angle = -angle;
            negateResult = true;
        }

        if (angle <= 2.0 * NORMALIZE_ANGLE_MAX_MEDIUM_DOUBLE_PIO2) {
            double fn = (int) (angle * PI_INV + 0.5);
            angle = angle - fn * PI_HI - fn * PI_LO;
            if (angle < -Math.PI / 2) {
                angle = angle + PI_HI + PI_LO;
            } else if (angle > Math.PI / 2) {
                angle = angle - PI_HI - PI_LO;
            }

            return negateResult ? -angle : angle;
        } else if (angle < Double.POSITIVE_INFINITY) {
            angle = heavyRemainderPi(angle);
            return negateResult ? -angle : angle;
        } else {
            return Double.NaN;
        }
    }

    private static strictfp long remainderPiO2(double angle) {
        if (USE_JDK_MATH) {
            return jdkRemainderPiO2(angle, false);
        }

        boolean negateResult = false;
        if (angle < 0.0) {
            angle = -angle;
            negateResult = true;
        }

        if (angle <= NORMALIZE_ANGLE_MAX_MEDIUM_DOUBLE_PIO2) {
            int n = (int) (angle * PIO2_INV + 0.5);
            double fn = n;
            angle = angle - fn * PIO2_HI - fn * PIO2_LO;
            if (angle < -Math.PI / 4) {
                angle = angle + PIO2_HI + PIO2_LO;
                n--;
            } else if (angle > Math.PI / 4) {
                angle = angle - PIO2_HI - PIO2_LO;
                n++;
            }

            if (negateResult) {
                angle = -angle;
            }

            return encodeRemainderAndQuadrant(angle, n & 3);
        } else {
            return angle < Double.POSITIVE_INFINITY ? heavyRemainderPiO2(angle, negateResult) : encodeRemainderAndQuadrant(Double.NaN, 0);
        }
    }

    private static strictfp double remainderTwoPiFast(double angle) {
        if (USE_JDK_MATH) {
            return jdkRemainderTwoPi(angle);
        }

        boolean negateResult = false;
        if (angle < 0.0) {
            angle = -angle;
            negateResult = true;
        }

        if (!(angle <= TWO_POW_26 * (Math.PI * 2))) {
            if (!(angle <= TWO_POW_52 * (Math.PI * 2))) {
                if (angle < Double.POSITIVE_INFINITY) {
                    return 0.0;
                }

                return Double.NaN;
            }

            double fn = (int) (angle * (TWOPI_INV / TWO_POW_26) + 0.5);
            angle = angle - fn * (TWOPI_HI * TWO_POW_26) - fn * (TWOPI_LO * TWO_POW_26);
            if (angle < 0.0) {
                angle = -angle;
                negateResult = !negateResult;
            }
        }

        double fn = (int) (angle * TWOPI_INV + 0.5);
        angle = angle - fn * TWOPI_HI - fn * TWOPI_LO;
        if (angle < -Math.PI) {
            angle = angle + TWOPI_HI + TWOPI_LO;
        } else if (angle > Math.PI) {
            angle = angle - TWOPI_HI - TWOPI_LO;
        }

        return negateResult ? -angle : angle;
    }

    private static strictfp double remainderPiFast(double angle) {
        if (USE_JDK_MATH) {
            return jdkRemainderPi(angle);
        }

        boolean negateResult = false;
        if (angle < 0.0) {
            angle = -angle;
            negateResult = true;
        }

        if (!(angle <= TWO_POW_26 * Math.PI)) {
            if (!(angle <= TWO_POW_52 * Math.PI)) {
                if (angle < Double.POSITIVE_INFINITY) {
                    return 0.0;
                }

                return Double.NaN;
            }

            double fn = (int) (angle * (PI_INV / TWO_POW_26) + 0.5);
            angle = angle - fn * (PI_HI * TWO_POW_26) - fn * (PI_LO * TWO_POW_26);
            if (angle < 0.0) {
                angle = -angle;
                negateResult = !negateResult;
            }
        }

        double fn = (int) (angle * PI_INV + 0.5);
        angle = angle - fn * PI_HI - fn * PI_LO;
        if (angle < -Math.PI / 2) {
            angle = angle + PI_HI + PI_LO;
        } else if (angle > Math.PI / 2) {
            angle = angle - PI_HI - PI_LO;
        }

        return negateResult ? -angle : angle;
    }
}
