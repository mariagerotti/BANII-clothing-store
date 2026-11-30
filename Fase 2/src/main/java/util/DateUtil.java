package util;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Conversão entre {@link LocalDate} (Java) e {@link Date} (MongoDB).
 * As datas de compra/venda são armazenadas à meia-noite UTC.
 */
public class DateUtil {

    private DateUtil() {
    }

    public static Date toDate(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        return Date.from(localDate.atStartOfDay(ZoneOffset.UTC).toInstant());
    }

    public static LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
    }
}
