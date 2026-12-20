package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.NamingException;

import static org.junit.Assert.*;

/**
 * Tests for {@link MockInitialContextFactory#getContext()}.
 */
public class MockInitialContextFactory_getContext_3_STest {

    private static final String INITIAL_CONTEXT_FACTORY_PROP = Context.INITIAL_CONTEXT_FACTORY;
    private String originalFactoryProperty;

    @Before
    public void setUp() {
        // Preserve any existing setting so we can restore it later
        originalFactoryProperty = System.getProperty(INITIAL_CONTEXT_FACTORY_PROP);
        // Tell JNDI to use the mock factory for this test
        System.setProperty(INITIAL_CONTEXT_FACTORY_PROP,
                MockInitialContextFactory.class.getName());
    }

    @After
    public void tearDown() {
        // Restore the original property value (or clear it if it was not set)
        if (originalFactoryProperty != null) {
            System.setProperty(INITIAL_CONTEXT_FACTORY_PROP, originalFactoryProperty);
        } else {
            System.clearProperty(INITIAL_CONTEXT_FACTORY_PROP);
        }
    }

    @Test
    public void testGetContext() throws NamingException {
        // Obtain the context for the first time
        MockInitialContext ctx1 = MockInitialContextFactory.getContext();
        assertNotNull("The first call to getContext() must not return null", ctx1);

        // Obtain the context a second time and verify that the same instance is returned
        MockInitialContext ctx2 = MockInitialContextFactory.getContext();
        assertSame("Subsequent calls to getContext() should return the same instance", ctx1, ctx2);

        // Verify basic JNDI operations on the mock context
        String name = "java:comp/env/testKey";
        String expectedValue = "testValue";

        ctx1.bind(name, expectedValue);
        Object actualValue = ctx2.lookup(name);
        assertEquals("Value retrieved via lookup must match the value bound earlier",
                expectedValue, actualValue);
    }
}
