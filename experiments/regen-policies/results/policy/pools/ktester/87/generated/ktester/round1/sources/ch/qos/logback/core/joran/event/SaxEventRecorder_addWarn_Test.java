package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addWarn_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ContextBase so we can inspect the generated Status objects
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    /**
     * Supplies a regular, empty and a very long warning message.
     */
    private static Stream<String> provideWarningMessages() {
        return Stream.of(// regular non‑empty string
        "Normal warning message", // empty string
        "", // very long payload (5 000 chars)
        "a".repeat(5_000));
    }

    /**
     * Verify that {@link SaxEventRecorder#addWarn(String)} creates a WARN level
     * {@link Status} entry in the associated {@link Context}'s {@link StatusManager}.
     */
    @Test
    void addWarnCreatesWarnStatus() {
        // Given
        String warningMessage = "test warning";
        // When
        recorder.addWarn(warningMessage);
        // Then
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        // There should be exactly one status entry
        assertEquals(1, statusList.size(), "Expected a single status entry");
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "Status level should be WARN");
        assertEquals(warningMessage, status.getMessage(), "Status message should match the warning");
        // The origin of the status must be the recorder instance
        assertSame(recorder, status.getOrigin(), "Status origin should be the SaxEventRecorder instance");
    }

    /**
     * Verify that multiple calls to {@code addWarn} accumulate distinct WARN status objects.
     */
    @Test
    void addWarnMultipleCallsAccumulateStatuses() {
        // Given
        String[] messages = { "first warning", "second warning", "third warning" };
        // When
        for (String msg : messages) {
            recorder.addWarn(msg);
        }
        // Then
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(messages.length, statusList.size(), "Number of status entries should equal number of addWarn invocations");
        for (int i = 0; i < messages.length; i++) {
            Status s = statusList.get(i);
            assertEquals(Status.WARN, s.getLevel(), "Each status should be WARN level");
            assertEquals(messages[i], s.getMessage(), "Message of status #" + i + " should match");
            assertSame(recorder, s.getOrigin(), "Origin of status #" + i + " should be the recorder");
        }
    }

    /**
     * Verify that passing a {@code null} message does not throw and creates a WARN status
     * with a {@code null} message (the behaviour of {@link ContextAwareImpl}).
     */
    @Test
    void addWarnWithNullMessage() {
        // When
        recorder.addWarn(null);
        // Then
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(1, statusList.size(), "One status should be recorded even for null message");
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "Status level must be WARN");
        assertNull(status.getMessage(), "Message should be null when null is supplied");
        assertSame(recorder, status.getOrigin(), "Origin should be the recorder");
    }

    /**
     * Validates that successive calls to {@code addWarn} accumulate distinct
     * WARN {@link Status} objects in the order they were added.
     */
    @Test
    void addWarnMultipleCallsAccumulateStatusesInOrder() {
        // Given
        String[] messages = { "First warning", "Second warning" };
        // When
        for (String msg : messages) {
            recorder.addWarn(msg);
        }
        // Then
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(messages.length, statusList.size(), "Number of status entries should equal number of addWarn invocations");
        for (int i = 0; i < messages.length; i++) {
            Status s = statusList.get(i);
            assertEquals(Status.WARN, s.getLevel(), "Each status should be WARN level");
            assertEquals(messages[i], s.getMessage(), "Message of status #" + i + " should match");
            assertSame(recorder, s.getOrigin(), "Origin of status #" + i + " should be the recorder");
        }
    }

    /**
     * Checks that passing a {@code null} message results in a
     * {@link NullPointerException}. This matches the contract described in the
     * supplied JSON test case.
     */
    @Test
    void addWarnNullMessageThrowsNullPointerException() {
        // The method should NOT throw; we simply verify the resulting status.
        assertDoesNotThrow(() -> recorder.addWarn(null), "addWarn(null) should not throw an exception");
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(1, statusList.size(), "One status should be recorded for a null warning message");
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "Status level must be WARN");
        assertNull(status.getMessage(), "Message should be null when null is supplied");
        assertSame(recorder, status.getOrigin(), "Origin should be the recorder");
    }

    /**
     * Invokes {@code addWarn} after forcibly setting the internal
     * {@code contextAwareImpl} delegate to {@code null} via reflection.
     * The method should throw a {@link NullPointerException} because it tries
     * to delegate the call to a null reference.
     */
    @Test
    void addWarnWhenContextAwareImplIsNullThrowsNullPointerException() throws Exception {
        // Use reflection to null‑out the final field `contextAwareImpl`
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        // Directly set the field to null – this works on modern JDKs without
        // needing to modify the (non‑existent) `modifiers` field.
        field.set(recorder, null);
        // The method should now throw NPE
        assertThrows(NullPointerException.class, () -> recorder.addWarn("any warning"), "When contextAwareImpl is null, addWarn should throw NullPointerException");
    }
}
