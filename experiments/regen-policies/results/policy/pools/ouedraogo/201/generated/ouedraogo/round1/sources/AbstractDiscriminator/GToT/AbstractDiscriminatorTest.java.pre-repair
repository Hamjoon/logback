package ch.qos.logback.core.sift;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete implementation of {@link AbstractDiscriminator}
     * required for testing the lifecycle methods defined in the abstract class.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<String> {
        @Override
        public String getDiscriminatingValue(String e) {
            // Simple deterministic implementation – not used in lifecycle tests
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
    public void testInitialStateIsNotStarted() {
        TestDiscriminator d = new TestDiscriminator();
        assertFalse("Discriminator should be stopped initially", d.isStarted());
    }

    /**
     * Basic test: {@code start()} should set the internal flag to {@code true}.
     */
    @Test
    public void testStartSetsStartedTrue() {
        TestDiscriminator d = new TestDiscriminator();
        d.start();
        assertTrue("Discriminator should be started after start()", d.isStarted());
    }

    /**
     * Basic test: {@code stop()} should set the internal flag to {@code false}.
     */
    @Test
    public void testStopSetsStartedFalse() {
        TestDiscriminator d = new TestDiscriminator();
        d.start(); // ensure it is started first
        d.stop();
        assertFalse("Discriminator should be stopped after stop()", d.isStarted());
    }

    /**
     * Edge case: calling {@code start()} multiple times must leave the discriminator
     * in the started state without throwing or changing the flag unexpectedly.
     */
    @Test
    public void testStartIdempotent() {
        TestDiscriminator d = new TestDiscriminator();
        d.start();
        assertTrue(d.isStarted());
        d.start(); // second call – should have no adverse effect
        assertTrue("Discriminator should remain started after second start()", d.isStarted());
    }

    /**
     * Edge case: calling {@code stop()} multiple times must leave the discriminator
     * in the stopped state without throwing or changing the flag unexpectedly.
     */
    @Test
    public void testStopIdempotent() {
        TestDiscriminator d = new TestDiscriminator();
        d.stop(); // stopping before start – should simply keep it stopped
        assertFalse(d.isStarted());
        d.start();
        assertTrue(d.isStarted());
        d.stop();
        assertFalse(d.isStarted());
        d.stop(); // second stop – should stay stopped
        assertFalse("Discriminator should remain stopped after second stop()", d.isStarted());
    }

    /**
     * Edge case: after a {@code stop()}, a subsequent {@code start()} should correctly
     * transition the discriminator back to the started state.
     */
    @Test
    public void testStartAfterStop() {
        TestDiscriminator d = new TestDiscriminator();
        d.start();
        assertTrue(d.isStarted());
        d.stop();
        assertFalse(d.isStarted());
        d.start();
        assertTrue("Discriminator should be started again after start()", d.isStarted());
    }

    /**
     * Verify that the concrete implementation of the abstract methods works
     * (even though they are not the focus of lifecycle testing). This ensures
     * the test subclass is well‑formed.
     */
    @Test
    public void testConcreteDiscriminatorMethods() {
        TestDiscriminator d = new TestDiscriminator();
        assertEquals("testKey", d.getKey());

        assertEquals("HELLO", d.getDiscriminatingValue("hello"));
        assertNull(d.getDiscriminatingValue(null));
    }
}
