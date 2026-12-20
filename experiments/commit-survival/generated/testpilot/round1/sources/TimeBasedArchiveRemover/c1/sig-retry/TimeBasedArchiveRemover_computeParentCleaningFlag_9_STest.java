package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_STest {

    @Test
    public void testComputeParentCleaningFlag() {
        // Arrange – a pattern that contains a directory element after the date token
        ContextBase context = new ContextBase();

        FileNamePattern patternWithParent = new FileNamePattern("logs/%d{yyyy-MM-dd}/app.log", context);
        FileNamePattern patternWithoutParent = new FileNamePattern("logs/app-%d{yyyy-MM-dd}.log", context);

        // RollingCalendar needs the same pattern and context used for the remover
        RollingCalendar rcWithParent = new RollingCalendar(patternWithParent, context);
        RollingCalendar rcWithoutParent = new RollingCalendar(patternWithoutParent, context);

        // TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar
        TimeBasedArchiveRemover removerWithParent = new TimeBasedArchiveRemover(patternWithParent, rcWithParent);
        TimeBasedArchiveRemover removerWithoutParent = new TimeBasedArchiveRemover(patternWithoutParent, rcWithoutParent);

        // Act
        boolean flagWithParent = removerWithParent.computeParentCleaningFlag(patternWithParent);
        boolean flagWithoutParent = removerWithoutParent.computeParentCleaningFlag(patternWithoutParent);

        // Assert
        assertThat("Pattern containing a parent directory should yield true", flagWithParent, is(true));
        assertThat("Pattern without a parent directory should yield false", flagWithoutParent, is(false));
    }
}
