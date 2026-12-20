package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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

        // Verify that the duration is indeed unbounded.
        // Newer Logback versions expose an isInfinite() method; older versions do not.
        // We first try to invoke it via reflection; if it does not exist we fall back
        // to inspecting the internal 'length' field.
        try {
            java.lang.reflect.Method isInfiniteMethod = Duration.class.getMethod("isInfinite");
            Boolean infinite = (Boolean) isInfiniteMethod.invoke(unbounded);
            assertTrue("Duration should be infinite (via isInfinite())", infinite);
        } catch (NoSuchMethodException e) {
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
        } catch (Exception ex) {
            fail("Unexpected exception while checking unbounded nature: " + ex);
        }

        // The millisecond representation should be the maximum possible value.
        // This is true for the current Logback implementation.
        assertEquals("Unbounded duration should report Long.MAX_VALUE milliseconds",
                Long.MAX_VALUE, unbounded.getMilliseconds());
    }
}
