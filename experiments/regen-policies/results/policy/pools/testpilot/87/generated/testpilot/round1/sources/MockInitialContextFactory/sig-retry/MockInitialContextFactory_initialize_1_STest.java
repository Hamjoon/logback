package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

/**
 * Tests for {@link MockInitialContextFactory#initialize()}.
 */
public class MockInitialContextFactory_initialize_1_STest {

    @Test
    public void testInitialize() throws NamingException {
        // Preserve the original property so we can restore it after the test
        String originalProperty = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        try {
            // Invoke the method under test
            MockInitialContextFactory.initialize();

            // Verify that the system property was set to the fully‑qualified name of the factory class
            String factoryProp = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
            assertNotNull("System property " + Context.INITIAL_CONTEXT_FACTORY + " should be set", factoryProp);
            assertEquals("Factory property should point to MockInitialContextFactory",
                    MockInitialContextFactory.class.getName(), factoryProp);

            // Verify that a new InitialContext can be created without throwing an exception
            InitialContext ctx = new InitialContext();
            assertNotNull("InitialContext should be non‑null after initialization", ctx);

            // The context returned should be the mock implementation created by the factory.
            // Since the mock class is not a public top‑level type, we check its name instead of
            // using a direct instanceof check.
            String ctxClassName = ctx.getClass().getName();
            assertTrue("InitialContext should be an instance of the mock context created by MockInitialContextFactory",
                    ctxClassName.endsWith("$MockContext"));
        } finally {
            // Restore the original property to avoid side‑effects for other tests
            if (originalProperty != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, originalProperty);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
        }
    }
}
