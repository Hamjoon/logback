package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code getOrigin()} method of {@link CAI_WithLocatorSupport}.
 * The test uses a concrete subclass that exposes the protected methods for verification.
 */
public class CAI_WithLocatorSupport_getOrigin_1_STest {

    /**
     * Concrete subclass that makes the protected {@code setOrigin} and {@code getOrigin}
     * methods publicly accessible for testing purposes.
     */
    private static class TestableCAI extends CAI_WithLocatorSupport {
        TestableCAI(Context context, String name) {
            super(context, name);
        }

        /** Expose the protected {@code setOrigin} method. */
        public void setOriginPublic(Object origin) {
            super.setOrigin(origin);
        }

        /** Expose the protected {@code getOrigin} method. */
        public Object getOriginPublic() {
            return super.getOrigin();
        }
    }

    @Test
    public void testGetOrigin() {
        // Arrange: create a mock Context and the testable subclass instance.
        Context mockContext = Mockito.mock(Context.class);
        TestableCAI cai = new TestableCAI(mockContext, "test");

        // Initially, the origin should be null.
        assertNull("Origin should be null before it is set", cai.getOriginPublic());

        // Act: set a specific origin object.
        String expectedOrigin = "myOrigin";
        cai.setOriginPublic(expectedOrigin);

        // Assert: getOrigin should return the object that was set.
        assertEquals("Origin returned by getOrigin() does not match the value set via setOrigin()",
                expectedOrigin, cai.getOriginPublic());

        // Additional check with a different type of object.
        Object anotherOrigin = new Object();
        cai.setOriginPublic(anotherOrigin);
        assertSame("Origin should be the exact same instance that was set", anotherOrigin, cai.getOriginPublic());
    }
}
