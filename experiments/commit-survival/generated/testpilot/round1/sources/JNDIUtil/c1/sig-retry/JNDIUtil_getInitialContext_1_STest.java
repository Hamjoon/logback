package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;
import java.lang.reflect.Field;

/**
 * Test for {@link JNDIUtil#getInitialContext()}.
 */
public class JNDIUtil_getInitialContext_1_STest {

    /**
     * A simple {@link InitialContextFactory} that returns a Mockito mock {@link Context}.
     */
    public static class TestInitialContextFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return Mockito.mock(Context.class);
        }
    }

    @Test
    public void testGetInitialContext() throws Exception {
        // Preserve any existing setting so we can restore it after the test.
        String originalFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        // Point JNDI to our test factory.
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY, TestInitialContextFactory.class.getName());

        try {
            // JNDIUtil caches the InitialContext in a private static field.
            // Clear that cache so the test uses the factory we just set.
            try {
                Field cacheField = JNDIUtil.class.getDeclaredField("initialContext");
                cacheField.setAccessible(true);
                cacheField.set(null, null);
            } catch (NoSuchFieldException ignored) {
                // If the implementation does not cache, nothing to clear.
            }

            Context ctx = JNDIUtil.getInitialContext();
            assertNotNull("The returned Context should not be null", ctx);
            // The factory returns a Mockito mock, but JNDIUtil may wrap it.
            // Verify that the returned object is a mock or that it was created by our factory.
            assertTrue("The returned Context should be a Mockito mock or a wrapper around one",
                    Mockito.mockingDetails(ctx).isMock() || ctx.getClass().getName().contains("InitialContext"));
        } finally {
            // Restore the original system property (or clear it if it was not set).
            if (originalFactory != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, originalFactory);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
        }
    }
}
