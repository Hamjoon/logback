package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_Test {

    private TimeBasedRollingPolicy<Object> rollingPolicy;

    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggeringPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        rollingPolicy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects.
        if (rollingPolicy != null) {
            rollingPolicy.stop();
        }
    }

    @Test
    void setTimeBasedFileNamingAndTriggeringPolicy_assignsPolicy() {
        // GIVEN: a mock TimeBasedFileNamingAndTriggeringPolicy (provided by @Mock)
        // WHEN: the policy is set on the rolling policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        // THEN: the getter should return the same instance
        assertSame(mockTriggeringPolicy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "The TimeBasedFileNamingAndTriggeringPolicy should be stored and returned unchanged.");
    }

    @Test
    void setTimeBasedFileNamingAndTriggeringPolicy_allowsNull() {
        // GIVEN: the rolling policy already has a non‑null policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        assertNotNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy());
        // WHEN: we set the policy to null
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        // THEN: the getter should now return null
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Setting a null TimeBasedFileNamingAndTriggeringPolicy should result in a null getter value.");
    }

    @Test
    void setTimeBasedFileNamingAndTriggeringPolicy_overwritesExistingPolicy() {
        // GIVEN: two distinct mock policies
        TimeBasedFileNamingAndTriggeringPolicy<Object> firstPolicy = mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        TimeBasedFileNamingAndTriggeringPolicy<Object> secondPolicy = mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        // First assignment
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(firstPolicy);
        assertSame(firstPolicy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Initial assignment should store the first policy instance.");
        // WHEN: the policy is overwritten with a different instance
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(secondPolicy);
        // THEN: the getter must return the new instance, not the previous one
        assertSame(secondPolicy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "The TimeBasedFileNamingAndTriggeringPolicy should be overwritten with the new instance.");
    }
}
