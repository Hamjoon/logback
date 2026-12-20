package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusUtil_contextHasStatusListener_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks – @Mock fields are already handled by MockitoExtension,
        // but we reset them to guarantee a clean state for each test.
        MockitoAnnotations.openMocks(this);
        // Default behaviour: context returns the mocked status manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference
        reset(mockContext, mockStatusManager);
    }

    /**
     * Supplies non‑empty listener lists for the parameterized test.
     *
     * @return a stream of lists, each containing mock {@link StatusListener}s
     */
    private static Stream<List<StatusListener>> nonEmptyListenerLists() {
        // single listener case
        StatusListener single = mock(StatusListener.class);
        // multiple listeners case
        StatusListener first = mock(StatusListener.class);
        StatusListener second = mock(StatusListener.class);
        StatusListener third = mock(StatusListener.class);
        return Stream.of(Collections.singletonList(single), Arrays.asList(first, second, third));
    }

    @Test
    void whenStatusManagerIsNull_thenReturnsFalse() {
        // given: Context returns null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        // when
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // then
        assertFalse(result, "Expected false when StatusManager is null");
    }

    @Test
    void whenListenerListIsNull_thenReturnsFalse() {
        // given: StatusManager returns null listener list
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(null);
        // when
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // then
        assertFalse(result, "Expected false when listener list is null");
    }

    @Test
    void whenListenerListIsEmpty_thenReturnsFalse() {
        // given: StatusManager returns an empty listener list
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(Collections.emptyList());
        // when
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // then
        assertFalse(result, "Expected false when listener list is empty");
    }

    @Test
    void whenListenerListHasElements_thenReturnsTrue() {
        // given
        StatusListener dummyListener = mock(StatusListener.class);
        List<StatusListener> listeners = Collections.singletonList(dummyListener);
        when(mockStatusManager.getCopyOfStatusListenerList()).thenReturn(listeners);
        // when
        boolean result = StatusUtil.contextHasStatusListener(mockContext);
        // then
        assertTrue(result, "Expected true when listener list contains at least one listener");
    }
}
