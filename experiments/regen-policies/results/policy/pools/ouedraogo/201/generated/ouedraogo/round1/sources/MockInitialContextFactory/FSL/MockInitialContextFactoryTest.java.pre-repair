package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Hashtable;
import javax.naming.NamingException;

/**
 * Comprehensive JUnit‑4 test suite for {@link MockInitialContextFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>static initialization block execution</li>
 *   <li>{@link MockInitialContextFactory#initialize()}</li>
 *   <li>{@link MockInitialContextFactory#getInitialContext(Hashtable)}</li>
 *   <li>{@link MockInitialContextFactory#getContext()}</li>
 *   <li>basic interaction with the underlying {@link MockInitialContext}</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests instantiate real
 * objects exactly as the production code expects.
 */
public class MockInitialContextFactoryTest {

    /**
     * Verify that the static initializer has been executed and that the
     * {@code mic} field has been populated with a non‑null {@link MockInitialContext}
     * instance.
     *
     * The static block prints a line to {@code System.out}; loading the class
     * via {@code Class.forName} guarantees that the block runs exactly once.
     */
    @Test
    public void testStaticInitializerCreatesContext() throws Exception {
        // Force class loading (if it hasn't happened already)
        Class.forName("ch.qos.logback.core.testUtil.MockInitialContextFactory");

        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer should create a non‑null MockInitialContext", ctx);
    }

    /**
     * Ensure that {@link MockInitialContextFactory#initialize()} creates a fresh
     * {@link MockInitialContext} each time it is called.
     */
    @Test
    public void testInitializeCreatesNewInstance() throws NamingException {
        // Capture the current instance
        MockInitialContext first = MockInitialContextFactory.getContext();
        assertNotNull("First context should not be null", first);

        // Re‑initialise
        MockInitialContextFactory.initialize();

        MockInitialContext second = MockInitialContextFactory.getContext();
        assertNotNull("Second context should not be null", second);

        // The two instances must be different objects
        assertNotSame("initialize() should replace the existing context with a new one", first, second);
    }

    /**
     * Verify that {@link MockInitialContextFactory#getInitialContext(Hashtable)}
     * returns the same object that {@link MockInitialContextFactory#getContext()}
     * returns, regardless of the supplied environment map (including {@code null}).
     */
    @Test
    public void testGetInitialContextReturnsFactoryContext() throws NamingException {
        // Empty environment
        Hashtable<?, ?> env = new Hashtable<>();
        Context ctxFromFactory = MockInitialContextFactory.getInitialContext(env);
        MockInitialContext ctxFromGetter = MockInitialContextFactory.getContext();

        assertSame("getInitialContext should return the same instance as getContext()", ctxFromGetter, ctxFromFactory);

        // Null environment – method signature allows null, behaviour should be identical
        Context ctxFromNullEnv = MockInitialContextFactory.getInitialContext(null);
        assertSame("getInitialContext(null) should also return the same instance", ctxFromGetter, ctxFromNullEnv);
    }

    /**
     * Basic functional test of the underlying {@link MockInitialContext}.
     *
     * The {@code map} field is public, so we can populate it and verify that
     * {@code lookup(String)} correctly retrieves the stored value.
     */
    @Test
    public void testLookupWorksWithPopulatedMap() throws NamingException {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Context must be available for lookup test", ctx);

        // Prepare a test entry
        String key = "myResource";
        String expectedValue = "theValue";
        ctx.map.put(key, expectedValue);

        // Perform lookup via the context returned by the factory
        Object actual = ctx.lookup(key);
        assertEquals("lookup should return the object stored in the map", expectedValue, actual);
    }

    /**
     * Verify that looking up an unknown name results in a {@link NamingException}.
     * The exact exception type/message is implementation dependent, but the contract
     * of {@link javax.naming.Context#lookup(String)} specifies that a failure should
     * raise a {@code NamingException}.
     */
    @Test(expected = NamingException.class)
    public void testLookupUnknownNameThrowsException() throws NamingException {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Context must be available for lookup test", ctx);

        // Ensure the map does not contain the key
        String missingKey = "nonExistent";
        ctx.map.remove(missingKey);

        // This call is expected to throw NamingException
        ctx.lookup(missingKey);
    }
}
