package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class StatusListenerAsList_addStatusEvent_Test {

    private StatusListenerAsList listener;

    /**
     * Minimal concrete {@link Status} implementation used only by the test suite.
     * It creates an {@code INFO} level status with the supplied message.
     * <p>
     * We extend {@link InfoStatus} (a concrete {@link Status} implementation provided by
     * Logback) and simply pass {@code null} as the origin, because the tests never inspect
     * the origin or any other details of the status – they only care that the object
     * implements {@link Status} and can be stored in the listener.
     * </p>
     */
    private static class SimpleStatus extends InfoStatus {

        SimpleStatus(String message) {
            super(message, null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        listener = new StatusListenerAsList();
    }

    @Test
    void addStatusEvent_shouldAppendStatusToInternalList() {
        // given
        Status mockStatus = mock(Status.class);
        // when
        listener.addStatusEvent(mockStatus);
        // then
        List<Status> statusList = listener.getStatusList();
        assertNotNull(statusList, "The internal status list should not be null");
        assertEquals(1, statusList.size(), "The list should contain exactly one element after addition");
        assertSame(mockStatus, statusList.get(0), "The stored status should be the same instance that was added");
    }

    @Test
    void addStatusEvent_multipleCalls_accumulatesStatusesInOrder() {
        // given
        Status first = mock(Status.class);
        Status second = mock(Status.class);
        Status third = mock(Status.class);
        // when
        listener.addStatusEvent(first);
        listener.addStatusEvent(second);
        listener.addStatusEvent(third);
        // then
        List<Status> statusList = listener.getStatusList();
        assertEquals(3, statusList.size(), "The list should contain three elements after three additions");
        assertSame(first, statusList.get(0));
        assertSame(second, statusList.get(1));
        assertSame(third, statusList.get(2));
    }

    @Test
    void addStatusEvent_singleNonNullStatus_isStoredCorrectly() {
        // description: Verifies that a normal, non‑null Status object is added to the internal list
        // and can be retrieved via getStatusList().
        // given
        SimpleStatus status = new SimpleStatus("OK");
        // when
        listener.addStatusEvent(status);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(1, list.size(), "List should contain exactly one element after adding a single non‑null status");
        assertSame(status, list.get(0), "The stored element must be the same SimpleStatus instance that was added");
    }

    @Test
    void addStatusEvent_nullStatus_isStoredAsNull() {
        // description: Ensures that the listener accepts a null Status object and stores it
        // without throwing an exception.
        // given
        Status nullStatus = null;
        // when
        listener.addStatusEvent(nullStatus);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(1, list.size(), "List should contain exactly one element after adding null");
        assertNull(list.get(0), "The stored element should be null");
    }

    @Test
    void addStatusEvent_multipleDistinctStatuses_preserveInsertionOrder() {
        // description: Verifies that successive calls preserve insertion order and each distinct
        // Status instance is stored correctly.
        // given
        SimpleStatus first = new SimpleStatus("FIRST");
        SimpleStatus second = new SimpleStatus("SECOND");
        SimpleStatus third = new SimpleStatus("THIRD");
        // when
        listener.addStatusEvent(first);
        listener.addStatusEvent(second);
        listener.addStatusEvent(third);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(3, list.size(), "List should contain three elements");
        assertSame(first, list.get(0), "First element should be the FIRST status");
        assertSame(second, list.get(1), "Second element should be the SECOND status");
        assertSame(third, list.get(2), "Third element should be the THIRD status");
    }

    @Test
    void addStatusEvent_duplicateStatusObjects_areBothStored() {
        // description: Checks that adding the same Status instance multiple times results in multiple
        // entries, confirming that the list does not deduplicate objects.
        // given
        SimpleStatus duplicate = new SimpleStatus("DUP");
        // when
        listener.addStatusEvent(duplicate);
        listener.addStatusEvent(duplicate);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(2, list.size(), "List should contain two entries for the duplicate status");
        assertSame(duplicate, list.get(0), "First element should reference the duplicate instance");
        assertSame(duplicate, list.get(1), "Second element should also reference the same duplicate instance");
    }

    @Test
    void addStatusEvent_getStatusListReturnsLiveReference_subsequentAdditionsVisible() {
        // description: Ensures that getStatusList() returns a reference to the internal list (not a copy),
        // so later additions are visible through the earlier reference.
        // given
        SimpleStatus init = new SimpleStatus("INIT");
        listener.addStatusEvent(init);
        // capture early reference
        List<Status> capturedList = listener.getStatusList();
        // when
        SimpleStatus later = new SimpleStatus("LATER");
        listener.addStatusEvent(later);
        // then
        assertEquals(2, capturedList.size(), "The previously obtained list reference should reflect the new addition");
        assertSame(init, capturedList.get(0), "First element should still be INIT");
        assertSame(later, capturedList.get(1), "Second element should be the newly added LATER status");
    }

    @Test
    void addStatusEvent_newInstanceStartsEmpty_andAccumulatesCorrectly() {
        // description: Confirms that a newly instantiated listener starts with an empty list and can
        // accumulate multiple entries without residual state from previous tests.
        // given
        // (listener is freshly created by @BeforeEach)
        SimpleStatus one = new SimpleStatus("ONE");
        SimpleStatus two = new SimpleStatus("TWO");
        // when
        listener.addStatusEvent(one);
        listener.addStatusEvent(two);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(2, list.size(), "A fresh listener should contain exactly the two added statuses");
        assertSame(one, list.get(0), "First element should be ONE");
        assertSame(two, list.get(1), "Second element should be TWO");
    }
}
