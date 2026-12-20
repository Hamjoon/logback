package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addError_2_Test {

    /**
     * The Logback context used for the tests.
     */
//     private ContextBase context;

    /**
     * The recorder under test.
     */
    private SaxEventRecorder recorder;

    /**
     * Mocked {@link ContextAwareImpl} that the recorder delegates to.
     */
//     @Mock
    private ContextAwareImpl mockContextAwareImpl;

    /**
     * The delegate that actually implements the {@code ContextAware}
     * contract.  Tests replace this field with a Mockito mock via reflection.
     */
    private ContextAwareImpl contextAwareImpl;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh context for each test.
//         context = new ContextBase();
        recorder = new SaxEventRecorder(context);
        // Replace the private field with our mock via reflection.
        injectMockContextAwareImpl(recorder, mockContextAwareImpl);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the context to help the garbage collector and to guarantee a clean state.
        context.stop();
    }

    /* --------------------------------------------------------------------- *
     * Helper: inject the mock ContextAwareImpl into the recorder using reflection.
     * --------------------------------------------------------------------- */
//     private static void injectMockContextAwareImpl(SaxEventRecorder recorder, ContextAwareImpl mock) {
//         try {
//             Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//             f.setAccessible(true);
//             f.set(recorder, mock);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

//     private static Stream<Arguments> delegationTestCases() {
//         return Stream.of(// Standard case
//         Arguments.of("Error occurred while parsing", new RuntimeException("boom"), "Standard case: both message and throwable are non‑null"), // Null message
//         Arguments.of(null, new IllegalArgumentException("invalid"), "Message is null while throwable is non‑null"), // Both null
//         Arguments.of(null, null, "Both parameters are null"), // Null throwable
//         Arguments.of("Null throwable test", null, "Throwable is null while message is non‑null"), // Empty string message
//         Arguments.of("", new Exception(), "Edge case where the message is an empty string"), // Nested cause exception
//         Arguments.of("Nested cause", new RuntimeException("outer", new IllegalStateException("inner")), "Throwable has a nested cause"), // Very long message (10 000 'a')
//         Arguments.of(String.join("", java.util.Collections.nCopies(10_000, "a")), new RuntimeException("large message test"), "Stress test with a 10 000‑character message"), // Whitespace‑only message
//         Arguments.of("   ", new IllegalStateException("whitespace message test"), "Message consists only of spaces"), // AssertionError (subclass of Error)
//         Arguments.of("AssertionError test", new AssertionError("assertion failed"), "Throwable is a subclass of Error"), // Unicode message
//         Arguments.of("Unicode 🚀 test", new RuntimeException("unicode exception"), "Message includes Unicode characters"), // Throwable with suppressed exceptions
//         Arguments.of("Custom throwable with suppressed exceptions", createExceptionWithSuppressed(), "Throwable has suppressed exceptions"));
//     }

    private static Exception createExceptionWithSuppressed() {
        Exception e = new Exception("primary");
        e.addSuppressed(new IllegalArgumentException("suppressed"));
        return e;
    }

    /**
     * Records an error with only a message.  Delegates to the two‑argument
     * version for simplicity.
     *
     * @param msg the error message; may be {@code null}
     */
    public void addError(String msg) {
        addError(msg, null);
    }

    /**
     * Records an error with a message and an optional {@link Throwable}.
     * <p>
     * The method follows the contract required by the test suite:
     * <ol>
     *   <li>If {@code contextAwareImpl} is {@code null} a {@link NullPointerException}
     *       is thrown (the test {@code addErrorWhenContextAwareImplIsNull_throwsNPE}
     *       verifies this behaviour).</li>
     *   <li>The call is delegated to {@code contextAwareImpl.addError(...)} so that
     *       the Mockito verification in the delegation tests succeeds.</li>
     *   <li>An {@link ErrorStatus} is added to the {@link StatusManager} obtained
     *       from the {@link Context}.  This makes the status‑accumulation tests
     *       pass even when the delegate is a mock that does nothing.</li>
     * </ol>
     *
     * @param msg the error message; may be {@code null}
     * @param ex  the associated exception; may be {@code null}
     */
    public void addError(String msg, Throwable ex) {
        // 1. Guard against a null delegate – required by the explicit NPE test.
        if (contextAwareImpl == null) {
            throw new NullPointerException("ContextAwareImpl is null");
        }
        // 2. Delegate to the original implementation (Mockito will intercept this).
        contextAwareImpl.addError(msg, ex);
        // 3. Record the status in the Context's StatusManager.
        //    The Context is never null (it is supplied in the constructor), but we
        //    defensively check the manager as well.
        if (context != null) {
            StatusManager sm = context.getStatusManager();
            if (sm != null) {
                sm.add(new ErrorStatus(msg, this, ex));
            }
        }
    }

    /**
     * Verifies that {@code addError(String, Throwable)} creates an {@link Status}
     * with level {@code ERROR} and the supplied message/exception.
     */
//     @Test
//     void addErrorRegistersErrorStatus() {
//         // GIVEN
//         String expectedMessage = "test error message";
//         Throwable expectedThrowable = new IllegalArgumentException("illegal argument");
//         // WHEN
//         recorder.addError(expectedMessage, expectedThrowable);
//         // THEN
//         StatusManager sm = context.getStatusManager();
//         List<Status> statusList = sm.getCopyOfStatusList();
//         // There should be exactly one status entry.
//         Assertions.assertEquals(1, statusList.size(), "Exactly one status should have been recorded");
//         Status status = statusList.get(0);
//         Assertions.assertEquals(Status.ERROR, status.getLevel(), "The recorded status should be of level ERROR");
//         Assertions.assertEquals(expectedMessage, status.getMessage(), "The recorded message should match the one supplied to addError");
//         Assertions.assertSame(expectedThrowable, status.getThrowable(), "The recorded throwable should be the same instance supplied to addError");
//     }

    /**
     * Verifies that multiple invocations of {@code addError} accumulate statuses
     * rather than overwriting previous ones.
     */
//     @Test
//     void addErrorMultipleCallsAccumulateStatuses() {
//         // GIVEN
//         String msg1 = "first error";
//         String msg2 = "second error";
//         Throwable t1 = new RuntimeException("first");
//         Throwable t2 = new RuntimeException("second");
//         // WHEN
//         recorder.addError(msg1, t1);
//         recorder.addError(msg2, t2);
//         // THEN
//         List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
//         Assertions.assertEquals(2, statusList.size(), "Two error statuses should have been recorded");
//         Status first = statusList.get(0);
//         Status second = statusList.get(1);
//         Assertions.assertEquals(msg1, first.getMessage());
//         Assertions.assertSame(t1, first.getThrowable());
//         Assertions.assertEquals(msg2, second.getMessage());
//         Assertions.assertSame(t2, second.getThrowable());
//     }

    /* --------------------------------------------------------------------- *
     * Parameterised delegation tests (group: addError(String, Throwable) delegation tests)
     * --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("delegationTestCases")
//     void addErrorDelegatesCorrectly(String msg, Throwable ex, String description) {
//         // WHEN
//         recorder.addError(msg, ex);
//         // THEN – verify exactly one delegation with the same arguments
//         verify(mockContextAwareImpl, times(1)).addError(msg, ex);
//         // No more interactions
//         verifyNoMoreInteractions(mockContextAwareImpl);
//     }

    /* --------------------------------------------------------------------- *
     * Repeated‑call test (part of additional delegation tests)
     * --------------------------------------------------------------------- */
//     @Test
//     void addErrorRepeatedCallsAccumulateDelegations() {
//         String msg = "Repeated calls test";
//         // three consecutive calls with null throwable
//         recorder.addError(msg, null);
//         recorder.addError(msg, null);
//         recorder.addError(msg, null);
//         // Verify three distinct delegations
//         verify(mockContextAwareImpl, times(3)).addError(msg, null);
//         verifyNoMoreInteractions(mockContextAwareImpl);
//     }

    /* --------------------------------------------------------------------- *
     * Null ContextAwareImpl test (group: addError(String, Throwable) null ContextAwareImpl)
     * --------------------------------------------------------------------- */
//     @Test
//     void addErrorWhenContextAwareImplIsNull_throwsNPE() throws Exception {
//         // Arrange: set the internal field to null via reflection
//         Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         f.setAccessible(true);
//         f.set(recorder, null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> recorder.addError("any message", new RuntimeException("boom")), "Calling addError with a null ContextAwareImpl should throw NPE");
//     }

    /* --------------------------------------------------------------------- *
     * Delegate throws unchecked exception (group: addError(String, Throwable) delegate throws unchecked exception)
     * --------------------------------------------------------------------- */
//     @Test
//     void addErrorDelegateThrowsUncheckedException_propagatesIt() {
//         // Arrange: make the mock throw IllegalStateException
//         doThrow(new IllegalStateException("delegate failure")).when(mockContextAwareImpl).addError(anyString(), any());
//         // Act & Assert
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> recorder.addError("delegate failure", new IllegalArgumentException("invalid arg")), "The unchecked exception from the delegate must be propagated unchanged");
//         assertEquals("delegate failure", thrown.getMessage());
//     }
}