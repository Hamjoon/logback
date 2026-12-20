package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code getOrigin()} method of {@link CAI_WithLocatorSupport}.
 * The test uses a concrete subclass that exposes the protected method and allows
 * direct manipulation of the protected {@code origin} field.
 */
public class CAI_WithLocatorSupport_getOrigin_1_STest {

    /**
     * Concrete subclass that makes {@code getOrigin()} publicly accessible.
     */
    private static class TestableCAI extends CAI_WithLocatorSupport {
        TestableCAI(Context context) {
            super(context);
        }

        /** Expose the protected method for testing. */
        public Object exposeGetOrigin() {
            return getOrigin();
        }
    }

    @Test
    public void testGetOrigin() {
        // Arrange: create a mock Context and an instance of the testable subclass.
        Context mockContext = Mockito.mock(Context.class);
        TestableCAI cai = new TestableCAI(mockContext);

        // Initially, origin should be null.
        assertNull("Origin should be null before it is set", cai.exposeGetOrigin());

        // Act: set the protected 'origin' field to a known value.
        Object expectedOrigin = "myOriginObject";
        // The field is protected, so we can assign it directly from the subclass.
        cai.origin = expectedOrigin; // direct access because we are in the same package

        // Assert: getOrigin() should return the value we just set.
        assertSame("getOrigin() should return the object that was set as origin",
                expectedOrigin, cai.exposeGetOrigin());

        // Change the origin to a different object and verify again.
        Object anotherOrigin = new Integer(42);
        cai.origin = anotherOrigin;
        assertSame("getOrigin() should reflect the updated origin value",
                anotherOrigin, cai.exposeGetOrigin());
    }
}
