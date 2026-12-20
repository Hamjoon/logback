package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        ContextBase context = new ContextBase();

        // 1. Date pattern contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}", context);
        boolean result1 = remover.computeParentCleaningFlag(patternWithSlashInDate);
        assertTrue("Parent cleaning should be required when date pattern contains '/'", result1);

        // 2. Literal after the date token contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/log.txt", context);
        boolean result2 = remover.computeParentCleaningFlag(patternWithSlashInLiteral);
        assertTrue("Parent cleaning should be required when literal after date token contains '/'", result2);

        // 3. Neither date pattern nor literals contain '/' → should NOT require parent cleaning
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}log.txt", context);
        boolean result3 = remover.computeParentCleaningFlag(patternWithoutSlash);
        assertFalse("Parent cleaning should NOT be required when no '/' is present", result3);
    }
}
