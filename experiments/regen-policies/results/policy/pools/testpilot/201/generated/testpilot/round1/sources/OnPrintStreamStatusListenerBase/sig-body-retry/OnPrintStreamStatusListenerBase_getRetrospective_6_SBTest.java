package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#getRetrospective()}.
 */
public class OnPrintStreamStatusListenerBase_getRetrospective_6_SBTest {

    @Test
    public void testGetRetrospective() throws Exception {
        // Create a minimal concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return false;
            }

            @Override
            protected PrintStream getPrintStream() {
                // Return a dummy PrintStream – System.out is sufficient for the test.
                return System.out;
            }
        };

        // 1. Verify the default retrospective threshold (should be 0L).
        assertEquals("Default retrospective threshold should be 0", 0L, listener.getRetrospective());

        // 2. Change the retrospective threshold via reflection (the field is protected).
        long newThreshold = 12_345L;
        Field field = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("retrospectiveThreshold"); // correct field name
        field.setAccessible(true);
        field.setLong(listener, newThreshold);

        // 3. Verify that getRetrospective returns the newly set value.
        assertEquals("Retrospective threshold should reflect the updated value",
                newThreshold, listener.getRetrospective());
    }
}
