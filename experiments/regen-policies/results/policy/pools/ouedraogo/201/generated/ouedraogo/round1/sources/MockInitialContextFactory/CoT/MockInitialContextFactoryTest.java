package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Hashtable;
import javax.naming.NamingException;

/**
 * JUnit 4 test suite for {@link MockInitialContextFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures extraction</li>
 *   <li>Basic functional behaviour</li>
 *   <li>Edge‑case handling (null environment, re‑initialisation)</li>
 *   <li>Exception contract of the factory methods</li>
 * </ul>
 */
public class MockInitialContextFactoryTest {

    /**
     * 1. Verify that the static initializer has created a non‑null context.
     */
    @Test
    public void testStaticInitializationCreatesContext() {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer should create a MockInitialContext instance", ctx);
    }

    /**
     * 2. getInitialContext should always return the same instance that
     *    {@link MockInitialContextFactory#getContext()} returns,
     *    regardless of the supplied environment (including {@code null}).
     */
    @Test
    public void testGetInitialContextReturnsSameInstance() throws NamingException {
        // Empty environment
        Hashtable<String, String> emptyEnv = new Hashtable<>();
        Context ctxFromFactory = MockInitialContextFactory.getInitialContext(emptyEnv);
        assertSame("Factory should return the static MockInitialContext instance",
                MockInitialContextFactory.getContext(),
                ctxFromFactory);

        // Null environment – the method signature allows it, and it must not throw
        Context ctxFromNullEnv = MockInitialContextFactory.getInitialContext(null);
        assertSame("Factory must ignore a null environment and return the same instance",
                MockInitialContextFactory.getContext(),
                ctxFromNullEnv);
    }

    /**
     * 3. Re‑initialising the factory should replace the stored context with a new one.
     *    This validates that {@link MockInitialContextFactory#initialize()} creates a fresh
     *    {@link MockInitialContext} each time it is called.
     */
    @Test
    public void testInitializeCreatesNewContextInstance() throws NamingException {
        MockInitialContext oldCtx = MockInitialContextFactory.getContext();
        assertNotNull("Pre‑condition: old context must exist", oldCtx);

        // Force a re‑initialisation
        MockInitialContextFactory.initialize();

        MockInitialContext newCtx = MockInitialContextFactory.getContext();
        assertNotNull("After initialise, a new context must exist", newCtx);
        assertNotSame("A fresh MockInitialContext should be created on initialise",
                oldCtx, newCtx);
    }

    /**
     * 4. The factory method declares {@code throws NamingException},
     *    but under normal circumstances it never propagates one.
     *    This test confirms that no exception is thrown for a valid call.
     */
    @Test
    public void testGetInitialContextDoesNotThrowNamingException() {
        try {
            MockInitialContextFactory.getInitialContext(new Hashtable<>());
        } catch (NamingException e) {
            fail("getInitialContext should not throw NamingException under normal conditions");
        }
    }

    /**
     * 5. Edge case: passing a Hashtable that contains unrelated keys/values.
     *    The factory still ignores the map, so the returned context must be unchanged.
     */
    @Test
    public void testGetInitialContextIgnoresEnvironmentContent() throws NamingException {
        Hashtable<String, Object> env = new Hashtable<>();
        env.put("someKey", "someValue");
        env.put("anotherKey", 12345);

        Context ctx = MockInitialContextFactory.getInitialContext(env);
        assertSame("Environment content must be ignored – same instance returned",
                MockInitialContextFactory.getContext(),
                ctx);
    }

    /**
     * 6. Verify that the static block indeed called {@link MockInitialContextFactory#initialize()}
     *    by checking that the internal static field is non‑null immediately after class loading.
     */
    @Test
    public void testStaticBlockInvokesInitialize() {
        // The class is already loaded when this test runs.
        // If the static block failed, getContext() would return null.
        assertNotNull("Static block should have invoked initialize()", MockInitialContextFactory.getContext());
    }
}
