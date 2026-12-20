package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StatusUtil_diff_20_SBTest {

    @Test
    public void testDiff() {
        // Create mock Status objects
        Status left = Mockito.mock(Status.class);
        Status right = Mockito.mock(Status.class);

        // Stub values that differ
        Mockito.when(left.getLevel()).thenReturn(0);
        Mockito.when(right.getLevel()).thenReturn(1);

        Mockito.when(left.getTimestamp()).thenReturn(1000L);
        Mockito.when(right.getTimestamp()).thenReturn(2000L);

        Mockito.when(left.getMessage()).thenReturn("foo");
        Mockito.when(right.getMessage()).thenReturn("bar");

        // Verify diff reports all three differences in the expected order
        String diff = StatusUtil.diff(left, right);
        String expected = " left.level 0 != right.level 1"
                        + " left.timestamp 1000 != right.timestamp 2000"
                        + " left.message foo != right.message bar";
        assertEquals(expected, diff);

        // Now make the right status identical to the left status
        Mockito.when(right.getLevel()).thenReturn(0);
        Mockito.when(right.getTimestamp()).thenReturn(1000L);
        Mockito.when(right.getMessage()).thenReturn("foo");

        // Verify diff returns an empty string when there are no differences
        String diffEqual = StatusUtil.diff(left, right);
        assertEquals("", diffEqual);
    }
}
