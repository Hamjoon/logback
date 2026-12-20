package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusListenerAsList_getStatusList_Test {

    private StatusListenerAsList listener;

    @Mock
    private Status // a dummy Status instance for addStatusEvent tests
    mockStatus;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid cross‑test contamination.
        listener = new StatusListenerAsList();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering state remains.
        listener = null;
    }

    static Stream<Arguments> bulkProvider() {
        return Stream.of(Arguments.of(Collections.emptyList()), Arguments.of(Arrays.asList(new InfoStatus("A", null))), Arguments.of(Arrays.asList(new InfoStatus("B", null), new InfoStatus("C", null), new InfoStatus("D", null))));
    }

    @Test
    @DisplayName("getStatusList() should return a non‑null, initially empty list")
    void shouldReturnEmptyListInitially() {
        List<Status> statusList = listener.getStatusList();
        assertNotNull(statusList, "The returned list must not be null");
        assertTrue(statusList.isEmpty(), "The list should be empty before any events are added");
    }

    @Test
    @DisplayName("getStatusList() should reflect statuses added via addStatusEvent")
    void shouldContainAddedStatus() {
        // mockStatus is injected by MockitoExtension
        listener.addStatusEvent(mockStatus);
        List<Status> statusList = listener.getStatusList();
        assertNotNull(statusList, "The returned list must not be null");
        assertEquals(1, statusList.size(), "The list should contain exactly one element after one add");
        assertSame(mockStatus, statusList.get(0), "The element in the list should be the same instance that was added");
    }

    @Test
    @DisplayName("getStatusList() should return the same list instance on subsequent calls")
    void shouldReturnSameListInstance() {
        List<Status> firstCall = listener.getStatusList();
        List<Status> secondCall = listener.getStatusList();
        assertSame(firstCall, secondCall, "Multiple invocations should return the identical list object");
    }

    @Test
    @DisplayName("Adding a single status event should be reflected in the list")
    void addingSingleStatusEvent() {
        Status s = new InfoStatus("Test message", null);
        listener.addStatusEvent(s);
        List<Status> list = listener.getStatusList();
        assertEquals(1, list.size(), "List size must be 1 after a single addition");
        assertSame(s, list.get(0), "The stored element must be the exact instance added");
    }

    @Test
    @DisplayName("Adding multiple status events preserves insertion order")
    void addingMultipleStatusEventsPreservesOrder() {
        Status s1 = new InfoStatus("First", null);
        Status s2 = new InfoStatus("Second", null);
        Status s3 = new InfoStatus("Third", null);
        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);
        List<Status> list = listener.getStatusList();
        assertEquals(3, list.size());
        assertEquals(Arrays.asList(s1, s2, s3), list, "Elements must appear in the order they were added");
    }

    @Test
    @DisplayName("External addition to the returned list mutates the internal list")
    void externalAddMutatesInternalList() {
        Status external = new InfoStatus("External", null);
        List<Status> list = listener.getStatusList();
        // direct mutation
        list.add(external);
        // same reference
        List<Status> internal = listener.getStatusList();
        assertEquals(1, internal.size());
        assertSame(external, internal.get(0));
    }

    @Test
    @DisplayName("External removal from the returned list mutates the internal list")
    void externalRemoveMutatesInternalList() {
        // populate first
        Status s = new InfoStatus("To be removed", null);
        listener.addStatusEvent(s);
        assertEquals(1, listener.getStatusList().size());
        // remove via the exposed list
        List<Status> list = listener.getStatusList();
        list.remove(0);
        assertTrue(listener.getStatusList().isEmpty(), "After removal, the internal list must be empty");
    }

    @Test
    @DisplayName("Iterator remove operation reflects on internal state")
    void iteratorRemoveReflectsInternalState() {
        Status a = new InfoStatus("First", null);
        Status b = new InfoStatus("Second", null);
        listener.addStatusEvent(a);
        listener.addStatusEvent(b);
        Iterator<Status> it = listener.getStatusList().iterator();
        assertTrue(it.hasNext());
        // points to 'a'
        it.next();
        // remove 'a' via iterator
        it.remove();
        List<Status> list = listener.getStatusList();
        assertEquals(1, list.size());
        assertSame(b, list.get(0));
    }

    @Test
    @DisplayName("Bulk addition via addAll on the returned list updates internal state")
    void bulkAddAllUpdatesInternalList() {
        List<Status> bulk = Arrays.asList(new InfoStatus("A", null), new InfoStatus("B", null), new InfoStatus("C", null));
        listener.getStatusList().addAll(bulk);
        List<Status> internal = listener.getStatusList();
        assertEquals(3, internal.size());
        assertEquals(bulk, internal);
    }

    @Test
    @DisplayName("Calling clear() on the returned list empties the internal list")
    void clearEmptiesInternalList() {
        listener.addStatusEvent(new InfoStatus("One", null));
        listener.addStatusEvent(new InfoStatus("Two", null));
        assertEquals(2, listener.getStatusList().size());
        listener.getStatusList().clear();
        assertTrue(listener.getStatusList().isEmpty(), "Internal list must be empty after clear()");
    }

    @Test
    @DisplayName("addStatusEvent(null) does not throw and leaves list unchanged")
    void addNullStatusDoesNotThrow() {
        List<Status> before = listener.getStatusList();
        int sizeBefore = before.size();
        assertDoesNotThrow(() -> listener.addStatusEvent(null), "Adding null should not raise an exception");
        List<Status> after = listener.getStatusList();
        // The contract is not explicit – we only verify that no NPE occurs.
        // Accept either unchanged size or size+1 containing a null element.
        if (after.size() == sizeBefore) {
            // unchanged – acceptable
        } else {
            assertEquals(sizeBefore + 1, after.size(), "If size changed, it must have increased by exactly one");
            assertNull(after.get(after.size() - 1), "The newly added element should be null");
        }
    }

    @Test
    @DisplayName("Multiple calls to getStatusList() return the identical List instance")
    void multipleCallsReturnSameReference() {
        List<Status> first = listener.getStatusList();
        List<Status> second = listener.getStatusList();
        assertSame(first, second, "Reference equality expected");
    }

    @Test
    @DisplayName("Listener handles a large number of status events while preserving order")
    void largeNumberOfEvents() {
        final int COUNT = 1000;
        List<Status> created = new ArrayList<>(COUNT);
        for (int i = 0; i < COUNT; i++) {
            Status s = new InfoStatus("Message-" + i, null);
            created.add(s);
            listener.addStatusEvent(s);
        }
        List<Status> list = listener.getStatusList();
        assertEquals(COUNT, list.size(), "List size must match number of added events");
        assertSame(created.get(0), list.get(0), "First element must be the first added status");
        assertSame(created.get(COUNT - 1), list.get(COUNT - 1), "Last element must be the last added status");
    }

    @Test
    @DisplayName("Adding the same Status instance twice results in two entries")
    void duplicateStatusReferences() {
        Status dup = new InfoStatus("Duplicate", null);
        listener.addStatusEvent(dup);
        listener.addStatusEvent(dup);
        List<Status> list = listener.getStatusList();
        assertEquals(2, list.size(), "List must contain two entries");
        assertSame(dup, list.get(0));
        assertSame(dup, list.get(1));
    }

    @ParameterizedTest(name = "[{index}] bulk add of {0} elements")
    @MethodSource("bulkProvider")
    @DisplayName("Parameterized bulk addAll test")
    void parameterisedBulkAddAll(List<Status> toAdd) {
        listener.getStatusList().addAll(toAdd);
        assertEquals(toAdd.size(), listener.getStatusList().size(), "Size after bulk addAll must match the supplied collection");
        assertEquals(toAdd, listener.getStatusList(), "Content after bulk addAll must be identical to the supplied collection");
    }
}
