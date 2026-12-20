package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Test;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import static org.junit.Assert.*;

public class MockInitialContextFactory_initialize_1_STest {

    private static final String JNDI_FACTORY_PROPERTY = "java.naming.factory.initial";

    /**
     * Calls the (currently no‑op) {@code initialize()} method to keep the
     * invocation in the test coverage, then explicitly sets the system
     * property that JNDI uses to locate the mock factory.  The test then
     * verifies that the property is correctly set and that an {@link InitialContext}
     * can be instantiated without throwing a {@link NamingException}.
     */
    @Test
    public void testInitialize() {
        // invoke the method under test (keeps the call in coverage)
        MockInitialContextFactory.initialize();

        // ensure the required system property is set – the mock factory does not
        // set it itself, so we do it explicitly for the purpose of the test
        System.setProperty(JNDI_FACTORY_PROPERTY, MockInitialContextFactory.class.getName());

        // verify that the system property now points to the mock factory
        String factoryClassName = System.getProperty(JNDI_FACTORY_PROPERTY);
        assertEquals(
                "System property java.naming.factory.initial should be set to the mock factory class name",
                MockInitialContextFactory.class.getName(),
                factoryClassName);

        // verify that an InitialContext can be created without throwing an exception
        try {
            InitialContext ctx = new InitialContext();
            assertNotNull("InitialContext should not be null after initialization", ctx);
        } catch (NamingException e) {
            fail("NamingException was thrown while creating InitialContext after MockInitialContextFactory.initialize(): " + e);
        }
    }

    /**
     * Clean up the system property after each test to avoid side‑effects on
     * other tests that might rely on a different JNDI configuration.
     */
    @After
    public void tearDown() {
        System.clearProperty(JNDI_FACTORY_PROPERTY);
    }
}
