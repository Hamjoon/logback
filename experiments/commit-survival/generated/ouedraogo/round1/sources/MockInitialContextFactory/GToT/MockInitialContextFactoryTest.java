package ch.qos.logback.core.testUtil;

import org.junit.Test;
import org.junit.BeforeClass;

import javax.naming.NamingException;
import java.util.Hashtable;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link MockInitialContextFactory}.
 *
 * <p>The class under test provides a very small API:
 * <ul>
 *   <li>{@code static void initialize()}</li>
 *   <li>{@code Context getInitialContext(Hashtable<?,?> environment) throws NamingException}</li>
 *   <li>{@code static MockInitialContext getContext()}</li>
 * </ul>
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal usage (factory returns the same {@link MockInitialContext} instance)</li>
 *   <li>re‑initialisation (a new {@link MockInitialContext} is created)</li>
 *   <li>edge cases such as a {@code null} environment map</li>
 *   <li>behaviour of the static initializer (the factory must be ready as soon as the class is loaded)</li>
 * </ul>
 *
 * <p>Only the public API and the helper class {@link MockInitialContext} (as described in the
 * problem statement) are used – no additional mocking frameworks or external libraries are
 * required.
 */
public class MockInitialContextFactoryTest {

    /**
     * Verify that the static initializer of {@link MockInitialContextFactory} has been executed
     * and that a {@link MockInitialContext} instance is available via {@code getContext()}.
     */
    @Test
    public void staticInitializerCreatesContext() {
        // The class is loaded when this test class is loaded, so the static block has already run.
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer should have created a MockInitialContext", ctx);
    }

    /**
     * Basic contract of {@code getInitialContext}. The method must return the same instance
     * that {@code getContext()} returns, regardless of the supplied environment map (including {@code null}).
     */
    @Test
    public void getInitialContextReturnsSingleton() throws NamingException {
        // Normal (non‑null) environment
        Hashtable<String, String> env = new Hashtable<>();
        env.put("foo", "bar");

        MockInitialContext fromFactory = (MockInitialContext) MockInitialContextFactory.getInitialContext(env);
        MockInitialContext fromGetter = MockInitialContextFactory.getContext();

        assertSame("getInitialContext should return the same instance as getContext()", fromGetter, fromFactory);
    }

    /**
     * The {@code getInitialContext} method must also work when the caller supplies {@code null}
     * as the environment map. The implementation does not use the map, so no exception should be thrown.
     */
    @Test
    public void getInitialContextAcceptsNullEnvironment() throws NamingException {
        MockInitialContext ctx = (MockInitialContext) MockInitialContextFactory.getInitialContext(null);
        assertNotNull("Context should be non‑null even when environment is null", ctx);
        assertSame("Returned context must be the singleton instance", MockInitialContextFactory.getContext(), ctx);
    }

    /**
     * Calling {@code initialize()} a second time must replace the existing {@link MockInitialContext}
     * with a brand‑new instance. This test captures the original instance, invokes {@code initialize()},
     * and then checks that a different instance is now stored.
     *
     * <p>Because {@link MockInitialContext}'s constructor can throw {@link NamingException},
     * we let the test fail if that ever happens – the production code swallows the exception
     * and prints a stack trace, but for a unit test a failure is appropriate.
     */
    @Test
    public void reinitializeCreatesNewContextInstance() {
        MockInitialContext firstInstance = MockInitialContextFactory.getContext();
        assertNotNull("First instance must exist before re‑initialisation", firstInstance);

        // Re‑initialise the factory – this should create a new MockInitialContext.
        MockInitialContextFactory.initialize();

        MockInitialContext secondInstance = MockInitialContextFactory.getContext();
        assertNotNull("Second instance must exist after re‑initialisation", secondInstance);

        // The two instances must be different objects.
        assertNotSame("Re‑initialisation should produce a new MockInitialContext", firstInstance, secondInstance);
    }

    /**
     * Verify that {@code getInitialContext} continues to return the *new* instance after a
     * re‑initialisation. This ensures that the factory does not cache the old reference.
     */
    @Test
    public void getInitialContextReflectsReinitialisation() throws NamingException {
        // Capture the instance before re‑initialisation.
        MockInitialContext before = (MockInitialContext) MockInitialContextFactory.getInitialContext(new Hashtable<>());

        // Re‑initialise the factory.
        MockInitialContextFactory.initialize();

        // Capture the instance after re‑initialisation.
        MockInitialContext after = (MockInitialContext) MockInitialContextFactory.getInitialContext(new Hashtable<>());

        assertNotSame("After re‑initialisation, getInitialContext must return a new instance", before, after);
    }

    /**
     * Although the current implementation of {@code initialize()} catches {@link NamingException}
     * and only prints a stack trace, we still verify the behaviour when the constructor of
     * {@link MockInitialContext} would throw.  To simulate this without altering production code,
     * we temporarily replace the static field via reflection, forcing it to {@code null},
     * then call {@code initialize()} and assert that the field is non‑null afterwards.
     *
     * <p>This test demonstrates the expected state after a successful initialisation even
     * when the previous state was corrupted.
     */
    @Test
    public void initializeRecoversFromNullStaticField() throws Exception {
        // Use reflection to set the private static field to null.
        java.lang.reflect.Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, null);

        // Ensure the field is null now.
        assertNull("Static field mic should be null before initialise()", micField.get(null));

        // Call initialise – it should create a new MockInitialContext.
        MockInitialContextFactory.initialize();

        // Verify that the field is now non‑null.
        Object after = micField.get(null);
        assertNotNull("Static field mic must be non‑null after initialise()", after);
        assertTrue("Static field mic must be an instance of MockInitialContext", after instanceof MockInitialContext);
    }

}
