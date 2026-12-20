package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import java.util.function.Function;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBDTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Helper to create a FileNamePattern with a fresh context
        Function<String, FileNamePattern> patternFactory = patternStr ->
                new FileNamePattern(patternStr, new ContextBase());

        // A dummy pattern/rolling calendar needed for the remover's constructor
        FileNamePattern dummyPattern = patternFactory.apply("%d{yyyy-MM-dd}");
        RollingCalendar dummyCalendar = new RollingCalendar(dummyPattern, new ContextBase());

        // The remover instance (the actual pattern passed to computeParentCleaningFlag is supplied per‑assertion)
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(dummyPattern, dummyCalendar);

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
