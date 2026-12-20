package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class StatusUtil_diff_20_SBTest {

    @Test
    public void testDiff() {
        // -----------------------------------------------------------------
        // 1. Identical statuses – diff should be empty
        // -----------------------------------------------------------------
        Status leftIdentical = mock(Status.class);
        Status rightIdentical = mock(Status.class);
        when(leftIdentical.getLevel()).thenReturn(Status.INFO);
        when(leftIdentical.getTimestamp()).thenReturn(1000L);
        when(leftIdentical.getMessage()).thenReturn("same");
        when(rightIdentical.getLevel()).thenReturn(Status.INFO);
        when(rightIdentical.getTimestamp()).thenReturn(1000L);
        when(rightIdentical.getMessage()).thenReturn("same");

        assertEquals("Diff should be empty for identical statuses",
                     "", StatusUtil.diff(leftIdentical, rightIdentical));

        // -----------------------------------------------------------------
        // 2. Different level – diff should contain the level information
        // -----------------------------------------------------------------
        Status leftLevel = mock(Status.class);
        Status rightLevel = mock(Status.class);
        when(leftLevel.getLevel()).thenReturn(Status.INFO);
        when(leftLevel.getTimestamp()).thenReturn(2000L);
        when(leftLevel.getMessage()).thenReturn("msg");
        when(rightLevel.getLevel()).thenReturn(Status.WARN);
        when(rightLevel.getTimestamp()).thenReturn(2000L);
        when(rightLevel.getMessage()).thenReturn("msg");

        String diffLevel = StatusUtil.diff(leftLevel, rightLevel);
        assertThat("Diff must mention left.level", diffLevel, Matchers.containsString("left.level"));
        assertThat("Diff must contain left level value", diffLevel,
                   Matchers.containsString(String.valueOf(Status.INFO)));
        assertThat("Diff must contain right level value", diffLevel,
                   Matchers.containsString(String.valueOf(Status.WARN)));

        // -----------------------------------------------------------------
        // 3. Different timestamp and message – diff should contain both
        // -----------------------------------------------------------------
        Status leftAll = mock(Status.class);
        Status rightAll = mock(Status.class);
        when(leftAll.getLevel()).thenReturn(Status.ERROR);
        when(leftAll.getTimestamp()).thenReturn(3000L);
        when(leftAll.getMessage()).thenReturn("leftMsg");
        when(rightAll.getLevel()).thenReturn(Status.ERROR);
        when(rightAll.getTimestamp()).thenReturn(4000L);
        when(rightAll.getMessage()).thenReturn("rightMsg");

        String diffAll = StatusUtil.diff(leftAll, rightAll);
        assertThat("Diff must mention left.timestamp", diffAll,
                   Matchers.containsString("left.timestamp"));
        assertThat("Diff must contain left timestamp value", diffAll,
                   Matchers.containsString("3000"));
        assertThat("Diff must contain right timestamp value", diffAll,
                   Matchers.containsString("4000"));
        assertThat("Diff must mention left.message", diffAll,
                   Matchers.containsString("left.message"));
        assertThat("Diff must contain left message", diffAll,
                   Matchers.containsString("leftMsg"));
        assertThat("Diff must contain right message", diffAll,
                   Matchers.containsString("rightMsg"));
    }
}
