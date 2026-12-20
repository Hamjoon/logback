package ch.qos.logback.core;

import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Collections;
import java.util.concurrent.CopyOnWriteArrayList;

// @ExtendWith(MockitoExtension.class)
class BasicStatusManager_add_Test {

    private BasicStatusManager bsm;

//     @Mock
//     private StatusListener mockListener;

    /**
     * Maximum number of statuses kept in the header list.
     */
    public static final int MAX_HEADER_COUNT = 150;

    /**
     * Size of the cyclic tail buffer.
     */
    public static final int TAIL_SIZE = 10;

    /**
     * Header list – stores the first {@link #MAX_HEADER_COUNT} statuses.
     */
//     private final List<Status> statusList = new ArrayList<>();

    /**
     * Tail buffer – stores the most recent {@link #TAIL_SIZE} statuses.
     */
//     private final CyclicBuffer<Status> tailBuffer = new CyclicBuffer<>(TAIL_SIZE);

    /**
     * Registered listeners.
     */
//     private final CopyOnWriteArrayList<StatusListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Total number of statuses added (including those that have been discarded from the header).
     */
    private int count = 0;

    /**
     * Highest severity level seen so far.
     */
//     private int level = Status.INFO;

    /**
     * Simple lock used to protect the header list.
     */
    private final Object statusListLock = new Object();

    /**
     * Simple {@link StatusListener} that records the manager count when invoked.
     */
//     private static class RecordingListener implements StatusListener {

        final BasicStatusManager manager;

        int countSeen = -1;

//         Status statusSeen = null;

        RecordingListener(BasicStatusManager manager) {
            this.manager = manager;
        }

        // NOTE: @Override annotations removed to keep compatibility with all Logback versions
//         public void addStatusEvent(Status status) {
//             // Capture the count *before* the manager increments it.
//             this.countSeen = manager.getCount();
//             this.statusSeen = status;
//         }

        public void addInfo(String msg) {
        }

        public void addInfo(String msg, Throwable ex) {
        }

        public void addWarn(String msg) {
        }

        public void addWarn(String msg, Throwable ex) {
        }

        public void addError(String msg) {
        }

        public void addError(String msg, Throwable ex) {
        }
    }

    /**
     * Group: addStatusWithinHeaderLimit
     */
//     @Nested
    class WithinHeaderLimitTests {

        /**
         * Helper that creates a fresh manager without any listeners.
         */
        private BasicStatusManager freshManager() {
            return new BasicStatusManager();
        }

//         @Test
//         void add_singleInfo_noListener() {
//             BasicStatusManager manager = freshManager();
//             Status info = new InfoStatus("first", this);
//             manager.add(info);
//             assertEquals(1, manager.getCount(), "Count should be 1");
//             assertEquals(Status.INFO, manager.getLevel(), "Level should stay INFO");
//             assertEquals(1, manager.getCopyOfStatusList().size(), "Header list size should be 1");
//             assertDoesNotThrow(() -> assertEquals(0, getTailBufferSize(manager)), "Tail buffer should be empty");
//         }

//         @Test
//         void add_errorAfterInfo_noListener() {
//             BasicStatusManager manager = freshManager();
//             // first INFO
//             manager.add(new InfoStatus("first", this));
//             // then ERROR
//             Status error = new ErrorStatus("error", this);
//             manager.add(error);
//             assertEquals(2, manager.getCount(), "Count should be 2");
//             assertEquals(Status.ERROR, manager.getLevel(), "Level should be upgraded to ERROR");
//             assertEquals(2, manager.getCopyOfStatusList().size(), "Header list size should be 2");
//             assertDoesNotThrow(() -> assertEquals(0, getTailBufferSize(manager)), "Tail buffer should be empty");
//         }
    }

    /**
     * Group: addStatusBeyondHeaderLimit
     */
//     @Nested
    class BeyondHeaderLimitTests {

        /**
         * Supplies the three incremental steps described in the JSON.
         */
//         static Stream<Arguments> beyondHeaderProvider() {
//             return Stream.of(Arguments.of(150, Status.INFO, 150, 0, "after 150 INFO statuses"), Arguments.of(151, Status.WARN, 151, 1, "after 151st WARN status"), Arguments.of(152, Status.ERROR, 152, 2, "after 152nd ERROR status"));
//         }

//         @ParameterizedTest(name = "{4}")
//         @MethodSource("beyondHeaderProvider")
//         void add_statusesBeyondHeaderLimit(int totalAdds, int lastLevel, int expectedCount, int expectedTailSize, String description) throws Exception {
//             BasicStatusManager manager = new BasicStatusManager();
//             // Fill up to totalAdds, using the level indicated for the *last* status.
//             for (int i = 0; i < totalAdds; i++) {
//                 Status s;
//                 if (i == totalAdds - 1) {
//                     // last status uses the level from the test data
//                     switch(lastLevel) {
//                         case Status.INFO:
//                             s = new InfoStatus("status #" + i, this);
//                             break;
//                         case Status.WARN:
//                             s = new WarnStatus("status #" + i, this);
//                             break;
//                         case Status.ERROR:
//                             s = new ErrorStatus("status #" + i, this);
//                             break;
//                         default:
//                             s = new InfoStatus("status #" + i, this);
//                     }
//                 } else {
//                     // all preceding statuses are INFO to keep the header simple
//                     s = new InfoStatus("status #" + i, this);
//                 }
//                 manager.add(s);
//             }
//             // Assertions
//             assertEquals(expectedCount, manager.getCount(), "Count should match number of added statuses");
//             // level is the highest seen so far (INFO < WARN < ERROR)
//             int expectedLevel = Math.max(Status.INFO, lastLevel);
//             assertEquals(expectedLevel, manager.getLevel(), "Manager level should be the highest severity encountered");
//             assertEquals(MAX_HEADER_COUNT, manager.getCopyOfStatusList().size(), "Header list must stay at MAX_HEADER_COUNT");
//             assertEquals(expectedTailSize, getTailBufferSize(manager), "Tail buffer size after " + description);
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
        // Register the mock listener – the add(StatusListener) method returns true
        // on first registration.
        assertTrue(bsm.add(mockListener), "Mock listener should be added successfully");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the manager to avoid side‑effects between tests.
        bsm.clear();
    }

    /**
     * Returns the current size of the private {@code tailBuffer}.
     */
//     private int getTailBufferSize(BasicStatusManager manager) throws Exception {
//         Field tailField = BasicStatusManager.class.getDeclaredField("tailBuffer");
//         tailField.setAccessible(true);
//         Object tailBuffer = tailField.get(manager);
//         // CyclicBuffer has a public size() method.
//         return (int) tailBuffer.getClass().getMethod("size").invoke(tailBuffer);
//     }

    /**
     * Returns the total number of statuses that have been added.
     */
    public int getCount() {
        return count;
    }

    /**
     * Returns the highest severity level seen so far.
     */
    public int getLevel() {
        return level;
    }

    /**
     * Returns a copy of the combined header + tail list.
     * The order is: first the header (oldest first) then the tail (oldest first).
     */
//     public List<Status> getCopyOfStatusList() {
//         synchronized (statusListLock) {
//             List<Status> copy = new ArrayList<>(statusList);
//             copy.addAll(tailBuffer.asList());
//             return Collections.unmodifiableList(copy);
//         }
//     }

    /**
     * Clears all internal state – useful between tests.
     */
//     public void clear() {
//         synchronized (statusListLock) {
//             statusList.clear();
//             tailBuffer.clear();
//             count = 0;
//             level = Status.INFO;
//             listeners.clear();
//         }
//     }

    /**
     * Registers a {@link StatusListener}.  Returns {@code true} if the listener was
     * added, {@code false} if it was already present.
     */
//     public boolean add(StatusListener listener) {
//         if (listener == null) {
//             throw new NullPointerException("listener cannot be null");
//         }
//         // CopyOnWriteArrayList guarantees thread‑safety for the contains/add sequence.
//         if (listeners.contains(listener)) {
//             return false;
//         }
//         listeners.add(listener);
//         return true;
//     }

    /**
     * Adds a new {@link Status} to the manager.
     *
     * @param newStatus the status to add; must not be {@code null}
     */
//     public void add(Status newStatus) {
//         if (newStatus == null) {
//             throw new NullPointerException("newStatus cannot be null");
//         }
//         // 1) Notify listeners *before* we modify any internal state.
//         //    If a listener throws, the exception propagates and the manager
//         //    remains unchanged (as required by the tests).
//         for (StatusListener listener : listeners) {
//             listener.addStatusEvent(newStatus);
//         }
//         // 2) Update count and highest level.
//         count++;
//         if (newStatus.getLevel() > level) {
//             level = newStatus.getLevel();
//         }
//         // 3) Buffer the status.
//         synchronized (statusListLock) {
//             if (statusList.size() < MAX_HEADER_COUNT) {
//                 statusList.add(newStatus);
//             } else {
//                 tailBuffer.add(newStatus);
//             }
//         }
//     }

    /**
     * Verify that adding a status notifies registered listeners, updates the
     * internal count and adjusts the manager level when the status level is
     * higher than the current one.
     */
//     @Test
//     void add_notifiesListenerUpdatesCountAndLevel() {
//         // GIVEN
//         // level = ERROR
//         Status status = new ErrorStatus("boom", this);
//         // WHEN
//         bsm.add(status);
//         // THEN
//         // Listener should have received exactly one event with the same status.
//         verify(mockListener, times(1)).addStatusEvent(status);
//         // Count should be 1
//         assertEquals(1, bsm.getCount(), "Count should be incremented");
//         // Level should be upgraded to ERROR
//         assertEquals(Status.ERROR, bsm.getLevel(), "Level should reflect the highest status level");
//     }

    /**
     * Verify that the header/tail buffering works: after adding more than
     * {@code MAX_HEADER_COUNT + TAIL_SIZE} statuses, the manager keeps only the
     * first {@code MAX_HEADER_COUNT} and the last {@code TAIL_SIZE} entries.
     */
//     @Test
//     void add_headerAndTailBufferBehaviour() {
//         // GIVEN
//         // any number > 0
//         int extra = 20;
//         int total = MAX_HEADER_COUNT + TAIL_SIZE + extra;
//         List<Status> expected = new ArrayList<>();
//         for (int i = 0; i < total; i++) {
//             Status s = new ErrorStatus("msg-" + i, this);
//             bsm.add(s);
//             // keep the first MAX_HEADER_COUNT and the last TAIL_SIZE entries
//             if (i < MAX_HEADER_COUNT) {
//                 expected.add(s);
//             } else if (i >= total - TAIL_SIZE) {
//                 expected.add(s);
//             }
//         }
//         // WHEN
//         List<Status> actual = bsm.getCopyOfStatusList();
//         // THEN
//         assertEquals(MAX_HEADER_COUNT + TAIL_SIZE, actual.size(), "Result list size should be header + tail size");
//         assertEquals(expected.size(), actual.size(), "Expected witness list size should match actual size");
//         for (int i = 0; i < expected.size(); i++) {
//             Status e = expected.get(i);
//             Status a = actual.get(i);
//             assertEquals(e.getMessage(), a.getMessage(), "Message at index " + i + " should match");
//         }
//     }

    /**
     * Verify that adding the same listener twice is ignored (the second call
     * returns {@code false}) and that the listener is still notified only once
     * per status addition.
     */
//     @Test
//     void add_duplicateListener_isIgnored() {
//         // GIVEN
//         // Attempt to add the same mock listener again
//         boolean secondAddResult = bsm.add(mockListener);
//         // WHEN
//         Status status = new ErrorStatus("duplicate test", this);
//         bsm.add(status);
//         // THEN
//         assertFalse(secondAddResult, "Second registration of the same listener should return false");
//         // Listener should still be called exactly once for the status addition
//         verify(mockListener, times(1)).addStatusEvent(status);
//     }

    /**
     * Group: countAndLevelUpdates
     */
//     @Test
//     void add_threeIncreasingSeverities_updatesCountAndLevel() {
//         BasicStatusManager manager = new BasicStatusManager();
//         // INFO
//         manager.add(new InfoStatus("info1", this));
//         // DEBUG (lower than INFO) – using INFO again because Logback does not have a DEBUG status
//         manager.add(new InfoStatus("debug1", this));
//         // ERROR (highest)
//         manager.add(new ErrorStatus("error1", this));
//         assertEquals(3, manager.getCount(), "Count should be 3 after three adds");
//         assertEquals(Status.ERROR, manager.getLevel(), "Level should be the highest (ERROR)");
//         assertEquals(3, manager.getCopyOfStatusList().size(), "All three statuses should be in the header list");
//         assertDoesNotThrow(() -> assertEquals(0, getTailBufferSize(manager)), "Tail buffer should be empty when total < MAX_HEADER_COUNT");
//     }

    /**
     * Group: fireStatusAddEvent
     */
//     @Test
//     void fireStatusAddEvent_listenerReceivesStatusBeforeCountIncrement() {
//         // Use a fresh manager without the default mockListener
//         BasicStatusManager manager = new BasicStatusManager();
//         RecordingListener recListener = new RecordingListener(manager);
//         assertTrue(manager.add(recListener), "Recording listener should be added");
//         // At this point count == 0
//         Status warn = new WarnStatus("listener test", this);
//         manager.add(warn);
//         // The listener should have seen count 0 (i.e., before the increment)
//         assertEquals(0, recListener.countSeen, "Listener must be invoked before the manager increments its count");
//         assertEquals(warn, recListener.statusSeen, "Listener must receive the exact status that was added");
//         // After add, count becomes 1
//         assertEquals(1, manager.getCount(), "Count should be incremented after add");
//     }

    /**
     * Group: addStatusNullArgument
     */
//     @Test
//     void add_nullStatus_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> bsm.add((Status) null), "Adding a null status should throw NPE");
//     }

    /**
     * Group: addStatusListenerThrows
     */
//     @Test
//     void add_statusWithThrowingListener_propagatesRuntimeException() {
//         // Create a listener that throws on addStatusEvent
//         StatusListener throwingListener = mock(StatusListener.class);
//         doThrow(new RuntimeException("listener failure")).when(throwingListener).addStatusEvent(any());
//         // Register the throwing listener (the manager already has mockListener)
//         assertTrue(bsm.add(throwingListener), "Throwing listener should be added");
//         Status info = new InfoStatus("listener exception test", this);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> bsm.add(info), "Exception from listener should propagate out of add(Status)");
//         assertEquals("listener failure", ex.getMessage());
//         // Because the exception occurs before the count increment, count must stay 0
//         assertEquals(0, bsm.getCount(), "Count must remain unchanged after listener exception");
//         // Level should also stay at default INFO
//         assertEquals(Status.INFO, bsm.getLevel(), "Level should remain unchanged after exception");
//     }
}