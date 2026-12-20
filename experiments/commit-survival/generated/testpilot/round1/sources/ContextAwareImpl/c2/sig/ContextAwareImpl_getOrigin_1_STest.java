package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_getOrigin_1_STest {

    @Test
    public void testGetOrigin() {
        // Mock a Context – the actual behavior is irrelevant for this test
        Context mockContext = Mockito.mock(Context.class);

        // 1. Verify that the origin supplied via the 3‑arg constructor is returned unchanged
        Object expectedOrigin = new Object();
        ContextAwareImpl implWithOrigin = new ContextAwareImpl(mockContext, "test", expectedOrigin);
        assertSame("Origin should be the same object passed to the constructor", expectedOrigin, implWithOrigin.getOrigin());

        // 2. Verify that the no‑arg constructor yields a null origin
        ContextAwareImpl implDefault = new ContextAwareImpl();
        assertNull("Origin should be null when the default constructor is used", implDefault.getOrigin());

        // 3. Verify that the 2‑arg constructor (Context, name) also yields a null origin
        ContextAwareImpl implNoOrigin = new ContextAwareImpl(mockContext, "testNoOrigin");
        assertNull("Origin should be null when the 2‑arg constructor is used", implNoOrigin.getOrigin());
    }
}
