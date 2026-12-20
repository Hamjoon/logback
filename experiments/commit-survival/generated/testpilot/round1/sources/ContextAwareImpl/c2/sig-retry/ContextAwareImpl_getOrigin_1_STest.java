package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_getOrigin_1_STest {

    @Test
    public void testGetOrigin() {
        // Mock a Context – the actual behavior is irrelevant for this test
        Context mockContext = Mockito.mock(Context.class);

        // 1. Verify that the origin supplied via the (Context, Object) constructor is returned unchanged
        Object expectedOrigin = new Object();
        ContextAwareImpl implWithOrigin = new ContextAwareImpl(mockContext, expectedOrigin);
        assertSame("Origin should be the same object passed to the constructor",
                expectedOrigin, implWithOrigin.getOrigin());

        // 2. Verify that passing a null origin results in a null return value from getOrigin()
        ContextAwareImpl implWithNullOrigin = new ContextAwareImpl(mockContext, null);
        assertNull("Origin should be null when a null value is supplied to the constructor",
                implWithNullOrigin.getOrigin());
    }
}
