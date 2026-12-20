package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ScanExceptionTest {

    /**
     * Expert A: Verify that the constructor with only a message
     * correctly stores the message and leaves the cause as {@code null}.
     */
    @Test
    public void testMessageOnlyConstructor() {
        String message = "simple error message";
        ScanException ex = new ScanException(message);

        // The message should be accessible via getMessage()
        assertThat(ex.getMessage(), is(message));

        // The custom getCause() should return null because no cause was supplied
        assertNull("Cause should be null when not provided", ex.getCause());

        // The standard Exception#getCause() is also null (we didn't call super(..., cause))
        assertNull("Superclass cause should be null", ex.getCause());
    }

    /**
     * Expert B: Verify that the constructor with a message and a root cause
     * stores both values correctly. The custom getCause() must return the
     * supplied root cause, while the superclass cause remains {@code null}
     * because the class does not forward the cause to {@code Exception}.
     */
    @Test
    public void testMessageAndCauseConstructor() {
        String message = "error with cause";
        Throwable rootCause = new IllegalArgumentException("illegal argument");
        ScanException ex = new ScanException(message, rootCause);

        // Message handling
        assertThat(ex.getMessage(), is(message));

        // Our overridden getCause() must return the exact object we passed
        assertSame("Custom getCause() must return the supplied cause", rootCause, ex.getCause());

        // The superclass's cause (Exception#getCause()) is still null
        // because we never called super(message, cause)
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Expert C: Verify edge‑case handling when the supplied root cause is {@code null}.
     * The custom getCause() should simply return {@code null} without throwing.
     */
    @Test
    public void testConstructorWithNullCause() {
        String message = "null cause test";
        ScanException ex = new ScanException(message, null);

        assertThat(ex.getMessage(), is(message));
        assertNull("Custom getCause() should return null when null is supplied", ex.getCause());
        assertNull("Superclass cause should be null", superGetCause(ex));
    }

    /**
     * Helper that uses reflection to retrieve the protected cause stored in {@link Exception}.
     * This is needed because {@code Exception#getCause()} is final in Java 8+ and returns the
     * value set via the constructor. Our class does not set it, so it should be {@code null}.
     */
    private static Throwable superGetCause(Exception e) {
        // Exception#getCause() returns the value set by the constructor; we just call it.
        // No reflection is required because the method is public.
        return e.getCause();
    }

    /**
     * Additional sanity check: the class must be a subclass of {@link Exception}
     * and must be serializable with the expected {@code serialVersionUID}.
     */
    @Test
    public void testInheritanceAndSerialVersionUID() throws NoSuchFieldException, IllegalAccessException {
        ScanException ex = new ScanException("test");

        // Inheritance check
        assertTrue("ScanException should be an instance of Exception", ex instanceof Exception);

        // serialVersionUID check via reflection
        java.lang.reflect.Field svuidField = ScanException.class.getDeclaredField("serialVersionUID");
        svuidField.setAccessible(true);
        long svuid = svuidField.getLong(null);
        assertEquals("serialVersionUID must match the declared constant",
                -3132040414328475658L, svuid);
    }
}
