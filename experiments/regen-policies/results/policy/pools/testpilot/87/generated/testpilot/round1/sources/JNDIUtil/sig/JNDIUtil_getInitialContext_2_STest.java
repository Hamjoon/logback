package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;

/**
 * Tests for {@link JNDIUtil#getInitialContext(java.util.Hashtable)}.
 */
public class JNDIUtil_getInitialContext_2_STest {

    /**
     * Verifies that {@code JNDIUtil.getInitialContext} creates an {@link InitialContext}
     * using the supplied environment properties.  A custom {@link InitialContextFactory}
     * is supplied that returns a Mockito mock {@link Context}. The test asserts that the
     * returned context is exactly the mock supplied by the factory.
     */
    @Test
    public void testGetInitialContext() throws NamingException {
        // Create a mock Context that the factory will return.
        Context mockContext = Mockito.mock(Context.class);

        // Install the mock into the dummy factory.
        DummyFactory.setMockContext(mockContext);

        // Prepare the environment Hashtable that points to our DummyFactory.
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, DummyFactory.class.getName());

        // Invoke the method under test.
        Context result = JNDIUtil.getInitialContext(env);

        // Verify that the returned context is the same mock we prepared.
        assertSame("JNDIUtil should return the Context produced by the factory", mockContext, result);
    }

    /**
     * A minimal {@link InitialContextFactory} implementation that simply returns a
     * pre‑configured mock {@link Context}. This avoids the need for a real JNDI
     * provider while still exercising the code path that creates an {@code InitialContext}
     * with a supplied environment.
     */
    public static class DummyFactory implements InitialContextFactory {

        private static Context mockContext;

        public static void setMockContext(Context ctx) {
            mockContext = ctx;
        }

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            // In a real factory the environment would be used to configure the context.
            // For the test we simply return the pre‑configured mock.
            return mockContext;
        }
    }
}
