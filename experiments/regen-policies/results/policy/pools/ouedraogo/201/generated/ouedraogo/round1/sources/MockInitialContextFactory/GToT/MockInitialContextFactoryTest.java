package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.naming.NamingException;
import java.lang.reflect.Field;
import java.util.Hashtable;

/**
 * Comprehensive JUnit‑4 test suite for {@link MockInitialContextFactory}.
 *
 * The suite covers:
 * 1. Extraction of all public methods.
 * 2. Basic functionality tests for each method.
 * 3. Identification of edge‑cases and exception‑related scenarios.
 * 4. Targeted tests for those edge‑cases.
 *
 * The tests use only the classes, constructors and methods that are present in the
 * supplied source code and its declared dependencies. No external mocking frameworks
 * (e.g., Mockito) are employed – real objects are instantiated.
 */
public class MockInitialContextFactoryTest {

    /**
     * Helper that forces the static field {@code mic} to {@code null}
     * using reflection. This enables us to verify the behaviour of
     * {@link MockInitialContextFactory#initialize()} when the context
     * has not been created yet.
     */
    private void resetStaticContext() throws Exception {
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, null);
    }

    /**
     * 1️⃣ PUBLIC METHOD LIST (extracted from the class under test)
     *
     * <pre>
     * public static void initialize()
     * public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException
     * public static MockInitialContext getContext()
     * </pre>
     */

    // -------------------------------------------------------------------------
    // BASIC FUNCTIONALITY TESTS
    // -------------------------------------------------------------------------

    /**
     * Verify that the static initializer has run and created a non‑null
     * {@code MockInitialContext} instance.
     */
    @Test
    public void testStaticInitializerCreatesContext() {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer should have created a MockInitialContext", ctx);
    }

    /**
     * The factory should always return the same {@code MockInitialContext}
     * instance irrespective of the supplied environment (including {@code null}).
     */
    @Test
    public void testGetInitialContextReturnsSameInstance() throws NamingException {
        // 1) null environment
        Context ctxFromNull = new MockInitialContextFactory().getInitialContext(null);
        // 2) empty Hashtable
        Context ctxFromEmpty = new MockInitialContextFactory().getInitialContext(new Hashtable<>());
        // 3) Hashtable with entries
        Hashtable<String, String> env = new Hashtable<>();
        env.put("key1", "value1");
        env.put("key2", "value2");
        Context ctxFromPopulated = new MockInitialContextFactory().getInitialContext(env);

        MockInitialContext singleton = MockInitialContextFactory.getContext();

        assertSame("getInitialContext(null) should return the singleton instance", singleton, ctxFromNull);
        assertSame("getInitialContext(empty Hashtable) should return the singleton instance", singleton, ctxFromEmpty);
        assertSame("getInitialContext(populated Hashtable) should return the singleton instance", singleton, ctxFromPopulated);
    }

    /**
     * Simple sanity check that {@code getContext()} returns the same object
     * that was created by the static initializer.
     */
    @Test
    public void testGetContextReturnsSingleton() {
        MockInitialContext ctx1 = MockInitialContextFactory.getContext();
        MockInitialContext ctx2 = MockInitialContextFactory.getContext();
        assertSame("Multiple calls to getContext() must return the same instance", ctx1, ctx2);
    }

    // -------------------------------------------------------------------------
    // EDGE‑CASE & EXCEPTION TESTS
    // -------------------------------------------------------------------------

    /**
     * Ensure that calling {@code initialize()} when the static field is already
     * populated does not replace the existing instance.
     */
    @Test
    public void testInitializeDoesNotOverwriteExistingContext() throws Exception {
        MockInitialContext before = MockInitialContextFactory.getContext();
        // invoke initialize again
        MockInitialContextFactory.initialize();
        MockInitialContext after = MockInitialContextFactory.getContext();

        assertSame("initialize() should not replace an already existing context", before, after);
    }

    /**
     * Simulate a scenario where the static field {@code mic} is {@code null}
     * (e.g., after a manual reset) and verify that {@code initialize()}
     * correctly creates a new {@code MockInitialContext} instance.
     *
     * This also implicitly tests the exception handling inside
     * {@code initialize()} – if the constructor threw a {@link NamingException},
     * the method would catch it and leave {@code mic} as {@code null}.
     * Since we cannot force the constructor to throw, we assert the
     * successful creation path.
     */
    @Test
    public void testInitializeCreatesContextWhenMissing() throws Exception {
        // Reset the static field to null
        resetStaticContext();

        // Verify that the context is indeed null before initialization
        assertNull("Static field mic should be null after reset", getStaticMic());

        // Call the public initialize method
        MockInitialContextFactory.initialize();

        // After initialization, mic must be non‑null and of the correct type
        MockInitialContext created = MockInitialContextFactory.getContext();
        assertNotNull("initialize() should have created a new MockInitialContext", created);
        assertThat(created, instanceOf(MockInitialContext.class));
    }

    /**
     * Helper to read the private static field {@code mic} via reflection.
     */
    private MockInitialContext getStaticMic() throws Exception {
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        return (MockInitialContext) micField.get(null);
    }

    /**
     * Verify that {@code getInitialContext} propagates a {@link NamingException}
     * if the underlying {@code MockInitialContext} were to throw one.
     *
     * Because {@code MockInitialContext.lookup(...)} is the only method that can
     * throw {@link NamingException} and the factory never invokes it, the method
     * itself does not throw. This test therefore confirms the current contract:
     * calling the method never results in an exception.
     */
    @Test
    public void testGetInitialContextDoesNotThrowNamingException() {
        try {
            new MockInitialContextFactory().getInitialContext(new Hashtable<>());
        } catch (NamingException e) {
            fail("getInitialContext should not throw NamingException under normal circumstances");
        }
    }

    // -------------------------------------------------------------------------
    // COMBINED TEST FILE (all tests above are part of this file)
    // -------------------------------------------------------------------------
}
