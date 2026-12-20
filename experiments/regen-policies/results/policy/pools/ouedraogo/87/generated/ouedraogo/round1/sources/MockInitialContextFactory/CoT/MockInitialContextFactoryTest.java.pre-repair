package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;

/**
 * JUnit4 test suite for {@link MockInitialContextFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures and basic contract.</li>
 *   <li>Static initialisation side‑effects.</li>
 *   <li>Normal usage of {@code getInitialContext} and {@code getContext}.</li>
 *   <li>Edge cases such as a {@code null} environment or a populated {@code Hashtable}.</li>
 *   <li>Re‑initialisation behaviour (a new {@link MockInitialContext} should be created).</li>
 * </ul>
 */
public class MockInitialContextFactoryTest {

    /**
     * Verify that the static initializer has run and created a non‑null
     * {@link MockInitialContext} instance.
     */
    @Test
    public void staticInitializerCreatesContext() {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer should create a MockInitialContext", ctx);
    }

    /**
     * Basic contract of {@code getInitialContext}: it must return the same
     * instance that {@code getContext()} returns, regardless of the supplied
     * environment.
     */
    @Test
    public void getInitialContextReturnsFactoryContext() throws NamingException {
        // environment can be null
        Context ctxFromFactory = MockInitialContextFactory.getInitialContext(null);
        MockInitialContext ctxFromGetter = MockInitialContextFactory.getContext();

        assertSame("getInitialContext(null) should return the same instance as getContext()", 
                   ctxFromGetter, ctxFromFactory);
    }

    /**
     * Ensure that a non‑null, populated {@code Hashtable} does not affect the
     * returned context.
     */
    @Test
    public void getInitialContextIgnoresEnvironment() throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        env.put("java.naming.factory.initial", "some.value");
        env.put("custom.key", "custom.value");

        Context ctx = MockInitialContextFactory.getInitialContext(env);
        assertNotNull("Context should not be null even with a populated environment", ctx);
        assertSame("Context returned should be the same as the singleton stored in the factory",
                   MockInitialContextFactory.getContext(), ctx);
    }

    /**
     * Verify that calling {@code initialize()} again replaces the stored
     * {@link MockInitialContext} with a new instance.
     */
    @Test
    public void reinitializeCreatesNewContextInstance() {
        MockInitialContext firstInstance = MockInitialContextFactory.getContext();
        assertNotNull("First instance must be non‑null before re‑initialisation", firstInstance);

        // Re‑initialise the factory
        MockInitialContextFactory.initialize();

        MockInitialContext secondInstance = MockInitialContextFactory.getContext();
        assertNotNull("Second instance must be non‑null after re‑initialisation", secondInstance);
        assertNotSame("Re‑initialisation should produce a different MockInitialContext instance",
                      firstInstance, secondInstance);
    }

    /**
     * The {@link MockInitialContext} returned by the factory should behave like a
     * regular {@link Context}. We perform a simple lookup on the underlying map to
     * ensure the object is functional.
     */
    @Test
    public void returnedContextIsFunctional() throws NamingException {
        MockInitialContext ctx = MockInitialContextFactory.getContext();

        // The map inside MockInitialContext is public – put a test entry.
        ctx.map.put("testKey", "testValue");

        Object lookedUp = ctx.lookup("testKey");
        assertEquals("Lookup should return the value that was put into the map", 
                     "testValue", lookedUp);
    }

    /**
     * Edge case: lookup of a non‑existent name should result in a {@link NamingException}.
     * This verifies the exception handling of the underlying {@link MockInitialContext}.
     */
    @Test(expected = NamingException.class)
    public void lookupNonExistentNameThrowsNamingException() throws NamingException {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        // Ensure the key is absent
        ctx.map.remove("missingKey");
        ctx.lookup("missingKey"); // should throw NamingException
    }
}
