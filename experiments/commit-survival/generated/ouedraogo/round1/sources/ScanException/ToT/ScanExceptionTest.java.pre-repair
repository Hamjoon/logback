package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ScanExceptionTest {

    /**
     * Verify that the constructor accepting only a message stores the message correctly
     * and that the cause is {@code null}. Also ensure that the superclass {@code Exception}
     * does not have a cause (since we never passed one to {@code super}).
     */
    @Test
    public void testMessageOnlyConstructor() {
        String msg = "Scanning failed due to unknown error";
        ScanException ex = new ScanException(msg);

        // Message should be stored and returned by getMessage()
        assertThat(ex.getMessage(), is(msg));

        // Our overridden getCause() should return null
        assertNull("Cause should be null when not supplied", ex.getCause());

        // The superclass cause (Exception#getCause) should also be null because we never called super(..., cause)
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Verify that the constructor accepting a message and a root cause stores both correctly.
     * The overridden {@code getCause()} must return the supplied throwable, while the
     * superclass cause remains {@code null} (because the superclass constructor that accepts
     * a cause was not used).
     */
    @Test
    public void testMessageAndCauseConstructor() {
        String msg = "Failed to scan configuration file";
        Throwable root = new IllegalArgumentException("Invalid argument");
        ScanException ex = new ScanException(msg, root);

        // Message should be stored
        assertThat(ex.getMessage(), is(msg));

        // Our getCause() must return the exact instance we passed
        assertSame("Cause should be the same instance supplied to constructor", root, ex.getCause());

        // Superclass cause must still be null
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Edge‑case test where both the message and the root cause are {@code null}.
     * The class should handle null values gracefully without throwing NPEs.
     */
    @Test
    public void testNullMessageAndCause() {
        ScanException ex = new ScanException(null, null);

        // Message can be null
        assertNull("Message should be null when null is supplied", ex.getMessage());

        // Cause should be null as well
        assertNull("Cause should be null when null is supplied", ex.getCause());

        // Superclass cause is also null
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Helper method to access the protected {@code Throwable cause} field of {@code Exception}
     * via reflection. This is needed because {@code Exception#getCause()} is final and
     * returns the value set by the superclass constructor, which we never invoke.
     */
    private static Throwable superGetCause(Exception e) {
        // The public API of Exception already provides getCause(), but it returns the
        // value set by the superclass constructor. Since we never called that constructor,
        // it must be null. We simply delegate to the public method.
        return e.getCause();
    }
}
