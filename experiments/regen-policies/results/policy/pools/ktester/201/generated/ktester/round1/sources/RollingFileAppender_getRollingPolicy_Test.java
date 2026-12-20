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
import java.nio.file.Files;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_getRollingPolicy_Test {

    private RollingFileAppender<Object> appender;

    private Context context = new ContextBase();

    @Mock
    private RollingPolicy mockPolicy;

    /**
     * A minimal custom {@link RollingPolicy} that overrides {@code equals}
     * but not {@code hashCode}.  It also provides the required
     * {@code getActiveFileName()} implementation.
     */
    static class ExoticEqualsPolicy implements RollingPolicy {

        private final String id;

        // required by RollingPolicy
        private FileAppender<?> parent;

        ExoticEqualsPolicy(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ExoticEqualsPolicy))
                return false;
            return id.equals(((ExoticEqualsPolicy) o).id);
        }

        // hashCode deliberately not overridden
        // ---- Boiler‑plate required by the RollingPolicy interface ----
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

//         @Override
//         public void setContext(Context context) {
//         }

//         @Override
//         public Context getContext() {
//             return null;
//         }

        @Override
        public void setParent(FileAppender<?> parent) {
            this.parent = parent;
        }

//         @Override
//         public FileAppender<?> getParent() {
//             return parent;
//         }

        @Override
        public void rollover() throws RolloverFailure {
        }

        // RollingPolicy also defines getCompressionMode()
        // This method is *not* part of the RollingPolicy interface in the
        // version used for the test, so we omit the @Override annotation.
        public CompressionMode getCompressionMode() {
            // No compression for this test policy
            return CompressionMode.NONE;
        }

        // Required by RollingPolicy
        @Override
        public String getActiveFileName() {
            return null;
        }

        // These methods are not part of RollingPolicy but are kept for completeness.
        public void setName(String name) {
        }

        public String getName() {
            return null;
        }
    }

    /**
     * A custom {@link RollingPolicy} whose {@code start()} throws an unchecked
     * exception.  The appender's getter must not trigger {@code start()}, therefore
     * no exception should be thrown.
     */
    static class ExceptionThrowingPolicy implements RollingPolicy {

        // required by RollingPolicy
        private FileAppender<?> parent;

        @Override
        public void start() {
            throw new RuntimeException("Start failed");
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

//         @Override
//         public void setContext(Context context) {
//         }

//         @Override
//         public Context getContext() {
//             return null;
//         }

        @Override
        public void setParent(FileAppender<?> parent) {
            this.parent = parent;
        }

//         @Override
//         public FileAppender<?> getParent() {
//             return parent;
//         }

        @Override
        public void rollover() throws RolloverFailure {
        }

        // Required by RollingPolicy – not part of the interface in this version,
        // so we keep it without @Override.
        public CompressionMode getCompressionMode() {
            return CompressionMode.NONE;
        }

        // Required by RollingPolicy
        @Override
        public String getActiveFileName() {
            return null;
        }

        // These methods are not part of RollingPolicy; they are kept without @Override.
        public void setName(String name) {
        }

        public String getName() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new RollingFileAppender<>();
        // The appender needs a context for proper operation of setRollingPolicy,
        // even though the method under test does not use it directly.
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any file handles.
        appender.stop();
    }

    @Test
    @DisplayName("getRollingPolicy() should return null when no policy has been set")
    void getRollingPolicyReturnsNullWhenNotSet() {
        assertNull(appender.getRollingPolicy(), "Expected getRollingPolicy() to return null before a policy is assigned");
    }

    @Test
    @DisplayName("getRollingPolicy() should return the policy that was set via setRollingPolicy")
    void getRollingPolicyReturnsSetPolicy() {
        // When a RollingPolicy is set, the appender should store and return the same instance.
        appender.setRollingPolicy(mockPolicy);
        assertSame(mockPolicy, appender.getRollingPolicy(), "Expected getRollingPolicy() to return the exact instance supplied to setRollingPolicy()");
    }

    @Test
    @DisplayName("getRollingPolicy() should return null after setRollingPolicy(null)")
    void getRollingPolicyReturnsNullAfterClearing() {
        appender.setRollingPolicy(mockPolicy);
        assertNotNull(appender.getRollingPolicy(), "Pre‑condition failed: policy should be set");
        appender.setRollingPolicy(null);
        assertNull(appender.getRollingPolicy(), "Expected getRollingPolicy() to return null after clearing the policy");
    }

    @Test
    @DisplayName("Latest setRollingPolicy overrides previous one")
    void getRollingPolicyAfterMultipleSets() {
        RollingPolicy first = mock(RollingPolicy.class);
        RollingPolicy second = mock(RollingPolicy.class);
        appender.setRollingPolicy(first);
        assertSame(first, appender.getRollingPolicy(), "First policy should be returned");
        appender.setRollingPolicy(second);
        assertSame(second, appender.getRollingPolicy(), "Second policy should overwrite the first one");
    }

    @Test
    @DisplayName("Transition from non‑null to null after clearing")
    void getRollingPolicyTransitionNonNullToNull() {
        RollingPolicy policy = mock(RollingPolicy.class);
        appender.setRollingPolicy(policy);
        assertNotNull(appender.getRollingPolicy(), "Policy should be set");
        appender.setRollingPolicy(null);
        assertNull(appender.getRollingPolicy(), "After clearing, getter must return null");
    }

    @Test
    @DisplayName("Policy reference survives stop()")
    void getRollingPolicyAfterStop() throws IOException {
        RollingPolicy policy = mock(RollingPolicy.class);
        appender.setRollingPolicy(policy);
        // Minimal file setup so that start() does not fail
        File tempFile = Files.createTempFile("rolling", ".log").toFile();
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        appender.stop();
        assertSame(policy, appender.getRollingPolicy(), "Stopping the appender must not clear the rolling policy");
    }

    @Test
    @DisplayName("Policy reference survives stop() and subsequent start()")
    void getRollingPolicyAfterStopAndRestart() throws IOException {
        RollingPolicy policy = mock(RollingPolicy.class);
        appender.setRollingPolicy(policy);
        File tempFile = Files.createTempFile("rolling", ".log").toFile();
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        appender.stop();
        // Restart without resetting the policy
        appender.start();
        assertSame(policy, appender.getRollingPolicy(), "Policy should remain the same after stop/start cycle");
    }

    @Test
    @DisplayName("Rollover does not replace the stored RollingPolicy")
    void getRollingPolicyAfterRollover() {
        RollingPolicy policy = mock(RollingPolicy.class);
        // Stub the rollover method to avoid side effects
        doNothing().when(policy).rollover();
        appender.setRollingPolicy(policy);
        // first rollover
        appender.rollover();
        assertSame(policy, appender.getRollingPolicy(), "Policy must stay unchanged after first rollover");
        // second rollover
        appender.rollover();
        assertSame(policy, appender.getRollingPolicy(), "Policy must stay unchanged after subsequent rollovers");
    }

    @Test
    @DisplayName("Concurrent getRollingPolicy() calls see a consistent reference")
    void getRollingPolicyThreadSafety() throws InterruptedException, ExecutionException {
        RollingPolicy policy = mock(RollingPolicy.class);
        appender.setRollingPolicy(policy);
        int readerThreads = 4;
        int readsPerThread = 10_000;
        ExecutorService executor = Executors.newFixedThreadPool(readerThreads + 1);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>(null);
        // Reader task – repeatedly calls getRollingPolicy()
        Runnable reader = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < readsPerThread; i++) {
                    RollingPolicy p = appender.getRollingPolicy();
                    // All reads must be either the policy or null (if cleared later)
                    if (p != null && p != policy) {
                        throw new AssertionError("Unexpected RollingPolicy instance observed");
                    }
                }
            } catch (Throwable t) {
                error.set(t);
            }
        };
        // Writer task – after a short delay clears the policy
        Runnable writer = () -> {
            try {
                startLatch.await();
                // Give readers a head‑start
                Thread.sleep(10);
                appender.setRollingPolicy(null);
            } catch (Throwable t) {
                error.set(t);
            }
        };
        // Submit tasks
        for (int i = 0; i < readerThreads; i++) {
            executor.submit(reader);
        }
        Future<?> writerFuture = executor.submit(writer);
        // start all threads
        startLatch.countDown();
        // Wait for completion
        writerFuture.get();
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // Verify no unexpected exception was captured
        if (error.get() != null) {
            fail("Thread‑safety test failed with exception: " + error.get());
        }
        // Final state must be null after writer cleared it
        assertNull(appender.getRollingPolicy(), "After writer cleared the policy, getter must return null");
    }

    @Test
    @DisplayName("Custom policy with exotic equals is returned by reference")
    void getRollingPolicyWithCustomExoticEqualsPolicy() {
        ExoticEqualsPolicy custom = new ExoticEqualsPolicy("myPolicy");
        appender.setRollingPolicy(custom);
        assertSame(custom, appender.getRollingPolicy(), "Getter must return the exact instance, not a copy, even for exotic equals implementations");
    }

    @Test
    @DisplayName("Getter tolerates a policy whose start() throws an exception")
    void getRollingPolicyWithExceptionThrowingPolicy() {
        ExceptionThrowingPolicy badPolicy = new ExceptionThrowingPolicy();
        // setRollingPolicy does not invoke start(), so no exception should be observed here
        appender.setRollingPolicy(badPolicy);
        assertSame(badPolicy, appender.getRollingPolicy(), "Getter must simply return the reference without invoking start()");
    }
}