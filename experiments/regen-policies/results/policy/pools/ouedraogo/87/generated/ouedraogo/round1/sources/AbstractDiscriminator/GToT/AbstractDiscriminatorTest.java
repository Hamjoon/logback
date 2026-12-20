package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractDiscriminator}.
 *
 * <p>The class under test is abstract, therefore a minimal concrete
 * implementation is provided inside the test file.  The implementation
 * supplies trivial {@code getDiscriminatingValue} and {@code getKey}
 * methods so that the {@link AbstractDiscriminator} lifecycle methods
 * can be exercised.</p>
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>Normal lifecycle behaviour (start, stop, isStarted)</li>
 *   <li>Edge‑case sequences such as calling {@code stop()} before {@code start()},
 *       multiple successive {@code start()} calls, and repeated {@code stop()}
 *       calls.</li>
 *   <li>Verification that the internal {@code started} flag reflects the
 *       expected state after each operation.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are required – the test uses only
 * the public API supplied in the problem statement.</p>
 */
public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete subclass of {@link AbstractDiscriminator}.
     * It satisfies the {@link Discriminator} contract with stubbed
     * implementations that are irrelevant for lifecycle testing.
     */
    private static class SimpleDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object e) {
            return e == null ? null : e.toString();
        }

        @Override
        public String getKey() {
            return "simpleKey";
        }
    }

    /** Helper to obtain a fresh instance for each test. */
    private SimpleDiscriminator newDiscriminator() {
        return new SimpleDiscriminator();
    }

    // -----------------------------------------------------------------
    // 1. Basic lifecycle verification
    // -----------------------------------------------------------------

    @Test
    public void testInitiallyNotStarted() {
        SimpleDiscriminator d = newDiscriminator();
        assertFalse("Discriminator should be non‑started after construction", d.isStarted());
    }

    @Test
    public void testStartSetsStartedTrue() {
        SimpleDiscriminator d = newDiscriminator();
        d.start();
        assertTrue("After start() the discriminator must report started", d.isStarted());
    }

    @Test
    public void testStopSetsStartedFalse() {
        SimpleDiscriminator d = newDiscriminator();
        d.start();                // ensure we are in started state first
        d.stop();
        assertFalse("After stop() the discriminator must report not started", d.isStarted());
    }

    // -----------------------------------------------------------------
    // 2. Edge‑case sequences
    // -----------------------------------------------------------------

    @Test
    public void testStopBeforeStartLeavesNotStarted() {
        SimpleDiscriminator d = newDiscriminator();
        d.stop();                 // legal – should simply set flag to false
        assertFalse("Calling stop() before start() must leave started == false", d.isStarted());
    }

    @Test
    public void testMultipleStartCallsAreIdempotent() {
        SimpleDiscriminator d = newDiscriminator();
        d.start();
        assertTrue(d.isStarted());
        d.start();                // second call – should keep flag true
        assertTrue("Repeated start() calls must not toggle the flag", d.isStarted());
    }

    @Test
    public void testMultipleStopCallsAreIdempotent() {
        SimpleDiscriminator d = newDiscriminator();
        d.start();
        d.stop();
        assertFalse(d.isStarted());
        d.stop();                 // second call – flag stays false
        assertFalse("Repeated stop() calls must not toggle the flag", d.isStarted());
    }

    @Test
    public void testStartStopStartSequence() {
        SimpleDiscriminator d = newDiscriminator();

        // first start
        d.start();
        assertTrue("After first start() the discriminator must be started", d.isStarted());

        // stop
        d.stop();
        assertFalse("After stop() the discriminator must be not started", d.isStarted());

        // start again
        d.start();
        assertTrue("After second start() the discriminator must be started again", d.isStarted());
    }

    // -----------------------------------------------------------------
    // 3. Sanity checks for the stubbed Discriminator methods
    // -----------------------------------------------------------------

    @Test
    public void testGetKeyReturnsConfiguredValue() {
        SimpleDiscriminator d = newDiscriminator();
        assertEquals("simpleKey", d.getKey());
    }

    @Test
    public void testGetDiscriminatingValueHandlesNull() {
        SimpleDiscriminator d = newDiscriminator();
        assertNull("Discriminating value for null input should be null", d.getDiscriminatingValue(null));
    }

    @Test
    public void testGetDiscriminatingValueUsesToString() {
        SimpleDiscriminator d = newDiscriminator();
        Object obj = new Object() {
            @Override public String toString() { return "customString"; }
        };
        assertEquals("customString", d.getDiscriminatingValue(obj));
    }
}
