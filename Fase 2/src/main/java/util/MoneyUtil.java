package util;

import org.bson.types.Decimal128;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Conversão entre {@link BigDecimal} (Java) e {@link Decimal128} (MongoDB)
 * para valores monetários com precisão decimal.
 */
public class MoneyUtil {

    private static final int SCALE = 2;

    private MoneyUtil() {
    }

    public static Decimal128 toDecimal128(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return new Decimal128(value.setScale(SCALE, RoundingMode.HALF_UP));
    }

    public static BigDecimal toBigDecimal(Decimal128 value) {
        if (value == null) {
            return null;
        }
        return value.bigDecimalValue().setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Decimal128 decimal128) {
            return toBigDecimal(decimal128);
        }
        if (value instanceof BigDecimal bigDecimal) {
            return bigDecimal.setScale(SCALE, RoundingMode.HALF_UP);
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue()).setScale(SCALE, RoundingMode.HALF_UP);
        }
        return new BigDecimal(value.toString()).setScale(SCALE, RoundingMode.HALF_UP);
    }
}
