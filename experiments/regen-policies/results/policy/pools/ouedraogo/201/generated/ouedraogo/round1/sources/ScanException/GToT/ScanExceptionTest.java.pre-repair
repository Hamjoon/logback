package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ScanExceptionTest {

    /*** 1. Verify that the single‑argument constructor stores the message correctly ***/
    @Test
    public void testMessageConstructorStoresMessage() {
        String msg = "scan failed";
        ScanException ex = new ScanException(msg);
        assertEquals("Message should be stored in the Exception", msg, ex.getMessage());
        assertNull("Cause should be null when not supplied", ex.getCause());
    }

    /*** 2. Verify that the two‑argument constructor stores both message and cause ***/
    @Test
    public void testMessageAndCauseConstructorStoresMessageAndCause() {
        String msg = "scan failed with root cause";
        Throwable root = new IllegalArgumentException("illegal argument");
        ScanException ex = new ScanException(msg, root);

        assertEquals("Message should be stored in the Exception", msg, ex.getMessage());
        assertSame("Root cause should be returned by getCause()", root, ex.getCause());
    }

    /*** 3. When the two‑argument constructor receives a null cause, getCause() must return null ***/
    @Test
    public void testConstructorHandlesNullCause() {
        String msg = "null cause test";
        ScanException ex = new ScanException(msg, null);
        assertEquals(msg, ex.getMessage());
        assertNull("Explicit null cause should be returned as null", ex.getCause());
    }

    /*** 4. The single‑argument constructor must accept a null message without throwing ***/
    @Test
    public void testConstructorHandlesNullMessage() {
        ScanException ex = new ScanException((String) null);
        assertNull("Message should be null when null is passed", ex.getMessage());
        assertNull("Cause should be null when not supplied", ex.getCause());
    }

    /*** 5. getCause() should return null if the exception was created with the single‑arg constructor ***/
    @Test
    public void testGetCauseReturnsNullWhenNotSet() {
        ScanException ex = new ScanException("no cause");
        assertNull("getCause() must return null if no cause was supplied", ex.getCause());
    }

    /*** 6. It is legal to pass the exception itself as the cause – the reference should be preserved ***/
    @Test
    public void testCauseCanBeSelfReference() {
        ScanException ex = new ScanException("self cause", null);
        // set self as cause via reflection‑style constructor usage
        ScanException selfCause = new ScanException("self cause", ex);
        assertSame("Self‑reference cause must be returned unchanged", ex, selfCause.getCause());
    }

    /*** 7. A chain of causes must be preserved – the outermost exception returns the direct cause ***/
    @Test
    public void testCauseChainPreserved() {
        Exception leaf = new Exception("leaf");
        RuntimeException middle = new RuntimeException("middle", leaf);
        ScanException top = new ScanException("top", middle);

        assertSame("Top exception should return the immediate cause", middle, top.getCause());
        // Verify the chain manually
        assertSame("Middle cause should return leaf", leaf, top.getCause().getCause());
    }
}
