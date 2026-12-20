package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBDTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange: a remover instance (no special configuration needed)
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Helper to create a FileNamePattern with a fresh context
        java.util.function.Function<String, FileNamePattern> patternFactory = patternStr ->
                new FileNamePattern(patternStr, new ContextBase());

        // 1. Date pattern contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInDate = patternFactory.apply("%d{yyyy/MM/dd}.log");
        assertTrue("Pattern with '/' inside date token should require parent cleaning",
                remover.computeParentCleaningFlag(patternWithSlashInDate));

        // 2. Literal after the date token contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInLiteral = patternFactory.apply("%d{yyyy-MM-dd}/log-%i.txt");
        assertTrue("Pattern with '/' in literal after date token should require parent cleaning",
                remover.computeParentCleaningFlag(patternWithSlashInLiteral));

        // 3. No '/' anywhere in the pattern → should NOT require parent cleaning
        FileNamePattern patternWithoutSlash = patternFactory.apply("%d{yyyy-MM-dd}.log");
        assertFalse("Pattern without any '/' should not require parent cleaning",
                remover.computeParentCleaningFlag(patternWithoutSlash));
    }
}
