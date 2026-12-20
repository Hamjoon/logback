package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ScanExceptionTest {

    @Test
    public void testMessageOnlyConstructor_setsMessageAndNoCause() {
        String message = "simple error";
        ScanException ex = new ScanException(message);

        // Verify that the message is stored correctly
        assertEquals(message, ex.getMessage());

        // The custom cause field should be null because it was not supplied
        assertNull("Cause should be null when not provided", ex.getCause());

        // The exception should still be an instance of java.lang.Exception
        assertTrue(ex instanceof Exception);
    }

    @Test
    public void testMessageAndCauseConstructor_storesBoth() {
        String message = "error with root cause";
        Throwable rootCause = new IllegalArgumentException("invalid argument");
        ScanException ex = new ScanException(message, rootCause);

        // Verify message propagation
        assertEquals(message, ex.getMessage());

        // Verify that the cause we passed is returned by getCause()
        assertSame("Returned cause must be the same instance supplied to constructor",
                rootCause, ex.getCause());
    }

    @Test
    public void testConstructorWithNullMessage() {
        ScanException ex = new ScanException(null);

        // A null message is allowed; getMessage() should return null
        assertNull("Message should be null when null is passed to constructor", ex.getMessage());

        // No cause supplied, so cause must be null
        assertNull(ex.getCause());
    }

    @Test
    public void testConstructorWithNullCause() {
        String message = "message only, null cause";
        ScanException ex = new ScanException(message, null);

        // Message should be stored correctly
        assertEquals(message, ex.getMessage());

        // Explicit null cause should be reflected by getCause()
        assertNull("Cause should be null when null is supplied", ex.getCause());
    }

    @Test
    public void testCauseIsIndependentFromThrowableSuperCause() {
        // The superclass (Throwable) maintains its own cause, but ScanException overrides getCause()
        // to return its own field. We verify that the overridden method does not delegate
        // to the superclass's internal cause.
        Throwable root = new RuntimeException("root");
        ScanException ex = new ScanException("msg", root);

        // The overridden getCause returns the field we set
        assertSame(root, ex.getCause());

        // Using reflection we can check that the superclass's private cause field is still null
        // (i.e., the constructor did not call super(message, cause)).
        try {
            java.lang.reflect.Field superCauseField = Throwable.class.getDeclaredField("cause");
            superCauseField.setAccessible(true);
            Object superCause = superCauseField.get(ex);
            assertNull("Superclass's internal cause should remain null", superCause);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If reflection fails, we fail the test because the guarantee cannot be verified
            fail("Reflection error while checking superclass cause field: " + e);
        }
    }

    @Test
    public void testSerialVersionUIDConstant() throws NoSuchFieldException, IllegalAccessException {
        // Verify that the declared serialVersionUID matches the expected constant value.
        java.lang.reflect.Field uidField = ScanException.class.getDeclaredField("serialVersionUID");
        uidField.setAccessible(true);
        long uid = uidField.getLong(null);
        assertEquals(-3132040414328475658L, uid);
    }
}
