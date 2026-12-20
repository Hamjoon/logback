package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;

/**
 * Tests for {@link JNDIUtil#getInitialContext(java.util.Hashtable)}.
 * The test supplies a custom {@code InitialContextFactory} that returns a Mockito mock
 * {@link Context}. This avoids the need for a real JNDI provider.
 */
public class JNDIUtil_getInitialContext_2_SBTest {

    // A mock Context that will be returned by the custom factory.
    private static final Context MOCK_CONTEXT = Mockito.mock(Context.class);

    /**
     * Custom {@link InitialContextFactory} used only for this test.
     * It returns the {@link #MOCK_CONTEXT} instance regardless of the supplied environment.
     */
    public static class MockInitialContextFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(java.util.Hashtable<?, ?> environment) throws NamingException {
            return MOCK_CONTEXT;
        }
    }

    @Test
    public void testGetInitialContext() throws Exception {
        // Save any existing value so we can restore it after the test.
        final String propName = Context.INITIAL_CONTEXT_FACTORY;
        final String originalValue = System.getProperty(propName);

        // Point the JNDI system property to our mock factory.
        System.setProperty(propName, MockInitialContextFactory.class.getName());

        try {
            // JNDIUtil ignores the supplied Hashtable when it is null, but it
            // respects the system property set above.
            Context ctx = JNDIUtil.getInitialContext(null);

            // Verify that the returned Context is exactly the mock we supplied.
            assertSame(
                "The returned Context should be the mock provided by the factory",
                MOCK_CONTEXT,
                ctx
            );
        } finally {
            // Restore the original system property (or clear it if it was not set).
            if (originalValue != null) {
                System.setProperty(propName, originalValue);
            } else {
                System.clearProperty(propName);
            }
        }
    }
}
