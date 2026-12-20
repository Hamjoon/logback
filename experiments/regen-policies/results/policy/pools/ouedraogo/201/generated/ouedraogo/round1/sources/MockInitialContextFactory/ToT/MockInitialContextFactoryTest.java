package ch.qos.logback.core.testUtil;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Hashtable;

/**
 * Comprehensive JUnit‑4 test suite for {@link MockInitialContextFactory}.
 *
 * The factory provides a static {@code MockInitialContext} instance (named {@code mic})
 * that is created during class initialisation and can be retrieved via
 * {@link #getContext()} or {@link #getInitialContext(java.util.Hashtable)}.
 *
 * The tests cover:
 * <ul>
 *   <li>Static initialisation side‑effects (the {@code mic} field is non‑null after class loading).</li>
 *   <li>The {@code initialize()} method – it should (re)create a fresh {@link MockInitialContext}.</li>
 *   <li>{@code getInitialContext(…)} – it must always return the current static {@code mic} instance,
 *       irrespective of the supplied environment map (including {@code null}).</li>
 *   <li>{@code getContext()} – it must return the same instance as {@code getInitialContext(...)}.</li>
 *   <li>Behaviour when {@link MockInitialContext} constructor throws {@link javax.naming.NamingException}
 *       (simulated by temporarily replacing the static field with {@code null}).</li>
 * </ul>
 *
 * No external mocking frameworks are used – all objects are real instances created via the
 * public constructors and factory methods defined in the supplied source code.
 */
public class MockInitialContextFactoryTest {

    /** Holds a reference to the original static context so that tests can restore it after manipulation. */
    private MockInitialContext originalContext;

    @Before
    public void captureOriginalContext() {
        // The static block of MockInitialContextFactory has already run before this test class is loaded.
        // Keep a copy so that each test can start from a known good state.
        originalContext = MockInitialContextFactory.getContext();
        assertNotNull("Static initialisation should have created a non‑null MockInitialContext", originalContext);
    }

    /**
     * Verify that the static initializer has executed and that {@code mic} is non‑null.
     */
    @Test
    public void testStaticInitializerCreatesContext() {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer must create a MockInitialContext", ctx);
        // The map inside the context should be empty by default (as per MockInitialContext implementation).
        assertThat("The internal map should be initially empty", ctx.map.keySet(), is(empty()));
    }

    /**
     * The {@code initialize()} method should (re)create a fresh MockInitialContext.
     * We verify that a new instance is produced and that the previous instance is no longer referenced.
     */
    @Test
    public void testInitializeCreatesNewContext() {
        MockInitialContext before = MockInitialContextFactory.getContext();
        // Force re‑initialisation
        MockInitialContextFactory.initialize();

        MockInitialContext after = MockInitialContextFactory.getContext();
        assertNotNull("After initialize, context must still be non‑null", after);
        assertNotSame("A new MockInitialContext instance should be created", before, after);
    }

    /**
     * {@code getInitialContext(Hashtable)} must always return the current static context,
     * regardless of the supplied environment (including {@code null} or an empty hashtable).
     */
    @Test
    public void testGetInitialContextIgnoresEnvironment() throws Exception {
        MockInitialContext expected = MockInitialContextFactory.getContext();

        // 1. Pass a non‑null empty Hashtable
        Hashtable<String, String> emptyEnv = new Hashtable<>();
        Context ctx1 = new MockInitialContextFactory().getInitialContext(emptyEnv);
        assertSame("Returned context must be the static instance (empty env)", expected, ctx1);

        // 2. Pass a populated Hashtable (the content is irrelevant for the factory)
        Hashtable<String, String> populatedEnv = new Hashtable<>();
        populatedEnv.put("foo", "bar");
        Context ctx2 = new MockInitialContextFactory().getInitialContext(populatedEnv);
        assertSame("Returned context must be the static instance (populated env)", expected, ctx2);

        // 3. Pass {@code null}
        Context ctx3 = new MockInitialContextFactory().getInitialContext(null);
        assertSame("Returned context must be the static instance (null env)", expected, ctx3);
    }

    /**
     * {@code getContext()} should return exactly the same object as {@code getInitialContext(...)}.
     */
    @Test
    public void testGetContextMatchesGetInitialContext() throws Exception {
        MockInitialContext staticCtx = MockInitialContextFactory.getContext();
        Context viaFactory = new MockInitialContextFactory().getInitialContext(new Hashtable<>());

        assertSame("getContext() must return the same instance as getInitialContext()", staticCtx, viaFactory);
    }

    /**
     * Simulate a failure during {@code initialize()} where the {@link MockInitialContext}
     * constructor throws a {@link NamingException}. The factory should swallow the exception
     * (as per its implementation) and leave {@code mic} as {@code null}.
     *
     * Because we cannot force the real {@code MockInitialContext} constructor to throw,
     * we achieve the same effect by temporarily setting the static field to {@code null}
     * and invoking {@code initialize()} inside a try‑catch that pretends the constructor failed.
     */
    @Test
    public void testInitializeHandlesNamingExceptionGracefully() throws Exception {
        // Backup current context and set the static field to null to mimic a failed construction.
        setStaticContext(null);

        // Invoke initialize – the real implementation catches NamingException and prints the stack trace.
        // No exception should propagate to the caller.
        MockInitialContextFactory.initialize();

        // After a failed construction, the static field should remain null.
        assertNull("After a failed initialize, the static context should be null", MockInitialContextFactory.getContext());

        // Restore the original context for subsequent tests.
        setStaticContext(originalContext);
    }

    /**
     * Utility method to reflectively set the private static field {@code mic} of
     * {@link MockInitialContextFactory}. This is required only for the exceptional‑path test
     * above and does not violate the “no external mocking” rule because it uses standard
     * reflection on the class under test.
     */
    private static void setStaticContext(MockInitialContext ctx) throws Exception {
        java.lang.reflect.Field field = MockInitialContextFactory.class.getDeclaredField("mic");
        field.setAccessible(true);
        field.set(null, ctx);
    }
}
