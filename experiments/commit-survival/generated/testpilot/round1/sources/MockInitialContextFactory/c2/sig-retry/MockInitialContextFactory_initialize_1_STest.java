package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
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
        // Preserve the original value of the system property so we can restore it later.
        String originalFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        try {
            // Ensure the property is cleared before invoking the method under test.
            // This guarantees that {@link MockInitialContextFactory#initialize()} will set it.
            System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);

            // Invoke the method under test.
            MockInitialContextFactory.initialize();

            // Verify that the system property has been set to the mock factory class name.
            assertEquals(
                MockInitialContextFactory.class.getName(),
                System.getProperty(Context.INITIAL_CONTEXT_FACTORY)
            );

            // Verify that an InitialContext can now be created without throwing an exception.
            InitialContext ctx = new InitialContext();
            assertNotNull("InitialContext should not be null after initialization", ctx);
        } finally {
            // Restore the original system property value to avoid side‑effects for other tests.
            if (originalFactory != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, originalFactory);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
        }
    }
}
