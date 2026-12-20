package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Helper method that safely obtains the expected canonical host name using the
     * static API of {@link NetworkAddressUtil}. If the static call fails (e.g. due to
     * network problems) the test will fall back to the instance based safe method,
     * which is the same algorithm used by the class under test.
     */
    private String getExpectedCanonicalHostName() {
        try {
            return NetworkAddressUtil.getCanonicalLocalHostName();
        } catch (Exception e) {
            // The static method may throw UnknownHostException or SocketException.
            // In that case we fall back to the safe instance method which never
            // propagates the exception.
            NetworkAddressUtil nua = new NetworkAddressUtil(null);
            return nua.safelyGetCanonicalLocalHostName();
        }
    }

    /**
     * Verify that the public method signature exists and is callable.
     */
    @Test
    public void testPublicMethodSignature() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // The method is defined in PropertyDefiner and must return a String.
        String value = definer.getPropertyValue();
        assertNotNull("getPropertyValue() must not return null", value);
    }

    /**
     * Basic functionality test – the value returned by the definer must be equal
     * to the value obtained directly from {@link NetworkAddressUtil}.
     */
    @Test
    public void testGetPropertyValueMatchesNetworkAddressUtil() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        String actual = definer.getPropertyValue();
        String expected = getExpectedCanonicalHostName();

        assertThat("Canonical host name returned by the definer should match the util",
                actual, is(equalTo(expected)));
    }

    /**
     * Re‑entrancy test – calling the method several times must yield the same
     * result and must not throw any exception.
     */
    @Test
    public void testGetPropertyValueMultipleInvocations() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        String first = definer.getPropertyValue();
        String second = definer.getPropertyValue();
        String third = definer.getPropertyValue();

        assertNotNull(first);
        assertNotNull(second);
        assertNotNull(third);
        assertEquals(first, second);
        assertEquals(second, third);
    }

    /**
     * Edge‑case test – the definer works even when no explicit Context is set.
     * {@link ContextAwareBase#getContext()} returns {@code null} by default,
     * therefore the constructor of {@link NetworkAddressUtil} receives {@code null}.
     * The implementation must tolerate this situation and still return a string.
     */
    @Test
    public void testGetPropertyValueWithoutExplicitContext() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // Do NOT call setContext – we keep the default (null) context.
        String value = definer.getPropertyValue();
        assertNotNull("Value should be non‑null even when context is null", value);
        // The value should still be a plausible host name (non‑empty string)
        assertThat(value.trim().length(), greaterThan(0));
    }

    /**
     * Edge‑case test – verify that the definer does not propagate unchecked
     * exceptions thrown by the underlying util.  The safe method in
     * {@link NetworkAddressUtil} catches {@link java.net.UnknownHostException}
     * and {@link java.net.SocketException} and returns a fallback string.
     * We cannot force those exceptions without a mock, but we can assert that
     * the result is never {@code null} and never the literal string
     * {@code "null"} (which would indicate a programming error).
     */
    @Test
    public void testResultIsNeverLiteralNullString() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        String result = definer.getPropertyValue();
        assertNotEquals("Result must not be the literal string \"null\"",
                "null", result);
    }
}
