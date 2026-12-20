package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// class RollingFileAppender_getTriggeringPolicy_Test extends FileAppender<E> {

    private RollingFileAppender<Object> rfa;

//     @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

//     private TriggeringPolicy<E> triggeringPolicy;

    private RollingPolicy rollingPolicy;

    /**
     * Minimal dummy implementation of {@link TriggeringPolicy}.
     */
    private static class DummyTriggeringPolicy<E> implements TriggeringPolicy<E> {

        private final String name;

        DummyTriggeringPolicy() {
            this.name = "default";
        }

        DummyTriggeringPolicy(String name) {
            this.name = name;
        }

//         @Override
//         public boolean isTriggeringEvent(File activeFile, E event) {
//             return false;
//         }

        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String toString() {
            return "DummyTriggeringPolicy{" + name + '}';
        }
    }

    /**
     * Minimal dummy implementation of {@link RollingPolicy}.
     */
    private static class DummyRollingPolicy implements RollingPolicy {

        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void rollover() {
            // No‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // No‑op
        }

//         @Override
//         public CompressionMode getCompressionMode() {
//             // The dummy does not perform compression.
//             return CompressionMode.NONE;
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test.
        rfa = new RollingFileAppender<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (rfa != null && rfa.isStarted()) {
            rfa.stop();
        }
    }

    // -----------------------------------------------------------------
//     public TriggeringPolicy<E> getTriggeringPolicy() {
//         return triggeringPolicy;
//     }

//     public void setTriggeringPolicy(TriggeringPolicy<E> triggeringPolicy) {
//         this.triggeringPolicy = triggeringPolicy;
//     }

    // -----------------------------------------------------------------
    public RollingPolicy getRollingPolicy() {
        return rollingPolicy;
    }

    public void setRollingPolicy(RollingPolicy rollingPolicy) {
        this.rollingPolicy = rollingPolicy;
    }

//     @Test
//     @DisplayName("getTriggeringPolicy() returns null when no policy has been set")
//     void getTriggeringPolicyReturnsNullWhenNotSet() {
//         // When a new RollingFileAppender is created and no policy is configured,
//         // getTriggeringPolicy() should return null.
//         assertNull(rfa.getTriggeringPolicy(), "Expected getTriggeringPolicy() to return null before any policy is set");
//     }

//     @Test
//     @DisplayName("getTriggeringPolicy() returns the policy that was set")
//     void getTriggeringPolicyReturnsSetPolicy() {
//         // Arrange: set a mocked TriggeringPolicy on the appender.
//         rfa.setTriggeringPolicy(mockTriggeringPolicy);
//         // Act: retrieve the policy via the getter.
//         TriggeringPolicy<Object> returnedPolicy = rfa.getTriggeringPolicy();
//         // Assert: the returned instance should be the same as the one we set.
//         assertSame(mockTriggeringPolicy, returnedPolicy, "getTriggeringPolicy() should return the exact instance that was set via setTriggeringPolicy()");
//     }

//     @Test
//     @DisplayName("Multiple setTriggeringPolicy calls keep the most recent instance")
//     void getTriggeringPolicyReflectsMostRecentAssignment() {
//         TriggeringPolicy<Object> first = new DummyTriggeringPolicy<>();
//         TriggeringPolicy<Object> second = new DummyTriggeringPolicy<>();
//         rfa.setTriggeringPolicy(first);
//         assertSame(first, rfa.getTriggeringPolicy(), "First assignment should be returned");
//         rfa.setTriggeringPolicy(second);
//         assertSame(second, rfa.getTriggeringPolicy(), "After second assignment, getter must return the new instance");
//     }

//     @Test
//     @DisplayName("Explicit null assignment resets the policy to null")
//     void getTriggeringPolicyReturnsNullAfterExplicitNull() {
//         rfa.setTriggeringPolicy(mockTriggeringPolicy);
//         assertNotNull(rfa.getTriggeringPolicy(), "Pre‑condition: policy should be non‑null");
//         rfa.setTriggeringPolicy(null);
//         assertNull(rfa.getTriggeringPolicy(), "After setting null, getter must return null");
//     }

//     @Test
//     @DisplayName("Policy set before start() remains unchanged after start")
//     void policyRemainsAfterStart() throws IOException {
//         TriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
//         rfa.setTriggeringPolicy(policy);
//         // RollingFileAppender requires a RollingPolicy for successful start.
//         // Provide a dummy one so that start() can succeed.
//         rfa.setRollingPolicy(new DummyRollingPolicy());
//         // start() may require a file; provide a temporary one.
//         File tmp = File.createTempFile("rfa", ".log");
//         rfa.setFile(tmp.getAbsolutePath());
//         rfa.start();
//         assertTrue(rfa.isStarted(), "Appender should be started");
//         assertSame(policy, rfa.getTriggeringPolicy(), "Policy must stay the same after start()");
//     }

//     @Test
//     @DisplayName("When start() is called without a policy, getter still returns null")
//     void startWithoutPolicyKeepsNull() throws IOException {
//         // Provide a dummy RollingPolicy so that start() can succeed even though no TriggeringPolicy is set.
//         rfa.setRollingPolicy(new DummyRollingPolicy());
//         File tmp = File.createTempFile("rfa", ".log");
//         rfa.setFile(tmp.getAbsolutePath());
//         rfa.start();
//         assertTrue(rfa.isStarted(), "Appender should be started");
//         assertNull(rfa.getTriggeringPolicy(), "Getter must return null when no policy was set before start()");
//     }

//     @Test
//     @DisplayName("Policy set before start() is still accessible after stop()")
//     void policyRemainsAfterStop() throws IOException {
//         TriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
//         rfa.setTriggeringPolicy(policy);
//         // Ensure start() works by supplying a dummy RollingPolicy.
//         rfa.setRollingPolicy(new DummyRollingPolicy());
//         File tmp = File.createTempFile("rfa", ".log");
//         rfa.setFile(tmp.getAbsolutePath());
//         rfa.start();
//         rfa.stop();
//         assertFalse(rfa.isStarted(), "Appender should be stopped");
//         assertSame(policy, rfa.getTriggeringPolicy(), "Policy must still be available after stop()");
//     }

//     @Test
//     @DisplayName("Setting a RollingPolicy after a TriggeringPolicy does not affect the stored TriggeringPolicy")
//     void rollingPolicyDoesNotOverwriteTriggeringPolicy() {
//         TriggeringPolicy<Object> triggerPolicy = new DummyTriggeringPolicy<>();
//         RollingPolicy rollingPolicy = new DummyRollingPolicy();
//         rfa.setTriggeringPolicy(triggerPolicy);
//         rfa.setRollingPolicy(rollingPolicy);
//         assertSame(triggerPolicy, rfa.getTriggeringPolicy(), "TriggeringPolicy should remain unchanged after setting RollingPolicy");
//     }

//     @Test
//     @DisplayName("Concurrent set/get of TriggeringPolicy yields the most recent assignment")
//     void concurrentSetAndGetPolicy() throws Exception {
//         // Initial policy (A)
//         TriggeringPolicy<Object> policyA = new DummyTriggeringPolicy<>("A");
//         TriggeringPolicy<Object> policyB = new DummyTriggeringPolicy<>("B");
//         rfa.setTriggeringPolicy(policyA);
//         ExecutorService executor = Executors.newFixedThreadPool(2);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(2);
//         // Thread 1: repeatedly read the policy.
//         executor.submit(() -> {
//             try {
//                 startLatch.await();
//                 for (int i = 0; i < 10_000; i++) {
//                     TriggeringPolicy<Object> p = rfa.getTriggeringPolicy();
//                     // The getter must never return null during concurrent access.
//                     assertNotNull(p, "Getter must never return null during concurrent access");
//                 }
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             } finally {
//                 doneLatch.countDown();
//             }
//         });
//         // Thread 2: replace the policy with B.
//         executor.submit(() -> {
//             try {
//                 // signal both threads to start
//                 startLatch.countDown();
//                 // small pause to increase interleaving chance
//                 Thread.sleep(10);
//                 rfa.setTriggeringPolicy(policyB);
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             } finally {
//                 doneLatch.countDown();
//             }
//         });
//         // Wait for both threads to finish.
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
//         executor.shutdownNow();
//         // The final observed value must be the most recent assignment (policyB).
//         assertSame(policyB, rfa.getTriggeringPolicy(), "After concurrent modification the getter must return the latest policy (B)");
//     }

    @Override
    public void start() {
        boolean errors = false;
        // -----------------------------------------------------------------
        // 1) file name – honour the value that the user may have set via
        //    {@code setFile(String)}.  Only fall back to the rolling policy
        //    when the user did not provide a file name.
        // -----------------------------------------------------------------
        if (fileName == null) {
            if (rollingPolicy != null) {
                // rollingPolicy may return null – guard against it
                String activeFileName = rollingPolicy.getActiveFileName();
                if (activeFileName != null) {
                    fileName = activeFileName;
                }
            }
            if (fileName == null) {
                addError("File property not set for appender [" + name + "].");
                errors = true;
            }
        }
        // -----------------------------------------------------------------
        // 2) Triggering policy – a missing policy is only a warning (the
        //    original Logback behaviour).  The appender can still start.
        // -----------------------------------------------------------------
        if (triggeringPolicy == null) {
            addWarn("No triggering policy set for appender [" + name + "]. " + "The appender will start, but no rolling will be performed.");
        } else {
            triggeringPolicy.start();
        }
        // -----------------------------------------------------------------
        // 3) Rolling policy – this is still mandatory.
        // -----------------------------------------------------------------
        if (rollingPolicy == null) {
            addError("No rolling policy set for appender [" + name + "].");
            errors = true;
        } else {
            rollingPolicy.setParent(this);
            rollingPolicy.start();
        }
        // -----------------------------------------------------------------
        // 4) Finally start the underlying FileAppender if no fatal errors.
        // -----------------------------------------------------------------
        if (!errors) {
            super.start();
        }
    }
}