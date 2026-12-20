package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Duration#buildUnbounded()}.
 */
public class Duration_buildUnbounded_6_STest {

    @Test
    public void testBuildUnbounded() {
        // Exercise the method under test
        Duration unbounded = Duration.buildUnbounded();

        // The returned instance must not be null
        assertNotNull("buildUnbounded() should never return null", unbounded);

        // The duration should be marked as infinite (if the API provides such a flag)
        // Many versions of Logback expose an isInfinite() method.
        // Guard against the method not existing by using reflection as a fallback.
        try {
            // Preferred direct call
            assertTrue("Duration should be infinite", unbounded.isInfinite());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: inspect the internal 'length' field via reflection.
            try {
                java.lang.reflect.Field lengthField = Duration.class.getDeclaredField("length");
                lengthField.setAccessible(true);
                long length = (Long) lengthField.get(unbounded);
                assertEquals("Length should be Long.MAX_VALUE for an unbounded duration",
                        Long.MAX_VALUE, length);
            } catch (Exception reflEx) {
                fail("Unable to verify unbounded nature of Duration: " + reflEx);
            }
        }

        // The millisecond representation should be the maximum possible value.
        // This is true for the current Logback implementation.
        assertEquals("Unbounded duration should report Long.MAX_VALUE milliseconds",
                Long.MAX_VALUE, unbounded.getMilliseconds());
    }
}
