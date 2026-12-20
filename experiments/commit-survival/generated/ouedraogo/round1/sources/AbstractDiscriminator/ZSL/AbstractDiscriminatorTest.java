package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractDiscriminator}.
 *
 * The tests focus on the lifecycle management provided by {@link AbstractDiscriminator}
 * (start, stop, isStarted) and verify that a concrete subclass correctly inherits
 * this behaviour while also fulfilling the {@link Discriminator} contract.
 *
 * No external Logback classes (e.g., {@code Context}) are instantiated – the test
 * uses only the public API shown in the problem statement.
 */
public class AbstractDiscriminatorTest {

    /**
     * A minimal concrete implementation of {@link AbstractDiscriminator} that works
     * with {@link String} events.  It simply returns the supplied string as the
     * discriminating value and a constant key.
     */
    private static class TestStringDiscriminator extends AbstractDiscriminator<String>
            implements Discriminator<String> {

        private static final String KEY = "testKey";

        @Override
        public String getDiscriminatingValue(String event) {
            // For the purpose of the test we just return the event itself.
            // A null event is allowed and will result in a null discriminating value.
            return event;
        }

        @Override
        public String getKey() {
            return KEY;
        }
    }

    /**
     * Verify that a newly created discriminator is not started.
     */
    @Test
    public void testInitialStateIsNotStarted() {
        TestStringDiscriminator discriminator = new TestStringDiscriminator();
        assertFalse("Discriminator should be stopped initially", discriminator.isStarted());
    }

    /**
     * Verify that calling {@code start()} sets the internal flag to {@code true}
     * and that {@code isStarted()} reports the correct state.
     */
    @Test
    public void testStartSetsStartedTrue() {
        TestStringDiscriminator discriminator = new TestStringDiscriminator();
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());
    }

    /**
     * Verify that calling {@code stop()} resets the internal flag to {@code false}
     * and that {@code isStarted()} reports the correct state.
     */
    @Test
    public void testStopResetsStartedFalse() {
        TestStringDiscriminator discriminator = new TestStringDiscriminator();
        discriminator.start(); // first start it
        discriminator.stop();
        assertFalse("Discriminator should be stopped after stop()", discriminator.isStarted());
    }

    /**
     * Ensure that multiple start/stop invocations are idempotent – the flag always
     * reflects the last operation performed.
     */
    @Test
    public void testMultipleStartStopCalls() {
        TestStringDiscriminator discriminator = new TestStringDiscriminator();

        // start twice
        discriminator.start();
        discriminator.start();
        assertTrue("Discriminator should remain started after repeated start()", discriminator.isStarted());

        // stop once
        discriminator.stop();
        assertFalse("Discriminator should be stopped after stop()", discriminator.isStarted());

        // stop again – should stay stopped
        discriminator.stop();
        assertFalse("Discriminator should stay stopped after repeated stop()", discriminator.isStarted());

        // start again
        discriminator.start();
        assertTrue("Discriminator should be started again after start()", discriminator.isStarted());
    }

    /**
     * Verify that the concrete subclass correctly implements the {@link Discriminator}
     * contract – {@code getKey()} returns the expected constant and {@code getDiscriminatingValue()}
     * returns the supplied event (including handling of {@code null}).
     */
    @Test
    public void testDiscriminatorContract() {
        TestStringDiscriminator discriminator = new TestStringDiscriminator();

        // key verification
        assertEquals("testKey", discriminator.getKey());

        // discriminating value for a normal string
        String event = "myEvent";
        assertEquals(event, discriminator.getDiscriminatingValue(event));

        // discriminating value for null – our implementation returns null
        assertNull("Discriminating value should be null when event is null",
                discriminator.getDiscriminatingValue(null));
    }

    /**
     * Exercise the inherited {@link ContextAwareBase} methods to confirm they are
     * callable and do not throw unexpected exceptions.  These methods are not
     * part of the lifecycle logic but are available through inheritance.
     */
    @Test
    public void testContextAwareBaseMethodsAreSafe() {
        TestStringDiscriminator discriminator = new TestStringDiscriminator();

        // The following calls are simple smoke tests; they should not throw.
        discriminator.addInfo("info message");
        discriminator.addWarn("warn message");
        discriminator.addError("error message");
    }
}
