package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

public class OnPrintStreamStatusListenerBase_getPrefix_3_SBTest {

    @Test
    public void testGetPrefix() {
        // Create a minimal concrete instance of the abstract base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            @Override
            public boolean isStarted() { return false; }

            @Override
            protected PrintStream getPrintStream() {
                // For testing purposes we can simply return System.out
                return System.out;
            }
        };

        // Verify the default prefix (Logback defines it as null or empty string)
        String defaultPrefix = listener.getPrefix();
        assertTrue("Default prefix should be null or empty", defaultPrefix == null || defaultPrefix.isEmpty());

        // Set a custom prefix and verify that getPrefix returns it
        String customPrefix = "TEST-";
        listener.setPrefix(customPrefix);
        assertEquals("Custom prefix should be returned by getPrefix()", customPrefix, listener.getPrefix());
    }
}
