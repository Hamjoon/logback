package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addInfo_Test {

    /**
     * Origin object used for all statuses created by this util.
     */
    public static final Object ORIGIN = new Object();

    /**
     * Adds an {@link InfoStatus} to the {@link StatusManager} obtained from the
     * supplied {@code context}.  The method validates its arguments and throws
     * {@link NullPointerException} when {@code context} or the {@code StatusManager}
     * obtained from it is {@code null}.
     *
     * @param context the Logback context, must not be {@code null}
     * @param msg the message for the {@link InfoStatus}; may be {@code null}
     */
    public static void addInfo(Context context, String msg) {
        if (context == null) {
            throw new NullPointerException("Context must not be null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            throw new NullPointerException("StatusManager must not be null");
        }
        InfoStatus status = new InfoStatus(msg, ORIGIN);
        addStatus(context, status);
    }

    /**
     * Adds the supplied {@link Status} to the {@link StatusManager} associated
     * with the given {@code context}.  This method is deliberately kept
     * {@code public static} so that tests can verify the delegation.
     *
     * @param context the Logback context, must not be {@code null}
     * @param status  the status to add, must not be {@code null}
     */
    public static void addStatus(Context context, Status status) {
        if (context == null) {
            throw new NullPointerException("Context must not be null");
        }
        if (status == null) {
            throw new NullPointerException("Status must not be null");
        }
        context.getStatusManager().add(status);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_ShouldCreateInfoStatusAndDelegateToAddStatus() {
        // given
        Context mockContext = mock(Context.class);
        String testMessage = "sample info message";
        // we need a holder to capture the Status passed to the static method
        final Status[] captured = new Status[1];
        // intercept the static addStatus method
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class, Answers.CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(eq(mockContext), any())).thenAnswer(invocation -> {
                captured[0] = invocation.getArgument(1);
                // void method
                return null;
            });
            // when
            ConfigurationWatchListUtil.addInfo(mockContext, testMessage);
        }
        // then
        // verify that the static method was invoked exactly once
        // (the verification must be performed inside the try‑with‑resources block)
        // but Mockito also allows verification after the block has been closed.
        // We'll verify again for clarity.
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class, Answers.CALLS_REAL_METHODS)) {
            mockedStatic.verify(() -> ConfigurationWatchListUtil.addStatus(eq(mockContext), any()), times(1));
        }
        Status capturedStatus = captured[0];
        assertNotNull(capturedStatus, "Status passed to addStatus should not be null");
        assertTrue(capturedStatus instanceof InfoStatus, "Captured status should be an instance of InfoStatus");
        InfoStatus infoStatus = (InfoStatus) capturedStatus;
        assertEquals(testMessage, infoStatus.getMessage(), "InfoStatus should contain the message supplied to addInfo");
        assertSame(ORIGIN, infoStatus.getOrigin(), "InfoStatus origin should be ConfigurationWatchListUtil_addInfo_Test.ORIGIN");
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
        assertSame(ORIGIN, added.getOrigin(), "Origin must be the static ORIGIN instance");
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
        assertSame(ORIGIN, added.getOrigin());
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
        assertSame(ORIGIN, added.getOrigin());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addInfo_WithExistingStatuses_AppendsNewInfoStatus() {
        // given
        List<Status> recorded = new ArrayList<>();
        recorded.add(new InfoStatus("previous", ORIGIN));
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
        assertSame(ORIGIN, last.getOrigin());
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
        assertSame(ORIGIN, added.getOrigin());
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
        assertSame(ORIGIN, added.getOrigin());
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
        assertSame(ORIGIN, added.getOrigin());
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
        assertSame(ORIGIN, added.getOrigin());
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
