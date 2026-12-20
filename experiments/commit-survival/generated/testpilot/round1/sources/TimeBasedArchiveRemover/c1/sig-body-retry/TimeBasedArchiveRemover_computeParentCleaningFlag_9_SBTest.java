package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange
        ContextBase context = new ContextBase();

        // 1. Date pattern contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}", context);
        RollingCalendar rc1 = new RollingCalendar(patternWithSlashInDate, context);
        TimeBasedArchiveRemover remover1 = new TimeBasedArchiveRemover(patternWithSlashInDate, rc1);
        boolean result1 = remover1.computeParentCleaningFlag(patternWithSlashInDate);
        assertTrue("Parent cleaning should be required when date pattern contains '/'", result1);

        // 2. Literal after the date token contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/log.txt", context);
        RollingCalendar rc2 = new RollingCalendar(patternWithSlashInLiteral, context);
        TimeBasedArchiveRemover remover2 = new TimeBasedArchiveRemover(patternWithSlashInLiteral, rc2);
        boolean result2 = remover2.computeParentCleaningFlag(patternWithSlashInLiteral);
        assertTrue("Parent cleaning should be required when literal after date token contains '/'", result2);

        // 3. Neither date pattern nor literals contain '/' → should NOT require parent cleaning
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}log.txt", context);
        RollingCalendar rc3 = new RollingCalendar(patternWithoutSlash, context);
        TimeBasedArchiveRemover remover3 = new TimeBasedArchiveRemover(patternWithoutSlash, rc3);
        boolean result3 = remover3.computeParentCleaningFlag(patternWithoutSlash);
        assertFalse("Parent cleaning should NOT be required when no '/' is present", result3);
    }
}
