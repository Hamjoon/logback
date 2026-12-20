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
     * The naming and triggering policy used by this rolling policy.
     */
//     private TimeBasedFileNamingAndTriggeringPolicy<E> timeBasedFileNamingAndTriggeringPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy = new TimeBasedRollingPolicy<>();
        // Provide a minimal context so that start() can run safely.
        rollingPolicy.setContext(new ContextBase());
        // The mock is injected by MockitoExtension via the @Mock annotation.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to release any async resources
        // that might have been created lazily by the class (e.g., futures). This is defensive.
        if (rollingPolicy != null) {
            rollingPolicy.stop();
        }
        if (rollingPolicy != null) {
            rollingPolicy.stop();
        }
    }

    /**
     * Set the {@link TimeBasedFileNamingAndTriggeringPolicy}.  The policy is
     * also given the current Logback context and a back‑reference to this
     * rolling policy.
     *
     * @param policy the policy to set (may be {@code null})
     */
//     public void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy<E> policy) {
//         this.timeBasedFileNamingAndTriggeringPolicy = policy;
//         if (policy != null) {
//             policy.setContext(context);
//             policy.setTimeBasedRollingPolicy(this);
//         }
//     }

    /**
     * Return the currently configured {@link TimeBasedFileNamingAndTriggeringPolicy},
     * or {@code null} if none has been set.
     *
     * @return the naming/triggering policy or {@code null}
     */
//     public TimeBasedFileNamingAndTriggeringPolicy<E> getTimeBasedFileNamingAndTriggeringPolicy() {
//         return timeBasedFileNamingAndTriggeringPolicy;
//     }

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
        assertDoesNotThrow(() -> rollingPolicy.start(), "Calling start() without a triggering policy should not throw an exception");
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter should still return null after start() when no policy was set");
    }

    /**
     * Starts the rolling policy.  If no naming/triggering policy has been set,
     * a default one is created **only** when this policy has a parent appender.
     * This guard prevents a {@code NullPointerException} that would otherwise
     * be thrown by the default policy when it tries to access the parent.
     */
//     @Override
//     public void start() {
//         // Create a default policy only when we have a parent (i.e. an appender)
//         // – otherwise the default policy would try to dereference a null parent.
//         if (timeBasedFileNamingAndTriggeringPolicy == null && this.parent != null) {
//             DefaultTimeBasedFileNamingAndTriggeringPolicy<E> defaultPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
//             defaultPolicy.setContext(context);
//             defaultPolicy.setTimeBasedRollingPolicy(this);
//             setTimeBasedFileNamingAndTriggeringPolicy(defaultPolicy);
//         }
//         // Start the naming/triggering policy if it exists.
//         if (timeBasedFileNamingAndTriggeringPolicy != null) {
//             timeBasedFileNamingAndTriggeringPolicy.start();
//         }
//         // Finally start the base rolling policy.
//         super.start();
//     }

    /**
     * Stops the rolling policy and also stops the associated naming/triggering
     * policy if one is present.
     */
//     @Override
//     public void stop() {
//         if (timeBasedFileNamingAndTriggeringPolicy != null) {
//             timeBasedFileNamingAndTriggeringPolicy.stop();
//         }
//         super.stop();
//     }
}