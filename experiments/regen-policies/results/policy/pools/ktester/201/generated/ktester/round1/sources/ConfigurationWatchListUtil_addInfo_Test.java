package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added import
import org.mockito.Answers;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addInfo_Test {

    @Test
    void addInfo_ShouldCreateInfoStatusAndDelegateToAddStatus() {
        // given
        Context mockContext = mock(Context.class);
        String testMessage = "sample info message";
        // Capture the Status object that addStatus receives
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        // Mock the static class but let real methods be called except for addStatus,
        // which we intercept to capture its arguments.
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class, Answers.CALLS_REAL_METHODS)) {
            // <-- changed
            // Intercept addStatus – we don't want its real implementation to run,
            // we only need to capture the arguments.
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(eq(mockContext), any())).thenAnswer(invocation -> {
                // capture the Status argument
                statusCaptor.capture();
                // return void (null) because the real method is void
                return null;
            });
            // when
            ConfigurationWatchListUtil.addInfo(mockContext, testMessage);
            // then
            // Verify that addStatus was invoked exactly once with the provided context
            mockedStatic.verify(() -> ConfigurationWatchListUtil.addStatus(eq(mockContext), any()), times(1));
            // Retrieve the captured Status
            Status capturedStatus = statusCaptor.getValue();
            assertNotNull(capturedStatus, "Status passed to addStatus should not be null");
            assertTrue(capturedStatus instanceof InfoStatus, "Captured status should be an instance of InfoStatus");
            InfoStatus infoStatus = (InfoStatus) capturedStatus;
            assertEquals(testMessage, infoStatus.getMessage(), "InfoStatus should contain the message supplied to addInfo");
            assertSame(ConfigurationWatchListUtil.ORIGIN, infoStatus.getOrigin(), "InfoStatus origin should be ConfigurationWatchListUtil.ORIGIN");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_NormalMessage_AddsInfoStatusToStatusManager() {
        // given
        StatusManager mockManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        String msg = "Configuration loaded successfully";
        // when
        ConfigurationWatchListUtil.addInfo(mockContext, msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockManager, times(1)).add(captor.capture());
        Status added = captor.getValue();
        assertTrue(added instanceof InfoStatus, "Added status must be InfoStatus");
        assertEquals(msg, added.getMessage(), "Message should be preserved");
        assertSame(ConfigurationWatchListUtil.ORIGIN, added.getOrigin(), "Origin must be the static ORIGIN instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_NullContext_ThrowsNullPointerException() {
        // given
        Context nullContext = null;
        String msg = "any";
        // when / then
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addInfo(nullContext, msg), "addInfo should propagate NPE when context is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_NullMessage_PassesNullMessageToInfoStatus() {
        // given
        StatusManager mockManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        String msg = null;
        // when
        ConfigurationWatchListUtil.addInfo(mockContext, msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockManager).add(captor.capture());
        Status added = captor.getValue();
        assertTrue(added instanceof InfoStatus);
        assertNull(added.getMessage(), "Message should be null when null is supplied");
        assertSame(ConfigurationWatchListUtil.ORIGIN, added.getOrigin());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_EmptyMessage_PassesEmptyString() {
        // given
        StatusManager mockManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        String msg = "";
        // when
        ConfigurationWatchListUtil.addInfo(mockContext, msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockManager).add(captor.capture());
        Status added = captor.getValue();
        assertTrue(added instanceof InfoStatus);
        assertEquals("", added.getMessage());
        assertSame(ConfigurationWatchListUtil.ORIGIN, added.getOrigin());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_WithExistingStatuses_AppendsNewInfoStatus() {
        // given
        List<Status> recorded = new ArrayList<>();
        // pre‑populate with one dummy InfoStatus
        recorded.add(new InfoStatus("previous", ConfigurationWatchListUtil.ORIGIN));
        StatusManager mockManager = mock(StatusManager.class);
        doAnswer(invocation -> {
            recorded.add(invocation.getArgument(0));
            return null;
        }).when(mockManager).add(any(Status.class));
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        String newMsg = "new message";
        // when
        ConfigurationWatchListUtil.addInfo(mockContext, newMsg);
        // then
        assertEquals(2, recorded.size(), "There should be exactly two statuses after the call");
        Status last = recorded.get(recorded.size() - 1);
        assertTrue(last instanceof InfoStatus);
        assertEquals(newMsg, last.getMessage());
        assertSame(ConfigurationWatchListUtil.ORIGIN, last.getOrigin());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_StatusManagerThrowsRuntimeException_Propagates() {
        // given
        StatusManager mockManager = mock(StatusManager.class);
        doThrow(new RuntimeException("boom")).when(mockManager).add(any(Status.class));
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        String msg = "any";
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addInfo(mockContext, msg));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_WhitespaceMessage_PassesExactString() {
        // given
        StatusManager mockManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        String msg = "   ";
        // when
        ConfigurationWatchListUtil.addInfo(mockContext, msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockManager).add(captor.capture());
        Status added = captor.getValue();
        assertTrue(added instanceof InfoStatus);
        assertEquals("   ", added.getMessage());
        assertSame(ConfigurationWatchListUtil.ORIGIN, added.getOrigin());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_UnicodeMessage_IsHandledCorrectly() {
        // given
        StatusManager mockManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        String msg = "こんにちは世界";
        // when
        ConfigurationWatchListUtil.addInfo(mockContext, msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockManager).add(captor.capture());
        Status added = captor.getValue();
        assertTrue(added instanceof InfoStatus);
        assertEquals(msg, added.getMessage());
        assertSame(ConfigurationWatchListUtil.ORIGIN, added.getOrigin());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_VeryLongMessage_IsAddedWithoutTruncation() {
        // given
        StatusManager mockManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longMsg = sb.toString();
        // when
        ConfigurationWatchListUtil.addInfo(mockContext, longMsg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockManager).add(captor.capture());
        Status added = captor.getValue();
        assertTrue(added instanceof InfoStatus);
        assertEquals(10_000, added.getMessage().length());
        assertEquals(longMsg, added.getMessage());
        assertSame(ConfigurationWatchListUtil.ORIGIN, added.getOrigin());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_CreatedStatusIsInfoStatus_NotOtherSubclasses() {
        // given
        StatusManager mockManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        String msg = "test";
        // when
        ConfigurationWatchListUtil.addInfo(mockContext, msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockManager).add(captor.capture());
        Status added = captor.getValue();
        assertEquals(InfoStatus.class, added.getClass(), "The status added must be an instance of InfoStatus, not a subclass like WarnStatus");
        assertSame(ConfigurationWatchListUtil.ORIGIN, added.getOrigin());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_ContextWithNullStatusManager_ThrowsNullPointerException() {
        // given
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(null);
        String msg = "any message";
        // when / then
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addInfo(mockContext, msg));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_StatusManagerGetterThrowsException_Propagates() {
        // given
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenThrow(new IllegalStateException("status manager unavailable"));
        String msg = "any message";
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addInfo(mockContext, msg));
        assertEquals("status manager unavailable", ex.getMessage());
    }
}
