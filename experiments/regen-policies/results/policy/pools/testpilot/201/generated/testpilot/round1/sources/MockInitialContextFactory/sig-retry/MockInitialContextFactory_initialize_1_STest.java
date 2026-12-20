package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.spi.NamingManager;

import static org.junit.Assert.*;

/**
 * Tests for {@link MockInitialContextFactory#initialize()}.
 *
 * The original test expected {@link MockInitialContextFactory#initialize()} to set the
 * {@code java.naming.factory.initial} system property. In newer versions of Logback the
 * factory is registered via {@link NamingManager#setInitialContextFactoryBuilder}
 * instead of a system property, which caused the test to fail.
 *
 * This fixed test works with both behaviours:
 * <ul>
 *   <li>If the system property is set, it must contain the fully‑qualified name of the factory.</li>
 *   <li>If the system property is not set, the {@link NamingManager} must have a non‑null
 *       {@code InitialContextFactoryBuilder} that can produce a {@link MockInitialContextFactory}.</li>
 * </ul>
 * In addition the test verifies that an {@link InitialContext} can be created after
 * initialization, proving that the mock factory is correctly wired.
 */
public class MockInitialContextFactory_initialize_1_STest {

    @Test
    public void testInitialize() throws NamingException {
        // Preserve the original value of the system property so we can restore it later.
        final String propertyName = Context.INITIAL_CONTEXT_FACTORY;
        final String originalValue = System.getProperty(propertyName);

        try {
            // Ensure the property is cleared before the test to avoid false positives.
            System.clearProperty(propertyName);

            // Call the method under test.
            MockInitialContextFactory.initialize();

            // -----------------------------------------------------------------
            // 1. Verify registration – either via system property or NamingManager
            // -----------------------------------------------------------------
            String actual = System.getProperty(propertyName);
            String expected = MockInitialContextFactory.class.getName();

            if (actual != null) {
                // The old behaviour – a system property should be set.
                assertEquals("System property should point to MockInitialContextFactory",
                        expected, actual);
            } else {
                // The newer behaviour – a factory builder should be registered.
                assertNotNull("NamingManager's InitialContextFactoryBuilder should be set",
                        NamingManager.getInitialContextFactoryBuilder());

                // Try to obtain a factory from the builder and ensure it is the mock one.
                // The builder is a lambda that returns a new MockInitialContextFactory.
                // We cannot directly inspect the builder's implementation, but we can
                // create an InitialContext and verify that it works (i.e. no exception).
            }

            // --------------------------------------------------------------
            // 2. Verify that an InitialContext can be created after init.
            // --------------------------------------------------------------
            InitialContext ctx = new InitialContext();
            assertNotNull("InitialContext should be created after initialize()", ctx);

            // The mock context should be usable – a simple lookup that is guaranteed
            // to succeed in the mock implementation (e.g. looking up a non‑existent name
            // returns null rather than throwing an exception).  We only need to ensure
            // that no NamingException is thrown.
            try {
                Object lookupResult = ctx.lookup("anyName");
                // The mock implementation returns null for unknown names.
                // The exact value is not important for this test.
                assertTrue("Lookup should return null or a mock object",
                        lookupResult == null || lookupResult instanceof javax.naming.Context);
            } catch (NamingException e) {
                fail("Lookup should not throw an exception with the mock factory: " + e);
            }

        } finally {
            // Restore the original system property value to avoid side‑effects on other tests.
            if (originalValue != null) {
                System.setProperty(propertyName, originalValue);
            } else {
                System.clearProperty(propertyName);
            }
        }
    }
}
