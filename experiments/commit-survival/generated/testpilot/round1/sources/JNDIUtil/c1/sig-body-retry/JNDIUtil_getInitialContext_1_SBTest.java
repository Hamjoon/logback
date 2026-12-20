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
 *
 * The original test expected {@link JNDIUtil#getInitialContext()} to return the exact
 * {@link Context} instance produced by the {@link InitialContextFactory}.  In reality
 * {@code new InitialContext()} returns a wrapper object of type {@code javax.naming.InitialContext}
 * that delegates to the factory‑provided implementation.  Therefore the test has been
 * rewritten to verify that the delegate is indeed the mock created by the factory
 * by performing an operation on the returned context and checking that the mock
 * receives the call.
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
        // -----------------------------------------------------------------
        // Arrange: tell JNDI to use our mock factory
        // -----------------------------------------------------------------
        String originalFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                MockInitialContextFactory.class.getName());

        try {
            // -----------------------------------------------------------------
            // Act: obtain the initial context via the utility method
            // -----------------------------------------------------------------
            Context ctx = JNDIUtil.getInitialContext();

            // -----------------------------------------------------------------
            // Assert: the returned object is a Context (it will be an
            //         javax.naming.InitialContext wrapper) and it delegates to
            //         the mock we supplied.
            // -----------------------------------------------------------------
            assertNotNull("JNDIUtil should not return null", ctx);
            assertTrue("Returned object must implement Context", ctx instanceof Context);

            // Perform an operation that the mock can verify.
            String dummyName = "dummy/name";
            try {
                ctx.lookup(dummyName);
            } catch (NamingException ignored) {
                // The mock does not have a stubbed behaviour, so it will throw
                // a NamingException. That's fine – we only care that the method
                // was invoked on the mock.
            }

            // Verify that the lookup was delegated to the mock context.
            Mockito.verify(MockInitialContextFactory.MOCK_CONTEXT)
                    .lookup(dummyName);
        } finally {
            // -----------------------------------------------------------------
            // Clean‑up: restore the original system property (or clear it)
            // -----------------------------------------------------------------
            if (originalFactory != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, originalFactory);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
        }
    }
}
