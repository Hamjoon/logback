package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete implementation of {@link AbstractDiscriminator}
     * used only for exercising the lifecycle methods defined in the abstract
     * base class.  The generic type is {@link String} and the discriminating
     * value is simply the string itself.
     */
    private static class SimpleStringDiscriminator extends AbstractDiscriminator<String> {
        @Override
        public String getDiscriminatingValue(String event) {
            return event; // trivial implementation
        }

        @Override
        public String getKey() {
            return "simpleKey";
        }
    }

    private SimpleStringDiscriminator discriminator;

    @Before
    public void setUp() {
        discriminator = new SimpleStringDiscriminator();
    }

    /**
     * Verify that a newly created discriminator is not started.
     */
    @Test
    public void testInitialStateIsNotStarted() {
        assertFalse("Discriminator should be stopped initially", discriminator.isStarted());
    }

    /**
     * Verify that {@code start()} puts the discriminator into the started state.
     */
    @Test
    public void testStartSetsStartedTrue() {
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());
    }

    /**
     * Verify that {@code stop()} puts the discriminator into the stopped state.
     */
    @Test
    public void testStopSetsStartedFalse() {
        // first start it, then stop it
        discriminator.start();
        assertTrue("Pre‑condition: discriminator must be started", discriminator.isStarted());

        discriminator.stop();
        assertFalse("Discriminator should be stopped after stop()", discriminator.isStarted());
    }

    /**
     * Verify that calling {@code start()} multiple times does not toggle the state.
     */
    @Test
    public void testStartIdempotent() {
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // second call – state should remain true
        discriminator.start();
        assertTrue("Calling start() twice should keep the discriminator started", discriminator.isStarted());
    }

    /**
     * Verify that calling {@code stop()} multiple times does not toggle the state.
     */
    @Test
    public void testStopIdempotent() {
        // Ensure we are in stopped state first
        assertFalse(discriminator.isStarted());

        discriminator.stop(); // first stop – no effect
        assertFalse("Calling stop() when already stopped should keep it stopped", discriminator.isStarted());

        // start then stop twice
        discriminator.start();
        assertTrue(discriminator.isStarted());

        discriminator.stop();
        assertFalse(discriminator.isStarted());

        discriminator.stop(); // second stop – still stopped
        assertFalse("Calling stop() twice should keep the discriminator stopped", discriminator.isStarted());
    }

    /**
     * Verify a start‑stop‑start sequence behaves as expected.
     */
    @Test
    public void testStartStopStartSequence() {
        discriminator.start();
        assertTrue(discriminator.isStarted());

        discriminator.stop();
        assertFalse(discriminator.isStarted());

        discriminator.start();
        assertTrue(discriminator.isStarted());
    }

    /**
     * Simple sanity check that the concrete subclass correctly returns its key
     * and discriminating value – this indirectly confirms that the abstract
     * class does not interfere with subclass behaviour.
     */
    @Test
    public void testConcreteImplementation() {
        String event = "myEvent";
        assertEquals("simpleKey", discriminator.getKey());
        assertEquals(event, discriminator.getDiscriminatingValue(event));
    }
}
