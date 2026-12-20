package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Hashtable;

/**
 * Comprehensive JUnit 4 tests for {@link MockInitialContextFactory}.
 *
 * The class under test contains:
 * <ul>
 *   <li>a static initializer that creates a {@link MockInitialContext}</li>
 *   <li>a public static {@code initialize()} method that (re)creates the context</li>
 *   <li>an instance method {@code getInitialContext(Hashtable)} required by {@code InitialContextFactory}</li>
 *   <li>a static accessor {@code getContext()}</li>
 * </ul>
 *
 * The tests verify that:
 * <ol>
 *   <li>the static block runs exactly once on class loading and provides a non‑null context</li>
 *   <li>{@code initialize()} creates a fresh {@link MockInitialContext} instance</li>
 *   <li>{@code getInitialContext(...)} always returns the current static context, regardless of the supplied environment (including {@code null})</li>
 *   <li>{@code getContext()} and {@code getInitialContext(...)} are consistent with each other</li>
 *   <li>the underlying {@link MockInitialContext} behaves as expected (simple map lookup)</li>
 * </ol>
 */
public class MockInitialContextFactoryTest {

    /**
     * Verify that the static initializer has executed and that the static
     * {@code mic} field holds a non‑null {@link MockInitialContext}.
     */
    @Test
    public void staticInitializerCreatesContext() {
        // The class is loaded when we reference it for the first time.
        MockInitialContext context = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer should have created a MockInitialContext", context);
        // The created object must be an instance of MockInitialContext.
        assertTrue("Context should be an instance of MockInitialContext", context instanceof MockInitialContext);
    }

    /**
     * Ensure that calling {@code initialize()} replaces the existing static
     * context with a brand‑new instance.
     */
    @Test
    public void initializeRecreatesContext() {
        MockInitialContext original = MockInitialContextFactory.getContext();
        assertNotNull("Original context must exist before re‑initialisation", original);

        // Re‑initialise the static context.
        MockInitialContextFactory.initialize();

        MockInitialContext after = MockInitialContextFactory.getContext();
        assertNotNull("Context after initialise() must not be null", after);
        // The new instance should be a different object (not the same reference).
        assertNotSame("initialize() should create a new MockInitialContext instance", original, after);
    }

    /**
     * {@code getInitialContext} must return the same static context irrespective
     * of the supplied environment (including a {@code null} environment).
     */
    @Test
    public void getInitialContextReturnsStaticContext() throws Exception {
        // Prepare a non‑empty environment map.
        Hashtable<String, String> env = new Hashtable<>();
        env.put("foo", "bar");

        // Retrieve the context via the factory method.
        MockInitialContext viaFactory = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(env);

        // The static accessor should return the exact same instance.
        MockInitialContext viaStatic = MockInitialContextFactory.getContext();

        assertSame("getInitialContext should return the static MockInitialContext", viaStatic, viaFactory);
    }

    /**
     * The same contract holds when {@code null} is passed as the environment.
     */
    @Test
    public void getInitialContextWithNullEnvironment() throws Exception {
        MockInitialContext viaFactory = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(null);
        MockInitialContext viaStatic = MockInitialContextFactory.getContext();

        assertSame("getInitialContext(null) should return the static MockInitialContext", viaStatic, viaFactory);
    }

    /**
     * Verify that {@code getContext()} and {@code getInitialContext(...)} are
     * consistent across multiple calls.
     */
    @Test
    public void repeatedCallsReturnSameInstance() throws Exception {
        MockInitialContext first = MockInitialContextFactory.getContext();
        MockInitialContext second = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(new Hashtable<>());

        assertSame("Repeated calls must return the same MockInitialContext instance", first, second);

        // Call again after a manual initialise() to ensure the contract still holds.
        MockInitialContextFactory.initialize();
        MockInitialContext afterInit = MockInitialContextFactory.getContext();
        MockInitialContext viaFactory = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(new Hashtable<>());

        assertSame("After initialise(), getContext() and getInitialContext() must stay in sync", afterInit, viaFactory);
    }

    /**
     * The underlying {@link MockInitialContext} stores values in a public map.
     * This test confirms that the map is usable and that {@code lookup} retrieves
     * the stored value.
     */
    @Test
    public void mockInitialContextLookupWorks() throws Exception {
        MockInitialContext ctx = MockInitialContextFactory.getContext();

        // Ensure the map is initially empty.
        assertTrue("The internal map should start empty", ctx.map.isEmpty());

        // Populate the map with a test entry.
        String name = "test/name";
        String expected = "expectedValue";
        ctx.map.put(name, expected);

        // Lookup should return the stored object.
        Object actual = ctx.lookup(name);
        assertEquals("lookup should return the value stored in the map", expected, actual);
    }

    /**
     * Verify that {@code lookup} throws a {@link NamingException} when the name
     * is not present in the map. This reflects the typical contract of a JNDI
     * context.
     */
    @Test
    public void lookupMissingNameThrowsException() {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        String missingName = "nonexistent";

        try {
            ctx.lookup(missingName);
            fail("lookup of a missing name should throw NamingException");
        } catch (NamingException e) {
            // Expected path – the exception message may contain the missing name.
            assertThat(e.getMessage(), containsString(missingName));
        }
    }
}
