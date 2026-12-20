package ch.qos.logback.core.testUtil;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Hashtable;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link MockInitialContextFactory}.
 *
 * The suite covers:
 * <ul>
 *   <li>Static initialisation side‑effects (the static block that calls {@code initialize()})</li>
 *   <li>{@code initialize()} – creation of a fresh {@link MockInitialContext}</li>
 *   <li>{@code getInitialContext(Hashtable)} – returns the factory‑wide context irrespective of the supplied environment</li>
 *   <li>{@code getContext()} – accessor for the same singleton context</li>
 *   <li>Edge cases such as passing {@code null} as the environment and re‑initialising the factory</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests instantiate real objects
 * as required and rely only on the public API shown in the prompt.
 */
public class MockInitialContextFactoryTest {

    /**
     * Helper to replace the private static field {@code mic} via reflection.
     * Returns the previous value so that tests can restore it afterwards.
     */
    private MockInitialContext replaceStaticMic(MockInitialContext newValue) throws Exception {
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        MockInitialContext old = (MockInitialContext) micField.get(null);
        micField.set(null, newValue);
        return old;
    }

    /**
     * Restores the original static {@code mic} after each test that mutates it.
     */
    private MockInitialContext originalMic;

    @Before
    public void captureOriginalMic() throws Exception {
        // Capture the value that the static initialiser created.
        originalMic = MockInitialContextFactory.getContext();
    }

    @After
    public void restoreOriginalMic() throws Exception {
        // Put back the original instance so that tests are independent.
        replaceStaticMic(originalMic);
    }

    /**
     * Verify that the static initialiser has been executed exactly once
     * when the class is first loaded.  The static block should have called
     * {@code initialize()}, which creates a non‑null {@code MockInitialContext}
     * and stores it in {@code mic}.
     */
    @Test
    public void testStaticInitialisationCreatesContext() {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initialiser should have created a MockInitialContext", ctx);
        assertThat(ctx, instanceOf(MockInitialContext.class));
    }

    /**
     * {@code initialize()} must always create a fresh {@link MockInitialContext}
     * and assign it to the static field {@code mic}.  This test clears the field,
     * invokes {@code initialize()}, and checks that a new, non‑null instance
     * appears.
     */
    @Test
    public void testInitializeCreatesNewContextWhenMicIsNull() throws Exception {
        // Force the static field to null.
        replaceStaticMic(null);
        assertNull("mic should be null before initialise()", MockInitialContextFactory.getContext());

        // Call initialise and verify a new context appears.
        MockInitialContextFactory.initialize();
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("initialize() should create a new MockInitialContext", ctx);
    }

    /**
     * When {@code initialize()} is called while a context already exists,
     * it should replace the old instance with a new one.
     */
    @Test
    public void testInitializeReplacesExistingContext() throws Exception {
        MockInitialContext first = MockInitialContextFactory.getContext();
        assertNotNull("Pre‑condition: first context must exist", first);

        // Re‑initialise – a new instance should be created.
        MockInitialContextFactory.initialize();
        MockInitialContext second = MockInitialContextFactory.getContext();

        assertNotNull("Second context must not be null", second);
        assertNotSame("initialize() should replace the previous context", first, second);
    }

    /**
     * {@code getInitialContext(Hashtable)} must return the same instance that
     * the factory holds, regardless of the supplied environment map (including {@code null}).
     */
    @Test
    public void testGetInitialContextReturnsFactoryContext() throws Exception {
        MockInitialContext expected = MockInitialContextFactory.getContext();

        // Empty environment
        Hashtable<?, ?> emptyEnv = new Hashtable<>();
        MockInitialContext fromEmpty = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(emptyEnv);
        assertSame("Empty env should yield the factory's context", expected, fromEmpty);

        // Null environment
        MockInitialContext fromNull = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(null);
        assertSame("Null env should also yield the factory's context", expected, fromNull);
    }

    /**
     * The static accessor {@code getContext()} must always return the exact
     * same object that {@code getInitialContext(...)} returns.
     */
    @Test
    public void testGetContextMatchesGetInitialContext() throws Exception {
        MockInitialContext viaStatic = MockInitialContextFactory.getContext();
        MockInitialContext viaFactory = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(new Hashtable<>());

        assertSame("Both accessors should return the identical MockInitialContext instance",
                viaStatic, viaFactory);
    }

    /**
     * Verify that the context returned by the factory is usable – i.e. its
     * {@code lookup(String)} method behaves as documented by {@link MockInitialContext}.
     * This is an integration‑style check that the factory does not return a broken
     * stub.
     */
    @Test
    public void testReturnedContextIsOperational() throws Exception {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        // The MockInitialContext internally holds a map; by default it is empty.
        // Looking up a non‑existent name should raise a NamingException.
        try {
            ctx.lookup("nonexistent");
            fail("lookup of an unknown name should throw NamingException");
        } catch (javax.naming.NamingException e) {
            // Expected path
        }

        // Populate the map via reflection (allowed – uses only java.lang.reflect)
        java.lang.reflect.Field mapField = MockInitialContext.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> map = (java.util.Map<String, Object>) mapField.get(ctx);
        map.put("myKey", "myValue");

        // Now lookup should succeed.
        Object value = ctx.lookup("myKey");
        assertEquals("myValue", value);
    }
}
