package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ScanExceptionTest {

    /**
     * Verify that the constructor which receives only a message
     * correctly sets the exception message and leaves the cause as {@code null}.
     */
    @Test
    public void testConstructorWithMessageOnly() {
        String msg = "simple error message";
        ScanException ex = new ScanException(msg);

        // Message comes from the superclass Exception
        assertEquals(msg, ex.getMessage());

        // The overridden getCause() should return null because no root cause was supplied
        assertNull("Cause should be null when not supplied", ex.getCause());

        // The standard Exception#getCause() also returns null (we did not pass a cause to super)
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Verify that the constructor which receives a message and a root cause
     * correctly stores both values.
     */
    @Test
    public void testConstructorWithMessageAndCause() {
        String msg = "error with cause";
        Throwable rootCause = new IllegalArgumentException("illegal argument");
        ScanException ex = new ScanException(msg, rootCause);

        // Message is stored in the superclass
        assertEquals(msg, ex.getMessage());

        // The overridden getCause() should return the supplied root cause
        assertSame("Cause should be the supplied root cause", rootCause, ex.getCause());

        // The superclass cause is still null because we never passed it to super()
        assertNull("Superclass cause should still be null", superGetCause(ex));
    }

    /**
     * Ensure that passing {@code null} as the root cause does not cause
     * a NullPointerException and that {@code getCause()} returns {@code null}.
     */
    @Test
    public void testConstructorWithNullCause() {
        String msg = "null cause test";
        ScanException ex = new ScanException(msg, null);

        assertEquals(msg, ex.getMessage());
        assertNull("Cause should be null when null is supplied", ex.getCause());
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Verify that {@code ScanException} is a subclass of {@code Exception}.
     */
    @Test
    public void testInheritance() {
        ScanException ex = new ScanException("inheritance test");
        assertThat(ex, instanceOf(Exception.class));
    }

    /**
     * Helper method to invoke {@code Exception#getCause()} via reflection.
     * This is necessary because {@code ScanException} overrides {@code getCause()}
     * and we want to assert the behaviour of the superclass implementation.
     */
    private Throwable superGetCause(ScanException ex) {
        try {
            // Use reflection to call the protected method in java.lang.Throwable
            java.lang.reflect.Method m = Throwable.class.getMethod("getCause");
            m.setAccessible(true);
            return (Throwable) m.invoke(ex);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
            return null; // unreachable
        }
    }
}
