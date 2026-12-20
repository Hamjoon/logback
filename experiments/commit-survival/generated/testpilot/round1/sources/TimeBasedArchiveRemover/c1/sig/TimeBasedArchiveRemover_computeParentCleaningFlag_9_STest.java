package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_STest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange – a pattern that contains a directory element after the date token
        ContextBase context = new ContextBase();
        FileNamePattern patternWithParent = new FileNamePattern("logs/%d{yyyy-MM-dd}/app.log", context);
        FileNamePattern patternWithoutParent = new FileNamePattern("logs/app-%d{yyyy-MM-dd}.log", context);

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Act
        boolean flagWithParent = remover.computeParentCleaningFlag(patternWithParent);
        boolean flagWithoutParent = remover.computeParentCleaningFlag(patternWithoutParent);

        // Assert
        assertThat("Pattern containing a parent directory should yield true", flagWithParent, is(true));
        assertThat("Pattern without a parent directory should yield false", flagWithoutParent, is(false));
    }
}
