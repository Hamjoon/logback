package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive tests for {@link CanonicalHostNamePropertyDefiner}.
 *
 * <p>The class under test simply delegates to {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}
 * using the {@link Context} that it inherits from {@link ch.qos.logback.core.PropertyDefinerBase}.
 *
 * <p>These tests verify:
 * <ul>
 *   <li>Correct delegation to {@code NetworkAddressUtil} (the returned value should match the static
 *       {@code NetworkAddressUtil.getCanonicalLocalHostName()} when the underlying host can be resolved).</li>
 *   <li>Behaviour when a {@link Context} is supplied (including a Mockito mock).</li>
 *   <li>That the {@code Context} handling in the base class works as expected (setter/getter).</li>
 *   <li>Idempotence of {@code getPropertyValue()} – repeated calls return the same result.</li>
 * </ul>
 *
 * <p>No mocking of {@code NetworkAddressUtil} is performed because the requirement forbids mocking
 * library classes; instead we rely on the real implementation and compare against its static method.
 */
public class CanonicalHostNamePropertyDefinerTest {

    private CanonicalHostNamePropertyDefiner definer;

    @Before
    public void setUp() {
        definer = new CanonicalHostNamePropertyDefiner();
    }

    /**
     * Helper that obtains the expected canonical host name using the static utility.
     *
     * @return the canonical host name as returned by {@link NetworkAddressUtil#getCanonicalLocalHostName()}
     * @throws UnknownHostException if the local host name cannot be resolved
     * @throws SocketException      if a socket error occurs
     */
    private String getExpectedCanonicalHostName() throws UnknownHostException, SocketException {
        // The static method may throw checked exceptions; the test methods that call this helper
        // declare the same exceptions so the test will fail if resolution is impossible.
        return NetworkAddressUtil.getCanonicalLocalHostName();
    }

    @Test
    public void getPropertyValue_withoutContext_returnsCanonicalHostName() throws Exception {
        // When no context is set, the definer should still delegate correctly.
        String actual = definer.getPropertyValue();
        String expected = getExpectedCanonicalHostName();

        assertNotNull("Property value should not be null", actual);
        assertEquals("Canonical host name should match static utility result", expected, actual);
    }

    @Test
    public void getPropertyValue_withMockContext_returnsCanonicalHostName() throws Exception {
        // Create a Mockito mock for Context. The mock does not need any behaviour for this test.
        Context mockContext = Mockito.mock(Context.class);
        definer.setContext(mockContext);

        // Verify that the context is stored correctly.
        assertSame("The context set should be retrievable via getContext()", mockContext, definer.getContext());

        String actual = definer.getPropertyValue();
        String expected = getExpectedCanonicalHostName();

        assertNotNull("Property value should not be null even when a mock context is supplied", actual);
        assertEquals("Canonical host name should be independent of the context", expected, actual);
    }

    @Test
    public void getPropertyValue_isIdempotent() throws Exception {
        // Call the method multiple times and ensure the result does not change.
        String first = definer.getPropertyValue();
        String second = definer.getPropertyValue();
        String third = definer.getPropertyValue();

        assertThat("First call should return a non‑null string", first, notNullValue());
        assertEquals("Second call should return the same value as the first", first, second);
        assertEquals("Third call should return the same value as the first", first, third);
    }

    @Test
    public void contextCanBeChangedAndReflectedInSubsequentCalls() throws Exception {
        // Initial call with default (null) context.
        String valueWithNullContext = definer.getPropertyValue();

        // Change the context to a mock and call again.
        Context mockContext = Mockito.mock(Context.class);
        definer.setContext(mockContext);
        String valueWithMockContext = definer.getPropertyValue();

        // The underlying NetworkAddressUtil does not depend on the context for hostname resolution,
        // therefore both values should be equal.
        assertEquals("Changing the context should not affect the canonical host name", 
                     valueWithNullContext, valueWithMockContext);
    }

    @Test
    public void safelyGetCanonicalLocalHostName_handlesExceptionsGracefully() throws Exception {
        // This test ensures that the method does not propagate checked exceptions.
        // Since we cannot force an exception without mocking, we simply verify that the call
        // completes without throwing and returns a non‑null string.
        String result = definer.getPropertyValue();
        assertNotNull("Result should never be null even if underlying lookup fails", result);
        // The result should be a non‑empty string (hostname). In pathological environments it might be
        // an empty string, but we accept any non‑null value as per the contract of "safely" methods.
    }
}
