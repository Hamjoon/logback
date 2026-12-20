package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_toString_14_SBTest {

    @Test
    public void testToString() {
        // Arrange: create an instance of the class under test.
        // The constructor requires a FileNamePattern and a RollingCalendar.
        // For the purpose of this test we can safely pass null values because
        // the toString() implementation does not depend on them.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                (FileNamePattern) null,
                (RollingCalendar) null
        );

        // Act: invoke the method under test.
        String result = remover.toString();

        // Assert: verify that the returned string matches the expected constant.
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", result);
    }
}
