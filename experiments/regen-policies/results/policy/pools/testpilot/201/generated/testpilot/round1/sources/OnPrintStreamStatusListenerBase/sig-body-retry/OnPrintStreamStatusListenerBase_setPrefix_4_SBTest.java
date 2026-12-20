package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.PrintStream;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setPrefix(String)}.
 */
public class OnPrintStreamStatusListenerBase_setPrefix_4_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code prefix} field via a getter.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        /** Required abstract method – we simply use {@link System#out}. */
        @Override
        protected PrintStream getPrintStream() {
            return System.out;
        }

        /** Expose the protected {@code prefix} field for verification. */
        @Override
        public String getPrefix() {
            return this.prefix;
        }
    }

    @Test
    public void testSetPrefix() {
        TestListener listener = new TestListener();

        // Initially the prefix should be null (the default value in the base class)
        assertNull("Prefix should be null before it is set", listener.getPrefix());

        // Set a new prefix and verify that it is stored correctly
        String expectedPrefix = ">>> ";
        listener.setPrefix(expectedPrefix);
        assertEquals("Prefix should be updated to the value passed to setPrefix",
                expectedPrefix, listener.getPrefix());

        // Change the prefix again to ensure the setter overwrites the previous value
        String anotherPrefix = "[LOG] ";
        listener.setPrefix(anotherPrefix);
        assertEquals("Prefix should reflect the most recent value set",
                anotherPrefix, listener.getPrefix());
    }
}
