package ch.qos.logback.core.testUtil;

import org.junit.Before;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;
import java.util.Map;

import static org.junit.Assert.*;

public class MockInitialContextFactoryTest {

    /**
     * Ensure that each test starts with a fresh {@link MockInitialContext}
     * created by the {@code initialize()} method. The static initializer of
     * {@link MockInitialContextFactory} already creates a context, but we call
     * {@code initialize()} explicitly so that the tests are independent of the
     * order in which JUnit executes them.
     */
    @Before
    public void setUp() {
        MockInitialContextFactory.initialize();
    }

    /**
     * Verify that the static initializer of {@link MockInitialContextFactory}
     * creates a non‑null {@link MockInitialContext}. The static block prints a
     * message to {@code System.out} – we don't capture that output, we only
     * assert the side‑effect (the created context).
     */
    @Test
    public void staticInitializationCreatesContext() {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Context should be created by static initializer", ctx);
        assertTrue("Context should be an instance of MockInitialContext",
                ctx instanceof MockInitialContext);
    }

    /**
     * The {@code initialize()} method must replace the existing context with a
     * brand‑new instance. We mutate the current context's map, invoke
     * {@code initialize()}, and then verify that a different object is now
     * stored and that its map is empty.
     */
    @Test
    public void initializeRecreatesContext() throws NamingException {
        // Grab the original context and put a dummy entry inside its public map.
        MockInitialContext original = MockInitialContextFactory.getContext();
        assertNotNull(original);
        Map<String, Object> originalMap = original.map;
        originalMap.put("dummyKey", "dummyValue");
        assertFalse("Original map should contain the dummy entry", originalMap.isEmpty());

        // Re‑initialize – this should create a new MockInitialContext.
        MockInitialContextFactory.initialize();

        MockInitialContext refreshed = MockInitialContextFactory.getContext();
        assertNotNull(refreshed);
        assertNotSame("A new instance must be created after initialize()", original, refreshed);

        // The new context's map must be empty (i.e., not carry over the previous entry).
        Map<String, Object> refreshedMap = refreshed.map;
        assertTrue("New context's map should be empty after re‑initialisation", refreshedMap.isEmpty());
    }

    /**
     * {@code getInitialContext()} must return the same instance that
     * {@code getContext()} returns, regardless of the supplied environment.
     */
    @Test
    public void getInitialContextReturnsSameInstance() throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        Context ctxFromFactory = MockInitialContextFactory.getInitialContext(env);
        MockInitialContext ctxFromGetter = MockInitialContextFactory.getContext();

        assertSame("getInitialContext should return the same instance as getContext()", ctxFromGetter, ctxFromFactory);
        assertTrue("Returned context must be a MockInitialContext", ctxFromFactory instanceof MockInitialContext);
    }

    /**
     * Verify that {@code getInitialContext()} works when a non‑empty environment
     * table is supplied. The method does not use the environment, but the test
     * ensures that no exception is thrown and the same instance is returned.
     */
    @Test
    public void getInitialContextWithNonEmptyEnvironment() throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        env.put("java.naming.provider.url", "ldap://example.com");
        env.put("java.naming.factory.initial", "com.example.FooFactory");

        Context ctx = MockInitialContextFactory.getInitialContext(env);
        assertNotNull("Context should not be null when environment is provided", ctx);
        assertSame("Context instance must be identical to the one stored in the factory",
                MockInitialContextFactory.getContext(), ctx);
    }

    /**
     * The factory's {@code getInitialContext} method declares {@code NamingException}
     * but never actually throws it. This test confirms that the method behaves
     * correctly when a {@code null} environment is passed.
     */
    @Test
    public void getInitialContextWithNullEnvironment() throws NamingException {
        Context ctx = MockInitialContextFactory.getInitialContext(null);
        assertNotNull("Context should be returned even when environment is null", ctx);
        assertSame("Returned context must be the singleton stored in the factory",
                MockInitialContextFactory.getContext(), ctx);
    }
}
