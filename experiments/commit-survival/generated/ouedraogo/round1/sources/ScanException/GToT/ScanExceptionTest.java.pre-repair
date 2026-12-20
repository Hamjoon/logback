package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ScanExceptionTest {

    /** 
     * Verify that the constructor with only a message stores the message correctly
     * and that the cause is {@code null}.
     */
    @Test
    public void testMessageOnlyConstructor() {
        String msg = "simple error";
        ScanException ex = new ScanException(msg);
        assertEquals("Message should be stored", msg, ex.getMessage());
        assertNull("Cause should be null when not supplied", ex.getCause());
    }

    /** 
     * Verify that a {@code null} message is accepted and retrieved unchanged.
     */
    @Test
    public void testMessageOnlyConstructorWithNullMessage() {
        ScanException ex = new ScanException(null);
        assertNull("Message should be null when supplied as null", ex.getMessage());
        assertNull("Cause should still be null", ex.getCause());
    }

    /** 
     * Verify that the two‑argument constructor stores both the message and the
     * supplied cause.
     */
    @Test
    public void testMessageAndCauseConstructor() {
        String msg = "wrapped error";
        Throwable root = new IllegalArgumentException("root cause");
        ScanException ex = new ScanException(msg, root);
        assertEquals("Message should be stored", msg, ex.getMessage());
        assertSame("Cause should be the supplied throwable", root, ex.getCause());
    }

    /** 
     * Verify that the two‑argument constructor tolerates a {@code null} cause.
     */
    @Test
    public void testMessageAndCauseConstructorWithNullCause() {
        String msg = "no root cause";
        ScanException ex = new ScanException(msg, null);
        assertEquals("Message should be stored", msg, ex.getMessage());
        assertNull("Cause should be null when supplied as null", ex.getCause());
    }

    /** 
     * Verify that an arbitrary {@link Throwable} (e.g., a checked exception)
     * is correctly returned by {@link ScanException#getCause()}.
     */
    @Test
    public void testCauseIsCheckedException() {
        Throwable root = new Exception("checked exception");
        ScanException ex = new ScanException("wrapper", root);
        assertSame("Cause should be the checked exception supplied", root, ex.getCause());
    }

    /** 
     * Verify that a runtime exception can be used as the cause.
     */
    @Test
    public void testCauseIsRuntimeException() {
        RuntimeException root = new RuntimeException("runtime");
        ScanException ex = new ScanException("wrapper", root);
        assertSame("Cause should be the runtime exception supplied", root, ex.getCause());
    }

    /** 
     * Edge case: the cause can be the same instance as the {@link ScanException}
     * itself (self‑reference). The class does not prevent this, so we test the
     * behaviour.
     */
    @Test
    public void testCauseIsSelfReference() {
        ScanException ex = new ScanException("self cause");
        // Manually set the internal cause field via reflection because there is
        // no public API to change it after construction.
        try {
            java.lang.reflect.Field causeField = ScanException.class.getDeclaredField("cause");
            causeField.setAccessible(true);
            causeField.set(ex, ex);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        assertSame("Cause should be the exception itself (self‑reference)", ex, ex.getCause());
    }

    /** 
     * Verify that the serialVersionUID field exists and has the expected value.
     * This is not a functional test of behaviour but ensures the class constant
     * is present as documented.
     */
    @Test
    public void testSerialVersionUID() throws Exception {
        java.lang.reflect.Field svuid = ScanException.class.getDeclaredField("serialVersionUID");
        svuid.setAccessible(true);
        long value = svuid.getLong(null);
        assertEquals("serialVersionUID should match the declared constant",
                -3132040414328475658L, value);
    }

    /** 
     * Ensure that {@link ScanException#getCause()} does not delegate to
     * {@link Throwable#getCause()} (the latter would be {@code null} because the
     * superclass constructor is never given a cause). This test confirms the
     * overridden method returns the field we set.
     */
    @Test
    public void testGetCauseDoesNotUseSuperCause() {
        Throwable root = new IllegalStateException("super cause");
        ScanException ex = new ScanException("wrapper", root);
        // The superclass cause is never set, so super.getCause() would return null.
        // Our overridden method must return the stored field.
        assertSame("Overridden getCause should return the stored cause", root, ex.getCause());
    }
}
