package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link TimeBasedArchiveRemover#computeParentCleaningFlag(FileNamePattern)}.
 */
public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_STest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Pattern where the date token is part of the file name only.
        // Expected: parent cleaning flag should be false because no date‑based sub‑directory is created.
        FileNamePattern simplePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", new ContextBase());
        RollingCalendar simpleCalendar = new RollingCalendar(simplePattern);
        TimeBasedArchiveRemover simpleRemover = new TimeBasedArchiveRemover(simplePattern, simpleCalendar);
        boolean simpleFlag = simpleRemover.computeParentCleaningFlag(simplePattern);
        assertThat("Parent cleaning should be false for simple file‑name pattern", simpleFlag, is(false));

        // Pattern where the date token appears in a directory component.
        // Expected: parent cleaning flag should be true because each date creates its own sub‑directory.
        FileNamePattern dirPattern = new FileNamePattern("logs/%d{yyyy-MM-dd}/log.txt", new ContextBase());
        RollingCalendar dirCalendar = new RollingCalendar(dirPattern);
        TimeBasedArchiveRemover dirRemover = new TimeBasedArchiveRemover(dirPattern, dirCalendar);
        boolean dirFlag = dirRemover.computeParentCleaningFlag(dirPattern);
        assertThat("Parent cleaning should be true for pattern with date token in a directory", dirFlag, is(true));
    }
}
