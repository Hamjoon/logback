package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#getRetrospective()}.
 */
public class OnPrintStreamStatusListenerBase_getRetrospective_6_STest {

    /**
     * Minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * required for instantiation.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected PrintStream getPrintStream() {
            // Use a harmless PrintStream; the test does not depend on its output.
            return System.out;
        }
    }

    @Test
    public void testGetRetrospective() {
        TestListener listener = new TestListener();

        // The default retrospective value in Logback is 300 (milliseconds).
        // Verify that the listener reports this default.
        assertEquals("Default retrospective should be 300", 300L, listener.getRetrospective());

        // Change the retrospective and verify the getter reflects the new value.
        long newRetrospective = 123456789L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective should reflect the value set via setRetrospective",
                     newRetrospective, listener.getRetrospective());
    }
}
