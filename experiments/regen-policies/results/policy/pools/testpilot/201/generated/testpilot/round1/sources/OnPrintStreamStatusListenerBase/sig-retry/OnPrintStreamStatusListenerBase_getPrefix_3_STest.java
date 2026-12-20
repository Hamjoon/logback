package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Fixed test for {@link OnPrintStreamStatusListenerBase#getPrefix()}.
 *
 * <p>The original test tried to instantiate {@code OnPrintStreamStatusListenerBase}
 * directly, but the class is abstract.  This version creates a minimal concrete
 * subclass (via an anonymous class) that supplies the required {@code getPrintStream()}
 * implementation, allowing the test to focus on the {@code prefix} behaviour.</p>
 */
public class OnPrintStreamStatusListenerBase_getPrefix_3_STest {

    @Test
    public void testGetPrefix() {
        // Create a concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            // The abstract method that the base class requires.
            @Override
            protected PrintStream getPrintStream() {
                // Use a dummy PrintStream that writes to a byte array – we never
                // actually write anything in this test, we just need a non‑null
                // stream to satisfy the contract.
                return new PrintStream(new ByteArrayOutputStream());
            }
        };

        // 1. The default prefix should be non‑null (the exact default value is not part of the contract)
        String defaultPrefix = listener.getPrefix();
        assertNotNull("Default prefix must not be null", defaultPrefix);

        // 2. After setting a custom prefix, getPrefix must return the exact value that was set
        String customPrefix = "MyCustomPrefix";
        listener.setPrefix(customPrefix);
        assertEquals("getPrefix should return the value set via setPrefix",
                     customPrefix, listener.getPrefix());
    }
}
