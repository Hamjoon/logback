package ch.qos.logback.core;

import static ch.qos.logback.core.BasicStatusManager.MAX_HEADER_COUNT;
import static ch.qos.logback.core.BasicStatusManager.TAIL_SIZE;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCopyOfStatusList_Test {

    private BasicStatusManager bsm;

    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        bsm = null;
    }

    /**
     * Clears the internal {@code statusList}. Used to guarantee a clean state
     * when a test only wants to exercise the tail buffer.
     */
    private void clearStatusList(BasicStatusManager manager) throws Exception {
        Field statusListField = BasicStatusManager.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> internalList = (List<Status>) statusListField.get(manager);
        internalList.clear();
    }

    /**
     * Clears the internal {@code tailBuffer}. Used to guarantee a clean state
     * when a test only wants to exercise the header list.
     */
    private void clearTailBuffer(BasicStatusManager manager) throws Exception {
        Field tailBufferField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailBufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tailBuffer = (CyclicBuffer<Status>) tailBufferField.get(manager);
        // Prefer the public clear() method if it exists
        try {
            Method clearMethod = CyclicBuffer.class.getMethod("clear");
            clearMethod.invoke(tailBuffer);
            return;
        } catch (NoSuchMethodException ignored) {
            // fall‑through to field‑based reset for older Logback versions
        }
        // Older Logback versions stored the counters in private fields named
        // "length" and "next". Reset them via reflection if they are present.
        try {
            Field lengthField = CyclicBuffer.class.getDeclaredField("length");
            lengthField.setAccessible(true);
            lengthField.setInt(tailBuffer, 0);
            Field nextField = CyclicBuffer.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.setInt(tailBuffer, 0);
        } catch (NoSuchFieldException e) {
            // If the fields are not present we cannot reset the buffer; in that
            // unlikely case we simply replace it with a fresh instance.
            Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
            maxSizeField.setAccessible(true);
            int maxSize = (int) maxSizeField.get(tailBuffer);
            CyclicBuffer<Status> newBuffer = new CyclicBuffer<>(maxSize);
            tailBufferField.set(manager, newBuffer);
        }
    }

    /**
     * Verify that a freshly added status appears in the returned copy and that
     * the manager level is updated accordingly.
     */
    @Test
    void smoke() {
        bsm.add(new ErrorStatus("hello", this));
        assertEquals(Status.ERROR, bsm.getLevel(), "Level should be ERROR after adding an error status");
        List<Status> copy = bsm.getCopyOfStatusList();
        assertNotNull(copy, "Returned list must not be null");
        assertEquals(1, copy.size(), "Exactly one status should be present");
        assertEquals("hello", copy.get(0).getMessage(), "Message of the stored status must match");
    }

    /**
     * Fill the manager with more entries than the header + tail limits and
     * verify that the copy contains exactly {@code MAX_HEADER_COUNT + TAIL_SIZE}
     * elements in the correct order.
     */
    @Test
    void many() {
        int margin = 300;
        int total = MAX_HEADER_COUNT + TAIL_SIZE + margin;
        List<Status> expected = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            Status s = new ErrorStatus(String.valueOf(i), this);
            bsm.add(s);
            // Keep the first MAX_HEADER_COUNT entries
            if (i < MAX_HEADER_COUNT) {
                expected.add(s);
            }
            // Keep the last TAIL_SIZE entries (i.e., after the margin)
            if (i >= MAX_HEADER_COUNT + margin) {
                expected.add(s);
            }
        }
        List<Status> actual = bsm.getCopyOfStatusList();
        assertNotNull(actual, "Returned list must not be null");
        assertEquals(MAX_HEADER_COUNT + TAIL_SIZE, actual.size(), "List size must equal header + tail size");
        // Verify element‑wise equality and report any differences
        for (int i = 0; i < expected.size(); i++) {
            Status expectedStatus = expected.get(i);
            Status actualStatus = actual.get(i);
            if (!expectedStatus.equals(actualStatus)) {
                String diff = StatusUtil.diff(expectedStatus, actualStatus);
                fail("Difference at index " + i + ":\n" + diff);
            }
        }
    }

    /**
     * When no status has been added the returned list should be empty but not null.
     */
    @Test
    void emptyList() {
        List<Status> copy = bsm.getCopyOfStatusList();
        assertNotNull(copy, "Returned list must not be null even when empty");
        assertTrue(copy.isEmpty(), "Returned list should be empty when no status has been added");
    }

    /**
     * Ensure that the returned list is a copy – modifications to it must not affect
     * the manager's internal state.
     */
    @Test
    void returnedListIsCopy() {
        bsm.add(new ErrorStatus("first", this));
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(1, copy.size());
        // Mutate the copy
        copy.clear();
        // The manager should still contain the original status
        List<Status> afterMutation = bsm.getCopyOfStatusList();
        assertEquals(1, afterMutation.size(), "Manager's internal list must remain unchanged after external mutation");
    }

    /**
     * Populate only {@code statusList} (the header collection) and verify that
     * {@code getCopyOfStatusList()} returns exactly those entries in insertion order.
     */
    @Test
    void statusListOnly() throws Exception {
        // Prepare a few statuses
        List<Status> expected = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            expected.add(new ErrorStatus("header-" + i, this));
        }
        // Inject them directly into the protected {@code statusList}
        Field statusListField = BasicStatusManager.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> internalList = (List<Status>) statusListField.get(bsm);
        internalList.addAll(expected);
        // Ensure the tail buffer is empty (it is by default, but we clear it explicitly)
        clearTailBuffer(bsm);
        // Verify the copy reflects only the header entries
        List<Status> actual = bsm.getCopyOfStatusList();
        assertEquals(expected.size(), actual.size(), "Returned list size should match the number of header entries");
        assertIterableEquals(expected, actual, "Returned list must contain the header statuses in insertion order");
    }

    /**
     * Populate only {@code tailBuffer} (the circular tail collection) and verify that
     * {@code getCopyOfStatusList()} returns exactly those entries in oldest‑to‑newest order.
     */
    @Test
    void tailBufferOnly() throws Exception {
        // Prepare a few statuses
        List<Status> expected = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            expected.add(new ErrorStatus("tail-" + i, this));
        }
        // Inject them directly into the protected {@code tailBuffer}
        Field tailBufferField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailBufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tailBuffer = (CyclicBuffer<Status>) tailBufferField.get(bsm);
        for (Status s : expected) {
            tailBuffer.add(s);
        }
        // Ensure the header list is empty
        clearStatusList(bsm);
        // Verify the copy reflects only the tail entries
        List<Status> actual = bsm.getCopyOfStatusList();
        assertEquals(expected.size(), actual.size(), "Returned list size should match the number of tail entries");
        assertIterableEquals(expected, actual, "Returned list must contain the tail statuses in oldest‑to‑newest order");
    }

    /**
     * Populate both collections and verify that the returned list contains the
     * header entries first, followed by the tail entries, preserving each collection's order.
     */
    @Test
    void combinedHeaderAndTailOrder() throws Exception {
        // Header entries
        List<Status> header = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            header.add(new ErrorStatus("header-" + i, this));
        }
        // Tail entries
        List<Status> tail = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            tail.add(new ErrorStatus("tail-" + i, this));
        }
        // Inject header
        Field statusListField = BasicStatusManager.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> internalList = (List<Status>) statusListField.get(bsm);
        internalList.addAll(header);
        // Inject tail
        Field tailBufferField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailBufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tailBuffer = (CyclicBuffer<Status>) tailBufferField.get(bsm);
        for (Status s : tail) {
            tailBuffer.add(s);
        }
        // Expected combined order: header first, then tail
        List<Status> expected = new ArrayList<>(header);
        expected.addAll(tail);
        List<Status> actual = bsm.getCopyOfStatusList();
        assertEquals(expected.size(), actual.size(), "Combined list size must match the sum of header and tail entries");
        assertIterableEquals(expected, actual, "Combined list must preserve header order followed by tail order");
    }
}
