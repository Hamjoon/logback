package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collections;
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
        // By default the context returns the mocked status manager.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to keep them independent.
        reset(mockContext, mockStatusManager);
    }

    @Test
    void whenStatusManagerIsNull_thenReturnsFalse() {
        // GIVEN
        when(mockContext.getStatusManager()).thenReturn(null);
        // WHEN
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // THEN
        assertFalse(result, "Expected false when StatusManager is null");
    }

    @Test
    void whenListenerListIsNull_thenReturnsFalse() {
        // GIVEN
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(null);
        // WHEN
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // THEN
        assertFalse(result, "Expected false when listener list is null");
    }

    @Test
    void whenListenerListIsEmpty_thenReturnsFalse() {
        // GIVEN
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());
        // WHEN
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // THEN
        assertFalse(result, "Expected false when listener list is empty");
    }

    @Test
    void whenListenerListHasElements_thenReturnsTrue() {
        // GIVEN
        List<StatusListener> listeners = new ArrayList<>();
        // add a dummy listener
        listeners.add(mock(StatusListener.class));
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(listeners);
        // WHEN
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // THEN
        assertTrue(result, "Expected true when listener list contains at least one element");
    }

    /**
     * Verify that a {@code null} Context argument causes a {@link NullPointerException}.
     *
     * The implementation dereferences the argument immediately
     * (calls {@code context.getStatusManager()}), so passing {@code null}
     * must result in an NPE.
     */
    @Test
    void whenContextIsNull_thenThrowsNullPointerException() {
        // GIVEN: a null context reference
        Context nullContext = null;
        // WHEN / THEN: invoking the method should throw NullPointerException
        assertThrows(NullPointerException.class, () -> StatusUtil.contextHasStatusListener(nullContext), "Expected NullPointerException when Context is null");
    }
}
