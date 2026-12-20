package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_diff_20_SBTest {

    @Test
    public void testDiff() {
        // ----- scenario 1: all fields differ -----
        InfoStatus left = new InfoStatus("msg", null);
        left.setTimestamp(1_000L);               // explicit timestamp

        WarnStatus right = new WarnStatus("msg2", null);
        right.setTimestamp(2_000L);              // explicit timestamp

        String diff = StatusUtil.diff(left, right);
        String expected = " left.level 20000 != right.level 30000"
                + " left.timestamp 1000 != right.timestamp 2000"
                + " left.message msg != right.message msg2";
        assertEquals("Diff should report differences in level, timestamp and message", expected, diff);

        // ----- scenario 2: no differences -----
        InfoStatus leftSame = new InfoStatus("same", null);
        leftSame.setTimestamp(5_000L);
        InfoStatus rightSame = new InfoStatus("same", null);
        rightSame.setTimestamp(5_000L);

        String diffSame = StatusUtil.diff(leftSame, rightSame);
        assertEquals("Diff should be empty when statuses are identical", "", diffSame);
    }
}
