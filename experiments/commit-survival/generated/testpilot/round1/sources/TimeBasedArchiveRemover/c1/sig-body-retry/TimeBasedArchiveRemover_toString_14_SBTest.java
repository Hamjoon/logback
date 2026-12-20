package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_toString_14_SBTest {

    @Test
    public void testToString() {
        // Arrange: the constructor requires a FileNamePattern and a RollingCalendar.
        // For the purpose of this test we can safely pass null values because the
        // toString() implementation does not depend on them.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, null);

        // Act
        String result = remover.toString();

        // Assert
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", result);
    }
}
