package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_contextHasStatusListener_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @BeforeEach
    void setupBeforeEach() {
        // By default the context returns the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests
        reset(mockContext, mockStatusManager);
    }

    @Test
    void shouldReturnFalseWhenStatusManagerIsNull() {
        // given
        when(mockContext.getStatusManager()).thenReturn(null);
        // when
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // then
        assertFalse(result, "Expected false when StatusManager is null");
    }

    @Test
    void shouldReturnFalseWhenListenerListIsNull() {
        // given
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(null);
        // when
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // then
        assertFalse(result, "Expected false when listener list is null");
    }

    @Test
    void shouldReturnFalseWhenListenerListIsEmpty() {
        // given
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(new ArrayList<>());
        // when
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // then
        assertFalse(result, "Expected false when listener list is empty");
    }

    @Test
    void shouldReturnTrueWhenListenerListIsNonEmpty() {
        // given
        List<StatusListener> listeners = new ArrayList<>();
        listeners.add(mock(StatusListener.class));
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(listeners);
        // when
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // then
        assertTrue(result, "Expected true when listener list contains at least one listener");
    }

    /**
     * Test case: Passing a {@code null} Context should result in a
     * {@link NullPointerException} because the method dereferences the argument
     * without a null‑check.
     */
    @Test
    void testContextHasStatusListener_NullContext() {
        assertThrows(NullPointerException.class, () -> StatusUtil.contextHasStatusListener(null), "Expected NullPointerException when Context is null");
    }

    /**
     * Test case: The Context throws an {@link IllegalStateException} while
     * retrieving the StatusManager. The method must not catch it; it should
     * propagate unchanged.
     */
    @Test
    void testContextHasStatusListener_StatusManagerThrows() {
        // given
        when(mockContext.getStatusManager()).thenThrow(new IllegalStateException("boom"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusUtil.contextHasStatusListener(mockContext), "Expected IllegalStateException to propagate from getStatusManager()");
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Test case: The StatusManager throws an {@link IllegalStateException}
     * while executing {@code getCopyOfStatusListenerList()}. The exception must
     * propagate unchanged.
     */
    @Test
    void testContextHasStatusListener_GetCopyThrows() {
        // given
        when(mockStatusManager.getCopyOfStatusListenerList()).thenThrow(new IllegalStateException("list error"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusUtil.contextHasStatusListener(mockContext), "Expected IllegalStateException to propagate from getCopyOfStatusListenerList()");
        assertEquals("list error", ex.getMessage());
    }

    /**
     * Test case: The list returned by {@code getCopyOfStatusListenerList()}
     * throws {@link UnsupportedOperationException} when {@code size()} is called.
     * The method should let the exception bubble up.
     */
    @Test
    void testContextHasStatusListener_ListSizeThrows() {
        // given
        @SuppressWarnings("unchecked")
        List<StatusListener> faultyList = mock(List.class);
        when(faultyList.size()).thenThrow(new UnsupportedOperationException("size not supported"));
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(faultyList);
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> StatusUtil.contextHasStatusListener(mockContext), "Expected UnsupportedOperationException to propagate from list.size()");
        assertEquals("size not supported", ex.getMessage());
    }
}
