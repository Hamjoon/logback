package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusListenerAsList_addStatusEvent_Test {

    /**
     * Instance under test.
     */
    private StatusListenerAsList listener;

    /**
     * A mock {@link Status} used in the tests.
     */
    @Mock
    private Status mockStatus;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh listener for each test.
        listener = new StatusListenerAsList();
    }

    /**
     * Supplies different collections of mock {@link Status} objects for the
     * parameterized test.
     */
    static Stream<List<Status>> statusProvider() {
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        return Stream.of(// single element
        List.of(s1), // two elements
        List.of(s1, s2), // three elements
        List.of(s1, s2, s3));
    }

    @Test
    void addStatusEvent_shouldAddStatusToInternalList() {
        // given
        // mockStatus is already created by @Mock
        // when
        listener.addStatusEvent(mockStatus);
        // then
        List<Status> statusList = listener.getStatusList();
        assertNotNull(statusList, "The internal status list should not be null");
        assertEquals(1, statusList.size(), "The list should contain exactly one element after addStatusEvent");
        assertSame(mockStatus, statusList.get(0), "The stored status should be the same instance that was added");
    }

    @Test
    void addStatusEvent_multipleCalls_accumulatesStatuses() {
        // given
        Status anotherMock = mock(Status.class);
        // when
        listener.addStatusEvent(mockStatus);
        listener.addStatusEvent(anotherMock);
        // then
        List<Status> statusList = listener.getStatusList();
        assertEquals(2, statusList.size(), "The list should contain two elements after two addStatusEvent calls");
        assertSame(mockStatus, statusList.get(0), "First element should be the first status added");
        assertSame(anotherMock, statusList.get(1), "Second element should be the second status added");
    }

    @Test
    void addStatusEvent_nullStatus_isStoredAsNull() {
        // when
        listener.addStatusEvent(null);
        // then
        List<Status> statusList = listener.getStatusList();
        assertEquals(1, statusList.size(), "The list should contain one element after adding null");
        assertNull(statusList.get(0), "The stored element should be null");
    }

    /**
     * Parameterized test that adds a variable number of {@link Status} instances
     * and checks that the internal list preserves order and size.
     */
    @ParameterizedTest
    @MethodSource("statusProvider")
    void addStatusEvent_parameterized_multipleStatuses(List<Status> statusesToAdd) {
        // when: add each status from the supplied list
        statusesToAdd.forEach(listener::addStatusEvent);
        // then
        List<Status> stored = listener.getStatusList();
        assertEquals(statusesToAdd.size(), stored.size(), "Stored list size must match number of added statuses");
        // Verify order preservation
        for (int i = 0; i < statusesToAdd.size(); i++) {
            assertSame(statusesToAdd.get(i), stored.get(i), "Element at index " + i + " should be the same instance that was added");
        }
    }
}
