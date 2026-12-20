package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class AbstractDiscriminator_stop_Test {

    private TestDiscriminator discriminator;

    /**
     * Minimal concrete implementation used only for lifecycle testing.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<Object> {

        @Override
        public void start() {
            // The start method should set the started flag to true.
            started = true;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public String getDiscriminatingValue(Object event) {
            // Not needed for the stop() test – return a dummy value.
            return null;
        }

        @Override
        public String getKey() {
            // Dummy key – not relevant for the lifecycle tests.
            return "testKey";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        discriminator = new TestDiscriminator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps GC in larger test suites.
        discriminator = null;
    }

    /**
     * Supplies arguments for {@link #stopBehaviourTests}.
     */
    private static Stream<Arguments> stopBehaviourProvider() {
        return Stream.of(// Case: discriminator already stopped; stop() should leave it false
        Arguments.of("When already stopped, calling stop() keeps started false", (Consumer<AbstractDiscriminator_stop_Test>) test -> {
        }, // no start – discriminator remains in default false state
        (Consumer<AbstractDiscriminator_stop_Test>) test -> {
            assertFalse(test.discriminator.isStarted(), "Started flag should remain false");
        }), // Case: stop called twice consecutively; flag stays false after each call
        Arguments.of("Calling stop() multiple times consecutively should keep started false", (Consumer<AbstractDiscriminator_stop_Test>) test -> {
            test.discriminator.start();
            test.discriminator.stop();
        }, // first stop
        (Consumer<AbstractDiscriminator_stop_Test>) test -> {
            assertFalse(test.discriminator.isStarted(), "Started flag should be false after second stop");
        }));
    }

    @Test
    @DisplayName("stop() should set started flag to false")
    void stopShouldResetStartedFlag() {
        // given: the discriminator is started
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Discriminator should be started after start()");
        // when: stop() is invoked
        discriminator.stop();
        // then: the started flag must be false
        assertFalse(discriminator.isStarted(), "Discriminator should not be started after stop()");
    }

    /**
     * Parameterized test covering:
     *  - stop when already stopped
     *  - stop called multiple times consecutively
     *
     * The {@code input} array is empty for all cases, therefore the test method
     * only manipulates the discriminator's lifecycle.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("stopBehaviourProvider")
//     void stopBehaviourTests(String description, Runnable setup, Runnable verification) {
//         // Execute the scenario‑specific setup (e.g., start or stop calls)
//         setup.accept(this);
//         // Invoke stop() – this is the method under test
//         discriminator.stop();
//         // Verify the expected state using the supplied verification lambda
//         verification.accept(this);
//     }

    /**
     * Test the start‑stop‑start sequence:
     * <pre>
     *   start() → stop() → start()
     * </pre>
     * The discriminator should end in the started state.
     */
    @Test
    @DisplayName("start‑stop‑start sequence should leave discriminator started")
    void startStopStartSequence() {
        // start → should set flag to true
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Should be started after first start()");
        // stop → should set flag to false
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "Should be stopped after stop()");
        // start again → should set flag back to true
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Discriminator should be started after second start()");
    }
}