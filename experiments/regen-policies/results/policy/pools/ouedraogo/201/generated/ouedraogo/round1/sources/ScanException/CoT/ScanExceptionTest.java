package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ScanExceptionTest {

    // -----------------------------------------------------------------
    // Public constructors and methods extracted from ScanException
    // -----------------------------------------------------------------
    // 1. public ScanException(String msg)
    // 2. public ScanException(String msg, Throwable rootCause)
    // 3. public Throwable getCause()
    // -----------------------------------------------------------------

    /**
     * Basic test for the constructor that accepts only a message.
     */
    @Test
    public void testConstructorWithMessage() {
        String message = "simple error message";
        ScanException ex = new ScanException(message);
        assertEquals("Message should be stored correctly", message, ex.getMessage());
        assertNull("Cause should be null when not supplied", ex.getCause());
    }

    /**
     * Basic test for the constructor that accepts a message and a cause.
     */
    @Test
    public void testConstructorWithMessageAndCause() {
        String message = "error with cause";
        Throwable rootCause = new RuntimeException("root cause");
        ScanException ex = new ScanException(message, rootCause);
        assertEquals("Message should be stored correctly", message, ex.getMessage());
        assertSame("Cause should be the same instance that was passed in", rootCause, ex.getCause());
    }

    /**
     * Edge case: passing a null message to the single‑argument constructor.
     */
    @Test
    public void testConstructorWithNullMessage() {
        ScanException ex = new ScanException((String) null);
        assertNull("Message should be null when null is supplied", ex.getMessage());
        assertNull("Cause should still be null", ex.getCause());
    }

    /**
     * Edge case: passing a null message together with a non‑null cause.
     */
    @Test
    public void testConstructorWithNullMessageAndCause() {
        Throwable rootCause = new IllegalStateException("state problem");
        ScanException ex = new ScanException(null, rootCause);
        assertNull("Message should be null when null is supplied", ex.getMessage());
        assertSame("Cause should be stored even if message is null", rootCause, ex.getCause());
    }

    /**
     * Edge case: passing a null cause to the two‑argument constructor.
     */
    @Test
    public void testConstructorWithNullCause() {
        String message = "message only";
        ScanException ex = new ScanException(message, null);
        assertEquals("Message should be stored correctly", message, ex.getMessage());
        assertNull("Cause should be null when null is supplied", ex.getCause());
    }

    /**
     * Verify that getCause() returns null when the exception was created
     * with the single‑argument constructor.
     */
    @Test
    public void testGetCauseWhenNotSet() {
        ScanException ex = new ScanException("no cause set");
        assertNull("getCause() should return null if no cause was supplied", ex.getCause());
    }

    /**
     * Edge case: using a non‑Exception Throwable (e.g., Error) as the cause.
     */
    @Test
    public void testConstructorWithErrorCause() {
        String message = "error cause test";
        Throwable rootCause = new Error("serious error");
        ScanException ex = new ScanException(message, rootCause);
        assertEquals("Message should be stored correctly", message, ex.getMessage());
        assertSame("Cause should be the exact Error instance supplied", rootCause, ex.getCause());
    }

    /**
     * Verify that ScanException is indeed a subclass of java.lang.Exception.
     */
    @Test
    public void testInheritance() {
        ScanException ex = new ScanException("inheritance check");
        assertTrue("ScanException should be an instance of Exception", ex instanceof Exception);
    }
}
