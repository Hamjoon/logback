package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link CanonicalHostNamePropertyDefiner}.
 *
 * <p>The class under test only overrides {@link #getPropertyValue()} which
 * delegates to {@code new NetworkAddressUtil(getContext())
 * .safelyGetCanonicalLocalHostName()}.
 *
 * <p>Because the production code uses only the public constructors
 * and methods shown in the supplied API, the tests create real instances
 * (no mocking) and verify the observable contract:
 *
 * <ul>
 *   <li>The returned value is never {@code null}.</li>
 *   <li>The returned value is the same as calling the utility class
 *       directly with the same {@code Context} (which may be {@code null}).</li>
 *   <li>Repeated invocations are consistent (idempotent).</li>
 * </ul>
 *
 * <p>Potential edge cases (e.g. network failures that cause
 * {@code UnknownHostException} or {@code SocketException}) are discussed
 * in the comments, but cannot be forced without a mock or a custom
 * {@code NetworkAddressUtil} subclass – both of which are disallowed by the
 * exercise constraints.
 */
public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Helper that creates a {@link CanonicalHostNamePropertyDefiner}
     * with the supplied {@link Context}.  The {@code Context} may be
     * {@code null} because {@code NetworkAddressUtil} tolerates a null
     * context (it only uses the context for status reporting).
     */
    private CanonicalHostNamePropertyDefiner createDefiner(Context ctx) {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        if (ctx != null) {
            definer.setContext(ctx);
        }
        return definer;
    }

    /**
     * Verifies that {@code getPropertyValue()} returns a non‑null,
     * non‑empty string.
     */
    @Test
    public void testGetPropertyValueIsNotNullOrEmpty() {
        CanonicalHostNamePropertyDefiner definer = createDefiner(null);
        String value = definer.getPropertyValue();

        assertNotNull("Canonical host name must not be null", value);
        assertFalse("Canonical host name must not be empty", value.trim().isEmpty());
    }

    /**
     * Checks that the value returned by the definer matches the value
     * returned by {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}
     * when both are created with the same (null) context.
     */
    @Test
    public void testGetPropertyValueMatchesUtilityDirectCall() {
        // Direct call to the utility (null context)
        NetworkAddressUtil util = new NetworkAddressUtil(null);
        String expected = util.safelyGetCanonicalLocalHostName();

        // Call through the PropertyDefiner
        CanonicalHostNamePropertyDefiner definer = createDefiner(null);
        String actual = definer.getPropertyValue();

        assertEquals("Definer should delegate to NetworkAddressUtil",
                     expected, actual);
    }

    /**
     * Repeated calls to {@code getPropertyValue()} must be consistent.
     * This also indirectly confirms that no internal mutable state
     * is introduced by the method.
     */
    @Test
    public void testGetPropertyValueIsIdempotent() {
        CanonicalHostNamePropertyDefiner definer = createDefiner(null);
        String first = definer.getPropertyValue();
        String second = definer.getPropertyValue();

        assertEquals("Subsequent calls must return the same value", first, second);
    }

    /**
     * -----------------------------------------------------------------
     * Edge‑case discussion (cannot be exercised without mocking/sub‑classing):
     *
     * <ul>
     *   <li>
     *     <strong>Network failures:</strong> If {@code NetworkAddressUtil}
     *     cannot determine the host name it falls back to a safe string
     *     (e.g. {@code "UNKNOWN_HOST"}).  A test that forces this behaviour
     *     would require a custom {@code NetworkAddressUtil} that throws
     *     {@code UnknownHostException} or {@code SocketException} from
     *     {@code safelyGetCanonicalLocalHostName()}.  The assignment forbids
     *     mocking or subclassing, so this scenario is documented only.
     *   </li>
     *   <li>
     *     <strong>Null Context:</strong> The current implementation works
     *     with a {@code null} context because {@code NetworkAddressUtil}
     *     only uses the context for status reporting.  The test suite
     *     already covers the null‑context path.
     *   </li>
     *   <li>
     *     <strong>Non‑null Context:</strong> Supplying a concrete
     *     {@link Context} implementation should not change the returned
     *     host name.  Providing a full {@code Context} implementation is
     *     out of scope for this exercise (the interface has many methods
     *     not listed).  The contract is therefore assumed to hold.
     *   </li>
     * </ul>
     * -----------------------------------------------------------------
     */

}
