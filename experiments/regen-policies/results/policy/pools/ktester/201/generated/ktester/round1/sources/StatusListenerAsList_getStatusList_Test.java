package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusListenerAsList_getStatusList_Test {

    /**
     * Instance of the class under test.
     */
    private StatusListenerAsList listener;

    /**
     * A mock {@link Status} that can be reused in several tests.
     */
    @Mock
    private Status mockStatus;

    /**
     * Create a fresh instance before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        listener = new StatusListenerAsList();
    }

    /**
     * The list returned by {@code getStatusList()} should be empty on a new instance.
     */
    @Test
    void shouldReturnEmptyListWhenNoStatusAdded() {
        // given – a freshly created listener (handled in @BeforeEach)
        // when
        var statusList = listener.getStatusList();
        // then
        assertNotNull(statusList, "The returned list must not be null");
        assertTrue(statusList.isEmpty(), "The list should be empty for a new listener");
    }

    /**
     * The list returned by {@code getStatusList()} must be mutable and reflect modifications.
     */
    @Test
    void shouldReturnMutableListThatReflectsChanges() {
        // given
        var statusList = listener.getStatusList();
        assertTrue(statusList.isEmpty(), "Precondition: list starts empty");
        // when – add a mock Status directly to the list
        Status mockStatus = mock(Status.class);
        statusList.add(mockStatus);
        // then – the same list instance now contains the added element
        assertEquals(1, statusList.size(), "List should contain exactly one element after addition");
        assertSame(mockStatus, statusList.get(0), "The element stored should be the mock that was added");
    }

    /**
     * Subsequent calls to {@code getStatusList()} must return the same list instance.
     */
    @Test
    void shouldReturnSameListInstanceOnRepeatedCalls() {
        // when
        List<Status> firstCall = listener.getStatusList();
        List<Status> secondCall = listener.getStatusList();
        // then
        assertSame(firstCall, secondCall, "Multiple invocations should return the identical list object");
    }

    /**
     * Adding a status via {@code addStatusEvent} should make it appear in the list returned by {@code getStatusList()}.
     */
    @Test
    void shouldCollectStatusViaAddStatusEvent() {
        // when
        listener.addStatusEvent(mockStatus);
        // then
        List<Status> statusList = listener.getStatusList();
        assertEquals(1, statusList.size(), "List should contain one element after addStatusEvent");
        assertSame(mockStatus, statusList.get(0), "The stored element must be the one supplied to addStatusEvent");
    }

    /**
     * Parameterised test that adds a varying number of {@link Status} objects via
     * {@code addStatusEvent} and verifies the list size matches the number added.
     *
     * @param count number of status objects to add
     */
    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 3, 5 })
    void shouldAccuratelyTrackMultipleAddedStatuses(int count) {
        // given – create distinct mock Status objects
        for (int i = 0; i < count; i++) {
            Status status = mock(Status.class, "status-" + i);
            listener.addStatusEvent(status);
        }
        // when
        List<Status> statusList = listener.getStatusList();
        // then
        assertEquals(count, statusList.size(), "The list size must equal the number of added Status objects");
        // additionally verify that each element is the exact mock we added
        for (int i = 0; i < count; i++) {
            assertEquals("status-" + i, statusList.get(i).toString(), "Element at index " + i + " should be the mock added at that position");
        }
    }
}
