package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_Test {

    // System under test
    private TimeBasedRollingPolicy<String> rollingPolicy;

    // Mocked dependency
    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<String> mockNamingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        rollingPolicy = new TimeBasedRollingPolicy<>();
        // Use a spy so that we can stub start()/stop() without invoking the real implementation
        rollingPolicy = spy(new TimeBasedRollingPolicy<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test if it was started
        // (not required for the getter test but good practice)
        rollingPolicy.stop();
        // Ensure the policy is stopped – the spy's stop() does nothing (stubbed below if needed)
        rollingPolicy.stop();
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_returnsNullWhenNotSet() {
        // GIVEN – a freshly created TimeBasedRollingPolicy (no naming policy set)
        // WHEN
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        // THEN
        assertNull(result, "Expected getter to return null when no policy has been set");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_returnsPolicyAfterSet() {
        // GIVEN – a TimeBasedRollingPolicy with a mocked naming policy injected
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        // WHEN
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        // THEN
        assertNotNull(result, "Getter should not return null after a policy has been set");
        assertSame(mockNamingPolicy, result, "Getter should return the exact instance that was set");
    }

    /**
     * Helper that creates a plain mock of {@link TimeBasedFileNamingAndTriggeringPolicy}.
     * Using a mock instead of a concrete implementation keeps the test lightweight.
     */
    @SuppressWarnings("unchecked")
    private TimeBasedFileNamingAndTriggeringPolicy<String> createDummyPolicy() {
        return mock(TimeBasedFileNamingAndTriggeringPolicy.class);
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_returnsMockInstanceWhenMockIsSet() {
        // GIVEN – a Mockito mock is injected
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        // WHEN
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        // THEN
        assertSame(mockNamingPolicy, result, "Getter should return the mock instance that was set");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_returnsNullAfterSettingNull() {
        // GIVEN – a policy is first set, then cleared
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(createDummyPolicy());
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        // WHEN
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        // THEN
        assertNull(result, "Setting null must clear the internal reference");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_returnsMostRecentPolicyWhenSetMultipleTimes() {
        // GIVEN – two different policies are set sequentially
        TimeBasedFileNamingAndTriggeringPolicy<String> first = createDummyPolicy();
        TimeBasedFileNamingAndTriggeringPolicy<String> second = createDummyPolicy();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(first);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(second);
        // WHEN
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        // THEN
        assertSame(second, result, "Getter should return the most recently set policy");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_consistentAcrossRepeatedCalls() {
        // GIVEN
        TimeBasedFileNamingAndTriggeringPolicy<String> dummy = createDummyPolicy();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(dummy);
        // WHEN / THEN – call the getter several times and verify the same reference is returned
        for (int i = 0; i < 5; i++) {
            TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
            assertSame(dummy, result, "Repeated getter calls must return the identical object reference");
        }
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_unchangedAfterStart() {
        // GIVEN – a policy is set and the rolling policy is started
        TimeBasedFileNamingAndTriggeringPolicy<String> dummy = createDummyPolicy();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(dummy);
        // Stub out the potentially complex start() implementation
        doNothing().when(rollingPolicy).start();
        // invoke the stubbed start
        rollingPolicy.start();
        // WHEN
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        // THEN
        assertSame(dummy, result, "Getter must still return the original policy after start()");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_unchangedAfterStop() {
        // GIVEN – a policy is set and the rolling policy is stopped
        TimeBasedFileNamingAndTriggeringPolicy<String> dummy = createDummyPolicy();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(dummy);
        // Stub out stop() to avoid side‑effects
        doNothing().when(rollingPolicy).stop();
        // invoke the stubbed stop
        rollingPolicy.stop();
        // WHEN
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        // THEN
        assertSame(dummy, result, "Getter must still return the original policy after stop()");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_setAfterStart() {
        // GIVEN – the rolling policy is started before a naming policy is set
        doNothing().when(rollingPolicy).start();
        rollingPolicy.start();
        TimeBasedFileNamingAndTriggeringPolicy<String> dummy = createDummyPolicy();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(dummy);
        // WHEN
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        // THEN
        assertSame(dummy, result, "Getter must return the newly set policy even if start() was called earlier");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_setAfterStop() {
        // GIVEN – a policy is set, the rolling policy is stopped, then a new policy is set
        TimeBasedFileNamingAndTriggeringPolicy<String> first = createDummyPolicy();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(first);
        doNothing().when(rollingPolicy).stop();
        rollingPolicy.stop();
        TimeBasedFileNamingAndTriggeringPolicy<String> second = createDummyPolicy();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(second);
        // WHEN
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        // THEN
        assertSame(second, result, "Getter must reflect the most recent policy after a stop() call");
    }
}