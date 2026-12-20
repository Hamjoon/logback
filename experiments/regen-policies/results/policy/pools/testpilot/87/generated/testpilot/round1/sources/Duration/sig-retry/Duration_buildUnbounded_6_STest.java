package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildUnbounded_6_STest {

    @Test
    public void testBuildUnbounded() {
        // Act: build an unbounded Duration
        Duration unbounded = Duration.buildUnbounded();

        // Assert: the result should not be null
        assertNotNull("Duration.buildUnbounded() returned null", unbounded);

        // Assert: an unbounded duration is represented by Long.MAX_VALUE milliseconds
        assertEquals(
                "Unbounded duration should have the maximum long value in milliseconds",
                Long.MAX_VALUE,
                unbounded.getMilliseconds()
        );
    }
}
