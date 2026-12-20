package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import java.io.File;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_setRollingPolicy_Test {

    private RollingFileAppender<Object> appender;

    /**
     * Minimal {@link TriggeringPolicy} implementation – all methods are no‑ops.
     */
//     private static class DummyTriggeringPolicy implements TriggeringPolicy<Object> {

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

//         @Override
//         public void setContext(Context context) {
//         }

//         @Override
//         public Context getContext() {
//             return null;
//         }

//         @Override
//         public void addInfo(String msg) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex) {
//         }

//         @Override
//         public void addWarn(String msg) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex) {
//         }

//         @Override
//         public void addError(String msg) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex) {
//         }
    }

    /**
     * Minimal {@link RollingPolicy} implementation – all methods are no‑ops.
     */
    private static class DummyRollingPolicy implements RollingPolicy {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void rollover() {
        }

        @Override
        public void setParent(FileAppender<?> parent) {
        }

//         @Override
//         public FileAppender<?> getParent() {
//             return null;
//         }

//         @Override
//         public void setContext(Context context) {
//         }

//         @Override
//         public Context getContext() {
//             return null;
//         }

        @Override
        public CompressionMode getCompressionMode() {
            // No compression for the dummy implementation
            return CompressionMode.NONE;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

//         @Override
//         public void addInfo(String msg) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex) {
//         }

//         @Override
//         public void addWarn(String msg) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex) {
//         }

//         @Override
//         public void addError(String msg) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex) {
//         }
    }

    /**
     * Dummy class that implements both {@link RollingPolicy} and {@link TriggeringPolicy}.
     */
    private static class DummyCombinedPolicy extends DummyRollingPolicy implements TriggeringPolicy<Object> {

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh appender for each test case
        appender = new RollingFileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Verify that when a {@link RollingPolicy} also implements {@link TriggeringPolicy},
     * {@code setRollingPolicy} stores the same instance as the triggering policy.
     */
    @Test
    void setRollingPolicy_assignsBothRollingAndTriggeringPolicy_whenPolicyImplementsTriggeringPolicy() {
        // Create a mock that implements both RollingPolicy and TriggeringPolicy
        RollingPolicy rollingPolicyMock = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        // Act
        appender.setRollingPolicy(rollingPolicyMock);
        // Assert
        assertSame(rollingPolicyMock, appender.getRollingPolicy(), "RollingPolicy should be stored unchanged");
        // The triggering policy should be the same instance, cast to the proper type
        assertSame(rollingPolicyMock, appender.getTriggeringPolicy(), "TriggeringPolicy should be set to the same instance when the policy implements it");
    }

    /**
     * Verify that when a {@link RollingPolicy} does NOT implement {@link TriggeringPolicy},
     * only the rolling policy field is populated.
     */
    @Test
    void setRollingPolicy_assignsOnlyRollingPolicy_whenPolicyDoesNotImplementTriggeringPolicy() {
        // Mock a plain RollingPolicy (no extra interfaces)
        RollingPolicy rollingPolicyMock = mock(RollingPolicy.class);
        // Act
        appender.setRollingPolicy(rollingPolicyMock);
        // Assert
        assertSame(rollingPolicyMock, appender.getRollingPolicy(), "RollingPolicy should be stored unchanged");
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should remain null when the policy does not implement it");
    }

    /**
     * Verify that a second call to {@code setRollingPolicy} replaces the previously
     * stored policies with the new ones.
     */
    @Test
    void setRollingPolicy_replacesPreviousPolicies() {
        // First policy implements TriggeringPolicy
        RollingPolicy firstPolicy = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        // Second policy does NOT implement TriggeringPolicy
        RollingPolicy secondPolicy = mock(RollingPolicy.class);
        // First assignment
        appender.setRollingPolicy(firstPolicy);
        assertSame(firstPolicy, appender.getRollingPolicy());
        assertSame(firstPolicy, appender.getTriggeringPolicy());
        // Second assignment
        appender.setRollingPolicy(secondPolicy);
        assertSame(secondPolicy, appender.getRollingPolicy(), "RollingPolicy should be replaced by the second instance");
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should be cleared because the second policy does not implement it");
    }

    /**
     * When a freshly created {@link RollingFileAppender} receives a {@code null}
     * policy, both {@code rollingPolicy} and {@code triggeringPolicy} fields
     * should become {@code null}.
     */
    @Test
    void testSetRollingPolicyWithNullOnFreshAppender() {
        // Act: set null policy on a brand‑new appender
        appender.setRollingPolicy(null);
        // Assert: both fields are null
        assertNull(appender.getRollingPolicy(), "RollingPolicy should be null after setting null on a fresh appender");
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should be null after setting null on a fresh appender");
    }

    /**
     * If a triggering policy was previously set via {@code setTriggeringPolicy},
     * calling {@code setRollingPolicy(null)} must NOT clear that triggering policy.
     */
    @Test
    void testSetRollingPolicyWithNullWhenTriggeringPolicyAlreadySet() {
        // Arrange: set a triggering policy directly
        DummyTriggeringPolicy dummyTrigger = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(dummyTrigger);
        assertSame(dummyTrigger, appender.getTriggeringPolicy(), "Pre‑condition: triggering policy must be set");
        // Act: call setRollingPolicy with null
        appender.setRollingPolicy(null);
        // Assert: rollingPolicy becomes null but triggeringPolicy stays unchanged
        assertNull(appender.getRollingPolicy(), "RollingPolicy should be null after setting null");
        assertSame(dummyTrigger, appender.getTriggeringPolicy(), "TriggeringPolicy must remain the previously set instance");
    }

    /**
     * A {@link RollingPolicy} that does NOT implement {@link TriggeringPolicy}
     * should be stored in {@code rollingPolicy}, while {@code triggeringPolicy}
     * remains unchanged (null).
     */
    @Test
    void testSetRollingPolicyWithRollingOnlyImplementation() {
        DummyRollingPolicy rollingOnly = new DummyRollingPolicy();
        appender.setRollingPolicy(rollingOnly);
        assertSame(rollingOnly, appender.getRollingPolicy(), "RollingPolicy should reference the supplied rolling‑only instance");
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should stay null when the supplied policy does not implement it");
    }

    /**
     * When the supplied policy implements both {@link RollingPolicy} and
     * {@link TriggeringPolicy}, {@code setRollingPolicy} must assign it to both
     * fields.
     */
    @Test
    void testSetRollingPolicyWithCombinedImplementation() {
        DummyCombinedPolicy combined = new DummyCombinedPolicy();
        appender.setRollingPolicy(combined);
        assertSame(combined, appender.getRollingPolicy(), "RollingPolicy should reference the combined policy instance");
        assertSame(combined, appender.getTriggeringPolicy(), "TriggeringPolicy should reference the same combined policy instance");
    }

    /**
     * Calling {@code setRollingPolicy} a second time should replace the previous
     * {@code rollingPolicy} and, if the new policy implements {@link TriggeringPolicy},
     * also replace the {@code triggeringPolicy}.
     */
    @Test
    void testSetRollingPolicyOverridesPreviousPolicy() {
        // First assign a rolling‑only policy
        DummyRollingPolicy first = new DummyRollingPolicy();
        appender.setRollingPolicy(first);
        assertSame(first, appender.getRollingPolicy());
        assertNull(appender.getTriggeringPolicy());
        // Second assign a combined policy
        DummyCombinedPolicy second = new DummyCombinedPolicy();
        appender.setRollingPolicy(second);
        // Verify replacement
        assertSame(second, appender.getRollingPolicy(), "RollingPolicy should be replaced by the second instance");
        assertSame(second, appender.getTriggeringPolicy(), "TriggeringPolicy should be replaced and point to the combined policy");
    }

    /**
     * Even though {@code setRollingPolicy} does not use explicit synchronization,
     * invoking it concurrently should not throw exceptions or corrupt the internal state.
     * The test spawns multiple threads that call {@code setRollingPolicy} with the same
     * combined policy and asserts that after all threads finish the fields reference
     * the same object.
     */
    @Test
    void testSetRollingPolicyThreadSafety() throws Exception {
        final int THREAD_COUNT = 20;
        DummyCombinedPolicy sharedPolicy = new DummyCombinedPolicy();
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                try {
                    startLatch.await();
                    appender.setRollingPolicy(sharedPolicy);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        startLatch.countDown();
        for (Future<?> f : futures) {
            // re‑throw any exception
            f.get();
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor should terminate");
        assertSame(sharedPolicy, appender.getRollingPolicy(), "RollingPolicy should reference the shared combined policy after concurrent updates");
        assertSame(sharedPolicy, appender.getTriggeringPolicy(), "TriggeringPolicy should reference the shared combined policy after concurrent updates");
    }
}