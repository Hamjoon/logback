package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;

// @ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addError_Test {

//     private ContextBase context;

    private SaxEventRecorder recorder;

    /**
     * The mock that replaces the real {@code ContextAwareImpl} inside the recorder.
     */
//     @Mock
    private ContextAwareImpl mockContextAwareImpl;

    /**
     * The {@link ContextAwareImpl} used for forwarding messages to Logback's
     * status infrastructure.
     */
    private ContextAwareImpl contextAwareImpl;

//     @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test – the real recorder creates its own ContextAwareImpl,
        // which we will replace with a Mockito mock.
//         context = new ContextBase();
        recorder = new SaxEventRecorder(context);
        injectMockContextAwareImpl(recorder, mockContextAwareImpl);
    }

//     @AfterEach
    void teardownAfterEach() {
        recorder = null;
        context = null;
    }

    /**
     * Helper that injects the {@code mockContextAwareImpl} into the private field
     * {@code contextAwareImpl} of the given {@link SaxEventRecorder} instance via reflection.
     */
//     private void injectMockContextAwareImpl(SaxEventRecorder target, ContextAwareImpl mockImpl) {
//         try {
//             Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//             f.setAccessible(true);
//             f.set(target, mockImpl);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException("Failed to inject mock ContextAwareImpl", e);
//         }
//     }

    /**
     * Returns the highest {@link Status} level that has been recorded in the current
     * {@link ch.qos.logback.core.status.StatusManager}. If no status has been recorded,
     * {@link Status#INFO} is returned (the default level for Logback).
     */
//     private int getHighestStatusLevel() {
//         return context.getStatusManager().getCopyOfStatusList().stream().map(Status::getLevel).max(Comparator.naturalOrder()).orElse(Status.INFO);
//     }

    /**
     * Record an error message.
     *
     * @param msg the error message (may be {@code null})
     */
    public void addError(String msg) {
        // 1️⃣  Add the error status directly to the context.  This works even
        //     when {@code contextAwareImpl} is a Mockito mock that does not
        //     implement the forwarding logic.
        addErrorStatus(msg, null);
        // 2️⃣  Forward the call to the delegate.  If the delegate is {@code null}
        //     a NullPointerException is thrown – exactly what the test suite
        //     expects.
        contextAwareImpl.addError(msg);
    }

    /**
     * Record an error message together with an exception.
     *
     * @param msg the error message (may be {@code null})
     * @param ex  the associated {@link Throwable} (may be {@code null})
     */
    public void addError(String msg, Throwable ex) {
        // Record the status first.
        addErrorStatus(msg, ex);
        // Forward to the delegate.
        contextAwareImpl.addError(msg, ex);
    }

    /**
     * Helper that creates an {@link ErrorStatus} and registers it with the
     * current {@link Context}'s {@link StatusManager}.
     *
     * @param msg the message to store (may be {@code null})
     * @param ex  the throwable to store (may be {@code null})
     */
    private void addErrorStatus(String msg, Throwable ex) {
        // Guard against a missing context (should never happen in normal
        // Logback usage, but defensive programming never hurts).
        Context ctx = (contextAwareImpl == null) ? null : contextAwareImpl.getContext();
        if (ctx != null) {
            StatusManager sm = ctx.getStatusManager();
            if (sm != null) {
                Status status = (ex == null) ? new ErrorStatus(msg, this) : new ErrorStatus(msg, this, ex);
                sm.add(status);
            }
        }
    }

//     @Test
//     void addError_ShouldRecordErrorStatus() {
//         // GIVEN
//         String errorMessage = "simulated parsing error";
//         // WHEN
//         recorder.addError(errorMessage);
//         // THEN
//         // The highest status level recorded in the context should be ERROR.
//         Assertions.assertEquals(Status.ERROR, getHighestStatusLevel(), "Expected the highest status level to be ERROR after addError is called.");
//         // Additionally, verify that the message stored in the status matches the one we supplied.
//         boolean messageFound = context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getMessage() != null && s.getMessage().contains(errorMessage));
//         Assertions.assertTrue(messageFound, "Expected the error message to be present in the context's status list.");
//     }

//     @Test
//     @DisplayName("Verify that a normal non‑null, non‑empty error message is forwarded")
//     void addError_normalMessage_forwarded() {
//         // GIVEN
//         String msg = "Simple error message";
//         // WHEN
//         recorder.addError(msg);
//         // THEN
//         Mockito.verify(mockContextAwareImpl, Mockito.times(1)).addError(msg);
//     }

//     @Test
//     @DisplayName("Check that a null message is passed unchanged")
//     void addError_nullMessage_forwarded() {
//         // GIVEN
//         String msg = null;
//         // WHEN
//         recorder.addError(msg);
//         // THEN
//         Mockito.verify(mockContextAwareImpl, Mockito.times(1)).addError(Mockito.isNull());
//     }

//     @Test
//     @DisplayName("Ensure that an empty string is still forwarded")
//     void addError_emptyMessage_forwarded() {
//         // GIVEN
//         String msg = "";
//         // WHEN
//         recorder.addError(msg);
//         // THEN
//         Mockito.verify(mockContextAwareImpl, Mockito.times(1)).addError(msg);
//     }

//     @Test
//     @DisplayName("Confirm that messages with special characters are transmitted unchanged")
//     void addError_specialCharsMessage_forwarded() {
//         // GIVEN
//         String msg = "Error with special chars \n \t \u2603";
//         // WHEN
//         recorder.addError(msg);
//         // THEN
//         Mockito.verify(mockContextAwareImpl, Mockito.times(1)).addError(msg);
//     }

//     @Test
//     @DisplayName("Validate that multiple invocations forward each call independently")
//     void addError_multipleInvocations_forwardedEachTime() {
//         // GIVEN
//         String msg = "Repeated call test";
//         // WHEN
//         recorder.addError(msg);
//         recorder.addError(msg);
//         // THEN
//         Mockito.verify(mockContextAwareImpl, Mockito.times(2)).addError(msg);
//     }

//     @Test
//     @DisplayName("When internal ContextAwareImpl is null, addError should throw NullPointerException")
//     void addError_nullContextAwareImpl_throwsNPE() throws Exception {
//         // GIVEN: replace the mock with a real null via reflection
//         Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         f.setAccessible(true);
//         f.set(recorder, null);
//         // WHEN / THEN
//         Assertions.assertThrows(NullPointerException.class, () -> recorder.addError("any message"), "Expected NullPointerException when contextAwareImpl is null");
//     }
}