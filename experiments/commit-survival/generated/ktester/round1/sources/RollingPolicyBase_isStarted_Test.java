package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_isStarted_Test {

    private RollingPolicyBase rollingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock that calls real methods for the non‑abstract members.
        rollingPolicy = mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the garbage collector and avoids
        // accidental reuse between tests.
        rollingPolicy = null;
    }

    /**
     * Provides the edge‑case scenarios described in the JSON test cases.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>List&lt;String&gt; actions – a sequence of {@code "start"} / {@code "stop"} calls</li>
     *   <li>Boolean expected – the expected result of {@code isStarted()}</li>
     *   <li>Boolean configurePattern – {@code null} means “no special configuration”,
     *       {@code true} forces a valid {@code fileNamePattern} before the first {@code start()},
     *       {@code false} explicitly leaves the pattern unset.</li>
     * </ul>
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// start, start  → still started
        Arguments.of(List.of("start", "start"), true, null), // stop before any start → not started
        Arguments.of(List.of("stop"), false, null), // start → stop → start  → started
        Arguments.of(List.of("start", "stop", "start"), true, null), // start without configuring fileNamePattern → should stay false
        Arguments.of(List.of("start"), false, false), // start with a proper fileNamePattern → should become true
        Arguments.of(List.of("start"), true, true));
    }

    @Test
    @DisplayName("isStarted() returns false before the policy is started")
    void isStartedInitiallyFalse() {
        // given – a freshly created RollingPolicyBase mock (setup in @BeforeEach)
        // when
        boolean started = rollingPolicy.isStarted();
        // then
        assertFalse(started, "Policy should not be started before start() is invoked");
    }

    @Test
    @DisplayName("isStarted() returns true after start()")
    void isStartedAfterStartTrue() {
        // given
        // (policy already created)
        // when
        // invoke the real start() implementation
        rollingPolicy.start();
        boolean started = rollingPolicy.isStarted();
        // then
        assertTrue(started, "Policy should be started after start() is invoked");
    }

    @Test
    @DisplayName("isStarted() returns false after stop()")
    void isStartedAfterStopFalse() {
        // given
        // ensure the policy is started first
        rollingPolicy.start();
        // when
        // invoke the real stop() implementation
        rollingPolicy.stop();
        boolean started = rollingPolicy.isStarted();
        // then
        assertFalse(started, "Policy should not be started after stop() is invoked");
    }

    @ParameterizedTest(name = "[{index}] actions={0}, expected={1}, configurePattern={2}")
    @MethodSource("edgeCaseProvider")
    @DisplayName("RollingPolicyBase.isStarted() edge‑case scenarios")
    void edgeCaseTests(List<String> actions, boolean expected, Boolean configurePattern) {
        // --------------------------------------------------------------
        // Optional configuration of the mandatory fileNamePattern.
        // --------------------------------------------------------------
        if (Boolean.TRUE.equals(configurePattern)) {
            // A minimal but syntactically valid pattern – the concrete policy does not
            // validate the content in these unit tests.
            rollingPolicy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
        }
        // --------------------------------------------------------------
        // Execute the supplied action sequence.
        // --------------------------------------------------------------
        for (String action : actions) {
            switch(action) {
                case "start" ->
                    rollingPolicy.start();
                case "stop" ->
                    rollingPolicy.stop();
                default ->
                    fail("Unsupported action: " + action);
            }
        }
        // --------------------------------------------------------------
        // Verify the final state.
        // --------------------------------------------------------------
        assertEquals(expected, rollingPolicy.isStarted(), () -> String.format("After actions %s (configurePattern=%s) expected isStarted=%s", actions, configurePattern, expected));
    }
}
