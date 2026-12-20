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
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addWarn_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Whenever the context asks for its StatusManager, return the mocked one.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to avoid cross‑test interference.
        clearInvocations(mockContext, mockStatusManager);
    }

    private static Stream<Arguments> provideMessagesForNormalBehaviour() {
        return Stream.of(// null message
        Arguments.of((String) null), // empty string
        Arguments.of(""), // special characters
        Arguments.of("Error: \n\t\u2603"));
    }

    @Test
    void addWarn_ShouldCreateAndAddWarnStatusToContext() {
        // GIVEN
        String warningMessage = "configuration file missing";
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, warningMessage);
        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof WarnStatus, "The added status should be an instance of WarnStatus");
        assertEquals(warningMessage, capturedStatus.getMessage(), "The WarnStatus must contain the original warning message");
        // Verify that the origin of the status is the singleton instance used by the util class.
        assertSame(ConfigurationWatchListUtil.origin, capturedStatus.getOrigin(), "The origin of the WarnStatus should be ConfigurationWatchListUtil.origin");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests for normal message handling (null, empty, etc.) *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg=''{0}''")
    @MethodSource("provideMessagesForNormalBehaviour")
    void addWarn_WithVariousMessages_ShouldCreateWarnStatus(String msg) {
        // GIVEN
        // (mockContext and mockStatusManager are already prepared by @BeforeEach)
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, msg);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof WarnStatus, "Status must be a WarnStatus");
        assertEquals(msg, status.getMessage(), "The WarnStatus message must match the supplied argument (including null/empty)");
        assertSame(ConfigurationWatchListUtil.origin, status.getOrigin(), "Origin must be ConfigurationWatchListUtil.origin");
    }

    /* --------------------------------------------------------------------- *
     *  Null context – expect NullPointerException                         *
     * --------------------------------------------------------------------- */
    @Test
    void addWarn_NullContext_ShouldThrowNPE() {
        // GIVEN
        Context nullContext = null;
        String anyMessage = "any";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(nullContext, anyMessage), "Passing a null Context must result in NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Context with a null StatusManager – expect NullPointerException    *
     * --------------------------------------------------------------------- */
    @Test
    void addWarn_ContextWithNullStatusManager_ShouldThrowNPE() {
        // GIVEN
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(null);
        String msg = "any message";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(ctx, msg), "When the Context returns a null StatusManager, addWarn should propagate NPE");
    }

    /* --------------------------------------------------------------------- *
     *  Context.getStatusManager() throws an exception – propagate it      *
     * --------------------------------------------------------------------- */
    @Test
    void addWarn_ContextGetStatusManagerThrows_ShouldPropagateException() {
        // GIVEN
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenThrow(new IllegalStateException("boom"));
        String msg = "any";
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addWarn(ctx, msg));
        assertEquals("boom", ex.getMessage(), "The original exception from getStatusManager must be propagated");
    }

    /* --------------------------------------------------------------------- *
     *  StatusManager.add throws RuntimeException – propagate it            *
     * --------------------------------------------------------------------- */
    @Test
    void addWarn_FailingStatusManager_ShouldPropagateRuntimeException() {
        // GIVEN
        doThrow(new RuntimeException("status manager failure")).when(mockStatusManager).add(any(Status.class));
        String msg = "any";
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addWarn(mockContext, msg));
        assertEquals("status manager failure", ex.getMessage(), "RuntimeException from StatusManager.add must be propagated");
    }

    /* --------------------------------------------------------------------- *
     *  Counting StatusManager – verify two distinct WarnStatus objects     *
     * --------------------------------------------------------------------- */
    @Test
    void addWarn_TwoCalls_CountingStatusManager_ShouldRecordTwoDistinctStatuses() {
        // GIVEN
        List<Status> recorded = new ArrayList<>();
        StatusManager countingManager = mock(StatusManager.class);
        // Record every status that is added.
        doAnswer(invocation -> {
            recorded.add(invocation.getArgument(0));
            return null;
        }).when(countingManager).add(any(Status.class));
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(countingManager);
        // WHEN
        ConfigurationWatchListUtil.addWarn(ctx, "first");
        ConfigurationWatchListUtil.addWarn(ctx, "second");
        // THEN
        assertEquals(2, recorded.size(), "Exactly two statuses should have been added");
        Status first = recorded.get(0);
        Status second = recorded.get(1);
        assertTrue(first instanceof WarnStatus && second instanceof WarnStatus, "Both recorded statuses must be WarnStatus instances");
        assertEquals("first", first.getMessage());
        assertEquals("second", second.getMessage());
        assertSame(ConfigurationWatchListUtil.origin, first.getOrigin(), "Origin of first status must be the static origin");
        assertSame(ConfigurationWatchListUtil.origin, second.getOrigin(), "Origin of second status must be the static origin");
        // Ensure they are distinct objects.
        assertNotSame(first, second, "Two separate WarnStatus instances must be created");
    }

    /* --------------------------------------------------------------------- *
     *  No‑op StatusManager – method should complete silently                *
     * --------------------------------------------------------------------- */
    @Test
    void addWarn_NoOpStatusManager_ShouldCompleteWithoutException() {
        // GIVEN
        // A mock StatusManager that does nothing (default behaviour of a mock).
        // No special stubbing required.
        String msg = "no-op";
        // WHEN / THEN – simply ensure no exception is thrown.
        assertDoesNotThrow(() -> ConfigurationWatchListUtil.addWarn(mockContext, msg));
        // Verify that add was indeed called once (even though it does nothing).
        verify(mockStatusManager, times(1)).add(any(Status.class));
    }
}
