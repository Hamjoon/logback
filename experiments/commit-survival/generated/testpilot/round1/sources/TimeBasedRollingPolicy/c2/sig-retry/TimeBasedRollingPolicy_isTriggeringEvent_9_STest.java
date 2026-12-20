package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)}.
 * The time‑based rolling policy does not trigger on a logging event;
 * it only rolls based on elapsed time. Therefore the method must always
 * return {@code false} regardless of the supplied file or event.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code TimeBasedRollingPolicy} was never started.  The policy creates its
 * internal {@code TimeBasedFileNamingAndTriggeringPolicy} during the
 * {@code start()} call, after the required context and file‑name pattern have
 * been set.  This fixed version performs the necessary initialization before
 * invoking {@code isTriggeringEvent}.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_STest {

    @Test
    public void testIsTriggeringEvent() {
        // Arrange: create a policy instance and initialise it correctly.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // a minimal Logback context is sufficient for the test
        policy.setContext(new ContextBase());

        // a valid file‑name pattern containing a date token; the actual pattern
        // does not matter for the behaviour under test
        policy.setFileNamePattern("dummy-%d{yyyy-MM-dd}.log");

        // start the policy – this creates the internal TimeBasedFileNamingAndTriggeringPolicy
        policy.start();

        // a dummy active file (it does not need to exist on disk for this test)
        File dummyFile = new File("dummy.log");

        // Act: invoke the method with a regular object as the event.
        boolean result = policy.isTriggeringEvent(dummyFile, new Object());

        // Assert: the method must always return false for a time‑based policy.
        assertFalse("TimeBasedRollingPolicy should never trigger on an event", result);

        // Clean‑up: stop the policy to release any resources it may hold.
        policy.stop();
    }
}
