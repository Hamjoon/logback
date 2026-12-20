package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareImpl_getOrigin_1_STest {

    // Subclass that exposes the protected getOrigin() method
    private static class TestableContextAwareImpl extends ContextAwareImpl {
        TestableContextAwareImpl(Object origin) {
            // ContextAwareImpl requires a Context and an origin; we pass null for the Context
            super(null, origin);
        }

        Object exposeGetOrigin() {
            return getOrigin();
        }
    }

    @Test
    public void testGetOrigin() {
        // Case 1: origin supplied via constructor
        String expectedOrigin = "myOrigin";
        TestableContextAwareImpl withOrigin = new TestableContextAwareImpl(expectedOrigin);
        assertEquals("Origin should be the object supplied to the constructor",
                expectedOrigin, withOrigin.exposeGetOrigin());

        // Case 2: no origin supplied (null)
        TestableContextAwareImpl withoutOrigin = new TestableContextAwareImpl(null);
        assertNull("Origin should be null when not supplied", withoutOrigin.exposeGetOrigin());
    }
}
