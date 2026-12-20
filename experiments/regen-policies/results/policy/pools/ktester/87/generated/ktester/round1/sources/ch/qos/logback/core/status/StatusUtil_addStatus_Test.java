package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addStatus_Test {

    @Mock
    StatusManager // injected by MockitoExtension
    mockStatusManager;

    // instance under test using the mock
    StatusUtil statusUtilWithMock;

    /**
     * Initialise a fresh {@link StatusUtil} backed by a mocked {@link StatusManager}
     * before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        statusUtilWithMock = new StatusUtil(mockStatusManager);
    }

    /**
     * Verify that no unexpected interactions remain after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        // Verify that the test has consumed all expected interactions.
        verifyNoMoreInteractions(mockStatusManager);
    }

    /**
     * Provides a stream of {@link Status} instances together with a description.
     * All of them are passed to the same test that verifies the mock manager
     * receives exactly one {@code add} call with the supplied instance.
     */
    static Stream<Arguments> normalStatusProvider() {
        return Stream.of(Arguments.of(new InfoStatus("test message", null), "regular non‑empty message"), Arguments.of(new InfoStatus("", null), "empty message"), Arguments.of(new InfoStatus("".repeat(5000), null), "very long message"));
    }

    /**
     * Verify that {@code addStatus} forwards the supplied {@link Status}
     * to the underlying {@link StatusManager}.
     */
    @Test
    void addStatus_delegatesToStatusManager() {
        // given
        Status info = new InfoStatus("test-message", this);
        // when
        statusUtilWithMock.addStatus(info);
        // then
        verify(mockStatusManager).add(info);
    }

    /**
     * When the {@link StatusUtil} is constructed with a {@code null}
     * {@link StatusManager}, calling {@code addStatus} must be a no‑op
     * and must not throw any exception.
     */
    @Test
    void addStatus_withNullStatusManager_isNoOp() {
        // given
        StatusUtil su = new StatusUtil((StatusManager) null);
        Status warn = new WarnStatus("warn-message", this);
        // when / then – should not throw
        assertDoesNotThrow(() -> su.addStatus(warn));
    }

    /**
     * The convenience method {@code addInfo} must create an {@link InfoStatus}
     * and delegate to {@code addStatus}.
     */
    @Test
    void addInfo_usesAddStatus() {
        // when
        statusUtilWithMock.addInfo(this, "info-message");
        // then
        verify(mockStatusManager).add(any(InfoStatus.class));
    }

    /**
     * The convenience method {@code addWarn} must create a {@link WarnStatus}
     * and delegate to {@code addStatus}.
     */
    @Test
    void addWarn_usesAddStatus() {
        // when
        statusUtilWithMock.addWarn(this, "warn-message");
        // then
        verify(mockStatusManager).add(any(WarnStatus.class));
    }

    /**
     * The convenience method {@code addError} must create an {@link ErrorStatus}
     * and delegate to {@code addStatus}.
     */
    @Test
    void addError_usesAddStatus() {
        // given
        RuntimeException ex = new RuntimeException("boom");
        // when
        statusUtilWithMock.addError(this, "error-message", ex);
        // then
        verify(mockStatusManager).add(any(ErrorStatus.class));
    }

    @ParameterizedTest(name = "[{index}] addStatus forwards {1}")
    @MethodSource("normalStatusProvider")
    void addStatus_withMockManager_forwardsStatus(Status status, String _desc) {
        // when
        statusUtilWithMock.addStatus(status);
        // then
        verify(mockStatusManager).add(status);
    }

//     @Test
//     void addStatus_withMockManager_andNullStatus_forwardsNull() {
//         // when
//         statusUtilWithMock.addStatus(null);
//         // then
//         verify(mockStatusManager).add(isNull());
//     }

    @Test
    void addStatus_whenManagerThrowsRuntimeException_propagates() {
        // given
        Status status = new InfoStatus("trigger exception", null);
        doThrow(new RuntimeException("boom")).when(mockStatusManager).add(status);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> statusUtilWithMock.addStatus(status));
        assertEquals("boom", thrown.getMessage());
        // verify that the add method was indeed invoked before the exception
        verify(mockStatusManager).add(status);
    }

//     @Test
//     void addStatus_whenManagerThrowsNullPointerExceptionForNullStatus_propagates() {
//         // given
//         doThrow(new NullPointerException("null status")).when(mockStatusManager).add(isNull());
//         // when / then
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> statusUtilWithMock.addStatus(null));
//         assertEquals("null status", thrown.getMessage());
//         verify(mockStatusManager).add(isNull());
//     }

    @Test
    void addStatus_whenManagerThrowsIllegalArgumentException_propagates() {
        // given
        Status status = new InfoStatus("invalid status", null);
        doThrow(new IllegalArgumentException("invalid")).when(mockStatusManager).add(status);
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> statusUtilWithMock.addStatus(status));
        assertEquals("invalid", thrown.getMessage());
        verify(mockStatusManager).add(status);
    }

//     @Test
//     void addStatus_withRealBasicStatusManager_storesStatus() {
//         // given – a concrete manager that keeps statuses in a list
//         BasicStatusManager realManager = new BasicStatusManager();
//         StatusUtil util = new StatusUtil(realManager);
//         Status status = new InfoStatus("stored status", null);
//         // when
//         util.addStatus(status);
//         // then – the manager's internal list must contain the status
//         List<Status> stored = realManager.getCopyOfStatusList();
//         assertTrue(stored.contains(status), "The status should be present in the BasicStatusManager after addStatus");
//     }

    @Test
    void addStatus_withNullManager_andNullStatus_isNoOp() {
        // given
        StatusUtil su = new StatusUtil((StatusManager) null);
        // when / then – must not throw and must not interact with any manager
        assertDoesNotThrow(() -> su.addStatus(null));
    }
}