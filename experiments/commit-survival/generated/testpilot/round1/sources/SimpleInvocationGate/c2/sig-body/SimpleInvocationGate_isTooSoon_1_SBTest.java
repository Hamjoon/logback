package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SimpleInvocationGate_isTooSoon_1_SBTest {

    @Test
    public void testIsTooSoon() {
        // Increment of 1 second (1000 ms)
        Duration increment = new Duration(1000);
        SimpleInvocationGate gate = new SimpleInvocationGate(increment);

        // Special case: -1 should never be considered "too soon"
        assertFalse("isTooSoon(-1) must return false", gate.isTooSoon(-1L));

        // First invocation at time 0: should be allowed (not too soon)
        assertFalse("First call at time 0 should not be too soon", gate.isTooSoon(0L));

        // Subsequent call before the next allowed time```java
package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SimpleInvocationGate_isTooSoon_1_SBTest {

    @Test
    public void testIsTooSoon() {
        // Increment of 1 second (1000 ms)
        Duration increment = new Duration(1000);
        SimpleInvocationGate gate = new SimpleInvocationGate(increment);

        // Special case: -1 should never be considered "too soon"
        assertFalse("isTooSoon(-1) must return false", gate.isTooSoon(-1L));

        // First invocation at time 0: should be allowed (not too soon)
        assertFalse("First call at time 0 should not be too soon", gate.isTooSoon(0L));

        // Subsequent call before the next allowed time (500 < 1000) -> too soon
        assertTrue("Call at 500ms should be too soon", gate.isTooSoon(500L));

        // Call exactly at the next allowed time (1000) -> not too soon
        assertFalse("Call at 1000ms should not be too soon", gate.isTooSoon(1000L));

        // Call again before the following window (1500 < 2000) -> too soon
        assertTrue("Call at 1500ms should be too soon", gate.isTooSoon(1500L));
    }
}
