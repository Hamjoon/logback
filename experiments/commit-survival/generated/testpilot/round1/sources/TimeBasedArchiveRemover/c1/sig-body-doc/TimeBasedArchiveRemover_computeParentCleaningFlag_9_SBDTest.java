package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedArchiveRemover#computeParentCleaningFlag(FileNamePattern)}.
 */
public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SBDTest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Mock a Logback Context – required by FileNamePattern and TimeBasedArchiveRemover
        Context mockContext = Mockito.mock(Context.class);

        // Instance under test
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        remover.setContext(mockContext);

        // 1. Date pattern itself contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInDate = new FileNamePattern("%d{yyyy/MM/dd}.log", mockContext);
        assertTrue("Slash inside date pattern must trigger parent cleaning",
                remover.computeParentCleaningFlag(patternWithSlashInDate));

        // 2. Literal part after the date token contains a '/' → should require parent cleaning
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/log-%i.txt", mockContext);
        assertTrue("Slash in literal after date token must trigger parent cleaning",
                remover.computeParentCleaningFlag(patternWithSlashInLiteral));

        // 3. No '/' anywhere in the pattern → should NOT require parent cleaning
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}.log", mockContext);
        assertFalse("Pattern without any slash must NOT trigger parent cleaning",
                remover.computeParentCleaningFlag(patternWithoutSlash));
    }
}
