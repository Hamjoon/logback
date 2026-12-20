package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ScanExceptionTest {

    @Test
    public void testMessageOnlyConstructor_setsMessageAndHasNoCause() {
        String expectedMessage = "simple error message";

        ScanException ex = new ScanException(expectedMessage);

        // Verify the message is stored correctly (inherited from Exception)
        assertEquals("Message should match the one passed to the constructor",
                expectedMessage, ex.getMessage());

        // The custom getCause() should return null because no cause was supplied
        assertNull("Cause should be null when constructor without cause is used", ex.getCause());

        // Also verify that the superclass's cause is null (since we never passed it to super)
        assertNull("Superclass cause should be null", superGetCauseViaReflection(ex));
    }

    @Test
    public void testMessageAndCauseConstructor_storesProvidedCause() {
        String expectedMessage = "error with root cause";
        RuntimeException root = new RuntimeException("root cause");

        ScanException ex = new ScanException(expectedMessage, root);

        // Message should be stored correctly
        assertEquals("Message should match the one passed to the constructor",
                expectedMessage, ex.getMessage());

        // The overridden getCause() should return the exact instance we supplied
        assertSame("Cause should be the exact instance supplied to the constructor", root, ex.getCause());

        // Superclass cause should still be null because we did not pass it to super()
        assertNull("Superclass cause should be null", superGetCauseViaReflection(ex));
    }

    @Test
    public void testNullCause_isHandledGracefully() {
        String expectedMessage = "null cause test";

        ScanException ex = new ScanException(expectedMessage, null);

        // Message must be correct
        assertEquals(expectedMessage, ex.getMessage());

        // Our getCause() should return null when null is supplied
        assertNull("Cause should be null when null is supplied to the constructor", ex.getCause());
    }

    @Test
    public void testCauseCanBeAnotherScanException() {
        ScanException inner = new ScanException("inner exception");
        ScanException outer = new ScanException("outer exception", inner);

        // Verify messages
        assertEquals("outer exception", outer.getMessage());
        assertEquals("inner exception", inner.getMessage());

        // Verify that the outer's cause is the inner ScanException instance
        assertSame("Outer cause should be the inner ScanException instance", inner, outer.getCause());
    }

    /**
     * Helper that uses reflection to retrieve the cause stored in java.lang.Throwable.
     * This is only for verification that the superclass's cause field remains untouched.
     */
    private static Throwable superGetCauseViaReflection(Throwable t) {
        try {
            java.lang.reflect.Field causeField = Throwable.class.getDeclaredField("cause");
            causeField.setAccessible(true);
            return (Throwable) causeField.get(t);
        } catch (Exception e) {
            // If reflection fails, the test should surface the problem.
            fail("Reflection failed while accessing Throwable.cause: " + e);
            return null; // unreachable
        }
    }
}
