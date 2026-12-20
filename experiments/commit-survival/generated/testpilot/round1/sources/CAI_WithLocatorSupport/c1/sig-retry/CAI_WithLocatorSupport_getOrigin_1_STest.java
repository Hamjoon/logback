package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for the protected {@code getOrigin()} method of {@link CAI_WithLocatorSupport}.
 * The test uses a concrete subclass that exposes the protected method and manipulates
 * the {@code origin} field via reflection (the field is package‑private in the
 * {@code ContextAwareImpl} superclass).
 */
public class CAI_WithLocatorSupport_getOrigin_1_STest {

    /**
     * Concrete subclass that makes {@code getOrigin()} publicly accessible.
     */
    private static class TestableCAI extends CAI_WithLocatorSupport {
        TestableCAI(Context context, SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }

        /** Expose the protected method for testing. */
        public Object exposeGetOrigin() {
            return getOrigin();
        }
    }

    @Test
    public void testGetOrigin() throws Exception {
        // Arrange: create mocks for Context and SaxEventInterpreter and an instance of the testable subclass.
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        TestableCAI cai = new TestableCAI(mockContext, mockInterpreter);

        // Initially, origin should be null.
        assertNull("Origin should be null before it is set", cai.exposeGetOrigin());

        // Use reflection to set the protected 'origin' field defined in ContextAwareImpl.
        Field originField = ContextAwareImpl.class.getDeclaredField("origin");
        originField.setAccessible(true);

        // Act & Assert: set a known value and verify getOrigin() returns it.
        Object expectedOrigin = "myOriginObject";
        originField.set(cai, expectedOrigin);
        assertSame("getOrigin() should return the object that was set as origin",
                expectedOrigin, cai.exposeGetOrigin());

        // Change the origin to a different object and verify again.
        Object anotherOrigin = Integer.valueOf(42);
        originField.set(cai, anotherOrigin);
        assertSame("getOrigin() should reflect the updated origin value",
                anotherOrigin, cai.exposeGetOrigin());
    }
}
