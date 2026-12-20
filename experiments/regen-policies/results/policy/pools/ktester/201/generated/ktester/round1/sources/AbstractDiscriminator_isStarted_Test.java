package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractDiscriminator_isStarted_Test {

    private TestDiscriminator discriminator;

    /**
     * Simple concrete discriminator used only for testing.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public void start() {
            // the real implementation would contain more logic,
            // but for the purpose of this test we only set the flag.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            // not needed for the current tests
            return null;
        }

        @Override
        public String getKey() {
            // key is irrelevant for these tests; return a dummy value
            return "test-key";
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

    private static Stream<Arguments> behaviorGroupProvider() {
        return Stream.of(// 1. freshly instantiated – no actions
        Arguments.of(List.of(), false, "A freshly instantiated discriminator should report not started (default value of the protected 'started' field)."), // 2. start() once
        Arguments.of(List.of("start"), true, "After invoking start() (which sets the protected 'started' flag to true), isStarted() must return true."), // 3. start() then stop()
        Arguments.of(List.of("start", "stop"), false, "After invoking stop() (which resets the 'started' flag to false), isStarted() must return false again."), // 4. start() multiple times
        Arguments.of(List.of("start", "start", "start"), true, "Calling start() multiple times should keep the discriminator in the started state; isStarted() continues to return true."), // 5. stop() when already stopped
        Arguments.of(List.of("stop", "stop"), false, "Calling stop() when the discriminator is already stopped must leave it in the stopped state; isStarted() returns false."));
    }

    private static Stream<Arguments> stateTransitionProvider() {
        return Stream.of(// start → stop → start
        Arguments.of(List.of("start", "stop", "start"), true, "Calling start(), then stop(), then start() again should bring the discriminator back to the started state; isStarted() returns true."), // stop (no‑op) → start
        Arguments.of(List.of("stop", "start"), true, "Calling stop() on a freshly instantiated discriminator (already stopped) followed by start() should transition to the started state; isStarted() returns true."), // start twice, stop once
        Arguments.of(List.of("start", "start", "stop"), false, "Calling start() twice and then stop() once should result in a stopped state; isStarted() returns false."), // stop twice
        Arguments.of(List.of("stop", "stop"), false, "Calling stop() twice consecutively should keep the discriminator stopped; isStarted() returns false."), // start then stop twice
        Arguments.of(List.of("start", "stop", "stop"), false, "Calling start() then stop() twice should leave the discriminator stopped; isStarted() returns false."), // full cycle start → stop → start → stop
        Arguments.of(List.of("start", "stop", "start", "stop"), false, "A full cycle of start → stop → start → stop should end in the stopped state; isStarted() returns false."));
    }

    private void invokeAction(String action) {
        switch(action) {
            case "start":
                discriminator.start();
                break;
            case "stop":
                discriminator.stop();
                break;
            default:
                throw new IllegalArgumentException("Unsupported action: " + action);
        }
    }

    @Test
    void isStarted_shouldReturnFalse_beforeStartIsCalled() {
        // given – a freshly created discriminator (setup in @BeforeEach)
        // when
        boolean result = discriminator.isStarted();
        // then
        assertFalse(result, "Discriminator should not be started before start() is invoked");
    }

    @Test
    void isStarted_shouldReturnTrue_afterStartIsCalled() {
        // given
        discriminator.start();
        // when
        boolean result = discriminator.isStarted();
        // then
        assertTrue(result, "Discriminator should be started after start() is invoked");
    }

    @Test
    void isStarted_shouldReturnFalse_afterStopIsCalled() {
        // given
        // set to true first
        discriminator.start();
        // then stop
        discriminator.stop();
        // when
        boolean result = discriminator.isStarted();
        // then
        assertFalse(result, "Discriminator should not be started after stop() is invoked");
    }

    /**
     * Tests the basic behaviour of {@code isStarted()} after a single lifecycle
     * operation (or none). The test data mirrors the first JSON group.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("behaviorGroupProvider")
    void behaviorGroup_shouldReflectLifecycleState(List<String> actions, boolean expected, String description) {
        // Execute the supplied actions in order.
        actions.forEach(this::invokeAction);
        // Verify the state reported by isStarted().
        assertEquals(expected, discriminator.isStarted(), () -> "Unexpected isStarted() result after actions: " + actions + ". " + description);
    }

    /**
     * Tests more complex sequences of start/stop calls. The test data mirrors the
     * second JSON group.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stateTransitionProvider")
    void stateTransitionGroup_shouldReflectLifecycleState(List<String> actions, boolean expected, String description) {
        actions.forEach(this::invokeAction);
        assertEquals(expected, discriminator.isStarted(), () -> "Unexpected isStarted() result after actions: " + actions + ". " + description);
    }
}
