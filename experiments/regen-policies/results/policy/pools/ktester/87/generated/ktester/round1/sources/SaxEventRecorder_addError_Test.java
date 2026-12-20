package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.mockito.*;
import java.lang.reflect.Field;
import java.util.Comparator;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addError_Test {

    private ContextBase context;

//     private StatusChecker statusChecker;

    private SaxEventRecorder recorder;

    /**
     * The mock that replaces the real {@code ContextAwareImpl} inside the recorder.
     */
    @Mock
    private ContextAwareImpl mockContextAwareImpl;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test – the real recorder creates its own ContextAwareImpl,
        // which we will replace with a Mockito mock.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
        injectMockContextAwareImpl(recorder, mockContextAwareImpl);
    }

    @AfterEach
    void teardownAfterEach() {
        recorder = null;
        context = null;
    }

    /**
     * Helper that injects the {@code mockContextAwareImpl} into the private field
     * {@code contextAwareImpl} of the given {@link SaxEventRecorder} instance via reflection.
     */
    private void injectMockContextAwareImpl(SaxEventRecorder target, ContextAwareImpl mockImpl) {
        try {
            Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
            f.setAccessible(true);
            f.set(target, mockImpl);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject mock ContextAwareImpl", e);
        }
    }

    /**
     * Returns the highest {@link Status} level that has been recorded in the current
     * {@link ch.qos.logback.core.status.StatusManager}. If no status has been recorded,
     * {@link Status#INFO} is returned (the default level for Logback).
     */
    private int getHighestStatusLevel() {
        return context.getStatusManager().getCopyOfStatusList().stream().map(Status::getLevel).max(Comparator.naturalOrder()).orElse(Status.INFO);
    }

    @Test
    void addError_ShouldRecordErrorStatus() {
        // GIVEN
        String errorMessage = "simulated parsing error";
        // WHEN
        recorder.addError(errorMessage);
        // THEN
        // The highest status level recorded in the context should be ERROR.
        Assertions.assertEquals(Status.ERROR, getHighestStatusLevel(), "Expected the highest status level to be ERROR after addError is called.");
        // Additionally, verify that the message stored in the status matches the one we supplied.
        boolean messageFound = context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getMessage() != null && s.getMessage().contains(errorMessage));
        Assertions.assertTrue(messageFound, "Expected the error message to be present in the context's status list.");
    }

    @Test
    @DisplayName("Verify that a normal non‑null, non‑empty error message is forwarded")
    void addError_normalMessage_forwarded() {
        // GIVEN
        String msg = "Simple error message";
        // WHEN
        recorder.addError(msg);
        // THEN
        Mockito.verify(mockContextAwareImpl, Mockito.times(1)).addError(msg);
    }

    @Test
    @DisplayName("Check that a null message is passed unchanged")
    void addError_nullMessage_forwarded() {
        // GIVEN
        String msg = null;
        // WHEN
        recorder.addError(msg);
        // THEN
        Mockito.verify(mockContextAwareImpl, Mockito.times(1)).addError(Mockito.isNull());
    }

    @Test
    @DisplayName("Ensure that an empty string is still forwarded")
    void addError_emptyMessage_forwarded() {
        // GIVEN
        String msg = "";
        // WHEN
        recorder.addError(msg);
        // THEN
        Mockito.verify(mockContextAwareImpl, Mockito.times(1)).addError(msg);
    }

    @Test
    @DisplayName("Confirm that messages with special characters are transmitted unchanged")
    void addError_specialCharsMessage_forwarded() {
        // GIVEN
        String msg = "Error with special chars \n \t \u2603";
        // WHEN
        recorder.addError(msg);
        // THEN
        Mockito.verify(mockContextAwareImpl, Mockito.times(1)).addError(msg);
    }

    @Test
    @DisplayName("Validate that multiple invocations forward each call independently")
    void addError_multipleInvocations_forwardedEachTime() {
        // GIVEN
        String msg = "Repeated call test";
        // WHEN
        recorder.addError(msg);
        recorder.addError(msg);
        // THEN
        Mockito.verify(mockContextAwareImpl, Mockito.times(2)).addError(msg);
    }

    @Test
    @DisplayName("When internal ContextAwareImpl is null, addError should throw NullPointerException")
    void addError_nullContextAwareImpl_throwsNPE() throws Exception {
        // GIVEN: replace the mock with a real null via reflection
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, null);
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class, () -> recorder.addError("any message"), "Expected NullPointerException when contextAwareImpl is null");
    }
}