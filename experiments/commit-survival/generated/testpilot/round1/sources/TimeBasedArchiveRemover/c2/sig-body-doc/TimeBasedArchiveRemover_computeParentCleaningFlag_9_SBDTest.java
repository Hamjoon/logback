package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBDTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Prepare a remover (no special configuration needed)
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Helper to create a FileNamePattern with a simple Context
        ContextBase context = new ContextBase();

        // 1. Date pattern itself contains a '/' -> should require parent cleaning
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}.log", context);
        assertTrue("Pattern with '/' inside date token should return true",
                remover.computeParentCleaningFlag(patternWithSlashInDate));

        // 2. Date pattern does NOT contain '/', but a literal after the date does -> should require parent cleaning
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/logfile.log", context);
        assertTrue("Pattern with '/' in literal after date token should return true",
                remover.computeParentCleaningFlag(patternWithSlashInLiteral));

        // 3. Neither date pattern nor any literal contains '/' -> should NOT require parent cleaning
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}.log", context);
        assertFalse("Pattern without any '/' should return false",
                remover.computeParentCleaningFlag(patternWithoutSlash));
    }
}
