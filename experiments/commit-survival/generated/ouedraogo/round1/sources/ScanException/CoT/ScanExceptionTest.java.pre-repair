package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ScanException}.
 */
public class ScanExceptionTest {

    /* -------------------------------------------------------------
     *  List of public methods (including constructors) in ScanException
     * -------------------------------------------------------------
     *
     * 1. public ScanException(String msg)
     * 2. public ScanException(String msg, Throwable rootCause)
     * 3. public Throwable getCause()
     *
     * ------------------------------------------------------------- */

    /**
     * Basic test for the one‑argument constructor.
     * Verifies that the message is stored correctly and that the
     * custom {@code cause} field remains {@code null}.
     */
    @Test
    public void testOneArgConstructorStoresMessage() {
        String message = "simple error";
        ScanException ex = new ScanException(message);

        // Message should be the one passed to the super constructor.
        assertEquals(message, ex.getMessage());

        // The overridden getCause() should return null because we did not set a root cause.
        assertNull(ex.getCause());

        // The standard Exception#getCause() (inherited) should also be null
        // because we never called super(..., cause).
        assertNull(superGetCause(ex));
    }

    /**
     * Basic test for the two‑argument constructor.
     * Checks that both the message and the supplied cause are stored.
     */
    @Test
    public void testTwoArgConstructorStoresMessageAndCause() {
        String message = "error with root cause";
        Throwable root = new IllegalArgumentException("illegal argument");
        ScanException ex = new ScanException(message, root);

        assertEquals(message, ex.getMessage());

        // Our overridden getCause() must return the supplied root cause.
        assertSame(root, ex.getCause());

        // The standard Exception#getCause() must still be null because we did not
        // forward the cause to the superclass.
        assertNull(superGetCause(ex));
    }

    /**
     * Edge case: pass {@code null} as the message to the one‑argument constructor.
     * The superclass permits a null message, so the exception should be created
     * without throwing a NullPointerException.
     */
    @Test
    public void testOneArgConstructorWithNullMessage() {
        ScanException ex = new ScanException((String) null);
        assertNull(ex.getMessage());
        assertNull(ex.getCause());
        assertNull(superGetCause(ex));
    }

    /**
     * Edge case: pass {@code null} as the root cause to the two‑argument constructor.
     * The custom {@code cause} field should be set to {@code null}.
     */
    @Test
    public void testTwoArgConstructorWithNullCause() {
        String message = "message only, null cause";
        ScanException ex = new ScanException(message, null);

        assertEquals(message, ex.getMessage());
        assertNull(ex.getCause());
        assertNull(superGetCause(ex));
    }

    /**
     * Edge case: use an empty string as the message.
     */
    @Test
    public void testConstructorWithEmptyMessage() {
        ScanException ex = new ScanException("");
        assertEquals("", ex.getMessage());
        assertNull(ex.getCause());
        assertNull(superGetCause(ex));
    }

    /**
     * Verify that {@code getCause()} returns the exact same instance that was
     * supplied to the two‑argument constructor (object identity test).
     */
    @Test
    public void testGetCauseReturnsExactInstance() {
        RuntimeException runtime = new RuntimeException("runtime");
        ScanException ex = new ScanException("wrapper", runtime);
        assertSame(runtime, ex.getCause());
    }

    /**
     * Helper method to invoke the protected {@code Throwable#getCause()} defined in
     * {@link java.lang.Throwable}. This mirrors the behaviour of the public
     * {@code Exception#getCause()} without relying on reflection.
     */
    private static Throwable superGetCause(Exception e) {
        // Exception does not expose a public method to fetch the superclass cause
        // other than the overridden getCause(). Since ScanException overrides it,
        // we call the method defined in Throwable via reflection.
        try {
            java.lang.reflect.Method m = Throwable.class.getMethod("getCause");
            return (Throwable) m.invoke(e);
        } catch (Exception reflectionEx) {
            // If reflection fails, the test should also fail.
            throw new AssertionError("Unable to invoke Throwable#getCause via reflection", reflectionEx);
        }
    }
}
