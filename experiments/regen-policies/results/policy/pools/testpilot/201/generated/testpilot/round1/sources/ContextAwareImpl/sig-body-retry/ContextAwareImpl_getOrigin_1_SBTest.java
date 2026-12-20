package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextAwareImpl_getOrigin_1_SBTest {

    @Test
    public void testGetOrigin() {
        // ---- Scenario 1: origin supplied via constructor ----
        String expectedOrigin = "TestOrigin";
        Context ctx = new ContextBase();

        ContextAwareImpl implWithOrigin = new ContextAwareImpl(ctx, expectedOrigin) {
            // expose the protected getOrigin() for testing
            public Object getOriginPublic() {
                return getOrigin();
            }
        };
        assertEquals("Origin should match the value passed to the constructor",
                expectedOrigin, implWithOrigin.getOriginPublic());

        // ---- Scenario 2: constructor with null origin ----
        ContextAwareImpl implDefault = new ContextAwareImpl(ctx, null) {
            public Object getOriginPublic() {
                return getOrigin();
            }
        };
        assertNull("Origin should be null when null is supplied to the constructor",
                implDefault.getOriginPublic());
    }
}
