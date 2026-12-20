package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.naming.Context;
import java.util.Hashtable;

/**
 * Tests for {@link MockInitialContextFactory#getInitialContext(java.util.Hashtable)}.
 */
public class MockInitialContextFactory_getInitialContext_2_STest {

    @Test
    public void testGetInitialContext() throws Exception {
        // Prepare a simple environment with a known binding
        Hashtable<String, Object> env = new Hashtable<>();
        env.put("testKey", "testValue");

        // Create the factory and obtain a Context
        MockInitialContextFactory factory = new MockInitialContextFactory();
        Context ctx = factory.getInitialContext(env);

        // The returned Context must not be null
        assertNotNull("Context should not be null", ctx);

        // The Context should expose the binding via lookup
        Object lookedUp = ctx.lookup("testKey");
        assertEquals("Lookup should return the value stored in the environment", "testValue", lookedUp);

        // The Context's environment should contain the same entry
        @SuppressWarnings("unchecked")
        Hashtable<Object, Object> ctxEnv = (Hashtable<Object, Object>) ctx.getEnvironment();
        assertThat("Context environment must contain the original entry",
                ctxEnv, Matchers.hasEntry("testKey", "testValue"));
    }
}
