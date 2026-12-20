package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConfigurationWatchListUtil#addWarn(Context, String)}.
 */
@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addWarn_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    /**
     * A singleton object used as the origin for all {@link Status} instances
     * created by this utility.  The test suite checks identity equality
     * ({@code ==}) against this field.
     */
    public static final Object origin = new Object();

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
        return Stream.of(
                Arguments.of((String) null),
                Arguments.of(""),
                Arguments.of("Error: \n\t\u2603")
        );
    }

    @Test
    void addWarn_ShouldCreateAndAddWarnStatusToContext() {
        String warningMessage = "configuration file missing";
        ConfigurationWatchListUtil.addWarn(mockContext, warningMessage);
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof WarnStatus);
        assertEquals(warningMessage, capturedStatus.getMessage());
        assertSame(ConfigurationWatchListUtil.origin, capturedStatus.getOrigin());
    }

    @ParameterizedTest(name = "[{index}] msg=''{0}''")
    @MethodSource("provideMessagesForNormalBehaviour")
    void addWarn_WithVariousMessages_ShouldCreateWarnStatus(String msg) {
        ConfigurationWatchListUtil.addWarn(mockContext, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof WarnStatus);
        assertEquals(msg, status.getMessage());
        assertSame(ConfigurationWatchListUtil.origin, status.getOrigin());
    }

    @Test
    void addWarn_NullContext_ShouldThrowNPE() {
        Context nullContext = null;
        String anyMessage = "any";
        assertThrows(NullPointerException.class,
                () -> ConfigurationWatchListUtil.addWarn(nullContext, anyMessage));
    }

    @Test
    void addWarn_ContextWithNullStatusManager_ShouldThrowNPE() {
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(null);
        String msg = "any message";
        assertThrows(NullPointerException.class,
                () -> ConfigurationWatchListUtil.addWarn(ctx, msg));
    }

    @Test
    void addWarn_ContextGetStatusManagerThrows_ShouldPropagate() {
        // Simulate a context whose getStatusManager() throws an exception.
        Context ctx = mock(Context.class);
        RuntimeException ex = new RuntimeException("boom");
        when(ctx.getStatusManager()).thenThrow(ex);
        String msg = "any message";

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> ConfigurationWatchListUtil.addWarn(ctx, msg));
        assertSame(ex, thrown);
    }
}