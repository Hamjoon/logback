package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ScanExceptionTest {

    /**
     * Verify that the constructor which accepts only a message
     * correctly stores the message in the {@link Exception} superclass
     * and leaves the custom cause field {@code null}.
     */
    @Test
    public void testConstructorWithMessageOnly() {
        String msg = "simple error";
        ScanException ex = new ScanException(msg);

        // message should be delegated to Exception#getMessage()
        assertEquals(msg, ex.getMessage());

        // custom cause field must be null because we did not supply one
        assertNull("Cause should be null when not provided", ex.getCause());
    }

    /**
     * Verify that the constructor which accepts a message and a root cause
     * stores both correctly. The message is handled by the superclass,
     * while the provided {@code Throwable} is stored in the custom
     * {@code cause} field and returned by {@link #getCause()}.
     */
    @Test
    public void testConstructorWithMessageAndCause() {
        String msg = "error with cause";
        RuntimeException rootCause = new RuntimeException("root problem");

        ScanException ex = new ScanException(msg, rootCause);

        // message must be passed to the superclass
        assertEquals(msg, ex.getMessage());

        // the custom cause field must return the exact instance we supplied
        assertSame("Cause should be the same instance supplied to constructor", rootCause, ex.getCause());
    }

    /**
     * Edge case: a {@code null} message is allowed. The superclass should
     * store {@code null} and the custom cause remains {@code null}.
     */
    @Test
    public void testConstructorWithNullMessage() {
        ScanException ex = new ScanException((String) null);

        assertNull("Message should be null when constructor receives null", ex.getMessage());
        assertNull("Cause should be null when not provided", ex.getCause());
    }

    /**
     * Edge case: a {@code null} cause is supplied together with a valid message.
     * The custom cause field should stay {@code null} and not affect the message.
     */
    @Test
    public void testConstructorWithNullCause() {
        String msg = "message only, null cause";
        ScanException ex = new ScanException(msg, null);

        assertEquals(msg, ex.getMessage());
        assertNull("Cause should be null when constructor receives null as cause", ex.getCause());
    }

    /**
     * Verify that the declared {@code serialVersionUID} matches the value
     * defined in the source. This is important for serialization compatibility.
     */
    @Test
    public void testSerialVersionUID() throws NoSuchFieldException, IllegalAccessException {
        Field svuidField = ScanException.class.getDeclaredField("serialVersionUID");
        svuidField.setAccessible(true);
        long svuid = svuidField.getLong(null);
        assertEquals("serialVersionUID must match the declared constant",
                -3132040414328475658L, svuid);
    }
}
