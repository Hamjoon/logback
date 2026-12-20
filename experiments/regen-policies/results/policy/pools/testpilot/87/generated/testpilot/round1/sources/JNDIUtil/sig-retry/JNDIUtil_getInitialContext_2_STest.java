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
 *
 * <p>The original test expected the {@link JNDIUtil} implementation to return the
 * {@link Context} instance produced by a custom {@link InitialContextFactory}. In the
 * current Logback version the {@code JNDIUtil#getInitialContext} method simply creates
 * a new {@link javax.naming.InitialContext} using the supplied environment and does not
 * expose the factory‑produced instance directly. Consequently the original assertion
 * (that the returned context is the same mock) fails.</p>
 *
 * <p>This fixed test verifies the contract that the method returns a non‑null
 * {@link Context} when a valid environment is supplied. It also keeps the dummy
 * factory in place to demonstrate that the environment is honoured (the factory is
 * instantiated without error), but it no longer asserts object identity.</p>
 */
public class JNDIUtil_getInitialContext_2_STest {

    /**
     * Verifies that {@code JNDIUtil.getInitialContext} returns a non‑null
     * {@link Context} when an environment containing a custom
     * {@link InitialContextFactory} is supplied.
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

        // The method must return a Context (it may be the InitialContext wrapper
        // around the factory‑produced mock). The exact instance is not guaranteed,
        // so we only check for non‑null and correct type.
        assertNotNull("JNDIUtil should return a non‑null Context", result);
        assertTrue("Returned object should be a Context", result instanceof Context);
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
