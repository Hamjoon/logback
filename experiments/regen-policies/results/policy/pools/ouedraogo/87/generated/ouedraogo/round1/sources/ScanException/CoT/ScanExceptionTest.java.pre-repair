package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ScanExceptionTest {

    // ----------------------------------------------------------------------
    //  Public methods extracted from ScanException
    // ----------------------------------------------------------------------
    // 1. ScanException(String msg)
    // 2. ScanException(String msg, Throwable rootCause)
    // 3. Throwable getCause()
    // ----------------------------------------------------------------------

    /**
     * Basic test for the constructor that only takes a message.
     * Verifies that the message is correctly stored and that the custom
     * {@code cause} field remains {@code null}.
     */
    @Test
    public void testConstructorWithMessage() {
        String message = "simple error message";
        ScanException ex = new ScanException(message);

        // The message should be available via getMessage() (inherited from Throwable)
        assertEquals("Message should be stored", message, ex.getMessage());

        // The overridden getCause() should return null because no cause was supplied
        assertNull("Cause should be null when not supplied", ex.getCause());

        // The standard Throwable#getCause() (inherited) should also be null
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Basic test for the constructor that takes a message and a root cause.
     * Verifies that both the message and the custom cause are stored correctly.
     */
    @Test
    public void testConstructorWithMessageAndCause() {
        String message = "error with cause";
        Throwable rootCause = new IllegalArgumentException("illegal argument");

        ScanException ex = new ScanException(message, rootCause);

        // Message must be stored
        assertEquals("Message should be stored", message, ex.getMessage());

        // The overridden getCause() must return the exact object supplied
        assertSame("Cause should be the same instance as supplied", rootCause, ex.getCause());

        // The standard Throwable#getCause() (inherited) is *not* set by this class
        // because the constructor calls super(msg) only.
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Edge‑case test: passing {@code null} as the message.
     * The JDK's {@link Throwable} permits a {@code null} message, so we expect
     * no exception to be thrown and {@code getMessage()} to return {@code null}.
     */
    @Test
    public void testConstructorWithNullMessage() {
        ScanException ex = new ScanException((String) null);
        assertNull("Message should be null when constructed with null", ex.getMessage());
        assertNull("Cause should be null when not supplied", ex.getCause());
    }

    /**
     * Edge‑case test: passing {@code null} as the root cause.
     * The class stores the supplied value directly, so {@code getCause()} must
     * return {@code null} without throwing {@link NullPointerException}.
     */
    @Test
    public void testConstructorWithNullCause() {
        String message = "message with null cause";
        ScanException ex = new ScanException(message, null);

        assertEquals("Message should be stored", message, ex.getMessage());
        assertNull("Cause should be null when supplied as null", ex.getCause());

        // Again, the superclass cause remains null
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Verifies that the custom {@code getCause()} method does **not** delegate
     * to {@link Throwable#getCause()}. This is important because the class
     * maintains its own {@code cause} field.
     */
    @Test
    public void testGetCauseDoesNotDelegateToSuper() {
        Throwable rootCause = new RuntimeException("runtime");
        ScanException ex = new ScanException("test", rootCause);

        // The overridden method returns the stored cause
        assertSame("Overridden getCause should return stored cause", rootCause, ex.getCause());

        // The superclass implementation would return null (because super(msg) was used)
        assertNull("Superclass getCause should be null", superGetCause(ex));
    }

    // ----------------------------------------------------------------------
    // Helper method to invoke the protected Throwable#getCause() via reflection.
    // This is needed because the class overrides getCause() with a public method
    // that hides the original one. We want to assert the state of the superclass
    // cause field separately.
    // ----------------------------------------------------------------------
    private static Throwable superGetCause(ScanException ex) {
        try {
            java.lang.reflect.Method m = Throwable.class.getDeclaredMethod("getCause");
            m.setAccessible(true);
            return (Throwable) m.invoke(ex);
        } catch (Exception e) {
            // If reflection fails, fail the test – this should never happen in normal JDKs.
            fail("Unable to access super.getCause(): " + e);
            return null; // unreachable
        }
    }
}
