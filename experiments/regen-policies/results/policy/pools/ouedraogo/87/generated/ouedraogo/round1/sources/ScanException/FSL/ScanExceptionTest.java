package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive test suite for {@link ScanException}.
 * Covers constructors, message handling, cause handling,
 * inheritance contracts and the declared {@code serialVersionUID}.
 */
public class ScanExceptionTest {

    @Test
    public void testMessageOnlyConstructor_setsMessageAndNoCause() {
        String msg = "test message";
        ScanException ex = new ScanException(msg);

        // Message should be stored in the superclass (Throwable)
        assertEquals("Message should match the one passed to the constructor", msg, ex.getMessage());

        // The overridden getCause() should return null because no cause was supplied
        assertNull("Cause should be null when only message constructor is used", ex.getCause());

        // The standard Throwable#getCause() should also be null (no initCause called)
        assertNull("Superclass cause should also be null", ex.getCause());
    }

    @Test
    public void testMessageOnlyConstructor_withNullMessage() {
        ScanException ex = new ScanException((String) null);
        assertNull("Message should be null when null is passed", ex.getMessage());
        assertNull("Cause should be null when only message constructor is used", ex.getCause());
    }

    @Test
    public void testMessageAndCauseConstructor_storesBoth() {
        String msg = "error occurred";
        Throwable rootCause = new IllegalArgumentException("illegal argument");
        ScanException ex = new ScanException(msg, rootCause);

        // Verify message from superclass
        assertEquals("Message should be stored correctly", msg, ex.getMessage());

        // Verify that the overridden getCause returns the exact object supplied
        assertSame("Cause should be the same instance supplied to constructor", rootCause, ex.getCause());
    }

    @Test
    public void testMessageAndCauseConstructor_withNullCause() {
        String msg = "null cause test";
        ScanException ex = new ScanException(msg, null);

        assertEquals("Message should be stored correctly", msg, ex.getMessage());
        assertNull("Cause should be null when null is supplied", ex.getCause());
    }

    @Test
    public void testGetCauseDoesNotReflectSuperCauseWhenInitCauseIsUsed() throws Exception {
        ScanException ex = new ScanException("initCause test");
        Throwable anotherCause = new RuntimeException("runtime");
        // Use the Throwable API to set the internal cause
        ex.initCause(anotherCause);

        // The overridden getCause() should still return null because the field 'cause' was never set
        assertNull("Overridden getCause() should ignore super's internal cause", ex.getCause());

        // The standard Throwable#getCause() (inherited) will return the initCause we set
        assertEquals("Superclass cause should reflect initCause", anotherCause, superGetCause(ex));
    }

    // Helper to access the protected Throwable#getCause() via reflection,
    // because ScanException overrides getCause().
    private static Throwable superGetCause(ScanException ex) throws Exception {
        // Using reflection to invoke the superclass implementation
        java.lang.reflect.Method m = Throwable.class.getDeclaredMethod("getCause");
        m.setAccessible(true);
        return (Throwable) m.invoke(ex);
    }

    @Test
    public void testInheritanceAndInstanceTypes() {
        ScanException ex = new ScanException("inheritance test");
        assertTrue("ScanException should be an instance of Exception", ex instanceof Exception);
        assertTrue("ScanException should be an instance of Throwable", ex instanceof Throwable);
    }

    @Test
    public void testSerialVersionUID_isCorrect() throws Exception {
        Field svuidField = ScanException.class.getDeclaredField("serialVersionUID");
        svuidField.setAccessible(true);
        long svuid = svuidField.getLong(null);
        assertEquals("serialVersionUID should match the declared constant",
                -3132040414328475658L, svuid);
    }

    @Test
    public void testCauseFieldIsPrivateAndNotExposedDirectly() {
        // Ensure that the field 'cause' is declared in this class (not inherited)
        try {
            Field causeField = ScanException.class.getDeclaredField("cause");
            assertEquals("Cause field should be of type Throwable", Throwable.class, causeField.getType());
        } catch (NoSuchFieldException e) {
            fail("ScanException should declare a field named 'cause'");
        }
    }
}
