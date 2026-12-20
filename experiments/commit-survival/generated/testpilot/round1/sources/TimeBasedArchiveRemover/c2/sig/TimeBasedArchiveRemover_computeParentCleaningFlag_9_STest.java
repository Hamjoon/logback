package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_STest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange: create a remover and several FileNamePattern instances
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // 1. Pattern without any parent directory after the date token – should be false
        FileNamePattern patternNoParent = new FileNamePattern(
                "logs/app-%d{yyyy-MM-dd}.log", new ContextBase());
        boolean flagNoParent = remover.computeParentCleaningFlag(patternNoParent);
        assertFalse("Expected false when no parent directory follows the date token", flagNoParent);

        // 2. Pattern that contains a parent directory after the date token – should be true
        FileNamePattern patternWithParent = new FileNamePattern(
                "logs/%d{yyyy-MM-dd}/app.log", new ContextBase());
        boolean flagWithParent = remover.computeParentCleaningFlag(patternWithParent);
        assertTrue("Expected true when a parent directory follows the date token", flagWithParent);

        // 3. Pattern that does not contain a date token at all – should be false
        FileNamePattern patternNoDate = new FileNamePattern(
                "logs/app.log", new ContextBase());
        boolean flagNoDate = remover.computeParentCleaningFlag(patternNoDate);
        assertFalse("Expected false when the pattern does not contain a date token", flagNoDate);
    }
}
