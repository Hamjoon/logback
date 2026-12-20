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
 * Test for {@link JNDIUtil#getInitialContext()}.
 */
public class JNDIUtil_getInitialContext_1_STest {

    /**
     * A simple {@link InitialContextFactory} that returns a Mockito mock {@link Context}.
     */
    public static class TestInitialContextFactory implements InitialContextFactory {
        static final Context MOCK_CONTEXT = Mockito.mock(Context.class);

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return MOCK_CONTEXT;
        }
    }

    @Test
    public void testGetInitialContext() throws Exception {
        // Preserve any existing setting
        String originalFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        // Point JNDI to our test factory
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY, TestInitialContextFactory.class.getName());

        try {
            Context ctx = JNDIUtil.getInitialContext();
            assertNotNull("InitialContext should not be null", ctx);
            assertSame("Returned Context should be the mock supplied by the test factory",
                    TestInitialContextFactory.MOCK_CONTEXT, ctx);
        } finally {
            // Restore original property (or clear it if it was not set)
            if (originalFactory != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, originalFactory);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
        }
    }
}
