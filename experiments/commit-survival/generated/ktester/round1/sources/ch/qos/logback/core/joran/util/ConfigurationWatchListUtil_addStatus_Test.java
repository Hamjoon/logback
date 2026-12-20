package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addStatus_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    // Holds the original System.out so we can restore it after the test that captures output
    private final PrintStream originalOut = System.out;

    private ByteArrayOutputStream outContent;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (already handled by MockitoExtension, but kept for clarity)
        MockitoAnnotations.openMocks(this);
        // Default behaviour: a non‑null context returns a non‑null StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockContext, mockStatusManager);
        // Restore System.out if it was redirected
        System.setOut(originalOut);
    }

    @Test
    void addStatus_nullContext_printsMessageAndReturns() {
        // Capture System.out
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        // Call the method with a null context
        ConfigurationWatchListUtil.addStatus(null, mock(Status.class));
        // Verify that the expected message was printed
        String output = outContent.toString().trim();
        assertTrue(output.contains("Null context in"), "Expected a message about a null context, got: " + output);
        // No interaction with any mock should have occurred
        verifyNoInteractions(mockContext, mockStatusManager);
    }

    @Test
    void addStatus_nullStatusManager_returnsSilently() {
        // Context returns null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        Status dummyStatus = mock(Status.class);
        ConfigurationWatchListUtil.addStatus(mockContext, dummyStatus);
        // Since the StatusManager is null, add(...) must never be called
        // ensure the call was made
        verify(mockContext).getStatusManager();
        verifyNoMoreInteractions(mockContext, dummyStatus);
    }

    @Test
    void addStatus_validContext_addsStatusToManager() {
        Status dummyStatus = mock(Status.class);
        ConfigurationWatchListUtil.addStatus(mockContext, dummyStatus);
        // Verify that the status manager's add method was invoked exactly once with the given status
        verify(mockContext).getStatusManager();
        verify(mockStatusManager).add(dummyStatus);
        verifyNoMoreInteractions(mockStatusManager);
    }

    @Test
    void addStatus_nullStatus_forwardsNullToManager() {
        // The manager should receive a null status; no guarding is performed.
        ConfigurationWatchListUtil.addStatus(mockContext, null);
        verify(mockContext).getStatusManager();
        verify(mockStatusManager).add((Status) null);
        verifyNoMoreInteractions(mockStatusManager);
    }

    @Test
    void addStatus_nullStatus_managerThrowsNullPointerException_propagates() {
        // Configure the mock manager to throw NPE when add(null) is invoked.
        doThrow(new NullPointerException("null status manager add")).when(mockStatusManager).add((Status) null);
        // The NullPointerException should propagate out of addStatus.
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, null));
        assertEquals("null status manager add", ex.getMessage());
    }

    @Test
    void addStatus_statusManagerThrowsIllegalStateException_propagates() {
        // Arrange a status that will be passed to the manager.
        WarnStatus status = new WarnStatus("boom", null);
        // Mock the manager to throw IllegalStateException on add.
        doThrow(new IllegalStateException("boom")).when(mockStatusManager).add(status);
        // Verify that the exception bubbles up.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, status));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void addStatus_realContext_statusIsStored() {
        // Use a real ContextBase (which creates a BasicStatusManager internally).
        ContextBase realContext = new ContextBase();
        InfoStatus infoStatus = new InfoStatus("real context info", null);
        // Call the method under test.
        ConfigurationWatchListUtil.addStatus(realContext, infoStatus);
        // Verify that the status appears in the underlying manager's list.
        StatusManager sm = realContext.getStatusManager();
        assertNotNull(sm, "StatusManager should not be null for a real ContextBase");
        assertTrue(sm.getCopyOfStatusList().contains(infoStatus), "The InfoStatus should have been added to the real StatusManager");
    }

    @Test
    void addStatus_realContext_duplicateStatusAddsTwoEntries() {
        ContextBase realContext = new ContextBase();
        WarnStatus warnStatus = new WarnStatus("duplicate", null);
        // First addition.
        ConfigurationWatchListUtil.addStatus(realContext, warnStatus);
        // Second addition with the same instance.
        ConfigurationWatchListUtil.addStatus(realContext, warnStatus);
        // Expect two entries (the manager does not deduplicate).
        StatusManager sm = realContext.getStatusManager();
        long count = sm.getCopyOfStatusList().stream().filter(s -> s == warnStatus).count();
        assertEquals(2L, count, "Expected two occurrences of the same WarnStatus instance");
    }

    @Test
    void addStatus_customStatusManagerNoOpCompletesSilently() {
        // Create a custom StatusManager that simply ignores add calls.
        StatusManager noOpManager = mock(StatusManager.class);
        // No stubbing needed – the default behaviour of a mock is a no‑op for void methods.
        // Context returns the custom manager.
        when(mockContext.getStatusManager()).thenReturn(noOpManager);
        WarnStatus status = new WarnStatus("no‑op", null);
        // Should complete without throwing.
        assertDoesNotThrow(() -> ConfigurationWatchListUtil.addStatus(mockContext, status));
        // Verify that add was indeed invoked (even though it does nothing).
        verify(mockContext).getStatusManager();
        verify(noOpManager).add(status);
        verifyNoMoreInteractions(noOpManager);
    }

    @Test
    void addStatus_contextGetStatusManagerThrows_propagatesException() {
        // Configure the mock context to throw when getStatusManager() is called.
        when(mockContext.getStatusManager()).thenThrow(new IllegalArgumentException("bad context"));
        WarnStatus status = new WarnStatus("msg", null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, status));
        assertEquals("bad context", ex.getMessage());
    }

    @Test
    void addStatus_statusManagerAddThrowsNullPointerException_propagates() {
        WarnStatus status = new WarnStatus("msg", null);
        // Mock manager to throw NPE on add.
        doThrow(new NullPointerException("null status manager add")).when(mockStatusManager).add(status);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, status));
        assertEquals("null status manager add", ex.getMessage());
    }

    @Test
    void addStatus_statusManagerAddThrowsAssertionError_propagates() {
        WarnStatus status = new WarnStatus("msg", null);
        // Mock manager to throw AssertionError on add.
        doThrow(new AssertionError("critical failure")).when(mockStatusManager).add(status);
        AssertionError err = assertThrows(AssertionError.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, status));
        assertEquals("critical failure", err.getMessage());
    }
}
