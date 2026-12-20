package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Helper to create a FileNamePattern with a minimal context
        ContextBase context = new ContextBase();

        // 1. Date pattern itself contains a '/' -> should require parent cleaning
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}", context);
        TimeBasedArchiveRemover remover1 = new TimeBasedArchiveRemover();
        assertTrue("Slash inside date pattern must trigger parent cleaning",
                remover1.computeParentCleaningFlag(patternWithSlashInDate));

        // 2. Literal part after the date token contains a '/' -> should require parent cleaning
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/log-%i", context);
        TimeBasedArchiveRemover remover2 = new TimeBasedArchiveRemover();
        assertTrue("Slash in literal after date token must trigger parent cleaning",
                remover2.computeParentCleaningFlag(patternWithSlashInLiteral));

        // 3. No '/' anywhere in the pattern -> should NOT require parent cleaning
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}-log-%i", context);
        TimeBasedArchiveRemover remover3 = new TimeBasedArchiveRemover();
        assertFalse("Pattern without any slash must NOT trigger parent cleaning",
                remover3.computeParentCleaningFlag(patternWithoutSlash));
    }
}
