package ch.qos.logback.core.rolling;

//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.FileAppender;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_Test {

    /**
     * Instance under test.
     */
    private TimeBasedRollingPolicy<Object> rollingPolicy;

    /**
     * Mocked dependent policy.
     */
    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggeringPolicy;

    /**
     * Mocked parent appender – required because {@link TimeBasedRollingPolicy#start()}
     * accesses {@code parent.rawFileProperty()}.
     */
    @Mock
    private FileAppender<Object> mockParentAppender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        rollingPolicy = new TimeBasedRollingPolicy<>();
        // Provide a minimal context so that start() can run safely.
        rollingPolicy.setContext(new ContextBase());
        // Attach a mock parent appender; stub the method that the policy
        // expects to call during start().
        when(mockParentAppender.rawFileProperty()).thenReturn("dummy.log");
        rollingPolicy.setParent(mockParentAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to release any async resources.
        if (rollingPolicy != null) {
            rollingPolicy.stop();
        }
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_returnsNullWhenNotSet() {
        TimeBasedFileNamingAndTriggeringPolicy<Object> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNull(result, "Expected null when no TimeBasedFileNamingAndTriggeringPolicy has been set");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_returnsSameInstanceThatWasSet() {
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        TimeBasedFileNamingAndTriggeringPolicy<Object> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull(result, "The getter should not return null after a policy has been set");
        assertSame(mockTriggeringPolicy, result, "The getter should return the exact instance that was set via the setter");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_returnsNullAfterSettingNull() {
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        assertNotNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Pre‑condition: the policy should be set before clearing it");
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter should return null after the policy has been cleared with a null argument");
    }

    @Test
    void getTimeBasedFileNamingAndTriggeringPolicy_returnsNullAfterStartWithoutPolicy() {
        // Some implementations of start() require a file name pattern.
        // If the method exists we set a minimal valid pattern via reflection.
        try {
            rollingPolicy.getClass().getMethod("setFileNamePattern", String.class).invoke(rollingPolicy, "log-%d{yyyy-MM-dd}.txt");
        } catch (ReflectiveOperationException ignored) {
            // If the method is absent we simply continue; the test is about the getter.
        }
        // The policy has a mock parent, so start() should no longer NPE.
        assertDoesNotThrow(() -> rollingPolicy.start(), "Calling start() without a triggering policy should not throw an exception");
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter should still return null after start() when no policy was set");
    }
}
