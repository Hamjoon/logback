package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_STest {

    @Test
    public void testGetPeriodOffsetForDeletionTarget() {
        // Create an instance of the class under test.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // 1. Default configuration – maxHistory is UNBOUNDED (Integer.MAX_VALUE) and
        //    cleanHistoryOnStart is false. The method should return the current maxHistory.
        assertEquals("Default period offset should be UNBOUNDED_HISTORY",
                CoreConstants.UNBOUNDED_HISTORY,
                remover.getPeriodOffsetForDeletionTarget());

        // 2. Set a bounded maxHistory and verify the returned offset matches it.
        remover.maxHistory = 5;
        remover.cleanHistoryOnStart = false;
        assertEquals("Period offset should equal maxHistory when cleanHistoryOnStart is false",
                5,
                remover.getPeriodOffsetForDeletionTarget());

        // 3. Enable cleanHistoryOnStart – the offset should be one less than maxHistory.
        remover.cleanHistoryOnStart = true;
        assertEquals("Period offset should be maxHistory - 1 when cleanHistoryOnStart is true",
                4,
                remover.getPeriodOffsetForDeletionTarget());
    }
}
