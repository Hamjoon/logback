package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Before;
import org.junit.Test;

import javax.naming.NamingException;
import java.util.Hashtable;

import static org.junit.Assert.*;

public class MockInitialContextFactoryTest {

    /**
     * Ensure a fresh MockInitialContext is created before each test so that
     * static state does not leak between test methods.
     */
    @Before
    public void setUp() {
        // Re‑initialise the factory – this will replace the static {@code mic}
        // with a new MockInitialContext instance.
        MockInitialContextFactory.initialize();
        assertNotNull("Factory should have a non‑null context after initialise()", MockInitialContextFactory.getContext());
    }

    /**
     * The static initializer of {@link MockInitialContextFactory} should create
     * a {@link MockInitialContext} instance as soon as the class is loaded.
     */
    @Test
    public void testStaticInitializerCreatesContext() throws Exception {
        // Force class loading (already loaded by the test runner, but we double‑check)
        Class<?> clazz = Class.forName("ch.qos.logback.core.testUtil.MockInitialContextFactory");
        // The static field should have been populated by the static block.
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer must have created a MockInitialContext", ctx);
    }

    /**
     * {@link MockInitialContextFactory#initialize()} must replace the existing
     * context with a brand‑new instance.
     */
    @Test
    public void testInitializeCreatesNewContext() {
        MockInitialContext first = MockInitialContextFactory.getContext();
        // Populate the map so we can detect a replacement later.
        first.map.put("key", "firstValue");

        // Re‑initialise – a new instance should be created.
        MockInitialContextFactory.initialize();
        MockInitialContext second = MockInitialContextFactory.getContext();

        assertNotNull("After initialise() the context must not be null", second);
        assertNotSame("A new MockInitialContext instance should be created", first, second);
        // The new context must start with an empty map.
        assertFalse("New context map should be empty", second.map.containsKey("key"));
    }

    /**
     * {@link MockInitialContextFactory#getInitialContext(java.util.Hashtable)} must
     * return the same instance that {@link MockInitialContextFactory#getContext()}
     * returns, irrespective of the supplied environment.
     */
    @Test
    public void testGetInitialContextReturnsFactoryContext() throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        env.put("foo", "bar");

        MockInitialContext fromFactory = MockInitialContextFactory.getContext();
        MockInitialContext fromMethod = (MockInitialContext) MockInitialContextFactory.getInitialContext(env);

        assertSame("getInitialContext must return the same object as getContext()", fromFactory, fromMethod);
    }

    /**
     * Verify that objects placed into the underlying {@link MockInitialContext#map}
     * can be retrieved via {@link MockInitialContext#lookup(String)}.
     */
    @Test
    public void testLookupReturnsStoredObject() throws NamingException {
        MockInitialContext ctx = MockInitialContextFactory.getContext();

        // Prepare test data
        String name = "myService";
        Object expected = new Object();
        ctx.map.put(name, expected);

        // Perform lookup through the context returned by the factory
        Object actual = ctx.lookup(name);
        assertSame("lookup should return the exact object stored in the map", expected, actual);
    }

    /**
     * When a name is not present in the map, {@link MockInitialContext#lookup(String)}
     * must throw a {@link NamingException}.
     */
    @Test(expected = NamingException.class)
    public void testLookupMissingNameThrowsException() throws NamingException {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        // Ensure the map is empty for the test name.
        ctx.map.remove("nonExisting");

        // This call should raise NamingException according to MockInitialContext contract.
        ctx.lookup("nonExisting");
    }

    /**
     * The factory should gracefully handle a {@code null} environment map.
     */
    @Test
    public void testGetInitialContextWithNullEnvironment() throws NamingException {
        MockInitialContext result = (MockInitialContext) MockInitialContextFactory.getInitialContext(null);
        assertSame("null environment must still return the factory's context", MockInitialContextFactory.getContext(), result);
    }
}
