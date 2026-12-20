package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Hashtable;
import javax.naming.NamingException;

/**
 * Comprehensive JUnit‑4 test suite for {@link MockInitialContextFactory}.
 *
 * The class under test contains only static state and three public members:
 * <ul>
 *   <li>{@code static MockInitialContext mic}</li>
 *   <li>{@code static void initialize()}</li>
 *   <li>{@code Context getInitialContext(Hashtable<?,?>)}</li>
 *   <li>{@code static MockInitialContext getContext()}</li>
 * </ul>
 *
 * The tests verify:
 * <ol>
 *   <li>that the static initializer correctly creates a {@link MockInitialContext} instance;</li>
 *   <li>that {@code getContext()} always returns the same {@link MockInitialContext} object that was created by the static block;</li>
 *   <li>that {@code getInitialContext(...)} returns the same instance as {@code getContext()};</li>
 *   <li>that calling {@code initialize()} replaces the existing context with a brand‑new instance;</li>
 *   <li>that the created {@link MockInitialContext} behaves as expected (its internal map is initially empty and lookup works for a value that we bind).</li>
 * </ol>
 *
 * No external mocking frameworks are used – all objects are real instances created via the public
 * constructors and factory methods defined in the source code.
 */
public class MockInitialContextFactoryTest {

    /**
     * Helper that forces the class loader to load {@link MockInitialContextFactory}
     * and triggers the static initializer.  The call to {@code Class.forName}
     * guarantees that the static block has been executed before the test body runs.
     */
    private void triggerStaticInitialization() throws ClassNotFoundException {
        Class.forName(MockInitialContextFactory.class.getName());
    }

    @Test
    public void staticInitializerCreatesContext() throws Exception {
        // Ensure the class is loaded and the static block executed.
        triggerStaticInitialization();

        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer should have created a MockInitialContext", ctx);
        assertThat(ctx, instanceOf(MockInitialContext.class));

        // The internal map of a freshly created MockInitialContext should be empty.
        assertTrue("New MockInitialContext should start with an empty map", ctx.map.isEmpty());
    }

    @Test
    public void getInitialContextReturnsSameInstanceAsGetContext() throws NamingException {
        // The factory instance – we need a concrete object to call the non‑static method.
        MockInitialContextFactory factory = new MockInitialContextFactory();

        // The environment can be null – the implementation ignores it.
        Context ctxFromFactory = factory.getInitialContext(null);
        assertNotNull("getInitialContext must not return null", ctxFromFactory);

        // It must be the same object that the static getter returns.
        MockInitialContext staticCtx = MockInitialContextFactory.getContext();
        assertSame("Factory.getInitialContext should return the static context", staticCtx, ctxFromFactory);
    }

    @Test
    public void initializeRecreatesContext() throws Exception {
        // Capture the original context created by the static initializer.
        triggerStaticInitialization();
        MockInitialContext original = MockInitialContextFactory.getContext();
        assertNotNull(original);

        // Add a dummy entry to the original context's map so we can detect replacement.
        original.map.put("key", "originalValue");
        assertEquals("originalValue", original.map.get("key"));

        // Call the public static initialize method – it should create a brand‑new instance.
        MockInitialContextFactory.initialize();

        MockInitialContext recreated = MockInitialContextFactory.getContext();
        assertNotNull(recreated);
        assertNotSame("initialize() should replace the static context with a new instance", original, recreated);

        // The new context's map must be empty (i.e., not carry over data from the old one).
        assertTrue("Recreated context should start with an empty map", recreated.map.isEmpty());

        // Verify that the factory still returns the new instance.
        MockInitialContextFactory factory = new MockInitialContextFactory();
        Context ctxFromFactory = factory.getInitialContext(new Hashtable<>());
        assertSame("After re‑initialisation, factory must return the new static context", recreated, ctxFromFactory);
    }

    @Test
    public void lookupWorksOnCreatedMockInitialContext() throws NamingException {
        // Obtain the current static context.
        MockInitialContext ctx = MockInitialContextFactory.getContext();

        // Bind a value into the internal map – this mimics what the real MockInitialContext does.
        String boundName = "myService";
        String boundValue = "serviceInstance";
        ctx.map.put(boundName, boundValue);

        // The lookup method should retrieve the same value.
        Object lookedUp = ctx.lookup(boundName);
        assertEquals("lookup should return the value bound in the map", boundValue, lookedUp);
    }

    @Test(expected = NamingException.class)
    public void lookupThrowsWhenNameNotBound() throws NamingException {
        MockInitialContext ctx = MockInitialContextFactory.getContext();

        // Ensure the map does not contain the queried name.
        ctx.map.remove("nonexistent");

        // According to the contract of MockInitialContext (mirroring javax.naming.Context),
        // a lookup of an unknown name should throw NamingException.
        ctx.lookup("nonexistent");
    }
}
