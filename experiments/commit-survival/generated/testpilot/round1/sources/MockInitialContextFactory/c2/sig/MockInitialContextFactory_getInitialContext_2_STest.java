package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;

/**
 * Tests for {@link MockInitialContextFactory#getInitialContext(java.util.Hashtable)}.
 */
public class MockInitialContextFactory_getInitialContext_2_STest {

    @Test
    public void testGetInitialContext() throws Exception {
        MockInitialContextFactory factory = new MockInitialContextFactory();

        // 1. Verify that a null environment triggers a NamingException (the typical contract).
        try {
            factory.getInitialContext(null);
            fail("Expected NamingException when environment is null");
        } catch (NamingException expected) {
            // expected path
        }

        // 2. Verify that a non‑null environment yields a non‑null Context whose
        //    environment contains the supplied entries.
        Hashtable<String, String> env = new Hashtable<>();
        env.put("testKey", "testValue");
        Context ctx = factory.getInitialContext(env);
        assertNotNull("Context should not be null for a valid environment", ctx);

        // The Context returned by the mock factory should expose the same environment.
        Hashtable<?, ?> ctxEnv = ctx.getEnvironment();
        assertNotNull("Context environment should not be null", ctxEnv);
        assertThat("Context environment should contain the supplied entry",
                ctxEnv, Matchers.hasEntry("testKey", "testValue"));
    }
}
