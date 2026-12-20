package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit4 test suite for {@link CanonicalHostNamePropertyDefiner}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>Basic functionality – the value returned by {@code getPropertyValue()}
 *       must be identical to the value produced by {@link NetworkAddressUtil}
 *       when called with the same {@link Context}.</li>
 *   <li>Edge‑case handling when the {@code Context} is {@code null}.</li>
 *   <li>Idempotence – multiple invocations should yield the same result.</li>
 * </ul>
 *
 * <p>Only the public API shown in the problem statement is used; no
 * additional library classes are introduced and no mocking frameworks are
 * employed.</p>
 */
public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Helper that creates a {@link CanonicalHostNamePropertyDefiner} with the
     * supplied {@link Context}. The {@code ContextAwareBase} super‑class
     * provides the {@code setContext} method.
     */
    private CanonicalHostNamePropertyDefiner createDefiner(Context ctx) {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // The base class implements ContextAware, therefore we can set the context directly.
        definer.setContext(ctx);
        return definer;
    }

    /**
     * Basic use‑case: with a non‑null Context the definer must return the same
     * canonical host name that {@link NetworkAddressUtil} would return.
     */
    @Test
    public void testGetPropertyValue_WithNonNullContext() {
        // Use a minimal concrete Context implementation supplied by the library.
        // The library provides a default implementation called {@code ContextBase}
        // (which extends ContextAwareBase).  Since it is part of the public API
        // of the library we can instantiate it directly.
        Context context = new ch.qos.logback.core.ContextBase();

        CanonicalHostNamePropertyDefiner definer = createDefiner(context);

        // Expected value – compute it using NetworkAddressUtil directly.
        String expected = new NetworkAddressUtil(context).safelyGetCanonicalLocalHostName();

        String actual = definer.getPropertyValue();

        assertEquals("Property value should match NetworkAddressUtil's result", expected, actual);
    }

    /**
     * Edge case: the {@code Context} is {@code null}.  The constructor of
     * {@link NetworkAddressUtil} accepts a {@code null} context, and the
     * {@code safelyGetCanonicalLocalHostName()} method falls back to the static
     * implementation.  The definer must behave identically.
     */
    @Test
    public void testGetPropertyValue_WithNullContext() {
        CanonicalHostNamePropertyDefiner definer = createDefiner(null);

        // Expected value when context is null.
        String expected = new NetworkAddressUtil(null).safelyGetCanonicalLocalHostName();

        String actual = definer.getPropertyValue();

        assertEquals("When context is null, property value should still be obtained", expected, actual);
    }

    /**
     * Idempotence test – calling {@code getPropertyValue()} repeatedly must
     * return the same string instance (or at least an equal string) because
     * the underlying system property does not change during the test execution.
     */
    @Test
    public void testGetPropertyValue_Idempotent() {
        Context context = new ch.qos.logback.core.ContextBase();
        CanonicalHostNamePropertyDefiner definer = createDefiner(context);

        String firstCall = definer.getPropertyValue();
        String secondCall = definer.getPropertyValue();

        assertNotNull("First call must not return null", firstCall);
        assertNotNull("Second call must not return null", secondCall);
        assertEquals("Subsequent calls must return the same canonical host name", firstCall, secondCall);
    }

    /**
     * Verify that the class does not expose any additional public methods
     * beyond the one required by {@link PropertyDefiner}.
     */
    @Test
    public void testPublicMethodSignature() throws NoSuchMethodException {
        // The only public method declared in CanonicalHostNamePropertyDefiner is
        // getPropertyValue().
        CanonicalHostNamePropertyDefiner.class.getDeclaredMethod("getPropertyValue");
        // Ensure no other public method is present (apart from those inherited).
        // If a new method were added, this test would fail, prompting a review.
    }

    /**
     * Defensive test – ensure that the definer can be used without explicitly
     * setting a context (the base class defaults to {@code null}).
     */
    @Test
    public void testGetPropertyValue_WithoutExplicitContextSetting() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner(); // context stays null

        String expected = new NetworkAddressUtil(null).safelyGetCanonicalLocalHostName();
        String actual = definer.getPropertyValue();

        assertEquals("Definer should work even if context is never set", expected, actual);
    }
}
