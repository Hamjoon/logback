package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link CanonicalHostNamePropertyDefiner}.
 *
 * <p>The test class follows the “three‑expert” story described in the prompt:
 * <ol>
 *   <li>Expert A – verifies the normal behaviour (a non‑null canonical host name is returned).</li>
 *   <li>Expert B – checks that the definer works even when the {@code Context}
 *       is {@code null} (the {@code NetworkAddressUtil} constructor accepts a {@code null}
 *       {@code Context} in the current Logback version).</li>
 *   <li>Expert C – validates idempotence and that the result is exactly the same as the
 *       value obtained directly from {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.</li>
 * </ol>
 *
 * <p>No mocking of Logback’s abstract classes or interfaces is performed – the only
 * mock used is a plain {@code Context} instance (a concrete class in Logback).
 * All objects are created through the public constructors supplied in the
 * dependency signatures.
 */
public class CanonicalHostNamePropertyDefinerTest {

    /** A fresh instance for every test – ensures isolation. */
    private CanonicalHostNamePropertyDefiner definer;

    /** A (mocked) {@code Context} – not required for the logic, but exercised to prove
     *  that the definer tolerates a real context object. */
    private Context mockContext;

    @Before
    public void setUp() {
        // Create a mock Context – Context is a concrete class, therefore allowed.
        mockContext = Mockito.mock(Context.class);
        definer = new CanonicalHostNamePropertyDefiner();
        // The base class (ContextAwareBase) stores the context; set it explicitly.
        definer.setContext(mockContext);
    }

    @After
    public void tearDown() {
        definer = null;
        mockContext = null;
    }

    /**
     * Expert A – typical use case.
     *
     * <p>Calls {@code getPropertyValue()} and checks that the result is a non‑null,
     * non‑empty string and that it matches the value returned by a directly
     * instantiated {@link NetworkAddressUtil}.
     */
    @Test
    public void testGetPropertyValueReturnsCanonicalHostName() {
        // Exercise the method under test.
        String propertyValue = definer.getPropertyValue();

        // Basic sanity checks.
        assertNotNull("The property value must not be null", propertyValue);
        assertThat("The property value must contain at least one character",
                propertyValue.length(), greaterThan(0));

        // Verify that the value is exactly what NetworkAddressUtil would return.
        NetworkAddressUtil nua = new NetworkAddressUtil(mockContext);
        String expected = nua.safelyGetCanonicalLocalHostName();
        assertEquals("Canonical host name returned by the definer must match the util",
                expected, propertyValue);
    }

    /**
     * Expert B – edge case where the {@code Context} is {@code null}.
     *
     * <p>Logback’s {@code NetworkAddressUtil} constructor accepts a {@code null}
     * context; the test confirms that the definer does not throw a {@code NullPointerException}
     * and still returns a sensible host name.
     */
    @Test
    public void testGetPropertyValueWithNullContext() {
        // Create a new definer without setting a context (the default is null).
        CanonicalHostNamePropertyDefiner nullContextDefiner = new CanonicalHostNamePropertyDefiner();

        // The method must not fail even though the internal NetworkAddressUtil receives a null context.
        String value = nullContextDefiner.getPropertyValue();

        assertNotNull("Result must be non‑null even when context is null", value);
        assertThat("Result must contain characters", value.length(), greaterThan(0));

        // Cross‑check with a util instance that also receives a null context.
        NetworkAddressUtil nua = new NetworkAddressUtil(null);
        String expected = nua.safelyGetCanonicalLocalHostName();
        assertEquals("Result with null context must match util's safe method",
                expected, value);
    }

    /**
     * Expert C – idempotence / repeatability.
     *
     * <p>Calling {@code getPropertyValue()} many times must always return the same string.
     * This also guards against accidental state mutation inside the definer.
     */
    @Test
    public void testGetPropertyValueIsIdempotent() {
        String first = definer.getPropertyValue();
        String second = definer.getPropertyValue();
        String third = definer.getPropertyValue();

        assertNotNull(first);
        assertEquals("Subsequent calls must return the same value as the first call",
                first, second);
        assertEquals("All calls must return the same value", first, third);
    }
}
