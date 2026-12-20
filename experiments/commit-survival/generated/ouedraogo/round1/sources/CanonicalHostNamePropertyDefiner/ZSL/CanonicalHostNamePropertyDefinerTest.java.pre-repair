package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive unit tests for {@link CanonicalHostNamePropertyDefiner}.
 *
 * The class under test is a very thin wrapper around {@link NetworkAddressUtil}
 * – it simply delegates to {@code safelyGetCanonicalLocalHostName()}.
 * The tests therefore verify:
 *
 * <ul>
 *   <li>Correct type hierarchy (implements {@link PropertyDefiner} and extends {@link PropertyDefinerBase}).</li>
 *   <li>That {@code getPropertyValue()} returns the same value as a direct call to {@link NetworkAddressUtil}
 *       with the same (null) context.</li>
 *   <li>That the returned value is non‑null and non‑empty under normal JVM conditions.</li>
 *   <li>Idempotence – repeated invocations return an identical result.</li>
 * </ul>
 *
 * No mocking or subclassing of Logback library interfaces/abstract classes is performed;
 * we rely only on the public constructors and methods listed in the supplied API.
 */
public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Helper that creates a {@link CanonicalHostNamePropertyDefiner}
     * with a {@code null} context (the default state of a newly constructed
     * {@link PropertyDefinerBase}). This mirrors the way the class is used
     * inside Logback where the context is injected later if required.
     */
    private CanonicalHostNamePropertyDefiner createDefiner() {
        return new CanonicalHostNamePropertyDefiner();
    }

    /**
     * Helper that creates a {@link NetworkAddressUtil} using the same
     * (null) context as the definer.
     */
    private NetworkAddressUtil createUtil() {
        // The constructor accepts a Context; passing {@code null} is legal
        // because {@link NetworkAddressUtil} only uses the context for status
        // reporting, which is optional for this test.
        return new NetworkAddressUtil(null);
    }

    @Test
    public void testClassHierarchy() {
        // The class must implement PropertyDefiner
        assertTrue("Should implement PropertyDefiner",
                PropertyDefiner.class.isAssignableFrom(CanonicalHostNamePropertyDefiner.class));

        // The class must extend PropertyDefinerBase
        assertTrue("Should extend PropertyDefinerBase",
                PropertyDefinerBase.class.isAssignableFrom(CanonicalHostNamePropertyDefiner.class));
    }

    @Test
    public void testGetPropertyValueMatchesNetworkAddressUtil() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();
        NetworkAddressUtil util = createUtil();

        String expected = util.safelyGetCanonicalLocalHostName();
        String actual = definer.getPropertyValue();

        assertThat("CanonicalHostNamePropertyDefiner should delegate to NetworkAddressUtil",
                actual, is(equalTo(expected)));
    }

    @Test
    public void testGetPropertyValueIsNonNullAndNonEmpty() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();

        String value = definer.getPropertyValue();

        assertNotNull("Returned host name must not be null", value);
        // In a typical environment the host name is at least one character long.
        // If the underlying util returns an empty string we still consider it a failure,
        // because Logback expects a meaningful identifier.
        assertThat("Returned host name must not be empty", value.trim(), not(isEmptyString()));
    }

    @Test
    public void testMultipleInvocationsReturnSameResult() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();

        String first = definer.getPropertyValue();
        String second = definer.getPropertyValue();
        String third = definer.getPropertyValue();

        assertEquals("First and second calls should return identical values", first, second);
        assertEquals("Second and third calls should return identical values", second, third);
    }

    @Test
    public void testDefinerWithoutExplicitContextStillWorks() {
        // The definer inherits ContextAwareBase; its context is initially null.
        CanonicalHostNamePropertyDefiner definer = createDefiner();

        // Verify that calling getContext() returns null (the default state)
        assertNull("Context should be null before any injection", definer.getContext());

        // The method under test must still succeed even when the context is null.
        String value = definer.getPropertyValue();
        assertNotNull("Value must still be obtainable without a context", value);
    }
}
