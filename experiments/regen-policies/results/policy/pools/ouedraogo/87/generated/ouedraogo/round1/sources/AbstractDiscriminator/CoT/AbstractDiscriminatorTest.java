package ch.qos.logback.core.sift;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractDiscriminator}.
 *
 * Since {@code AbstractDiscriminator} is abstract we provide a minimal concrete
 * implementation solely for the purpose of exercising the non‑abstract
 * lifecycle methods defined in the class.
 */
public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete discriminator used only for testing the lifecycle
     * methods of {@link AbstractDiscriminator}.  The generic type is {@link Object}
     * and the abstract methods return constant values – their behaviour is
     * irrelevant for the lifecycle tests.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object e) {
            return "test";
        }

        @Override
        public String getKey() {
            return "key";
        }
    }

    /**
     * Verify that a newly created discriminator is not started.
     */
    @Test
    public void testInitialState_isNotStarted() {
        TestDiscriminator d = new TestDiscriminator();
        assertFalse("Discriminator should be not started after construction", d.isStarted());
    }

    /**
     * Verify that {@code start()} sets the started flag to {@code true}.
     */
    @Test
    public void testStart_setsStartedTrue() {
        TestDiscriminator d = new TestDiscriminator();
        d.start();
        assertTrue("Discriminator should be started after calling start()", d.isStarted());
    }

    /**
     * Verify that {@code stop()} clears the started flag.
     */
    @Test
    public void testStop_clearsStartedFlag() {
        TestDiscriminator d = new TestDiscriminator();
        d.start();               // ensure it is started first
        d.stop();
        assertFalse("Discriminator should be not started after calling stop()", d.isStarted());
    }

    /**
     * Verify that calling {@code start()} multiple times does not toggle the flag
     * and does not throw an exception (idempotent behaviour).
     */
    @Test
    public void testStart_idempotent() {
        TestDiscriminator d = new TestDiscriminator();
        d.start();
        assertTrue(d.isStarted());
        d.start();               // second call – should remain started
        assertTrue("Repeated start() should keep the discriminator started", d.isStarted());
    }

    /**
     * Verify that calling {@code stop()} multiple times is safe and leaves the
     * discriminator stopped.
     */
    @Test
    public void testStop_idempotent() {
        TestDiscriminator d = new TestDiscriminator();
        d.start();
        d.stop();
        assertFalse(d.isStarted());
        d.stop();                // second call – should stay stopped
        assertFalse("Repeated stop() should keep the discriminator not started", d.isStarted());
    }

    /**
     * Verify the typical lifecycle: start → stop → start again.
     */
    @Test
    public void testStartStopStart_cycle() {
        TestDiscriminator d = new TestDiscriminator();

        d.start();
        assertTrue("Should be started after first start()", d.isStarted());

        d.stop();
        assertFalse("Should be not started after stop()", d.isStarted());

        d.start();
        assertTrue("Should be started after second start()", d.isStarted());
    }

    /**
     * Verify that calling {@code stop()} before {@code start()} does not cause
     * an exception and leaves the discriminator not started.
     */
    @Test
    public void testStopWithoutStart() {
        TestDiscriminator d = new TestDiscriminator();
        d.stop();                // stop without prior start
        assertFalse("Discriminator should remain not started after stop() without start()", d.isStarted());
    }

    /**
     * Verify that the discriminator correctly reports its started state after
     * a sequence of start/stop calls that includes redundant invocations.
     */
    @Test
    public void testComplexSequence() {
        TestDiscriminator d = new TestDiscriminator();

        // Initial state
        assertFalse(d.isStarted());

        // Start twice
        d.start();
        d.start();
        assertTrue(d.isStarted());

        // Stop once
        d.stop();
        assertFalse(d.isStarted());

        // Stop again (redundant)
        d.stop();
        assertFalse(d.isStarted());

        // Start again
        d.start();
        assertTrue(d.isStarted());
    }
}
