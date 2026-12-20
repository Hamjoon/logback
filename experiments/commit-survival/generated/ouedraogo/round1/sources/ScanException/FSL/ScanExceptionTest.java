package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ScanExceptionTest {

    @Test
    public void testMessageOnlyConstructor_WithNonNullMessage() {
        ScanException ex = new ScanException("error message");
        assertEquals("error message", ex.getMessage());
        assertNull("Cause should be null when only message constructor is used", ex.getCause());
    }

    @Test
    public void testMessageOnlyConstructor_WithNullMessage() {
        ScanException ex = new ScanException((String) null);
        assertNull("Message should be null when null is passed to constructor", ex.getMessage());
        assertNull("Cause should be null when only message constructor is used", ex.getCause());
    }

    @Test
    public void testMessageAndCauseConstructor_WithNonNullCause() {
        Throwable root = new IllegalArgumentException("root cause");
        ScanException ex = new ScanException("wrapped error", root);
        assertEquals("wrapped error", ex.getMessage());
        assertSame("The cause returned must be the exact object supplied to the constructor", root, ex.getCause());
    }

    @Test
    public void testMessageAndCauseConstructor_WithNullCause() {
        ScanException ex = new ScanException("msg", null);
        assertEquals("msg", ex.getMessage());
        assertNull("Cause should be null when null is supplied as rootCause", ex.getCause());
    }

    @Test
    public void testCauseReferenceIsIndependentFromOriginalVariable() {
        Throwable original = new RuntimeException("original");
        ScanException ex = new ScanException("msg", original);
        // Re‑assign the local variable – the exception must still hold the original reference
        original = new RuntimeException("different");
        assertNotSame("The stored cause must not change when the original variable is reassigned",
                original, ex.getCause());
    }

    @Test
    public void testExceptionIsInstanceOfExceptionAndThrowable() {
        ScanException ex = new ScanException("msg");
        assertTrue("ScanException must be an instance of Exception", ex instanceof Exception);
        assertTrue("ScanException must be an instance of Throwable", ex instanceof Throwable);
    }

    @Test
    public void testInitCauseDoesNotAffectOverriddenGetCause() throws Exception {
        ScanException ex = new ScanException("msg");
        Throwable superCause = new Exception("super cause");
        ex.initCause(superCause); // sets the cause in the superclass Throwable
        // The overridden getCause() returns the field 'cause', which is still null
        assertNull("Overridden getCause() should still return null after initCause()", ex.getCause());
        // However, the superclass' cause can be observed via reflection if needed;
        // we only assert that the public API (overridden method) is unchanged.
    }
}
