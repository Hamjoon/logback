package ch.qos.logback.core.rolling;

// @ExtendWith(MockitoExtension.class)
// class SizeBasedTriggeringPolicy_start_Test implements InvocationGate {

    private SizeBasedTriggeringPolicy<Object> policy;

    // <-- name required by the tests
//     private final Duration checkInterval;

//     @BeforeEach
    void setupBeforeEach() {
        // a fresh instance for each test
        policy = new SizeBasedTriggeringPolicy<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /**
     * Helper that uses reflection to read a private field from an object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws RuntimeException if reflection fails
     */
//     private static Object getPrivateField(Object target, String fieldName) {
//         try {
//             Field f = target.getClass().getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return f.get(target);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             throw new RuntimeException("Unable to access field '" + fieldName + "' on " + target, e);
//         }
//     }

    // debugging or future extensions.
//     public Duration getCheckInterval() {
//         return checkInterval;
//     }

    /**
     * When {@code checkIncrement} is {@code null} the {@code invocationGate}
     * should remain the default {@link SimpleInvocationGate} created at field
     * initialisation and the policy must be started.
     */
//     @Test
//     void start_WithNullCheckIncrement_ShouldKeepDefaultInvocationGate() {
//         // pre‑condition: checkIncrement is null (default)
//         assertNull(policy.getCheckIncrement());
//         // capture the default gate instance
//         SimpleInvocationGate defaultGate = (SimpleInvocationGate) policy.invocationGate;
//         // act
//         policy.start();
//         // verify that the same gate instance is still used
//         assertSame(defaultGate, policy.invocationGate, "InvocationGate should remain the default instance when checkIncrement is null");
//         // verify that the policy reports itself as started (super.start() was invoked)
//         assertTrue(policy.isStarted(), "Policy should be started after calling start()");
//     }

    /**
     * When a non‑null {@code checkIncrement} is supplied, {@code start()} must
     * replace the existing {@link SimpleInvocationGate} with a new one that
     * incorporates the supplied duration, and the policy must be started.
     */
//     @Test
//     void start_WithNonNullCheckIncrement_ShouldReplaceInvocationGate() {
//         // arrange: set a non‑null check increment
//         Duration increment = new Duration(TimeUnit.SECONDS.toMillis(10));
//         policy.setCheckIncrement(increment);
//         assertNotNull(policy.getCheckIncrement());
//         // capture the gate instance before start (the default one)
//         SimpleInvocationGate originalGate = (SimpleInvocationGate) policy.invocationGate;
//         // act
//         policy.start();
//         // the gate should have been replaced with a new instance
//         assertNotSame(originalGate, policy.invocationGate, "InvocationGate should be replaced when checkIncrement is non‑null");
//         assertTrue(policy.invocationGate instanceof SimpleInvocationGate, "New InvocationGate should be an instance of SimpleInvocationGate");
//         // verify that the new gate holds the configured duration
//         Duration actual = (Duration) getPrivateField(policy.invocationGate, "checkInterval");
//         assertEquals(increment, actual, "The new SimpleInvocationGate must contain the supplied checkIncrement");
//         // verify that the policy reports itself as started
//         assertTrue(policy.isStarted(), "Policy should be started after calling start()");
//     }

    /**
     * A zero‑length {@link Duration} is still a valid value; {@code start()}
     * should create a {@link SimpleInvocationGate} with a zero interval and start
     * the policy.
     */
//     @Test
//     void start_WithZeroDurationCheckIncrement_ShouldCreateGateWithZeroInterval() throws Exception {
//         // arrange
//         Duration zero = new Duration(TimeUnit.MILLISECONDS.toMillis(0));
//         policy.setCheckIncrement(zero);
//         assertNotNull(policy.getCheckIncrement());
//         // act
//         policy.start();
//         // verify gate type
//         assertTrue(policy.invocationGate instanceof SimpleInvocationGate, "InvocationGate should be a SimpleInvocationGate");
//         // verify the internal checkInterval equals zero
//         Duration actual = (Duration) getPrivateField(policy.invocationGate, "checkInterval");
//         assertEquals(zero, actual, "SimpleInvocationGate should contain a zero‑length checkInterval");
//         assertTrue(policy.isStarted(), "Policy should be started after start()");
//     }

    /**
     * Calling {@code start()} a second time must not replace the already
     * configured {@link SimpleInvocationGate}; the policy stays started and the
     * gate instance remains the same.
     */
//     @Test
//     void start_IdempotentWhenCalledTwice_ShouldNotReplaceInvocationGate() throws Exception {
//         // arrange
//         Duration increment = new Duration(TimeUnit.SECONDS.toMillis(2));
//         policy.setCheckIncrement(increment);
//         // first start
//         policy.start();
//         SimpleInvocationGate firstGate = (SimpleInvocationGate) policy.invocationGate;
//         // act: call start again
//         policy.start();
//         // verify that the gate instance has not changed
//         assertSame(firstGate, policy.invocationGate, "InvocationGate must remain the same after a second start() call");
//         // also verify the interval is still the one we set initially
//         Duration actual = (Duration) getPrivateField(policy.invocationGate, "checkInterval");
//         assertEquals(increment, actual, "checkInterval must stay unchanged after second start()");
//         assertTrue(policy.isStarted(), "Policy should still be started");
//     }

    /**
     * When a negative {@link Duration} is supplied via {@code setCheckIncrement},
     * {@link SimpleInvocationGate}'s constructor should reject it and {@code start()}
     * must propagate an {@link IllegalArgumentException}.
     */
//     @Test
//     void start_WithNegativeCheckIncrement_ShouldThrowIllegalArgumentException() {
//         // arrange: negative duration
//         Duration negative = new Duration(TimeUnit.SECONDS.toMillis(-5));
//         policy.setCheckIncrement(negative);
//         assertNotNull(policy.getCheckIncrement());
//         // act & assert
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> policy.start(), "start() should propagate IllegalArgumentException for negative Duration");
//         assertNotNull(ex.getMessage());
//     }

    /**
     * Returns {@code true} for every call – the real throttling behaviour is
     * not needed for the tests that exercise {@link SizeBasedTriggeringPolicy}.
     */
//     @Override
//     public boolean isInvocationAllowed() {
//         return true;
//     }
}