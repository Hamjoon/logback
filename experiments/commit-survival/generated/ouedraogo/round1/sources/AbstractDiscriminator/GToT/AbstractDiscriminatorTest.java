package ch.qos.logback.core.sift;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete implementation of AbstractDiscriminator required for testing.
     * The generic type is {@code String} and the discriminator methods are stubbed
     * because they are not the focus of the lifecycle tests.
     */
    private static class ConcreteDiscriminator extends AbstractDiscriminator<String> {
        @Override
        public String getDiscriminatingValue(String e) {
            return e; // simple identity implementation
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
    public void testInitialState_NotStarted() {
        ConcreteDiscriminator discriminator = new ConcreteDiscriminator();
        assertFalse("Discriminator should be not started after construction", discriminator.isStarted());
    }

    /**
     * Verify that {@code start()} sets the internal flag to {@code true}
     * and that {@code isStarted()} reflects this change.
     */
    @Test
    public void testStart_SetsStartedTrue() {
        ConcreteDiscriminator discriminator = new ConcreteDiscriminator();
        discriminator.start();
        assertTrue("Discriminator should be started after calling start()", discriminator.isStarted());
    }

    /**
     * Verify that calling {@code start()} multiple times does not toggle the flag
     * and leaves the discriminator in the started state.
     */
    @Test
    public void testStart_Idempotent() {
        ConcreteDiscriminator discriminator = new ConcreteDiscriminator();
        discriminator.start();
        discriminator.start(); // second call should have no adverse effect
        assertTrue("Discriminator should remain started after multiple start() calls", discriminator.isStarted());
    }

    /**
     * Verify that {@code stop()} clears the started flag and that {@code isStarted()}
     * returns {@code false} afterwards.
     */
    @Test
    public void testStop_SetsStartedFalse() {
        ConcreteDiscriminator discriminator = new ConcreteDiscriminator();
        discriminator.start(); // ensure we are in a started state first
        discriminator.stop();
        assertFalse("Discriminator should be not started after calling stop()", discriminator.isStarted());
    }

    /**
     * Verify that {@code stop()} is safe to call when the discriminator has never been started.
     * The method should simply leave the started flag as {@code false}.
     */
    @Test
    public void testStop_WithoutPriorStart() {
        ConcreteDiscriminator discriminator = new ConcreteDiscriminator();
        discriminator.stop(); // stop without start
        assertFalse("Discriminator should remain not started after stop() without prior start()", discriminator.isStarted());
    }

    /**
     * Verify that a start‑stop‑start sequence correctly toggles the state each time.
     */
    @Test
    public void testStartStopStart_Sequence() {
        ConcreteDiscriminator discriminator = new ConcreteDiscriminator();

        discriminator.start();
        assertTrue("After first start(), discriminator must be started", discriminator.isStarted());

        discriminator.stop();
        assertFalse("After stop(), discriminator must be not started", discriminator.isStarted());

        discriminator.start();
        assertTrue("After second start(), discriminator must be started again", discriminator.isStarted());
    }
}
