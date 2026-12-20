package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;

public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Helper that creates a fresh instance of the class under test.
     * The {@link CanonicalHostNamePropertyDefiner} does not require a non‑null
     * {@link Context} for the default implementation of {@code safelyGetCanonicalLocalHostName},
     * therefore we simply pass {@code null}.
     */
    private CanonicalHostNamePropertyDefiner createDefiner() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // Explicitly set a null context to document the edge‑case we are testing.
        definer.setContext(null);
        return definer;
    }

    /**
     * Basic sanity test – the property value must be a non‑null, non‑empty string.
     * It must also be identical to the value returned by {@link NetworkAddressUtil}
     * when called with the same (null) context.
     */
    @Test
    public void testGetPropertyValue_IsNonNullAndMatchesNetworkUtil() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();

        String propertyValue = definer.getPropertyValue();

        // The method must never return null.
        assertNotNull("Canonical host name must not be null", propertyValue);
        // It also must not be an empty string (a host name always has at least one character).
        assertFalse("Canonical host name must not be empty", propertyValue.isEmpty());

        // Verify that the value is exactly what NetworkAddressUtil would return.
        NetworkAddressUtil util = new NetworkAddressUtil((Context) null);
        String expected = util.safelyGetCanonicalLocalHostName();
        assertEquals("Property value should match NetworkAddressUtil result", expected, propertyValue);
    }

    /**
     * Re‑entrancy test – calling {@code getPropertyValue()} multiple times must
     * always return the same result (the underlying call is pure and does not
     * modify internal state).
     */
    @Test
    public void testGetPropertyValue_IsIdempotent() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();

        String firstCall = definer.getPropertyValue();
        String secondCall = definer.getPropertyValue();
        String thirdCall = definer.getPropertyValue();

        assertEquals("First and second calls must return the same value", firstCall, secondCall);
        assertEquals("Second and third calls must return the same value", secondCall, thirdCall);
    }

    /**
     * Edge‑case test – explicitly verify behaviour when a {@code null} context
     * is supplied. The implementation of {@link NetworkAddressUtil}
     * treats a null context as “no logging context”, but it must still return
     * a valid host name without throwing a {@code NullPointerException}.
     */
    @Test
    public void testGetPropertyValue_WithNullContext_DoesNotThrow() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // Do not call setContext – the internal context stays null.
        try {
            String result = definer.getPropertyValue();
            assertNotNull("Result must be non‑null even when context is null", result);
            assertFalse("Result must not be empty even when context is null", result.isEmpty());
        } catch (Exception e) {
            fail("Calling getPropertyValue() with a null context should not throw, but got: " + e);
        }
    }

    /**
     * Defensive test – the class inherits {@code setContext} and {@code getContext}
     * from {@link ch.qos.logback.core.spi.ContextAwareBase}. Verify that setting
     * and retrieving a context works as expected (even though the class itself
     * does not use the stored context directly in the overridden method).
     */
    @Test
    public void testContextAwareMethods() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Use a minimal stub for Context. We cannot rely on concrete Context
        // implementations that are not listed in the allowed API, therefore we
        // use an anonymous subclass of Context (which is a concrete class in
        // Logback). The stub does not need any behaviour for this test.
        Context dummyContext = new Context() {
            // all methods are default/no‑op – they are not used in this test
        };

        definer.setContext(dummyContext);
        assertSame("The context returned by getContext() must be the same instance set earlier",
                dummyContext, definer.getContext());
    }
}
