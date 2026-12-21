package tutorapplication.others;

public class TimeSlotUtils {

    private TimeSlotUtils() {
        throw new IllegalStateException("Utility class");
    }

    public static boolean isOverlapping(String slot1, String slot2) {
        if (slot1 == null || slot2 == null) {
            return false;
        }
        if (slot1.equalsIgnoreCase(slot2)) {
            return true;
        }

        int[] r1 = parseRange(slot1);
        int[] r2 = parseRange(slot2);
        if (r1 == null || r2 == null) {
            return false;
        }

        return r1[0] < r2[1] && r2[0] < r1[1];
    }

    private static int[] parseRange(String slot) {
        String[] parts = slot.trim().split("-");
        if (parts.length != 2) {
            return null;
        }
        int start = toMinutes(parts[0].trim());
        int end = toMinutes(parts[1].trim());
        if (start < 0 || end < 0 || start >= end) {
            return null;
        }
        return new int[]{start, end};
    }

    private static int toMinutes(String time) {
        String[] hm = time.split(":");
        try {
            int hours = Integer.parseInt(hm[0].trim());
            int minutes = hm.length == 2 ? Integer.parseInt(hm[1].trim()) : 0;
            if (hours < 0 || hours > 24 || minutes < 0 || minutes > 59) {
                return -1;
            }
            return hours * 60 + minutes;
        } catch (NumberFormatException _) {
            return -1;
        }
    }
}