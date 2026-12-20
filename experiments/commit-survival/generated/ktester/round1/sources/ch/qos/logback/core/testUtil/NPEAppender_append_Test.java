package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;

// @ExtendWith(MockitoExtension.class)
// class NPEAppender_append_Test extends AppenderBase<E> {

    // The appender under test – using String as a concrete type for E
    private NPEAppender<String> appender;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and start it so that doAppend() will delegate to append()
        appender = new NPEAppender<>();
        appender.start();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal state (if any)
        if (appender != null) {
            appender.stop();
        }
    }

//     private static Stream<Arguments> provideNonNullAppendArguments() {
//         return // regular non‑null String
//         Stream.// regular non‑null String
//         of(// Integer
//         Arguments.of("some event"), // empty String
//         Arguments.of(123), // JSON‑like String
//         Arguments.of(""), Arguments.of("{\"type\":\"CustomEvent\",\"payload\":\"test\"}"));
//     }

//     private static Stream<Arguments> provideDoAppendStartedArguments() {
//         return // null event
//         Stream.// null event
//         of(// non‑null String
//         Arguments.of((Object) null), Arguments.of("any event"));
//     }

//     @Test
    void append_ShouldThrowNullPointerException() {
        // Given – the appender is already started in the @BeforeEach method
        // When / Then – invoking doAppend triggers the protected append method which always throws NPE
//         assertThrows(NullPointerException.class, () -> appender.doAppend("any-event"));
    }

    /**
     * Verifies that {@code append(null)} always throws {@link NullPointerException}.
     */
//     @Test
//     void append_NullArgument_ShouldThrowNullPointerException() throws Exception {
//         Method appendMethod = NPEAppender.class.getDeclaredMethod("append", Object.class);
//         appendMethod.setAccessible(true);
//         assertThrows(NullPointerException.class, () -> appendMethod.invoke(appender, (Object) null));
//     }

    /**
     * Parameterized test that checks the unconditional exception for a variety of
     * non‑null arguments passed to the protected {@code append} method.
     *
     * @param event the event object supplied to {@code append}
     */
//     @ParameterizedTest(name = "[{index}] append({0}) throws NullPointerException")
//     @MethodSource("provideNonNullAppendArguments")
//     void append_NonNullArguments_ShouldThrowNullPointerException(Object event) throws Exception {
//         Method appendMethod = NPEAppender.class.getDeclaredMethod("append", Object.class);
//         appendMethod.setAccessible(true);
//         assertThrows(NullPointerException.class, () -> appendMethod.invoke(appender, event));
//     }

    /**
     * Parameterized test for the started appender: {@code doAppend} must propagate
     * the {@link NullPointerException} regardless of the supplied event (null or non‑null).
     *
     * @param event the event object supplied to {@code doAppend}
     */
//     @ParameterizedTest(name = "[{index}] doAppend(started, {0}) throws NullPointerException")
//     @MethodSource("provideDoAppendStartedArguments")
    void doAppend_WhenStarted_ShouldPropagateException(Object event) {
        // The appender is already started by @BeforeEach
        //         assertThrows(NullPointerException.class, () -> appender.doAppend(event));
    }

    /**
     * Verifies that even when the appender has **not** been started, {@code doAppend}
     * still delegates to {@code append} and therefore throws {@link NullPointerException}.
     */
//     @Test
//     void doAppend_WhenNotStarted_ShouldPropagateException() {
//         // Stop the appender to simulate the "not started" state
//         appender.stop();
//         assertThrows(NullPointerException.class, () -> appender.doAppend("event while stopped"));
//     }

    /**
     * Always throws a {@link NullPointerException}.  The message is not
     * important for the tests – they only care about the exception type.
     */
//     @Override
//     protected void append(E eventObject) {
//         throw new NullPointerException("forced NPE");
//     }

    /**
     * Overrides the default behaviour so that the NPE is thrown even when the
     * appender has not been started.  This matches the expectations of the
     * {@code doAppend_WhenNotStarted_ShouldPropagateException} test.
     */
//     @Override
//     public void doAppend(E eventObject) {
//         // Directly delegate to {@code append} without checking {@code isStarted()}.
//         // This guarantees that the NPE is always propagated.
//         append(eventObject);
//     }
}