package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StatusUtil_diff_20_SBTest {

    /**
     * Helper that uses reflection to set the {@code timestamp} field of a {@link Status}
     * instance. The field is package‑private in Logback and has no public setter,
     * therefore we need to bypass the visibility restriction for deterministic testing.
     */
    private static void setTimestamp(Status status, long ts) {
        try {
            Field tsField = Status.class.getDeclaredField("timestamp");
            tsField.setAccessible(true);
            tsField.setLong(status, ts);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set timestamp via reflection", e);
        }
    }

    @Test
    public void testDiff() {
        // ----- scenario 1: all fields differ -----
        InfoStatus left = new InfoStatus("msg", null);
        setTimestamp(left, 1_000L);               // explicit timestamp

        WarnStatus right = new WarnStatus("msg2", null);
        setTimestamp(right, 2_000L);              // explicit timestamp

        String diff = StatusUtil.diff(left, right);
        String expected = " left.level 20000 != right.level 30000"
                + " left.timestamp 1000 != right.timestamp 2000"
                + " left.message msg != right.message msg2";
        assertEquals("Diff should report differences in level, timestamp and message", expected, diff);

        // ----- scenario 2: no differences -----
        InfoStatus leftSame = new InfoStatus("same", null);
        setTimestamp(leftSame, 5_000L);
        InfoStatus rightSame = new InfoStatus("same", null);
        setTimestamp(rightSame, 5_000L);

        String diffSame = StatusUtil.diff(leftSame, rightSame);
        assertEquals("Diff should be empty when statuses are identical", "", diffSame);
    }
}
