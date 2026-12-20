package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractDiscriminator_isStarted_Test {

    private TestDiscriminator discriminator;

    /**
     * Simple concrete subclass used only for testing the protected {@code started} flag.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public void start() {
            // In the real implementation more work would be done;
            // for the purpose of these tests we only flip the flag.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            // Not relevant for the isStarted() tests.
            return null;
        }

        @Override
        public String getKey() {
            // The key is irrelevant for the lifecycle tests; returning null is sufficient.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        discriminator = new TestDiscriminator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        discriminator = null;
    }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // GIVEN – a freshly created discriminator (setup in @BeforeEach)
        // WHEN
        boolean result = discriminator.isStarted();
        // THEN
        assertFalse(result, "A newly constructed discriminator must not be started");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // GIVEN
        // toggles the protected flag to true
        discriminator.start();
        // WHEN
        boolean result = discriminator.isStarted();
        // THEN
        assertTrue(result, "Discriminator should report started after start() is called");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // GIVEN
        // set to true first
        discriminator.start();
        // then set back to false
        discriminator.stop();
        // WHEN
        boolean result = discriminator.isStarted();
        // THEN
        assertFalse(result, "Discriminator should report not started after stop() is called");
    }

    @Test
    void isStarted_ShouldRemainTrue_WhenStartCalledTwice() {
        // GIVEN
        // first start – flag becomes true
        discriminator.start();
        // second start – should leave flag true
        discriminator.start();
        // WHEN
        boolean result = discriminator.isStarted();
        // THEN
        assertTrue(result, "Calling start() twice in succession must keep the discriminator in a started state");
    }

    @Test
    void isStarted_ShouldRemainFalse_WhenStopCalledTwiceAfterStart() {
        // GIVEN
        // flag = true
        discriminator.start();
        // flag = false
        discriminator.stop();
        // second stop – should stay false
        discriminator.stop();
        // WHEN
        boolean result = discriminator.isStarted();
        // THEN
        assertFalse(result, "Calling stop() twice after a single start() must keep the discriminator stopped");
    }

    @Test
    void isStarted_ShouldRemainFalse_WhenStopCalledBeforeStart() {
        // GIVEN
        // stop without a prior start – flag should stay false
        discriminator.stop();
        // WHEN
        boolean result = discriminator.isStarted();
        // THEN
        assertFalse(result, "Calling stop() before any start() must leave the discriminator stopped");
    }

    @Test
    void isStarted_ShouldBeTrue_AfterStartStopStartSequence() {
        // GIVEN
        // true
        discriminator.start();
        // false
        discriminator.stop();
        // true again
        discriminator.start();
        // WHEN
        boolean result = discriminator.isStarted();
        // THEN
        assertTrue(result, "A start → stop → start sequence must leave the discriminator started");
    }

    @Test
    void isStarted_ShouldBeFalse_AfterFullLifecycleStartStopStartStop() {
        // GIVEN
        // true
        discriminator.start();
        // false
        discriminator.stop();
        // true
        discriminator.start();
        // false
        discriminator.stop();
        // WHEN
        boolean result = discriminator.isStarted();
        // THEN
        assertFalse(result, "A full lifecycle start → stop → start → stop must end with the discriminator stopped");
    }

    @Test
    void isStarted_ShouldBeTrue_AfterPartialLifecycleStartStopStart() {
        // GIVEN
        // true
        discriminator.start();
        // false
        discriminator.stop();
        // true
        discriminator.start();
        // WHEN
        boolean result = discriminator.isStarted();
        // THEN
        assertTrue(result, "A partial lifecycle start → stop → start must leave the discriminator started");
    }
}
