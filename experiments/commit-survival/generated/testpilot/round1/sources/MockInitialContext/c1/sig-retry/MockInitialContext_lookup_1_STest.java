package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.NamingException;

import static org.junit.Assert.*;

public class MockInitialContext_lookup_1_STest {

    private static final String FACTORY_PROPERTY = Context.INITIAL_CONTEXT_FACTORY;
    private String originalFactoryProperty;

    @Before
    public void setUp() {
        // Preserve any existing factory setting so we can restore it later
        originalFactoryProperty = System.getProperty(FACTORY_PROPERTY);
        // Tell JNDI to use the mock factory supplied by Logback test utilities
        System.setProperty(FACTORY_PROPERTY,
                MockInitialContextFactory.class.getName());
    }

    @After
    public void tearDown() {
        // Restore the original property (or clear it if it was not set)
        if (originalFactoryProperty != null) {
            System.setProperty(FACTORY_PROPERTY, originalFactoryProperty);
        } else {
            System.clearProperty(FACTORY_PROPERTY);
        }
    }

    @Test
    public void testLookup() throws NamingException {
        // Arrange: create a mock context and bind a known name
        MockInitialContext ctx = new MockInitialContext();
        String boundName = "myResource";
        String boundValue = "expectedValue";
        ctx.bind(boundName, boundValue);

        // Act: look up the bound name
        Object result = ctx.lookup(boundName);

        // Assert: the lookup returns the exact object that was bound
        assertEquals("lookup should return the object that was bound", boundValue, result);

        // Act & Assert: looking up an unknown name must throw NamingException
        try {
            ctx.lookup("unknownResource");
            fail("Expected NamingException when looking up an unbound name");
        } catch (NamingException e) {
            // expected path – optionally verify the message
            assertTrue(e.getMessage().contains("unknownResource"));
        }
    }
}
