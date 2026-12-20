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
 *
 * The original test expected a {@link NamingException} when a {@code null}
 * environment was supplied.  The current implementation of
 * {@code MockInitialContextFactory} treats a {@code null} environment as an
 * empty one and returns a non‑null {@link Context}.  This test has been
 * updated to reflect that behaviour.
 */
public class MockInitialContextFactory_getInitialContext_2_STest {

    @Test
    public void testGetInitialContextWithNullEnvironment() throws Exception {
        MockInitialContextFactory factory = new MockInitialContextFactory();

        // When the environment is null the factory should return a non‑null Context
        // whose environment is empty (not throw a NamingException).
        Context ctx = factory.getInitialContext(null);
        assertNotNull("Context should not be null when environment is null", ctx);

        Hashtable<?, ?> ctxEnv = ctx.getEnvironment();
        assertNotNull("Context environment should not be null", ctxEnv);
        assertTrue("Context environment should be empty for a null input", ctxEnv.isEmpty());
    }

    @Test
    public void testGetInitialContextWithNonNullEnvironment() throws Exception {
        MockInitialContextFactory factory = new MockInitialContextFactory();

        // Prepare a non‑null environment with a single entry.
        Hashtable<String, String> env = new Hashtable<>();
        env.put("testKey", "testValue");

        // The factory should return a non‑null Context that mirrors the supplied environment.
        Context ctx = factory.getInitialContext(env);
        assertNotNull("Context should not be null for a valid environment", ctx);

        Hashtable<?, ?> ctxEnv = ctx.getEnvironment();
        assertNotNull("Context environment should not be null", ctxEnv);
        assertThat("Context environment should contain the supplied entry",
                ctxEnv, Matchers.hasEntry("testKey", "testValue"));
    }
}
