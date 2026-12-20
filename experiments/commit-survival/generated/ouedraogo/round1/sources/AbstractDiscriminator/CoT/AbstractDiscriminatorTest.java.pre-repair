package ch.qos.logback.core.sift;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractDiscriminator}.
 *
 * The abstract class is exercised through a minimal concrete implementation
 * defined inside this test class.  The tests focus on the lifecycle methods
 * {@code start()}, {@code stop()} and {@code isStarted()} that are provided
 * by {@link AbstractDiscriminator}.
 */
public class AbstractDiscriminatorTest {

    /**
     * Simple concrete discriminator used only for testing the behaviour
     * inherited from {@link AbstractDiscriminator}.  The generic type is {@link String}
     * and the abstract methods return constant values – they are not the
     * subject of these tests.
     */
    private static class TestStringDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public String getDiscriminatingValue(String e) {
            // Not used in lifecycle tests – return a dummy value.
            return e == null ? null : e.toUpperCase();
        }

        @Override
        public String getKey() {
            return "testKey";
        }
    }

    /**
     * Verify that a newly created discriminator is not started.
     */
    @Test
    public void testInitialState_isNotStarted() {
        TestStringDiscriminator d = new TestStringDiscriminator();
        assertFalse("Discriminator should be not started after construction", d.isStarted());
    }

    /**
     * Verify that {@code start()} sets the started flag to {@code true}.
     */
    @Test
    public void testStart_setsStartedTrue() {
        TestStringDiscriminator d = new TestStringDiscriminator();
        d.start();
        assertTrue("Discriminator should be started after calling start()", d.isStarted());
    }

    /**
     * Verify that {@code stop()} sets the started flag to {@code false}.
     */
    @Test
    public void testStop_setsStartedFalse() {
        TestStringDiscriminator d = new TestStringDiscriminator();
        d.start(); // ensure we are in started state first
        d.stop();
        assertFalse("Discriminator should be stopped after calling stop()", d.isStarted());
    }

    /**
     * Calling {@code start()} multiple times must keep the discriminator in the
     * started state and must not throw any exception.
     */
    @Test
    public void testStart_idempotent() {
        TestStringDiscriminator d = new TestStringDiscriminator();
        d.start();
        d.start(); // second call – should be harmless
        assertTrue("Discriminator should remain started after repeated start()", d.isStarted());
    }

    /**
     * Calling {@code stop()} multiple times must keep the discriminator in the
     * stopped state and must not throw any exception.
     */
    @Test
    public void testStop_idempotent() {
        TestStringDiscriminator d = new TestStringDiscriminator();
        d.stop(); // stop before any start – should be harmless
        assertFalse("Discriminator should remain stopped after stop() without prior start()", d.isStarted());

        d.start();
        d.stop();
        d.stop(); // second stop – should stay stopped
        assertFalse("Discriminator should stay stopped after repeated stop()", d.isStarted());
    }

    /**
     * Normal lifecycle: start → stop → start again.
     */
    @Test
    public void testStartStopStart_cycle() {
        TestStringDiscriminator d = new TestStringDiscriminator();

        d.start();
        assertTrue(d.isStarted());

        d.stop();
        assertFalse(d.isStarted());

        d.start();
        assertTrue(d.isStarted());
    }

    /**
     * Edge case: stop() invoked before start() – the state should simply be false
     * and no exception should be thrown.
     */
    @Test
    public void testStopBeforeStart() {
        TestStringDiscriminator d = new TestStringDiscriminator();
        d.stop(); // no prior start
        assertFalse("Discriminator should be not started after stop() without prior start()", d.isStarted());
    }
}
