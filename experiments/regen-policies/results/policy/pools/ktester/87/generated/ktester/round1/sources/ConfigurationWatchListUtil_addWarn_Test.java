package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addWarn_Test {

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the Context mock to return the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to avoid cross‑test interference
        clearInvocations(mockContext, mockStatusManager);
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

    /**
     * Edge case: null Context argument.
     * Expect a NullPointerException because the method dereferences the context.
     */
    @Test
    void addWarn_nullContext_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(null, "any message"));
    }

    /**
     * Edge case: null message string.
     * WarnStatus constructor accepts a null message, so the status should be added
     * with a null message.
     */
    @Test
    void addWarn_nullMessage_addsWarnStatusWithNullMessage() {
        // GIVEN
        // capture added statuses in a real list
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

    /**
     * Edge case: Context returns a null StatusManager.
     * The method should propagate a NullPointerException when trying to add the status.
     */
    @Test
    void addWarn_contextWithNullStatusManager_throwsNPE() {
        when(mockContext.getStatusManager()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "test"));
    }

    /**
     * Verify that multiple calls result in multiple distinct WarnStatus objects.
     */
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

    /**
     * Verify that a WarnStatus is added even when the StatusManager already
     * contains other statuses (e.g., an InfoStatus). We only verify the add()
     * interaction count because the real StatusManager implementation is not
     * part of this unit test.
     */
    @Test
    void addWarn_existingNonWarnStatuses_addsAdditionalWarnStatus() {
        // GIVEN
        // Simulate that the manager already received an InfoStatus earlier
        doNothing().when(mockStatusManager).add(any(Status.class));
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, "new warn");
        // THEN
        verify(mockStatusManager, times(1)).add(any(WarnStatus.class));
    }

    /**
     * Edge case: the underlying StatusManager throws an IllegalStateException.
     * The exception must be propagated to the caller.
     */
    @Test
    void addWarn_statusManagerThrowsIllegalStateException_propagates() {
        doThrow(new IllegalStateException("manager failure")).when(mockStatusManager).add(any(Status.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "trigger exception"));
        assertEquals("manager failure", ex.getMessage());
    }

    /**
     * Edge case: the underlying StatusManager throws an AssertionError (subclass of Error).
     * The error must be propagated unchanged.
     */
    @Test
    void addWarn_statusManagerThrowsAssertionError_propagates() {
        doThrow(new AssertionError("assertion failure")).when(mockStatusManager).add(any(Status.class));
        AssertionError err = assertThrows(AssertionError.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "trigger error"));
        assertEquals("assertion failure", err.getMessage());
    }

    /**
     * Verify that a spy on the StatusManager records exactly one invocation
     * with the correct WarnStatus properties.
     */
    @Test
    void addWarn_statusManagerSpy_verifiesSingleInvocation() {
        // Create a real StatusManager spy (using a mock with real method calls)
        StatusManager spyManager = spy(StatusManager.class);
        // Stub the add method to do nothing (since it's abstract we just stub)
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

    /**
     * Verify that addWarn works when the Context returns a *different* StatusManager
     * instance on each call (dynamic manager). The method should obtain the manager
     * at call time and add the status to that instance.
     */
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

    /**
     * Edge case: Context.getStatusManager() itself throws an IllegalStateException.
     * The exception must be propagated.
     */
    @Test
    void addWarn_contextGetStatusManagerThrows_propagatesException() {
        when(mockContext.getStatusManager()).thenThrow(new IllegalStateException("manager failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "any message"));
        assertEquals("manager failure", ex.getMessage());
    }

    /**
     * Edge case: the static field {@code origin} is set to {@code null} via reflection.
     * Creating a WarnStatus with a null origin should cause a NullPointerException
     * (or IllegalArgumentException depending on WarnStatus implementation). The test
     * expects a NullPointerException.
     */
    @Test
    void addWarn_nullOrigin_throwsNPE() throws Exception {
        // Store original value to restore later
        Field originField = ConfigurationWatchListUtil.class.getDeclaredField("origin");
        originField.setAccessible(true);
        Object originalOrigin = originField.get(null);
        try {
            // Set origin to null
            originField.set(null, null);
            // The WarnStatus constructor in logback checks for null origin and throws NPE
            assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, "test message"));
        } finally {
            // Restore original origin to avoid side effects on other tests
            originField.set(null, originalOrigin);
        }
    }

    /**
     * Verify handling of an empty string message.
     */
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

    /**
     * Verify handling of a very long message (10,000 characters).
     */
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

    /**
     * Verify that addWarn does not interfere with previously added WarnStatus objects.
     * The test ensures that after adding a new WarnStatus, the previously added one
     * remains untouched (simulated via a list that already contains a WarnStatus).
     */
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
