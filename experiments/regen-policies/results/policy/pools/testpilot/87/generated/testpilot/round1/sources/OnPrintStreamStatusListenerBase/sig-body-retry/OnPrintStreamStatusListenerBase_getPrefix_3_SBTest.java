package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Test for {@link OnPrintStreamStatusListenerBase#getPrefix()}.
 * <p>
 * The original test tried to instantiate the abstract base class directly,
 * which is not allowed.  We provide a minimal concrete subclass that implements
 * the only abstract method ({@code getPrintStream}) so that the class can be
 * instantiated and the prefix behaviour can be verified.
 * </p>
 */
public class OnPrintStreamStatusListenerBase_getPrefix_3_SBTest {

    /** Minimal concrete implementation of the abstract base class. */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected PrintStream getPrintStream() {
            // Use a dummy stream; the actual output is irrelevant for this test.
            return new PrintStream(new ByteArrayOutputStream());
        }
    }

    @Test
    public void testGetPrefix() {
        // Instantiate the concrete subclass.
        OnPrintStreamStatusListenerBase listener = new TestListener();

        // 1. Verify the default prefix (should be the empty string).
        assertEquals("Default prefix should be empty", "", listener.getPrefix());

        // 2. Change the prefix using the public setter.
        listener.setPrefix("myPrefix");

        // 3. Verify that getPrefix now returns the newly set value.
        assertEquals("Prefix should reflect the value set via setPrefix",
                     "myPrefix", listener.getPrefix());
    }
}
