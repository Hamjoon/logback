package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_getRetrospective_6_STest {

    @Test
    public void testGetRetrospective() {
        // Create a minimal concrete subclass of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            public void addStatusEvent(Status status) {
                // No‑op for testing
            }

            @Override
            public void start() {
                // No‑op for testing
            }

            @Override
            public void stop() {
                // No‑op for testing
            }

            @Override
            public boolean isStarted() {
                return false;
            }

            @Override
            protected PrintStream getPrintStream() {
                // Return a simple PrintStream for the test; System.out is sufficient.
                return System.out;
            }
        };

        // Verify the default retrospective value (should be 0 as per Logback source).
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        // Change the retrospective value using the public setter and verify the getter reflects it.
        long newRetrospective = 7_500L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective getter should return the value set via setter",
                newRetrospective, listener.getRetrospective());
    }
}
