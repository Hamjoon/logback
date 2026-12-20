package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ScanException}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>All public constructors and methods.</li>
 *   <li>Typical usage (valid message and cause).</li>
 *   <li>Edge‑case scenarios such as {@code null} arguments.</li>
 *   <li>Verification that the custom {@code cause} field is returned by {@code getCause()}
 *       and does not interfere with {@link Exception#getCause()}.</li>
 * </ul>
 */
public class ScanExceptionTest {

    // -----------------------------------------------------------------------
    // Public API extraction (for reference)
    // -----------------------------------------------------------------------
    // 1) ScanException(String msg)
    // 2) ScanException(String msg, Throwable rootCause)
    // 3) Throwable getCause()
    // -----------------------------------------------------------------------

    /**
     * Verify that the single‑argument constructor stores the message correctly
     * and that {@code getCause()} returns {@code null}.
     */
    @Test
    public void testConstructorWithMessage() {
        String message = "simple error";
        ScanException ex = new ScanException(message);

        // Message should be the one passed to the super constructor
        assertEquals(message, ex.getMessage());

        // The custom cause field is never set → should be null
        assertNull("Custom cause should be null", ex.getCause());

        // The standard Exception cause (inherited) is also null because we never called initCause
        assertNull("Standard Exception cause should be null", superGetCause(ex));
    }

    /**
     * Verify that the two‑argument constructor stores both the message
     * and the supplied root cause.
     */
    @Test
    public void testConstructorWithMessageAndCause() {
        String message = "error with cause";
        Throwable rootCause = new IllegalArgumentException("illegal argument");
        ScanException ex = new ScanException(message, rootCause);

        // Message must be preserved
        assertEquals(message, ex.getMessage());

        // Custom getCause() must return the supplied root cause
        assertSame("Custom cause must be the supplied Throwable", rootCause, ex.getCause());

        // The inherited Exception cause should still be null (we did not call initCause)
        assertNull("Standard Exception cause should be null", superGetCause(ex));
    }

    /**
     * Edge case: pass {@code null} as the message to the one‑argument constructor.
     * The class should accept it (as {@link Exception} does) and {@code getMessage()}
     * must return {@code null}.
     */
    @Test
    public void testConstructorWithNullMessage() {
        ScanException ex = new ScanException((String) null);

        assertNull("Message should be null when constructed with null", ex.getMessage());
        assertNull("Custom cause should be null", ex.getCause());
    }

    /**
     * Edge case: pass {@code null} as the cause to the two‑argument constructor.
     * The custom cause field should be set to {@code null} without throwing.
     */
    @Test
    public void testConstructorWithNullCause() {
        String message = "msg with null cause";
        ScanException ex = new ScanException(message, null);

        assertEquals(message, ex.getMessage());
        assertNull("Custom cause should be null when null is supplied", ex.getCause());
    }

    /**
     * Verify that the custom {@code cause} field is independent of the
     * {@link Exception#getCause()} implementation.
     * We set the cause via the constructor and then call the protected
     * {@code initCause} method to set the standard cause – both should be
     * distinguishable.
     */
    @Test
    public void testCustomCauseIndependenceFromExceptionCause() {
        Throwable customCause = new RuntimeException("custom");
        Throwable standardCause = new IllegalStateException("standard");

        ScanException ex = new ScanException("independence test", customCause);
        // Use the protected initCause method via reflection because the class does not expose it.
        // This is allowed in a test environment.
        try {
            java.lang.reflect.Method initCauseMethod = Throwable.class.getDeclaredMethod("initCause", Throwable.class);
            initCauseMethod.setAccessible(true);
            initCauseMethod.invoke(ex, standardCause);
        } catch (Exception e) {
            fail("Reflection to set standard cause failed: " + e);
        }

        // Custom getter must return the custom cause
        assertSame("Custom cause should be returned by getCause()", customCause, ex.getCause());

        // Standard Exception cause (accessible via super.getCause()) must be the one set by initCause
        assertSame("Standard cause should be the one set via initCause()", standardCause, superGetCause(ex));
    }

    // -----------------------------------------------------------------------
    // Helper: retrieve the protected Exception#getCause() via reflection.
    // This isolates the test from the overridden getCause() method.
    // -----------------------------------------------------------------------
    private static Throwable superGetCause(Exception ex) {
        try {
            java.lang.reflect.Method m = Exception.class.getDeclaredMethod("getCause");
            m.setAccessible(true);
            return (Throwable) m.invoke(ex);
        } catch (Exception e) {
            // If reflection fails, rethrow as unchecked to fail the test.
            throw new RuntimeException("Unable to invoke Exception#getCause via reflection", e);
        }
    }
}
