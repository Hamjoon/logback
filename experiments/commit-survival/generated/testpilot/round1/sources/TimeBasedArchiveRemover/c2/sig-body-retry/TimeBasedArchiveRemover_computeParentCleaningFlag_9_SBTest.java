package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBTest {

    /**
     * Helper method that creates a {@link TimeBasedArchiveRemover} instance.
     * The constructor of {@code TimeBasedArchiveRemover} requires a {@link FileNamePattern}
     * and a {@link RollingCalendar}.  For the purpose of this test the concrete values
     * of those arguments are irrelevant because {@code computeParentCleaningFlag}
     * works only on the {@link FileNamePattern} passed to the method.
     */
    private TimeBasedArchiveRemover createRemover(FileNamePattern dummyPattern) {
        RollingCalendar rc = new RollingCalendar(dummyPattern, false);
        return new TimeBasedArchiveRemover(dummyPattern, rc);
    }

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange: a dummy pattern needed only for the remover's construction
        ContextBase context = new ContextBase();
        FileNamePattern dummyPattern = new FileNamePattern("%d{yyyy-MM-dd}", context);
        TimeBasedArchiveRemover remover = createRemover(dummyPattern);

        // 1. Date pattern itself contains a '/' → parent cleaning required
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}", context);
        assertTrue("Should require parent cleaning when date pattern contains '/'",
                remover.computeParentCleaningFlag(patternWithSlashInDate));

        // 2. Date pattern does NOT contain '/', but a literal after the date does → parent cleaning required
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/log-%i.txt", context);
        assertTrue("Should require parent cleaning when a literal after the date contains '/'",
                remover.computeParentCleaningFlag(patternWithSlashInLiteral));

        // 3. Neither date pattern nor any following literal contains '/' → no parent cleaning needed
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}log-%i.txt", context);
        assertFalse("Should NOT require parent cleaning when no '/' appears in pattern",
                remover.computeParentCleaningFlag(patternWithoutSlash));
    }
}
