package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class AbstractDiscriminator_stop_Test {

    private TestDiscriminator discriminator;

    /**
     * Concrete test implementation of {@link AbstractDiscriminator}.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public String getDiscriminatingValue(String event) {
            return "test";
        }

        // The {@code isCandidate} method is optional to override; the default
        // implementation in {@link AbstractDiscriminator} always returns {@code true}.
        // It is kept here for clarity.
        public boolean isCandidate(String event) {
            return true;
        }

        @Override
        public String getKey() {
            // a simple, constant key sufficient for the tests
            return "testKey";
        }
        // No need to override {@code start()} or {@code isStarted()} – they are
        // already provided by {@link AbstractDiscriminator}.
    }

    /**
     * Subclass that overrides {@code stop()} and invokes {@code super.stop()}.
     */
    private static class OverriddenStopDiscriminator extends TestDiscriminator {

        private boolean auxiliaryFlag = false;

        @Override
        public void stop() {
            // additional work before delegating to the base implementation
            auxiliaryFlag = true;
            super.stop();
        }

        boolean isAuxiliaryFlagSet() {
            return auxiliaryFlag;
        }
    }

    /**
     * Subclass that adds its own state which must stay untouched by {@code stop()}.
     */
    private static class CustomFieldDiscriminator extends TestDiscriminator {

        // known initial value
        private int customCounter = 42;

        int getCustomCounter() {
            return customCounter;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        discriminator = new TestDiscriminator();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        discriminator = null;
    }

    @Test
    void stopShouldSetStartedToFalseWhenPreviouslyStarted() {
        // given
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Precondition: discriminator must be started");
        // when
        discriminator.stop();
        // then
        assertFalse(discriminator.isStarted(), "After stop() the discriminator must not be started");
    }

    @Test
    void stopShouldLeaveStartedFalseWhenAlreadyStopped() {
        // given
        assertFalse(discriminator.isStarted(), "Precondition: discriminator must be not started");
        // when
        // should be a no‑op but must not throw
        discriminator.stop();
        // then
        assertFalse(discriminator.isStarted(), "stop() on an already stopped discriminator must keep it not started");
    }

    @Test
    @DisplayName("Multiple consecutive stop() calls keep the discriminator stopped")
    void stopMultipleCallsShouldRemainStopped() {
        // given
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Precondition: discriminator must be started");
        // when
        discriminator.stop();
        // second call – should be idempotent
        discriminator.stop();
        // then
        assertFalse(discriminator.isStarted(), "After multiple stop() calls the discriminator must remain not started");
    }

    @Test
    @DisplayName("After stop(), a subsequent start() puts the discriminator into started state again")
    void startAfterStopShouldSetStartedTrue() {
        // given
        discriminator.start();
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "Precondition: discriminator must be stopped");
        // when
        discriminator.start();
        // then
        assertTrue(discriminator.isStarted(), "Calling start() after stop() must set started flag to true");
    }

    @Test
    @DisplayName("Overridden stop() that calls super.stop() still clears the started flag")
    void overriddenStopCallsSuperShouldSetStartedFalse() {
        // given
        OverriddenStopDiscriminator sub = new OverriddenStopDiscriminator();
        sub.start();
        assertTrue(sub.isStarted(), "Precondition: discriminator must be started");
        assertFalse(sub.isAuxiliaryFlagSet(), "Auxiliary flag must be false before stop()");
        // when
        sub.stop();
        // then
        assertFalse(sub.isStarted(), "Base stop() must clear the started flag");
        assertTrue(sub.isAuxiliaryFlagSet(), "Overridden stop() must have performed its additional work");
    }

    @Test
    @DisplayName("Custom subclass fields are not modified by stop()")
    void customFieldUnchangedAfterStop() {
        // given
        CustomFieldDiscriminator sub = new CustomFieldDiscriminator();
        sub.start();
        assertTrue(sub.isStarted(), "Precondition: discriminator must be started");
        int before = sub.getCustomCounter();
        // when
        sub.stop();
        // then
        assertFalse(sub.isStarted(), "stop() must clear the started flag");
        assertEquals(before, sub.getCustomCounter(), "Custom field must retain its original value after stop()");
    }

    @Test
    @DisplayName("stop() is safe to call repeatedly across start/stop cycles")
    void stopIdempotentAcrossCycles() {
        // given
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Precondition: discriminator must be started");
        // Sequence: stop, stop, start, stop, stop
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "After first stop() discriminator must be stopped");
        // second stop – should stay stopped
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "After second stop() discriminator must still be stopped");
        discriminator.start();
        assertTrue(discriminator.isStarted(), "After start() discriminator must be started again");
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "After third stop() discriminator must be stopped");
        // final stop – idempotent
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "After final stop() discriminator must remain stopped");
    }
}
