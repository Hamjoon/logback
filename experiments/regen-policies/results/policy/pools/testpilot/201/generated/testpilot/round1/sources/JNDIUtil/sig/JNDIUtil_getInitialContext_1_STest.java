package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;

/**
 * Tests for {@link JNDIUtil#getInitialContext()}.
 *
 * The test installs a custom {@link InitialContextFactory} that returns a Mockito mock
 * {@link Context}. The factory class name is set via the standard JNDI system property
 * {@code java.naming.factory.initial}. After invoking {@code JNDIUtil.getInitialContext()}
 * we verify that the returned instance is exactly the mock we supplied.
 *
 * Only a single {@code @Test} method is provided as required.
 */
public class JNDIUtil_getInitialContext_1_STest {

    /**
     * A simple {@link InitialContextFactory} that always returns the same mock {@link Context}
     * instance. The mock is stored in a static field so the test can retrieve it for
     * verification.
     */
    public static class MockContextFactory implements InitialContextFactory {
        static Context mockContext = Mockito.mock(Context.class);

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return mockContext;
        }
    }

    @Test
    public void testGetInitialContext() throws Exception {
        // Preserve the original property so we can restore it after the test.
        String originalFactory = System.getProperty(CoreConstants.JNDI_INITIAL_CONTEXT_FACTORY);
        try {
            // Install our mock factory.
            System.setProperty(CoreConstants.JNDI_INITIAL_CONTEXT_FACTORY,
                    MockContextFactory.class.getName());

            // Invoke the method under test.
            Context ctx = JNDIUtil.getInitialContext();

            // Verify that the returned context is the mock created by our factory.
            assertSame("JNDIUtil should return the Context supplied by the custom InitialContextFactory",
                    MockContextFactory.mockContext, ctx);

            // Additional sanity check: the mock should behave as a Mockito mock.
            assertThat(ctx, Matchers.instanceOf(Context.class));
        } finally {
            // Restore the original system property to avoid side‑effects on other tests.
            if (originalFactory != null) {
                System.setProperty(CoreConstants.JNDI_INITIAL_CONTEXT_FACTORY, originalFactory);
            } else {
                System.clearProperty(CoreConstants.JNDI_INITIAL_CONTEXT_FACTORY);
            }
        }
    }
}
