package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_getRetrospective_6_STest {

    @Test
    public void testGetRetrospective() {
        // Create a minimal concrete instance of the abstract base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            public void addStatusEvent(Status status) {
                // No‑op for testing purposes
            }

            @Override
            protected PrintStream getPrintStream() {
                // Return a harmless PrintStream for the test (System.out is fine)
                return System.out;
            }
        };

        // Verify the default retrospective value (should be 0)
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        // Change the retrospective value using the public setter
        long newRetrospective = 12_345L;
        listener.setRetrospective(newRetrospective);

        // Verify that the getter returns the value that was set
        assertEquals("Getter should return the value set via setter",
                newRetrospective, listener.getRetrospective());
    }
}
