package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;

import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CanonicalHostNamePropertyDefiner}.
 *
 * <p>The class under test delegates the actual work to
 * {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.  Because the
 * library does not expose any hook to inject failures, the test focuses on
 * the observable contract:</p>
 *
 * <ul>
 *   <li>The returned value is never {@code null}.</li>
 *   <li>When a valid {@link Context} is supplied, the value matches the
 *       static {@link NetworkAddressUtil#getCanonicalLocalHostName()} result
 *       (i.e. the “happy path”).</li>
 *   <li>When the {@code Context} is {@code null}, the definer still returns a
 *       non‑null string – the utility class must be robust against a missing
 *       context.</li>
 * </ul>
 *
 * <p>A tiny concrete implementation of {@link Context} is provided because
 * the test must not use mocks or subclass any abstract library class.</p>
 */
public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Minimal {@link Context} implementation required for constructing
     * {@link NetworkAddressUtil}.  All methods are no‑ops because the
     * {@code CanonicalHostNamePropertyDefiner} does not interact with the
     * context beyond passing it to the utility class.
     */
    private static class SimpleContext implements Context {
        // The Context interface has many methods in the real library, but for
        // the purpose of this test we only need to satisfy the compiler.
        // All methods return {@code null} or do nothing.
        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
    }

    /**
     * Happy‑path test: with a proper {@link Context} the value returned by
     * {@code getPropertyValue()} must be equal to the static utility method
     * {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
     *
     * <p>If the static method throws an exception (unlikely on a correctly
     * configured host) the test fails, because the definer is expected to
     * propagate the same information via its safe wrapper.</p>
     */
    @Test
    public void testGetPropertyValueMatchesStaticUtility() throws UnknownHostException, SocketException {
        // Arrange
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        SimpleContext ctx = new SimpleContext();
        definer.setContext(ctx);

        // Act
        String propertyValue = definer.getPropertyValue();

        // Assert
        assertNotNull("Canonical host name must not be null", propertyValue);

        // The static method may throw – we let the test fail if it does,
        // because that would indicate a problem with the environment rather
        // than with our class.
        String expected = NetworkAddressUtil.getCanonicalLocalHostName();
        assertEquals("Property value should match the static canonical host name",
                     expected, propertyValue);
    }

    /**
     * Edge‑case test: verify that a {@code null} context does not cause a
     * {@link NullPointerException}.  The {@code NetworkAddressUtil} constructor
     * accepts {@code null} and the safe method should still return a sensible
     * host name (or at least a non‑null string).
     */
    @Test
    public void testGetPropertyValueWithNullContextDoesNotThrow() {
        // Arrange
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // Explicitly set a null context – the base class initialises its
        // context field to {@code null} anyway, but we make it explicit.
        definer.setContext(null);

        // Act
        String propertyValue = definer.getPropertyValue();

        // Assert
        assertNotNull("Even with null context the property value must not be null",
                      propertyValue);
        // The exact string is environment‑dependent; we only assert that it
        // contains at least one dot (a very loose sanity check for a host name).
        assertTrue("Returned host name should look like a DNS name",
                   propertyValue.contains("."));
    }

    /**
     * Defensive test: ensure that repeated invocations are consistent and do not
     * depend on mutable internal state.
     */
    @Test
    public void testRepeatedCallsReturnSameResult() {
        // Arrange
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(new SimpleContext());

        // Act
        String first = definer.getPropertyValue();
        String second = definer.getPropertyValue();

        // Assert
        assertNotNull(first);
        assertNotNull(second);
        assertEquals("Multiple calls must return the same host name", first, second);
    }
}
