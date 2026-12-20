package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.InfoStatus;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_add_Test {

    private BasicStatusManager bsm;

    @Mock
    private StatusListener mockListener;

    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
        // Register a mock listener so we can verify that it receives the status.
        assertTrue(bsm.add(mockListener), "Listener should be added successfully");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the manager to avoid cross‑test contamination.
        bsm.clear();
    }

    /**
     * Verify that {@code add(Status)} updates the internal count, the highest
     * severity level and stores the status in the header list while the header
     * limit is not reached.
     */
    @Test
    void addsStatusUpdatesCountLevelAndHeader() {
        // initial state
        assertEquals(0, bsm.getCount());
        assertEquals(Status.INFO, bsm.getLevel());
        // level = ERROR > INFO
        Status info = new ErrorStatus("info", this);
        bsm.add(info);
        assertEquals(1, bsm.getCount(), "Count should be incremented");
        assertEquals(Status.ERROR, bsm.getLevel(), "Level should be upgraded to ERROR");
        List<Status> copy = bsm.getCopyOfStatusList();
        assertNotNull(copy);
        assertEquals(1, copy.size());
        assertSame(info, copy.get(0));
        // Verify listener was notified exactly once with the same status instance.
        verify(mockListener, times(1)).addStatusEvent(info);
    }

    /**
     * When the header list reaches {@code MAX_HEADER_COUNT}, further statuses are
     * stored in the tail buffer. The total size of {@code getCopyOfStatusList()}
     * should then be {@code MAX_HEADER_COUNT + tailSize} (or less if fewer
     * tail entries have been added).
     */
    @Test
    void addsBeyondHeaderMovesToTail() {
        // Fill the header to its maximum capacity.
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            bsm.add(new ErrorStatus("header-" + i, this));
        }
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, bsm.getCopyOfStatusList().size());
        // Add one more status – this should go to the tail buffer.
        Status extra = new ErrorStatus("extra", this);
        bsm.add(extra);
        List<Status> all = bsm.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, all.size(), "Header full + one tail entry should be present");
        // The last element must be the extra status (tail buffer order is FIFO).
        assertSame(extra, all.get(all.size() - 1));
        // Verify listener received the extra status as well.
        verify(mockListener, times(1)).addStatusEvent(extra);
    }

    /**
     * After adding more than {@code MAX_HEADER_COUNT + TAIL_SIZE} statuses,
     * the oldest entries in the tail buffer are discarded while the header
     * remains unchanged.
     */
    @Test
    void tailBufferRollsOverAfterFull() {
        int total = BasicStatusManager.MAX_HEADER_COUNT + BasicStatusManager.TAIL_SIZE + 10;
        // Populate header.
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            bsm.add(new ErrorStatus("h-" + i, this));
        }
        // Populate tail buffer beyond its capacity.
        for (int i = 0; i < BasicStatusManager.TAIL_SIZE + 10; i++) {
            bsm.add(new ErrorStatus("t-" + i, this));
        }
        List<Status> list = bsm.getCopyOfStatusList();
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + BasicStatusManager.TAIL_SIZE, list.size(), "Result list size should be header + tail size");
        // The first tail entry ("t-0") should have been evicted.
        assertEquals("t-10", list.get(BasicStatusManager.MAX_HEADER_COUNT).getMessage(), "Tail buffer should contain the most recent entries");
    }

    /**
     * Add a single INFO‑level status when the header list is still empty.
     * Expected outcome:
     * <ul>
     *   <li>count becomes 1</li>
     *   <li>manager level stays {@link Status#INFO}</li>
     *   <li>statusList contains exactly the added status</li>
     *   <li>tail buffer remains empty</li>
     * </ul>
     */
    @Test
    void addStatusWhenListNotFullAndLevelUnchanged() throws Exception {
        // Verify initial state.
        assertEquals(0, bsm.getCount());
        assertEquals(Status.INFO, bsm.getLevel());
        assertTrue(bsm.getCopyOfStatusList().isEmpty());
        // Create an INFO‑level status.
        Status infoStatus = new InfoStatus("first info", this);
        bsm.add(infoStatus);
        // ---- Assertions on public API ----
        assertEquals(1, bsm.getCount(), "Count should be incremented to 1");
        assertEquals(Status.INFO, bsm.getLevel(), "Level should remain INFO");
        List<Status> statusList = bsm.getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Header list should contain exactly one entry");
        assertSame(infoStatus, statusList.get(0), "Stored status should be the same instance");
        // ---- Verify tail buffer is empty via reflection ----
        Field tailField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tailBuffer = (CyclicBuffer<Status>) tailField.get(bsm);
        // CyclicBuffer exposes a length() method.
        assertEquals(0, tailBuffer.length(), "Tail buffer must be empty");
        // Listener should have received the status exactly once.
        verify(mockListener, times(1)).addStatusEvent(infoStatus);
    }

    /**
     * Passing {@code null} to {@link BasicStatusManager#add(Status)} must result
     * in a {@link NullPointerException}. The exception is expected to be thrown
     * before any state mutation occurs.
     */
    @Test
    void addStatusWithNullArgumentThrowsNPE() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> bsm.add((Status) null), "add(null) should throw NullPointerException");
        // Optional: verify the message contains something useful (implementation‑specific).
        assertNotNull(npe.getMessage());
    }
}
