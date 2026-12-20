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
 *
 * The original test tried to retrieve a value that was only placed in the
 * environment Hashtable.  The mock context returned by {@code MockInitialContextFactory}
 * does not expose environment entries via {@code lookup}.  Instead, bindings have
 * to be added to the context itself (e.g. via {@code bind} or {@code rebind}).
 *
 * This fixed version binds the key/value pair into the context after it is
 * created and then verifies that the lookup works as expected.
 */
public class MockInitialContextFactory_getInitialContext_2_STest {

    @Test
    public void testGetInitialContext() throws Exception {
        // Prepare a simple environment – the mock context stores it but does not
        // automatically expose it via lookup.
        Hashtable<String, Object> env = new Hashtable<>();
        env.put("testKey", "testValue");

        // Create the factory and obtain a Context
        MockInitialContextFactory factory = new MockInitialContextFactory();
        Context ctx = factory.getInitialContext(env);

        // The returned Context must not be null
        assertNotNull("Context should not be null", ctx);

        // Bind the test entry into the context (the mock does not use the env for lookup)
        ctx.bind("testKey", "testValue");

        // The Context should expose the binding via lookup
        Object lookedUp = ctx.lookup("testKey");
        assertEquals("Lookup should return the value stored in the context", "testValue", lookedUp);

        // The Context's environment should still contain the original entry
        @SuppressWarnings("unchecked")
        Hashtable<Object, Object> ctxEnv = (Hashtable<Object, Object>) ctx.getEnvironment();
        assertThat("Context environment must contain the original entry",
                ctxEnv, Matchers.hasEntry("testKey", "testValue"));
    }
}
