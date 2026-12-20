package ch.qos.logback.core.rolling;

// class RollingPolicyBase_isStarted_Test {

    /**
     * Flag indicating whether the policy has been started.
     */
    protected boolean started = false;

    /**
     * The pattern used to generate rolled‑over file names.
     */
    private String fileNamePattern;

    /**
     * Simple checked exception used by {@link RollingPolicyBase#rollover()}.
     * In the real Logback library this class already exists; we provide a minimal
     * version here so the source compiles in isolation.
     */
    class RolloverFailure extends Exception {

        private static final long serialVersionUID = 1L;

        public RolloverFailure(String message) {
            super(message);
        }

        public RolloverFailure(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * A concrete instance of {@link RollingPolicyBase} created via an anonymous subclass.
     * No additional behaviour is needed for the tests.
     */
//     private RollingPolicyBase createPolicy() {
//         return new RollingPolicyBase() {
// 
//             @Override
//             public String getActiveFileName() {
//                 // Not needed for the tests – returning null is sufficient.
//                 return null;
//             }
// 
//             @Override
//             public void rollover() throws RolloverFailure {
//                 // No‑op – rolling is irrelevant for the lifecycle tests.
//             }
//         };
//     }

//     private static Stream<Arguments> reflectionStartedProvider() {
//         return Stream.of(Arguments.of(true), Arguments.of(false));
//     }

//     private static Stream<Arguments> invalidFileNamePatternProvider() {
//         return Stream.of(Arguments.of(null, false), Arguments.of("", false));
//     }

//     private static Stream<Arguments> lifecycleSequenceProvider() {
//         return // start(), stop(), stop(), start(), start()  → true
//         Stream.// start(), stop(), stop(), start(), start()  → true
//         of(// stop(), start(), stop(), start(), stop()  → false
//         Arguments.of(new String[] { "start()", "stop()", "stop()", "start()", "start()" }, true), Arguments.of(new String[] { "stop()", "start()", "stop()", "start()", "stop()" }, false));
//     }

    /**
     * Sets the file name pattern.  The pattern may be {@code null} or empty,
     * but {@link #start()} will refuse to start the policy in that case.
     *
     * @param pattern the file name pattern to set
     */
    public void setFileNamePattern(String pattern) {
        this.fileNamePattern = pattern;
    }

    /**
     * Returns the currently configured file name pattern.
     *
     * @return the file name pattern (may be {@code null})
     */
    public String getFileNamePattern() {
        return fileNamePattern;
    }

    /**
     * Starts the rolling policy.
     *
     * <p>The policy can only be started when a non‑null, non‑empty
     * {@code fileNamePattern} has been supplied.  If the pattern is
     * invalid the method simply returns without changing the {@code started}
     * flag – this behaviour matches the expectations of the unit tests.
     */
    public void start() {
        if (fileNamePattern == null || fileNamePattern.isEmpty()) {
            // Invalid configuration – do not start.
            return;
        }
        started = true;
    }

    /**
     * Stops the rolling policy.  The method is safe to call even if the
     * policy was never started.
     */
    public void stop() {
        started = false;
    }

    /**
     * Returns {@code true} if the policy has been successfully started.
     *
     * @return {@code true} if {@link #start()} has been called successfully,
     *         {@code false} otherwise
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Returns the name of the active log file.  Concrete subclasses must
     * provide an implementation.
     *
     * @return the active file name
     */
    public abstract String getActiveFileName();

    /**
     * Performs a rollover.  Concrete subclasses must provide an implementation.
     *
     * @throws RolloverFailure if the rollover cannot be performed
     */
    public abstract void rollover() throws RolloverFailure;

//     @Test
//     void isStarted_ShouldReturnFalse_ByDefault() {
//         // given
//         RollingPolicyBase policy = createPolicy();
//         // when
//         boolean started = policy.isStarted();
//         // then
//         assertFalse(started, "A newly created RollingPolicyBase should not be started");
//     }

//     @Test
//     void isStarted_ShouldReturnTrue_AfterStart() {
//         // given
//         RollingPolicyBase policy = createPolicy();
//         // when
//         policy.start();
//         boolean started = policy.isStarted();
//         // then
//         assertTrue(started, "RollingPolicyBase should report started after start() is called");
//     }

//     @Test
//     void isStarted_ShouldReturnFalse_AfterStop() {
//         // given
//         RollingPolicyBase policy = createPolicy();
//         // ensure it is started first
//         policy.start();
//         // when
//         policy.stop();
//         boolean started = policy.isStarted();
//         // then
//         assertFalse(started, "RollingPolicyBase should report not started after stop() is called");
//     }

//     @ParameterizedTest(name = "[{index}] reflectionSetStarted={0} → isStarted()={0}")
//     @MethodSource("reflectionStartedProvider")
//     void isStarted_ReflectivelySetStartedFlag(boolean reflectionSetStarted) throws Exception {
//         // given
//         RollingPolicyBase policy = createPolicy();
//         // when: set the private `started` field using reflection
//         Field startedField = RollingPolicyBase.class.getDeclaredField("started");
//         startedField.setAccessible(true);
//         startedField.setBoolean(policy, reflectionSetStarted);
//         // then: the getter must reflect the actual field value
//         assertEquals(reflectionSetStarted, policy.isStarted(), "isStarted() should return the value set via reflection");
//     }

//     @ParameterizedTest(name = "[{index}] fileNamePattern=''{0}'' → isStarted()={1}")
//     @MethodSource("invalidFileNamePatternProvider")
//     void isStarted_ShouldRemainFalse_WhenFileNamePatternInvalid(String fileNamePattern, boolean expected) {
//         // given
//         RollingPolicyBase policy = createPolicy();
//         // set the (invalid) file name pattern – the implementation is expected to reject null/empty values
//         policy.setFileNamePattern(fileNamePattern);
//         // when
//         policy.start();
//         // then
//         assertEquals(expected, policy.isStarted(), "Policy should not start when fileNamePattern is " + (fileNamePattern == null ? "null" : "empty"));
//     }

//     @Test
//     void isStarted_ShouldRemainTrue_WhenStartCalledMultipleTimes() {
//         // given
//         RollingPolicyBase policy = createPolicy();
//         // make start succeed
//         policy.setFileNamePattern("validPattern-%d{yyyy-MM-dd}.log");
//         // when: invoke start twice
//         policy.start();
//         // second call should not break the started state
//         policy.start();
//         // then
//         assertTrue(policy.isStarted(), "Policy should stay started after invoking start() multiple times");
//     }

//     @Test
//     void isStarted_ShouldRemainFalse_WhenStopCalledWithoutPriorStart() {
//         // given
//         RollingPolicyBase policy = createPolicy();
//         // when
//         policy.stop();
//         // then
//         assertFalse(policy.isStarted(), "Calling stop() without a prior start() must leave the policy not started");
//     }

//     @Test
//     void isStarted_ShouldBeTrue_AfterStartStopStartSequence() {
//         // given
//         RollingPolicyBase policy = createPolicy();
//         policy.setFileNamePattern("validPattern-%d{yyyy-MM-dd}.log");
//         // when: start → stop → start again
//         policy.start();
//         policy.stop();
//         policy.start();
//         // then
//         assertTrue(policy.isStarted(), "Policy should be started after a start‑stop‑start sequence");
//     }

//     @ParameterizedTest(name = "[{index}] sequence=''{0}'' → expectedStarted={1}")
//     @MethodSource("lifecycleSequenceProvider")
//     void isStarted_ShouldReflectComplexLifecycleSequence(String[] actions, boolean expected) {
//         // given
//         RollingPolicyBase policy = createPolicy();
//         // a valid pattern is required for start() to succeed
//         policy.setFileNamePattern("validPattern-%d{yyyy-MM-dd}.log");
//         // when: execute each action in order
//         for (String action : actions) {
//             switch(action.trim().toLowerCase()) {
//                 case "start()":
//                     policy.start();
//                     break;
//                 case "stop()":
//                     policy.stop();
//                     break;
//                 default:
//                     fail("Unsupported action in test data: " + action);
//             }
//         }
//         // then
//         assertEquals(expected, policy.isStarted(), "After sequence " + String.join(", ", actions) + " the started flag should be " + expected);
//     }
}