package ch.qos.logback.core.sift;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete implementation of {@link AbstractDiscriminator}
     * required for testing the lifecycle behaviour.
     */
    private static class DummyDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object e) {
            return "dummy";
        }

        @Override
        public String getKey() {
            return "dummyKey";
        }
    }

    private DummyDiscriminator discriminator;

    @Before
    public void setUp() {
        discriminator = new DummyDiscriminator();
    }

    /**
     * Verify the default state before any lifecycle method is invoked.
     */
    @Test
    public void defaultState_isNotStarted() {
        assertFalse("Discriminator should not be started by default", discriminator.isStarted());
    }

    /**
     * Typical usage: start the discriminator and ensure {@code isStarted()}
     * reports {@code true}.
     */
    @Test
    public void start_setsStartedFlag() {
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());
    }

    /**
     * Typical usage: stop the discriminator after it has been started and
     * ensure {@code isStarted()} reports {@code false}.
     */
    @Test
    public void stop_afterStart_clearsStartedFlag() {
        discriminator.start();
        assertTrue("Pre‑condition failed – should be started", discriminator.isStarted());

        discriminator.stop();
        assertFalse("Discriminator should not be started after stop()", discriminator.isStarted());
    }

    /**
     * Edge case: calling {@code stop()} before {@code start()} must leave the
     * discriminator in a non‑started state without throwing.
     */
    @Test
    public void stop_withoutStart_keepsNotStarted() {
        discriminator.stop(); // should be safe
        assertFalse("Discriminator should remain not started after stop() without prior start()", discriminator.isStarted());
    }

    /**
     * Edge case: calling {@code start()} multiple times must keep the discriminator
     * in the started state and must not throw.
     */
    @Test
    public void start_multipleCalls_idempotent() {
        discriminator.start();
        assertTrue(discriminator.isStarted());

        discriminator.start(); // second call – should be harmless
        assertTrue("Discriminator should stay started after repeated start()", discriminator.isStarted());
    }

    /**
     * Edge case: calling {@code stop()} multiple times must keep the discriminator
     * in the not‑started state and must not throw.
     */
    @Test
    public void stop_multipleCalls_idempotent() {
        discriminator.start();
        discriminator.stop();
        assertFalse(discriminator.isStarted());

        discriminator.stop(); // second call – should be harmless
        assertFalse("Discriminator should stay not started after repeated stop()", discriminator.isStarted());
    }

    /**
     * Sequence test: start → stop → start again → stop and verify the flag follows the
     * expected transitions.
     */
    @Test
    public void lifecycle_sequence_transitionsCorrectly() {
        // 1. start
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // 2. stop
        discriminator.stop();
        assertFalse(discriminator.isStarted());

        // 3. start again
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // 4. final stop
        discriminator.stop();
        assertFalse(discriminator.isStarted());
    }
}
