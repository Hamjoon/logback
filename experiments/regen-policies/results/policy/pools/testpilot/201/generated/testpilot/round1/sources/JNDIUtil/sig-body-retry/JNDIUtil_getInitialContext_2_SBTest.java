package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;

/**
 * Tests for {@link JNDIUtil#getInitialContext(java.util.Hashtable)}.
 *
 * The test installs a custom {@code InitialContextFactory} that returns a Mockito‑mocked
 * {@link Context}. This avoids the need for a real JNDI provider while still exercising
 * the {@code new InitialContext(props)} call inside {@code JNDIUtil}.
 */
public class JNDIUtil_getInitialContext_2_SBTest {

    /**
     * Verifies that {@code JNDIUtil.getInitialContext} returns the {@link Context}
     * produced by the {@code InitialContextFactory} and that the environment
     * supplied to the factory is the same {@code Hashtable} passed to the method.
     */
    @Test
    public void testGetInitialContext() throws NamingException {
        // Preserve any existing factory setting so we can restore it after the test.
        final String originalFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        // Install our test factory.
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                TestInitialContextFactory.class.getName());

        // Prepare a simple environment table.
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.PROVIDER_URL, "test://myProvider");
        env.put(Context.SECURITY_PRINCIPAL, "user");
        env.put(Context.SECURITY_CREDENTIALS, "secret");

        try {
            // Call the method under test.
            Context ctx = JNDIUtil.getInitialContext(env);

            // The factory should have returned the mock we created.
            assertNotNull("Returned Context must not be null", ctx);
            // The mock's getEnvironment() should return exactly the Hashtable we supplied.
            assertThat("Environment of the returned Context must match the supplied Hashtable",
                    ctx.getEnvironment(), sameInstance(env));
        } finally {
            // Clean up: restore the original factory property (or clear it if none existed).
            if (originalFactory != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, originalFactory);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
        }
    }

    /**
     * A custom {@link InitialContextFactory} used only for this test.
     * It creates a Mockito mock {@link Context} whose {@code getEnvironment()}
     * method returns the Hashtable supplied to {@code getInitialContext}.
     */
    public static class TestInitialContextFactory implements InitialContextFactory {

        @SuppressWarnings("unchecked")
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            // Create a mock Context.
            Context mockCtx = org.mockito.Mockito.mock(Context.class);
            // Stub getEnvironment() to return the exact Hashtable instance we received.
            org.mockito.Mockito.when(mockCtx.getEnvironment())
                    .thenReturn((Hashtable) environment);
            return mockCtx;
        }
    }
}
