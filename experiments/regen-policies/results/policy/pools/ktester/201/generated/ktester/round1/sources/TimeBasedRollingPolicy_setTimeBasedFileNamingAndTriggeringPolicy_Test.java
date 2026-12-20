package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_Test {

    /**
     * Instance of the class under test.
     */
    private TimeBasedRollingPolicy<Object> rollingPolicy;

    /**
     * Mocked dependency that will be injected via the setter.
     */
    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggeringPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        rollingPolicy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helpful for long test suites.
        rollingPolicy = null;
    }

    @Test
    void setTimeBasedFileNamingAndTriggeringPolicy_assignsPolicyCorrectly() {
        // GIVEN – a fresh TimeBasedRollingPolicy and a mocked triggering policy
        assertNotNull(rollingPolicy, "RollingPolicy should have been created in @BeforeEach");
        assertNotNull(mockTriggeringPolicy, "Mockito should have injected the mock");
        // WHEN – the setter is invoked with a non‑null policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        // THEN – the internal field should reference the same instance that was passed in
        TimeBasedFileNamingAndTriggeringPolicy<Object> retrieved = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertSame(mockTriggeringPolicy, retrieved, "The TimeBasedFileNamingAndTriggeringPolicy stored in the rolling policy must be the same instance that was set");
    }

    /**
     * Ensure that passing {@code null} does not throw and results in the internal
     * field being cleared (set to {@code null}).
     */
    @Test
    void setTimeBasedFileNamingAndTriggeringPolicy_allowsNull() {
        // GIVEN – a rolling policy that already holds a non‑null policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        assertNotNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Pre‑condition: policy should be set before clearing it");
        // WHEN – the setter is invoked with {@code null}
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        // THEN – the internal reference must be cleared
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Setting a null TimeBasedFileNamingAndTriggeringPolicy should result in a null field");
    }
}
