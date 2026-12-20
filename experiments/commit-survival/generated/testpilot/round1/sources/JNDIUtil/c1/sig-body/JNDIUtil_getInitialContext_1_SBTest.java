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
 * Tests for {@link JNDIUtil#getInitialContext()}.
 */
public class JNDIUtil_getInitialContext_1_SBTest {

    /**
     * A simple {@link InitialContextFactory} that returns a Mockito mock {@link Context}.
     */
    public static class MockInitialContextFactory implements InitialContextFactory {

        /** The mock Context that will be returned by the factory. */
        static final Context MOCK_CONTEXT = Mockito.mock(Context.class);

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return MOCK_CONTEXT;
        }
    }

    @Test
    public void testGetInitialContext() throws Exception {
        // Arrange: tell JNDI to use our mock factory
        String originalFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                MockInitialContextFactory.class.getName());

        try {
            // Act: obtain the initial context via the utility method
            Context ctx = JNDIUtil.getInitialContext();

            // Assert: the returned context is the mock we supplied
            assertSame("JNDIUtil should return the Context supplied by the factory",
                    MockInitialContextFactory.MOCK_CONTEXT, ctx);
        } finally {
            // Clean‑up: restore the original system property (or clear it)
            if (originalFactory != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, originalFactory);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
        }
    }
}
