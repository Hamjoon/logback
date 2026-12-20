// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.util.Duration
// public static Duration buildUnbounded()
public class Duration_buildUnbounded_6_STest {

    @Test
    public void testBuildUnbounded() {
        // Act: create an unbounded Duration instance
        Duration duration = Duration.buildUnbounded();

        // Assert: the instance is not null
        assertNotNull("Duration.buildUnbounded() should not return null", duration);

        // Assert: the Duration reports itself as infinite
        assertTrue("The Duration should be infinite", duration.isInfinite());

        // Assert: the underlying millisecond value corresponds to Long.MAX_VALUE
        assertEquals("Unbounded Duration should have Long.MAX_VALUE milliseconds",
                Long.MAX_VALUE, duration.getMilliseconds());
    }
}
