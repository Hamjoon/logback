package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractDiscriminator_stop_Test {

    private TestDiscriminator discriminator;

    /**
     * Concrete test implementation of {@link AbstractDiscriminator}.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public String getDiscriminatingValue(String event) {
            // not relevant for stop() tests
            return null;
        }

        @Override
        public String getKey() {
            return "testKey";
        }

        @Override
        public void start() {
            // The base class does not provide a default start implementation,
            // so we simply set the flag ourselves.
            this.started = true;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        discriminator = new TestDiscriminator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the instance is cleared between tests.
        discriminator = null;
    }

    @Test
    void stopShouldSetStartedFlagToFalse_whenPreviouslyStarted() {
        // given: the discriminator has been started
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Pre‑condition: discriminator must be started");
        // when: stop is invoked
        discriminator.stop();
        // then: the started flag must be false
        assertFalse(discriminator.isStarted(), "stop() should set started to false");
    }

    @Test
    void stopShouldLeaveStartedFlagFalse_whenAlreadyStopped() {
        // given: the discriminator is not started (default state)
        assertFalse(discriminator.isStarted(), "Pre‑condition: discriminator must be not started");
        // when: stop is invoked
        discriminator.stop();
        // then: the flag remains false and no exception is thrown
        assertFalse(discriminator.isStarted(), "stop() on an already stopped discriminator should keep started false");
    }

    @Test
    void stopRepeatedInvocationsShouldRemainIdempotent() {
        // given: discriminator is in default (stopped) state
        assertFalse(discriminator.isStarted());
        // when: stop is called multiple times
        discriminator.stop();
        // second call
        discriminator.stop();
        // third call
        discriminator.stop();
        // then: the flag is still false and no exception has been thrown
        assertFalse(discriminator.isStarted(), "Repeated stop() calls must keep started false");
    }

    @Test
    void startThenStopShouldResultInStoppedState() {
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Should be started after start()");
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "Should be stopped after stop()");
    }

    @Test
    void startStopStopSequenceShouldRemainStopped() {
        discriminator.start();
        // first stop
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "Should be stopped after first stop()");
        // second stop – idempotent
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "Second stop() must leave started false and not throw");
    }

    @Test
    void startStopStartShouldResultInStartedStateAgain() {
        discriminator.start();
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "Should be stopped after stop()");
        // start again
        discriminator.start();
        assertTrue(discriminator.isStarted(), "After start() following a stop(), discriminator must be started");
    }

    @Test
    void fullCycleStartStopStartStopShouldEndStopped() {
        // Cycle: start -> stop -> start -> stop
        discriminator.start();
        assertTrue(discriminator.isStarted(), "After first start()");
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "After first stop()");
        discriminator.start();
        assertTrue(discriminator.isStarted(), "After second start()");
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "After second stop(), final state must be stopped");
    }
}