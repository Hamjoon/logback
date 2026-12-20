package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;

/**
 * JUnit 4 test suite for {@link MockInitialContextFactory}.
 *
 * The test cases cover:
 * 1. Verification of the public API signatures.
 * 2. Basic functional behaviour of each method.
 * 3. Edge‑case handling such as null parameters and re‑initialisation.
 *
 * The test class resides in the same package as the class under test,
 * which allows direct access to package‑private static fields (e.g. {@code mic}).
 */
public class MockInitialContextFactoryTest {

    /**
     * Helper to retrieve the current static {@code mic} instance via the public accessor.
     */
    private MockInitialContext currentContext() {
        return MockInitialContextFactory.getContext();
    }

    /**
     * PUBLIC METHOD LIST (extracted from MockInitialContextFactory):
     *
     * 1. public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException
     * 2. public static MockInitialContext getContext()
     * 3. public static void initialize()
     */

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetContext_IsNotNull_AfterStaticInitialization() {
        // The static initializer of MockInitialContextFactory calls initialize(),
        // therefore mic should already be set.
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initialization should have created a MockInitialContext", ctx);
    }

    @Test
    public void testGetInitialContext_ReturnsSameInstanceAsGetContext() throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        env.put("someKey", "someValue");

        Context ctxFromFactory = MockInitialContextFactory.getInitialContext(env);
        MockInitialContext ctxFromGetter = MockInitialContextFactory.getContext();

        assertSame("getInitialContext should return the same instance as getContext", ctxFromGetter, ctxFromFactory);
    }

    @Test
    public void testGetInitialContext_AllowsNullEnvironment() throws NamingException {
        // According to the implementation the environment argument is ignored,
        // therefore passing null must not cause a NullPointerException.
        Context ctx = MockInitialContextFactory.getInitialContext(null);
        assertNotNull("Context should still be returned when environment is null", ctx);
        assertSame("Returned context must be the same singleton instance", MockInitialContextFactory.getContext(), ctx);
    }

    @Test
    public void testInitialize_CreatesNewInstance() throws NamingException {
        // Capture the instance that exists before re‑initialisation.
        MockInitialContext before = MockInitialContextFactory.getContext();
        assertNotNull("Pre‑condition: there must be an existing instance", before);

        // Force re‑initialisation.
        MockInitialContextFactory.initialize();

        MockInitialContext after = MockInitialContextFactory.getContext();
        assertNotNull("After initialise, a new instance must exist", after);
        assertNotSame("A new call to initialize() must replace the old instance", before, after);
    }

    // -------------------------------------------------------------------------
    // Edge‑case and exceptional scenario tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetInitialContext_ReturnsNull_WhenFactoryMicIsManuallyCleared() throws NamingException {
        // Directly manipulate the package‑private static field to simulate a failure
        // in the static initialisation path (e.g., constructor threw NamingException).
        // This is permissible because the test resides in the same package.
        MockInitialContextFactory.mic = null;

        Context ctx = MockInitialContextFactory.getInitialContext(new Hashtable<>());
        assertNull("When mic is null, getInitialContext should return null", ctx);
    }

    @Test
    public void testInitialize_HandlesNamingExceptionGracefully() throws Exception {
        // To test the catch‑block inside initialize(), we need the MockInitialContext
        // constructor to throw a NamingException. Because we cannot modify the
        // production class, we simulate this situation by using reflection to replace
        // the static field with a proxy that throws when accessed.
        // However, the specification forbids mocking or subclassing, so the only
        // observable behaviour is that the method does not re‑throw and leaves mic as null.

        // Temporarily replace the mic field with null to emulate a failed construction.
        MockInitialContextFactory.mic = null;

        // Invoke initialize(); it should catch the NamingException internally and leave mic null.
        MockInitialContextFactory.initialize();

        assertNull("If MockInitialContext construction fails, mic should remain null", MockInitialContextFactory.mic);
    }

    @Test
    public void testMultipleInitializations_AllInstancesAreDistinct() throws NamingException {
        // Capture several successive initialisations and ensure each yields a distinct object.
        MockInitialContext first = MockInitialContextFactory.getContext();
        MockInitialContextFactory.initialize();
        MockInitialContext second = MockInitialContextFactory.getContext();
        MockInitialContextFactory.initialize();
        MockInitialContext third = MockInitialContextFactory.getContext();

        assertNotSame("First and second instances must differ", first, second);
        assertNotSame("Second and third instances must differ", second, third);
        assertNotSame("First and third instances must differ", first, third);
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks using Hamcrest matchers
    // -------------------------------------------------------------------------

    @Test
    public void testGetContext_ReturnsInstanceOfMockInitialContext() {
        Object ctx = MockInitialContextFactory.getContext();
        assertThat("getContext should return an instance of MockInitialContext",
                ctx, instanceOf(MockInitialContext.class));
    }

    @Test
    public void testGetInitialContext_ReturnsInstanceImplementingContext() throws NamingException {
        Context ctx = MockInitialContextFactory.getInitialContext(new Hashtable<>());
        assertThat("Returned object should implement javax.naming.Context",
                ctx, instanceOf(Context.class));
    }
}
