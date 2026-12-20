package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_STest {

    @Test
    public void testGetPeriodOffsetForDeletionTarget() {
        // -----------------------------------------------------------------
        // 1. Create the minimal objects required by the TimeBasedArchiveRemover
        // -----------------------------------------------------------------
        // A simple file name pattern – the actual pattern does not matter for
        // this test because we never trigger any file‑system activity.
        FileNamePattern fileNamePattern = new FileNamePattern(
                "test-%d{yyyy-MM-dd}.log", new ContextBase());

        // RollingCalendar is a concrete helper that only needs the pattern.
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern);

        // Construct the remover with the required arguments.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // -----------------------------------------------------------------
        // 2. Verify the default configuration (maxHistory = UNBOUNDED, cleanHistoryOnStart = false)
        // -----------------------------------------------------------------
        assertEquals("Default period offset should be UNBOUNDED_HISTORY",
                CoreConstants.UNBOUNDED_HISTORY,
                remover.getPeriodOffsetForDeletionTarget());

        // -----------------------------------------------------------------
        // 3. Set a bounded maxHistory and verify the returned offset matches it
        // -----------------------------------------------------------------
        remover.setMaxHistory(5);
        remover.setCleanHistoryOnStart(false);
        assertEquals("Period offset should equal maxHistory when cleanHistoryOnStart is false",
                5,
                remover.getPeriodOffsetForDeletionTarget());

        // -----------------------------------------------------------------
        // 4. Enable cleanHistoryOnStart – the offset should be one less than maxHistory
        // -----------------------------------------------------------------
        remover.setCleanHistoryOnStart(true);
        assertEquals("Period offset should be maxHistory - 1 when cleanHistoryOnStart is true",
                4,
                remover.getPeriodOffsetForDeletionTarget());
    }
}
