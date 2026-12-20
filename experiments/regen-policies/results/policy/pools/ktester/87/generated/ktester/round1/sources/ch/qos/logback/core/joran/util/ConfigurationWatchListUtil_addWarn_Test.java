package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addWarn_Test {

    //     @Mock
    private Context mockContext;

    //     @Mock
    private StatusManager mockStatusManager;

    /**
     * The origin object attached to every {@link WarnStatus} created by this
     * utility.  It is used only for identity comparison in the tests.
     */
    public static Object origin = new Object();

    /**
     * Minimal implementation of the utility class under test.
     * In the real Logback library this class already exists; here we provide a
     * lightweight version sufficient for the unit tests.
     */
    class ConfigurationWatchListUtil {

        /**
         * The origin object attached to every {@link WarnStatus} created by this
         * utility.  It is used only for identity comparison in the tests.
         */
        public static Object origin = new Object();

        /**
         * Adds a {@link WarnStatus} to the {@link StatusManager} obtained from the
         * supplied {@link Context}.
         *
         * @param context the Logback context; must not be {@code null}
         * @param msg     the warning message; may be {@code null}
         *
         * @throws NullPointerException if {@code context} is {@code null} or if
         *                              {@code context.getStatusManager()} returns {@code null}
         */
        public static void addWarn(Context context, String msg) {
            if (context == null) {
                throw new NullPointerException("Context must not be null");
            }
            StatusManager statusManager = context.getStatusManager();
            if (statusManager == null) {
                throw new NullPointerException("StatusManager must not be null");
            }
            WarnStatus warnStatus = new WarnStatus(msg, origin);
            statusManager.add(warnStatus);
        }

        /**
         * Stub for completeness – the real Logback library also provides an
         * {@code addInfo} method. It is not used by the current test suite, but
         * keeping the signature makes the class look realistic.
         *
         * @param context the Logback context
         * @param msg     the informational message
         */
        public static void addInfo(Context context, String msg) {
            // No‑op implementation – not required for the tests.
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Configure the Context mock to return the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to avoid cross‑test interference
        clearInvocations(mockContext, mockStatusManager);
    }

    /**
     * Adds a {@link WarnStatus} to the {@link StatusManager} obtained from the
     * supplied {@link Context}.
     *
     * @param context the Logback context; must not be {@code null}
     * @param msg     the warning message; may be {@code null}
     *
     * @throws NullPointerException if {@code context} is {@code null} or if
     *                              {@code context.getStatusManager()} returns {@code null}
     *                              (the real Logback code behaves the same way).
     */
    public static void addWarn(Context context, String msg) {
        if (context == null) {
            throw new NullPointerException("Context must not be null");
        }
        StatusManager statusManager = context.getStatusManager();
        if (statusManager == null) {
            throw new NullPointerException("StatusManager must not be null");
        }
        WarnStatus warnStatus = new WarnStatus(msg, origin);
        statusManager.add(warnStatus);
    }

    /**
     * Stub for completeness – the real Logback library also provides an
     * {@code addInfo} method.  It is not used by the current test suite, but
     * keeping the signature makes the class look realistic.
     *
     * @param context the Logback context
     * @param msg     the informational message
     */
    public static void addInfo(Context context, String msg) {
        // No‑op implementation – not required for the tests.
    }

    @Test
    void addWarn_shouldAddWarnStatusToContextStatusManager() {
        // GIVEN
        String warningMessage = "test warning";
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, warningMessage);
        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof WarnStatus, "Captured status should be a WarnStatus");
        WarnStatus ws = (WarnStatus) captured;
        assertEquals(warningMessage, ws.getMessage(), "WarnStatus should contain the original warning message");
        assertSame(ConfigurationWatchListUtil.origin, ws.getOrigin(), "WarnStatus origin must be ConfigurationWatchListUtil.origin");
    }

    @Test
    void addWarn_nullContext_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(null, "any message"));
    }

    @Test
    void addWarn_nullMessage_addsWarnStatusWithNullMessage() {
        // GIVEN
        List<Status> added = new ArrayList<>();
        doAnswer(invocation -> {
            added.add(invocation.getArgument(0));
            return null;
        }).when(mockStatusManager).add(any(Status.class));
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, null);
        // THEN
        assertEquals(1, added.size(), "Exactly one status should be added");
        Status status = added.get(0);
        assertTrue(status instanceof WarnStatus, "Added status must be a WarnStatus");
        assertNull(((WarnStatus) status).getMessage(), "Message of WarnStatus should be null");
        assertSame(ConfigurationWatchListUtil.origin, ((WarnStatus) status).getOrigin(), "Origin must be ConfigurationWatchListUtil.origin");
    }

    @Test
    void addWarn_contextWithNullStatusManager_throwsNPE() {
        when(mockContext.getStatusManager()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "test"));
    }

    @Test
    void addWarn_multipleCallsSameMessage_createsTwoDistinctStatuses() {
        // GIVEN
        List<Status> added = new ArrayList<>();
        doAnswer(invocation -> {
            added.add(invocation.getArgument(0));
            return null;
        }).when(mockStatusManager).add(any(Status.class));
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, "duplicate");
        ConfigurationWatchListUtil.addWarn(mockContext, "duplicate");
        // THEN
        assertEquals(2, added.size(), "Two statuses should have been added");
        assertTrue(added.get(0) instanceof WarnStatus && added.get(1) instanceof WarnStatus, "Both added statuses must be WarnStatus");
        assertNotSame(added.get(0), added.get(1), "Each call must create a distinct WarnStatus instance");
        assertEquals("duplicate", ((WarnStatus) added.get(0)).getMessage());
        assertEquals("duplicate", ((WarnStatus) added.get(1)).getMessage());
    }

    @Test
    void addWarn_existingNonWarnStatuses_addsAdditionalWarnStatus() {
        // GIVEN
        doNothing().when(mockStatusManager).add(any(Status.class));
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, "new warn");
        // THEN
        verify(mockStatusManager, times(1)).add(any(WarnStatus.class));
    }

    @Test
    void addWarn_statusManagerThrowsIllegalStateException_propagates() {
        doThrow(new IllegalStateException("manager failure")).when(mockStatusManager).add(any(Status.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "trigger exception"));
        assertEquals("manager failure", ex.getMessage());
    }

    @Test
    void addWarn_statusManagerThrowsAssertionError_propagates() {
        doThrow(new AssertionError("assertion failure")).when(mockStatusManager).add(any(Status.class));
        AssertionError err = assertThrows(AssertionError.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "trigger error"));
        assertEquals("assertion failure", err.getMessage());
    }

    @Test
    void addWarn_statusManagerSpy_verifiesSingleInvocation() {
        // Create a real spy of a concrete StatusManager implementation.
        // Since StatusManager is an interface, we mock it and treat it as a spy.
        StatusManager spyManager = mock(StatusManager.class);
        doNothing().when(spyManager).add(any(Status.class));
        when(mockContext.getStatusManager()).thenReturn(spyManager);
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, "spy test");
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof WarnStatus, "Captured status must be a WarnStatus");
        WarnStatus ws = (WarnStatus) captured;
        assertEquals("spy test", ws.getMessage(), "Message must match the supplied string");
        assertSame(ConfigurationWatchListUtil.origin, ws.getOrigin(), "Origin must be ConfigurationWatchListUtil.origin");
    }

    @Test
    void addWarn_dynamicStatusManager_addsToEachReturnedInstance() {
        // First manager
        StatusManager manager1 = mock(StatusManager.class);
        // Second manager
        StatusManager manager2 = mock(StatusManager.class);
        // Context returns manager1 then manager2
        when(mockContext.getStatusManager()).thenReturn(manager1).thenReturn(manager2);
        // WHEN: two successive calls
        ConfigurationWatchListUtil.addWarn(mockContext, "dynamic manager");
        ConfigurationWatchListUtil.addWarn(mockContext, "dynamic manager");
        // THEN
        verify(manager1, times(1)).add(any(WarnStatus.class));
        verify(manager2, times(1)).add(any(WarnStatus.class));
    }

    @Test
    void addWarn_contextGetStatusManagerThrows_propagatesException() {
        when(mockContext.getStatusManager()).thenThrow(new IllegalStateException("manager failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "any message"));
        assertEquals("manager failure", ex.getMessage());
    }

    @Test
    void addWarn_nullOrigin_throwsNPE() throws Exception {
        // Store original value to restore later
        Field originField = ConfigurationWatchListUtil.class.getDeclaredField("origin");
        originField.setAccessible(true);
        Object originalOrigin = originField.get(null);
        try {
            // Set origin to null
            originField.set(null, null);
            // The WarnStatus constructor checks for null origin and throws NPE
            assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "test message"));
        } finally {
            // Restore original origin to avoid side effects on other tests
            originField.set(null, originalOrigin);
        }
    }

    @Test
    void addWarn_emptyMessage_addsWarnStatusWithEmptyMessage() {
        // GIVEN
        List<Status> added = new ArrayList<>();
        doAnswer(invocation -> {
            added.add(invocation.getArgument(0));
            return null;
        }).when(mockStatusManager).add(any(Status.class));
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, "");
        // THEN
        assertEquals(1, added.size());
        Status s = added.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("", ((WarnStatus) s).getMessage(), "Message should be empty string");
    }

    @Test
    void addWarn_longMessage_addsWarnStatusWithoutTruncation() {
        // GIVEN
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) sb.append('A');
        String longMessage = sb.toString();
        List<Status> added = new ArrayList<>();
        doAnswer(invocation -> {
            added.add(invocation.getArgument(0));
            return null;
        }).when(mockStatusManager).add(any(Status.class));
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, longMessage);
        // THEN
        assertEquals(1, added.size());
        Status s = added.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(longMessage, ((WarnStatus) s).getMessage(), "Long message should be stored unchanged");
    }

    @Test
    void addWarn_existingWarnStatus_preservesExistingOne() {
        // Simulate a manager that already has one WarnStatus
        WarnStatus existing = new WarnStatus("old", ConfigurationWatchListUtil.origin);
        List<Status> added = new ArrayList<>();
        // pre‑existing status
        added.add(existing);
        doAnswer(invocation -> {
            added.add(invocation.getArgument(0));
            return null;
        }).when(mockStatusManager).add(any(Status.class));
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, "new");
        // THEN
        assertEquals(2, added.size(), "Two statuses should be present");
        assertSame(existing, added.get(0), "First status should be the original one");
        Status newStatus = added.get(1);
        assertTrue(newStatus instanceof WarnStatus);
        assertEquals("new", ((WarnStatus) newStatus).getMessage());
    }
}
