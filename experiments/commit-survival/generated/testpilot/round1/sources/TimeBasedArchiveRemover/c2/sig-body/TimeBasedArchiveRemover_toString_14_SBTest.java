package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_toString_14_SBTest {

    @Test
    public void testToString() {
        // Arrange: create an instance of the class under test
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Act: invoke the method under test
        String result = remover.toString();

        // Assert: verify that the returned string matches the expected constant
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", result);
    }
}
