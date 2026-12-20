package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StatusListenerAsList_addStatusEvent_Test {

    private StatusListenerAsList listener;

    @Mock
    private Status mockStatus;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        listener = new StatusListenerAsList();
    }

    @AfterEach
    void teardownAfterEach() {
        listener = null;
    }

    /**
     * Creates a simple {@link Status} implementation used for assertions.
     */
    private static Status newSimpleStatus(String level, String message) {
        // Return a Mockito mock; the level and message are irrelevant for the
        // current test suite, but the parameters are kept to preserve the
        // original method signature.
        return mock(Status.class);
    }

    /**
     * Generates a list of distinct {@link Status} objects indexed by i.
     */
    private static List<Status> generateStatuses(int count) {
        List<Status> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(newSimpleStatus("LEVEL-" + i, "Message-" + i));
        }
        return list;
    }

    /* --------------------------------------------------------------------- *
     *  Group: Add Multiple Distinct Statuses – two sequential cases.
     *  Implemented as a parameterized test where the second case re‑uses the
     *  listener state from the first case (by feeding the same listener instance).
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> distinctStatusesProvider() {
        // first argument: the status to add
        // second argument: expected size after the addition
        // third argument: expected index of the added status
        // fourth argument: description (used only for readability)
        return Stream.of(Arguments.of(newSimpleStatus("WARN", "First"), 1, 0, "first distinct status"), Arguments.of(newSimpleStatus("ERROR", "Second"), 2, 1, "second distinct status"));
    }

    @Test
    void addStatusEvent_ShouldAddStatusToInternalList() {
        // when
        listener.addStatusEvent(mockStatus);
        // then
        assertNotNull(listener.getStatusList(), "Status list should not be null");
        assertEquals(1, listener.getStatusList().size(), "Status list size should be 1 after adding a status");
        assertSame(mockStatus, listener.getStatusList().get(0), "The status stored in the list should be the same instance that was added");
    }

    @Test
    void addStatusEvent_MultipleCalls_ShouldAccumulateStatusesInOrder() {
        // given
        Status secondStatus = mock(Status.class);
        // when
        listener.addStatusEvent(mockStatus);
        listener.addStatusEvent(secondStatus);
        // then
        assertEquals(2, listener.getStatusList().size(), "Status list size should reflect the number of added events");
        assertSame(mockStatus, listener.getStatusList().get(0), "First added status should be at index 0");
        assertSame(secondStatus, listener.getStatusList().get(1), "Second added status should be at index 1");
    }

    @Test
    void addStatusEvent_NullStatus_ShouldAddNullToList() {
        // when
        listener.addStatusEvent(null);
        // then
        assertEquals(1, listener.getStatusList().size(), "List should contain one element even if the added status is null");
        assertNull(listener.getStatusList().get(0), "The element stored should be null when a null status is added");
    }

    /**
     * Group: Initial Empty List
     */
    @Test
    void initialEmptyList_ShouldContainNoStatuses() {
        assertNotNull(listener.getStatusList(), "Status list should be instantiated");
        assertTrue(listener.getStatusList().isEmpty(), "A newly created StatusListenerAsList must have an empty status list");
    }

    /**
     * Group: Add Single Status
     */
    @Test
    void addSingleStatus_ShouldStoreProvidedStatusAtIndexZero() {
        // given
        Status status = newSimpleStatus("INFO", "All good");
        // when
        listener.addStatusEvent(status);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(1, list.size(), "List size must be 1 after adding a single status");
        assertSame(status, list.get(0), "The stored status must be the exact instance that was added");
    }

    /**
     * Group: Add Null Status
     */
    @Test
    void addNullStatus_ShouldAddNullElement() {
        // when
        listener.addStatusEvent(null);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(1, list.size(), "List size must be 1 after adding null");
        assertNull(list.get(0), "The element at index 0 must be null");
    }

    @ParameterizedTest(name = "[{index}] Add distinct status – {3}")
    @MethodSource("distinctStatusesProvider")
    void addMultipleDistinctStatuses_ShouldAccumulateInOrder(Status statusToAdd, int expectedSize, int expectedIndex, String _desc) {
        // Simulate cumulative behaviour for the second parameter set
        if (expectedSize == 2) {
            // add a first status so that the list already contains one element
            listener.addStatusEvent(newSimpleStatus("WARN", "First"));
        }
        // when
        listener.addStatusEvent(statusToAdd);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(expectedSize, list.size(), "List size should match the number of added distinct statuses");
        assertSame(statusToAdd, list.get(expectedIndex), "Status at index " + expectedIndex + " must be the newly added instance");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Add Duplicate Status Instance – two calls with the same object.
     * --------------------------------------------------------------------- */
    @Test
    void addDuplicateStatusInstance_FirstCall_ShouldStoreInstance() {
        // given
        Status duplicateStatus = mock(Status.class);
        // when
        listener.addStatusEvent(duplicateStatus);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(1, list.size(), "After first addition list size must be 1");
        assertSame(duplicateStatus, list.get(0), "Stored instance must be the duplicateStatus mock");
    }

    @Test
    void addDuplicateStatusInstance_SecondCall_ShouldStoreSecondReference() {
        // given
        Status duplicateStatus = mock(Status.class);
        listener.addStatusEvent(duplicateStatus);
        // when – add the same instance again
        listener.addStatusEvent(duplicateStatus);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(2, list.size(), "After adding the same instance twice, list size should be 2");
        assertSame(duplicateStatus, list.get(0), "First index must reference the duplicateStatus instance");
        assertSame(duplicateStatus, list.get(1), "Second index must also reference the same duplicateStatus instance");
    }

    /* --------------------------------------------------------------------- *
     *  Group: Add Large Number of Statuses – stress test with 1,000 entries.
     * --------------------------------------------------------------------- */
    @Test
    void addLargeNumberOfStatuses_ShouldMaintainOrderAndSize() {
        // given
        int count = 1000;
        List<Status> generated = generateStatuses(count);
        // when
        generated.forEach(listener::addStatusEvent);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(count, list.size(), "After adding 1,000 statuses the list size must be 1,000");
        for (int i = 0; i < count; i++) {
            assertSame(generated.get(i), list.get(i), "Element at index " + i + " should be the exact instance generated for that index");
        }
    }
}
