package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_getTriggeringPolicy_Test {

    private RollingFileAppender<Object> appender;

    private Context context;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicyA;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicyB;

    @Mock
    private RollingPolicy mockRollingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid cross‑test interference.
        context = new ContextBase();
        appender = new RollingFileAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up any internal resources.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("getTriggeringPolicy returns null when no policy has been set")
    void returnsNullWhenNotSet() {
        // Given: a newly created RollingFileAppender with no triggering policy configured.
        // When:
        TriggeringPolicy<Object> result = appender.getTriggeringPolicy();
        // Then:
        assertNull(result, "Expected getTriggeringPolicy() to return null when no policy is set");
    }

    @Test
    @DisplayName("getTriggeringPolicy returns the policy that was set via setTriggeringPolicy")
    void returnsPolicyAfterSet() {
        // Given:
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        // When:
        TriggeringPolicy<Object> result = appender.getTriggeringPolicy();
        // Then:
        assertSame(mockTriggeringPolicy, result, "Expected getTriggeringPolicy() to return the same instance that was set");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("setTriggeringPolicy(null) clears the stored policy")
    void resetPolicyToNull() {
        // Given a policy is set first
        appender.setTriggeringPolicy(mockTriggeringPolicyA);
        // When we clear it
        appender.setTriggeringPolicy(null);
        // Then
        assertNull(appender.getTriggeringPolicy(), "Expected getTriggeringPolicy() to return null after clearing the policy");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("triggering policy survives start() and stop() calls")
    void policyRemainsAfterLifecycle() throws IOException {
        // Prepare a temporary file so that start() does not fail due to missing file.
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();
        appender.setFile(tempFile.getAbsolutePath());
        appender.setTriggeringPolicy(mockTriggeringPolicyA);
        // When
        // may initialise internal structures
        appender.start();
        appender.stop();
        // Then
        assertSame(mockTriggeringPolicyA, appender.getTriggeringPolicy(), "Policy should survive start/stop lifecycle");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("subsequent setTriggeringPolicy replaces the previous one")
    void replaceExistingPolicy() {
        // Given first policy
        appender.setTriggeringPolicy(mockTriggeringPolicyA);
        // When second policy is set
        appender.setTriggeringPolicy(mockTriggeringPolicyB);
        // Then
        assertSame(mockTriggeringPolicyB, appender.getTriggeringPolicy(), "The later policy should replace the earlier one");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("changing rolling policy does not affect the triggering policy")
    void policyUnaffectedByRollingPolicyChange() {
        // Given a triggering policy
        appender.setTriggeringPolicy(mockTriggeringPolicyA);
        // When a rolling policy is set
        appender.setRollingPolicy(mockRollingPolicy);
        // Then the triggering policy is unchanged
        assertSame(mockTriggeringPolicyA, appender.getTriggeringPolicy(), "Rolling policy change must not alter the triggering policy");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("triggering policy remains after rollover()")
    void policyPersistsAfterRollover() {
        // Set both policies to avoid NPE inside rollover()
        appender.setTriggeringPolicy(mockTriggeringPolicyA);
        appender.setRollingPolicy(mockRollingPolicy);
        // When
        appender.rollover();
        // Then
        assertSame(mockTriggeringPolicyA, appender.getTriggeringPolicy(), "Rollover must not clear or replace the triggering policy");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("triggering policy is unchanged after incrementByteCount")
    void policyPersistsAfterByteCountUpdate() {
        // Given
        appender.setTriggeringPolicy(mockTriggeringPolicyA);
        // When
        appender.incrementByteCount(12_345L);
        // Then
        assertSame(mockTriggeringPolicyA, appender.getTriggeringPolicy(), "Byte‑count update must not affect the triggering policy");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("concurrent getTriggeringPolicy while another thread sets the policy")
    void concurrentGetWhileSettingPolicy() throws Exception {
        // Use a latch to ensure the setter thread runs after the getter loop has started.
        CountDownLatch setterReady = new CountDownLatch(1);
        CountDownLatch setterDone = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        // Setter task
        executor.submit(() -> {
            try {
                // Signal that we are about to set the policy
                setterReady.countDown();
                // Small pause to increase the chance of overlap
                Thread.sleep(50);
                appender.setTriggeringPolicy(mockTriggeringPolicyA);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                setterDone.countDown();
            }
        });
        // Wait until setter thread is ready
        setterReady.await();
        // Getter loop – run for a short period while the other thread sets the policy
        for (int i = 0; i < 100; i++) {
            TriggeringPolicy<Object> tp = appender.getTriggeringPolicy();
            // The getter must never throw NPE or return a corrupted reference.
            // It may return null before the setter runs, which is acceptable.
            // No assertion inside the loop – we only care about absence of exceptions.
        }
        // Ensure setter finished
        setterDone.await();
        executor.shutdownNow();
        // After the setter has run, the policy must be the newly set instance.
        assertSame(mockTriggeringPolicyA, appender.getTriggeringPolicy(), "After concurrent set, getTriggeringPolicy should return the final policy");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("getTriggeringPolicy stays null after start/stop when never set")
    void policyRemainsNullAfterStartStopWithoutSet() throws IOException {
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        appender.stop();
        assertNull(appender.getTriggeringPolicy(), "Policy should remain null when never set, even after start/stop");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("explicit null set followed by start() leaves policy null")
    void policyClearedAfterExplicitNullSetFollowedByStart() throws IOException {
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();
        appender.setFile(tempFile.getAbsolutePath());
        appender.setTriggeringPolicy(mockTriggeringPolicyA);
        // Explicitly clear
        appender.setTriggeringPolicy(null);
        // Start the appender – it should not resurrect the cleared policy
        appender.start();
        assertNull(appender.getTriggeringPolicy(), "Policy must stay null after being cleared and then starting the appender");
    }
}
