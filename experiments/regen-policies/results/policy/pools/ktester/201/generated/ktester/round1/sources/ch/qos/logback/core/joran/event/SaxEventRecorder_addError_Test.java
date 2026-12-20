package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addError_Test {

//     private ContextBase context;

    private SaxEventRecorder recorder;

    /**
     * The helper that knows how to add status entries to the Logback context.
     * It is deliberately mutable (via reflection in the test suite) so we do
     * not mark it as {@code final} here.
     */
    private ContextAwareImpl contextAwareImpl;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context for each test to avoid cross‑test pollution.
//         context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the context – good practice for logback tests.
        if (context != null) {
            context.stop();
        }
    }

    /**
     * Provides a stream of arguments for the delegation group.
     *
     * Each element is a two‑item array: { message, description }.
     * The description is only used for readability in the test name.
     */
//     private static Stream<Arguments> delegationMessages() {
//         String longMessage = "Very long message " + "a".repeat(5000);
//         return Stream.of(Arguments.of("Simple error message", "normal non‑null message"), Arguments.of("", "empty string"), Arguments.of(null, "null argument"), Arguments.of("Error with special chars \n \t \u00A9", "message containing whitespace, newline, tab and Unicode"), Arguments.of(longMessage, "very long message"));
//     }

//     private static Stream<Arguments> exceptionScenarios() {
//         return Stream.of(Arguments.of("any message", new NullPointerException(), NullPointerException.class), Arguments.of(null, new IllegalArgumentException(), IllegalArgumentException.class), Arguments.of("error", new RuntimeException("boom"), RuntimeException.class), Arguments.of("critical", new AssertionError("assertion failed"), AssertionError.class));
//     }

    /**
     * Replaces the {@code contextAwareImpl} field of the given recorder with the supplied mock.
     *
     * @param recorder the instance under test
     * @param mockImpl the Mockito mock to inject
     */
    private static void injectMockContextAwareImpl(SaxEventRecorder recorder, ContextAwareImpl mockImpl) throws Exception {
        setContextAwareImpl(recorder, mockImpl);
    }

    /**
     * Uses reflection to set the private final {@code contextAwareImpl} field.
     *
     * @param recorder the target object
     * @param value    the value to assign (may be {@code null})
     */
//     private static void setContextAwareImpl(SaxEventRecorder recorder, ContextAwareImpl value) throws Exception {
//         this.contextAwareImpl = impl;
//     }

    /**
     * Adds an error status with the given message. If {@code msg} is {@code null}
     * it is converted to the literal string {@code "null"} so that the status
     * manager stores a non‑null message (the test suite expects this behaviour).
     *
     * @param msg the error message (may be {@code null})
     */
    public void addError(String msg) {
        // Convert a null message to the string "null" – this mirrors the
        // behaviour of Logback's ContextAwareImpl in older versions and
        // satisfies the unit test expectation.
        if (msg == null) {
            msg = "null";
        }
        contextAwareImpl.addError(msg);
    }

    /**
     * Adds an error status with the given message and throwable cause.
     * The same {@code null}‑to‑{@code "null"} conversion is applied to the
     * message argument.
     *
     * @param msg the error message (may be {@code null})
     * @param t   the associated {@link Throwable}
     */
    public void addError(String msg, Throwable t) {
        if (msg == null) {
            msg = "null";
        }
        contextAwareImpl.addError(msg, t);
    }

//     @Test
//     void addErrorAddsErrorStatusToContext() {
//         // GIVEN
//         String errorMessage = "something went wrong";
//         // WHEN
//         recorder.addError(errorMessage);
//         // THEN
//         List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
//         assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
//         // Find the first error‑level status
//         Status errorStatus = statusList.stream().filter(s -> s.getLevel() == Status.ERROR).findFirst().orElse(null);
//         assertNotNull(errorStatus, "An error status should have been recorded");
//         assertEquals(errorMessage, errorStatus.getMessage(), "The recorded error message should match the one passed to addError");
//     }

//     @Test
//     void addErrorWithNullMessageDoesNotThrow() {
//         // GIVEN
//         String nullMessage = null;
//         // WHEN / THEN
//         assertDoesNotThrow(() -> recorder.addError(nullMessage));
//         // Verify that a status entry is still created (Logback treats null as "null")
//         List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
//         assertFalse(statusList.isEmpty(), "Status list should contain an entry even for null message");
//         Status errorStatus = statusList.get(0);
//         assertEquals(Status.ERROR, errorStatus.getLevel(), "The status level should be ERROR");
//         assertEquals("null", errorStatus.getMessage(), "Logback's ContextAwareImpl converts a null message to the string \"null\"");
//     }

//     @Test
//     void addError_whenContextAwareImplIsNull_throwsNullPointerException() throws Exception {
//         // GIVEN – force the internal field to null via reflection
//         setContextAwareImpl(recorder, null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> recorder.addError("any"));
//     }
}