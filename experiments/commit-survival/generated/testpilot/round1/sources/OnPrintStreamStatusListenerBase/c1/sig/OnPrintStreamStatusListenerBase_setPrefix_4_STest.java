package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

/**
 * Test for {@link OnPrintStreamStatusListenerBase#setPrefix(String)}.
 */
public class OnPrintStreamStatusListenerBase_setPrefix_4_STest {

    /**
     * Minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * that exposes the protected {@code prefix} field via a public getter.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }

        /** Expose the protected {@code prefix} field for verification. */
        public String getPrefix() {
            return this.prefix;
        }
    }

    @Test
    public void testSetPrefix() {
        // Arrange: a dummy PrintStream that discards output
        PrintStream dummy = new PrintStream(new ByteArrayOutputStream());

        TestListener listener = new TestListener(dummy);

        // The default prefix should be the empty string (as defined in the base class)
        assertEquals("Default prefix should be empty", "", listener.getPrefix());

        // Act: set a non‑null prefix
        String newPrefix = "TEST-";
        listener.setPrefix(newPrefix);

        // Assert: the prefix field is updated accordingly
        assertEquals("Prefix should be updated to the supplied value", newPrefix, listener.getPrefix());

        // Act: set a null prefix (the implementation does not guard against null)
        listener.setPrefix(null);

        // Assert: the prefix field now holds null
        assertNull("Prefix should be null after setting null", listener.getPrefix());
    }
}
