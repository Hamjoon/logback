package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete implementation of the abstract class so that we can
     * instantiate it and test the concrete lifecycle methods (start, stop,
     * isStarted).
     */
    private static class SimpleStringDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public String getDiscriminatingValue(String e) {
            // Simple deterministic implementation for testing purposes
            return e;
        }

        @Override
        public String getKey() {
            return "simpleKey";
        }
    }

    /**
     * List of public methods declared in AbstractDiscriminator:
     *   - void start()
     *   - void stop()
     *   - boolean isStarted()
     */

    @Test
    public void testInitialState_isStartedShouldBeFalse() {
        SimpleStringDiscriminator d = new SimpleStringDiscriminator();
        assertFalse("Discriminator should not be started before start() is called", d.isStarted());
    }

    @Test
    public void testStartSetsStartedTrue() {
        SimpleStringDiscriminator d = new SimpleStringDiscriminator();
        d.start();
        assertTrue("After start() the discriminator must report started = true", d.isStarted());
    }

    @Test
    public void testStopSetsStartedFalse() {
        SimpleStringDiscriminator d = new SimpleStringDiscriminator();
        d.start(); // ensure it is started first
        d.stop();
        assertFalse("After stop() the discriminator must report started = false", d.isStarted());
    }

    @Test
    public void testStartIsIdempotent() {
        SimpleStringDiscriminator d = new SimpleStringDiscriminator();
        d.start();
        boolean first = d.isStarted();
        d.start(); // second call should leave state unchanged
        boolean second = d.isStarted();
        assertTrue("First start() should set started to true", first);
        assertTrue("Second start() should keep started true", second);
    }

    @Test
    public void testStopIsIdempotent() {
        SimpleStringDiscriminator d = new SimpleStringDiscriminator();
        // stop without prior start – should remain false
        d.stop();
        assertFalse("Calling stop() when not started should keep started = false", d.isStarted());

        // start then stop twice
        d.start();
        d.stop();
        boolean afterFirstStop = d.isStarted();
        d.stop(); // second stop
        boolean afterSecondStop = d.isStarted();

        assertFalse("After first stop() started must be false", afterFirstStop);
        assertFalse("After second stop() started must still be false", afterSecondStop);
    }

    @Test
    public void testStartThenStopThenStartAgain() {
        SimpleStringDiscriminator d = new SimpleStringDiscriminator();

        d.start();
        assertTrue("Started after first start()", d.isStarted());

        d.stop();
        assertFalse("Not started after stop()", d.isStarted());

        d.start();
        assertTrue("Started again after second start()", d.isStarted());
    }

    @Test
    public void testDiscriminatorMethodsRemainFunctionalRegardlessOfLifecycle() {
        SimpleStringDiscriminator d = new SimpleStringDiscriminator();

        // The lifecycle methods should not affect the abstract contract methods
        assertEquals("key must be returned unchanged", "simpleKey", d.getKey());
        assertEquals("discriminating value should be the input string", "testValue",
                d.getDiscriminatingValue("testValue"));

        d.start();
        assertEquals("key unchanged after start()", "simpleKey", d.getKey());

        d.stop();
        assertEquals("discriminating value unchanged after stop()", "another",
                d.getDiscriminatingValue("another"));
    }
}
