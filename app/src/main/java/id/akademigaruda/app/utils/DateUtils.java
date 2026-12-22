package id.akademigaruda.app.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {

    private static final Locale LOCALE_ID = new Locale("id", "ID");
    private static final SimpleDateFormat ISO_DATE = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private static final SimpleDateFormat DISPLAY_FULL = new SimpleDateFormat("EEEE, dd MMM yyyy", LOCALE_ID);
    private static final SimpleDateFormat DISPLAY_SHORT = new SimpleDateFormat("dd MMM yyyy", LOCALE_ID);
    private static final SimpleDateFormat DISPLAY_CHART = new SimpleDateFormat("dd MMM", LOCALE_ID);
    private static final SimpleDateFormat DISPLAY_DAY = new SimpleDateFormat("EEEE", LOCALE_ID);

    private DateUtils() {
    }

    public static String todayIso() {
        return ISO_DATE.format(new Date());
    }

    public static String toIso(int year, int monthZeroIndexed, int dayOfMonth) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, monthZeroIndexed, dayOfMonth);
        return ISO_DATE.format(cal.getTime());
    }

    public static String formatFull(String isoDate) {
        Date d = parseIso(isoDate);
        return d != null ? DISPLAY_FULL.format(d) : (isoDate != null ? isoDate : "-");
    }

    public static String formatShort(String isoDate) {
        Date d = parseIso(isoDate);
        return d != null ? DISPLAY_SHORT.format(d) : (isoDate != null ? isoDate : "-");
    }

    public static String formatChartLabel(String isoDate) {
        Date d = parseIso(isoDate);
        return d != null ? DISPLAY_CHART.format(d) : (isoDate != null ? isoDate : "");
    }

    public static String formatDayAndTime(String isoDate, String jam) {
        Date d = parseIso(isoDate);
        String day = d != null ? DISPLAY_DAY.format(d) : (isoDate != null ? isoDate : "-");
        if (jam != null && !jam.isEmpty()) {
            return day + ", " + jam + " WIB";
        }
        return day;
    }

    public static boolean isWithinCurrentWeek(String isoDate) {
        Date d = parseIso(isoDate);
        if (d == null) return false;
        Calendar now = Calendar.getInstance();
        Calendar start = (Calendar) now.clone();
        start.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = (Calendar) start.clone();
        end.add(Calendar.DAY_OF_YEAR, 7);

        return !d.before(start.getTime()) && d.before(end.getTime());
    }

    public static boolean isWithinLastThreeMonths(String isoDate) {
        Date d = parseIso(isoDate);
        if (d == null) return false;
        Calendar limit = Calendar.getInstance();
        limit.add(Calendar.MONTH, -3);
        limit.set(Calendar.HOUR_OF_DAY, 0);
        limit.set(Calendar.MINUTE, 0);
        limit.set(Calendar.SECOND, 0);
        limit.set(Calendar.MILLISECOND, 0);
        return !d.before(limit.getTime());
    }

    public static Date parseIso(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) return null;
        try {
            return ISO_DATE.parse(isoDate.trim());
        } catch (ParseException e) {
            return null;
        }
    }
}
