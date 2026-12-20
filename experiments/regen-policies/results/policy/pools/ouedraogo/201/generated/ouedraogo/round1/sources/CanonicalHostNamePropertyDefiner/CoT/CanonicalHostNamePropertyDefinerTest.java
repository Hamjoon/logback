package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link CanonicalHostNamePropertyDefiner}.
 *
 * <p>The class under test has a single public method:
 * <pre>
 *     String getPropertyValue()
 * </pre>
 * which delegates to {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.
 *
 * <p>The tests verify the normal behaviour, consistency across multiple invocations,
 * and that the method never throws an exception even when the internal {@link Context}
 * is {@code null}.
 */
public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Helper that creates a {@link CanonicalHostNamePropertyDefiner} with the given
     * {@link Context}. The implementation of {@link CanonicalHostNamePropertyDefiner}
     * does not require a non‑null context, but the method is provided for completeness.
     *
     * @param ctx the context to set (may be {@code null})
     * @return a ready‑to‑use instance
     */
    private CanonicalHostNamePropertyDefiner createDefiner(Context ctx) {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // PropertyDefinerBase (via ContextAwareBase) provides setContext()
        definer.setContext(ctx);
        return definer;
    }

    /**
     * Basic functional test.
     *
     * <p>It verifies that {@code getPropertyValue()} returns the same value that
     * {@link NetworkAddressUtil}s {@code safelyGetCanonicalLocalHostName()} returns.
     *
     * <p>The test also checks that the result is not {@code null} and not an empty string,
     * which are reasonable expectations for a host name.
     */
    @Test
    public void testGetPropertyValueReturnsCanonicalHostName() {
        // Arrange – create the definer with a null context (allowed by the implementation)
        CanonicalHostNamePropertyDefiner definer = createDefiner(null);

        // Act – obtain the property value from the definer
        String propertyValue = definer.getPropertyValue();

        // Also obtain the expected value directly from NetworkAddressUtil
        String expected = new NetworkAddressUtil(null).safelyGetCanonicalLocalHostName();

        // Assert – the definer must delegate correctly
        assertNotNull("Property value must not be null", propertyValue);
        assertFalse("Property value must not be empty", propertyValue.trim().isEmpty());
        assertEquals("Definer should return the same canonical host name as NetworkAddressUtil",
                expected, propertyValue);
    }

    /**
     * Consistency test.
     *
     * <p>Calling {@code getPropertyValue()} repeatedly must yield the same result.
     * This also confirms that no hidden state is altered between invocations.
     */
    @Test
    public void testGetPropertyValueIsConsistentAcrossMultipleCalls() {
        // Arrange
        CanonicalHostNamePropertyDefiner definer = createDefiner(null);
        String firstCall = definer.getPropertyValue();

        // Act – invoke several more times
        String secondCall = definer.getPropertyValue();
        String thirdCall = definer.getPropertyValue();

        // Assert – all returned values must be identical
        assertEquals("First and second calls must return identical values", firstCall, secondCall);
        assertEquals("Second and third calls must return identical values", secondCall, thirdCall);
    }

    /**
     * Edge‑case test: ensure that providing a non‑null {@link Context} does not break
     * the operation. The concrete {@code Context} implementation from Logback is
     * {@code ch.qos.logback.core.ContextBase}, but because only the public API is
     * required, we can safely use the concrete class directly.
     *
     * <p>If the library version used in the test environment does not contain
     * {@code ContextBase}, the test will still compile because the variable is only
     * stored and never inspected.
     */
    @Test
    public void testGetPropertyValueWithNonNullContext() {
        // Arrange – use the real Context implementation if available; otherwise fall back to null.
        Context ctx;
        try {
            // Logback provides ContextBase as the default implementation.
            Class<?> ctxBaseClass = Class.forName("ch.qos.logback.core.ContextBase");
            ctx = (Context) ctxBaseClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            // If ContextBase is not present, use null – the method under test tolerates it.
            ctx = null;
        }

        CanonicalHostNamePropertyDefiner definer = createDefiner(ctx);

        // Act
        String value = definer.getPropertyValue();

        // Assert – same expectations as the basic test
        assertNotNull("Property value must not be null even with a non‑null context", value);
        assertFalse("Property value must not be empty even with a non‑null context", value.trim().isEmpty());

        // Verify that the value still matches what NetworkAddressUtil would produce with the same context.
        String expected = new NetworkAddressUtil(ctx).safelyGetCanonicalLocalHostName();
        assertEquals("Definer should delegate correctly when a context is supplied", expected, value);
    }

    /**
     * Defensive test: the method must never propagate checked exceptions.
     * If {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()} were to throw
     * a runtime exception, the test would fail. This test simply asserts that no
     * exception is thrown during the call.
     */
    @Test
    public void testGetPropertyValueDoesNotThrowException() {
        CanonicalHostNamePropertyDefiner definer = createDefiner(null);
        try {
            definer.getPropertyValue();
        } catch (Exception e) {
            fail("getPropertyValue() should not throw any exception, but threw: " + e);
        }
    }
}
