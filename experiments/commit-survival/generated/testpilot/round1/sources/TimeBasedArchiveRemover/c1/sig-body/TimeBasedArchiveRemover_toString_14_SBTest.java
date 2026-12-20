package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_toString_14_SBTest {

    @Test
    public void testToString() {
        // Arrange
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Act
        String result = remover.toString();

        // Assert
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", result);
    }
}
