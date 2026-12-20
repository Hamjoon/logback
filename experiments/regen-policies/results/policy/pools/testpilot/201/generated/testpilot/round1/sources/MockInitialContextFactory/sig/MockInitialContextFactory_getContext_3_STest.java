package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;

import static org.junit.Assert.*;

import javax.naming.NamingException;

/**
 * Tests for {@link MockInitialContextFactory#getContext()}.
 */
public class MockInitialContextFactory_getContext_3_STest {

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
        assertEquals("Value retrieved via lookup must match the value bound earlier", expectedValue, actualValue);
    }
}
