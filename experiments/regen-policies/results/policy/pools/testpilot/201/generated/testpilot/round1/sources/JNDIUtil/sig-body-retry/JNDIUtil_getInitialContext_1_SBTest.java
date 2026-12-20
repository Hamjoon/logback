package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.lang.reflect.Field;
import java.util.Hashtable;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link JNDIUtil#getInitialContext()}.
 *
 * The test installs a custom {@code InitialContextFactory} that returns a
 * Mockito‑mocked {@link Context}. This avoids the need for a real JNDI
 * provider while still exercising the static method logic.
 *
 * The original test failed because {@link JNDIUtil} caches the
 * {@link Context} in a private static field. When the test set the
 * {@code java.naming.factory.initial} system property, the cached instance
 * had already been created, so {@link JNDIUtil#getInitialContext()} returned
 * the previously cached {@link InitialContext} instead of the mock supplied
 * by our factory. The fix clears the cache via reflection before invoking
 * the method under test.
 */
public class JNDIUtil_getInitialContext_1_SBTest {

    /**
     * Custom {@code InitialContextFactory} used only for this test.
     * It returns a pre‑created mock {@link Context} instance.
     */
    public static class TestInitialContextFactory implements InitialContextFactory {
        // A single mock instance that the factory will always return.
        static final Context MOCK_CONTEXT = Mockito.mock(Context.class);

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return MOCK_CONTEXT;
        }
    }

    @Test
    public void testGetInitialContext() throws Exception {
        // Preserve any existing setting so we can restore it after the test.
        String originalFactory = System.getProperty("java.naming.factory.initial");
        // Preserve any previously cached Context inside JNDIUtil.
        Field cacheField = JNDIUtil.class.getDeclaredField("initialContext");
        cacheField.setAccessible(true);
        Object originalCachedContext = cacheField.get(null);

        try {
            // Install our test factory.
            System.setProperty("java.naming.factory.initial",
                    TestInitialContextFactory.class.getName());

            // Clear the cached Context so that JNDIUtil will create a new one
            // using the just‑installed factory.
            cacheField.set(null, null);

            // Invoke the method under test.
            Context ctx = JNDIUtil.getInitialContext();

            // Verify that the returned Context is exactly the mock supplied by our factory.
            assertSame(
                    "JNDIUtil should return the Context provided by the custom InitialContextFactory",
                    TestInitialContextFactory.MOCK_CONTEXT,
                    ctx);
        } finally {
            // Restore the original system property (or clear it if it was not set).
            if (originalFactory != null) {
                System.setProperty("java.naming.factory.initial", originalFactory);
            } else {
                System.clearProperty("java.naming.factory.initial");
            }
            // Restore the original cached Context (if any) to avoid side‑effects for other tests.
            cacheField.set(null, originalCachedContext);
        }
    }
}
