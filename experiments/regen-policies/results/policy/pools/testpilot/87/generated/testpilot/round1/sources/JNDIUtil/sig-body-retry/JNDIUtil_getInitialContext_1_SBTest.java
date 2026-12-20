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
 * Tests {@link JNDIUtil#getInitialContext()}.
 *
 * The default {@code InitialContext} implementation requires a JNDI provider.
 * To make the test deterministic we install a simple {@code InitialContextFactory}
 * that returns a Mockito mock {@link Context}. The test verifies that the
 * method returns a non‑null {@code Context} and that the returned instance is
 * exactly the mock created by our factory.
 */
public class JNDIUtil_getInitialContext_1_SBTest {

    /**
     * Simple {@code InitialContextFactory} that supplies a Mockito mock {@link Context}.
     * The mock is stored in a static field so the test can compare the returned
     * instance with the one created by the factory.
     */
    public static class MockInitialContextFactory implements InitialContextFactory {

        /** The mock Context that will be returned by the factory. */
        static final Context MOCK_CONTEXT = Mockito.mock(Context.class);

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            // Always return the same mock instance.
            return MOCK_CONTEXT;
        }
    }

    @Test
    public void testGetInitialContext() throws Exception {
        // Preserve any existing setting so we can restore it after the test.
        String originalFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        try {
            // Install our mock factory.
            System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                    MockInitialContextFactory.class.getName());

            // Invoke the method under test.
            Context ctx = JNDIUtil.getInitialContext();

            // Verify that a Context was returned.
            assertNotNull("InitialContext should not be null", ctx);

            // Verify that the returned Context is the exact mock created by our factory.
            assertSame("Returned Context should be the mock supplied by the factory",
                    MockInitialContextFactory.MOCK_CONTEXT, ctx);
        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalFactory != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, originalFactory);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
        }
    }
}
