package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.FileAppender;

@ExtendWith(MockitoExtension.class)
// class RollingPolicyBase_isStarted_Test extends ContextAwareBase implements RollingPolicy {

    private RollingPolicyBase rollingPolicy;

    /**
     * Flag indicating whether the policy has been started.
     */
    private boolean started = false;

    /**
     * The mandatory pattern used to generate rolled file names.
     */
    private String fileNamePattern;

    /**
     * The parent appender – required by {@link RollingPolicy}.
     */
    private FileAppender<?> parent;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock that calls real methods for the non‑abstract members.
        rollingPolicy = mock(RollingPolicyBase.class, CALLS_REAL_METHODS);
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
        return Stream.of(Arguments.of(List.of("start", "start"), true, null), Arguments.of(List.of("stop"), false, null), Arguments.of(List.of("start", "stop", "start"), true, null), Arguments.of(List.of("start"), false, false), Arguments.of(List.of("start"), true, true));
    }

    /**
     * Setter used by the tests (and by concrete policies) to configure the pattern.
     */
    public void setFileNamePattern(String fileNamePattern) {
        this.fileNamePattern = fileNamePattern;
    }

    /**
     * Getter for the pattern – useful for concrete subclasses.
     */
    public String getFileNamePattern() {
        return fileNamePattern;
    }

    @Test
    @DisplayName("isStarted() returns false before the policy is started")
    void isStartedInitiallyFalse() {
        // when
        boolean started = rollingPolicy.isStarted();
        // then
        assertFalse(started, "Policy should not be started before start() is invoked");
    }

    @Test
    @DisplayName("isStarted() returns true after start()")
    void isStartedAfterStartTrue() {
        // when
        rollingPolicy.start();
        boolean started = rollingPolicy.isStarted();
        // then
        assertTrue(started, "Policy should be started after start() is invoked");
    }

    @Test
    @DisplayName("isStarted() returns false after stop()")
    void isStartedAfterStopFalse() {
        // ensure the policy is started first
        rollingPolicy.start();
        // when
        rollingPolicy.stop();
        boolean started = rollingPolicy.isStarted();
        // then
        assertFalse(started, "Policy should not be started after stop() is invoked");
    }

    @ParameterizedTest(name = "[{index}] actions={0}, expected={1}, configurePattern={2}")
    @MethodSource("edgeCaseProvider")
    @DisplayName("RollingPolicyBase.isStarted() edge‑case scenarios")
    void edgeCaseTests(List<String> actions, boolean expected, Boolean configurePattern) {
        // Optional configuration of the mandatory fileNamePattern.
        if (Boolean.TRUE.equals(configurePattern)) {
            // A minimal but syntactically valid pattern – the concrete policy does not
            // validate the content in these unit tests.
            rollingPolicy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
        }
        // Execute the supplied action sequence.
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
        // Verify the final state.
        assertEquals(expected, rollingPolicy.isStarted(), () -> String.format("After actions %s (configurePattern=%s) expected isStarted=%s", actions, configurePattern, expected));
    }

    /**
     * Starts the rolling policy. The policy can only be started when a
     * {@code fileNamePattern} has been supplied; otherwise an error is logged
     * and the {@code started} flag remains {@code false}.
     */
    @Override
    public void start() {
        if (fileNamePattern == null) {
            // The real Logback library logs an error; we keep the same contract.
            addError("FileNamePattern must be set before starting RollingPolicy");
            // Do **not** set started = true
        } else {
            started = true;
        }
    }

    /**
     * Stops the rolling policy and clears the {@code started} flag.
     */
    @Override
    public void stop() {
        started = false;
    }

    /**
     * Returns {@code true} if the policy has been successfully started.
     */
    @Override
    public boolean isStarted() {
        return started;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setParent(FileAppender<?> parent) {
        this.parent = parent;
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public FileAppender<?> getParent() {
//         return parent;
//     }
}