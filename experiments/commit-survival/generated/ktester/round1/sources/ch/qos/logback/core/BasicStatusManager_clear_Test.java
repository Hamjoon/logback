package ch.qos.logback.core;

import java.util.List;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_clear_Test {

    private BasicStatusManager bsm;

    /**
     * The maximum number of entries kept in the tail buffer.
     */
    public static final int TAIL_SIZE = 150;

    /**
     * All statuses ever added (including those that may have been cleared).
     */
//     private final List<Status> statusList = new ArrayList<>();

    /**
     * Listeners registered with this manager.
     */
//     private final List<StatusListener> listenerList = new ArrayList<>();

    /**
     * Counter of added statuses.
     */
    private int count = 0;

    /**
     * Tail buffer that stores the most recent {@code TAIL_SIZE} statuses.
     */
    private final CyclicBuffer<Status> tailBuffer = new CyclicBuffer<>(TAIL_SIZE);

    @BeforeEach
    void setup() {
        bsm = new BasicStatusManager();
    }

    //     @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    /**
     * Adds a new {@link Status} to the manager.
     *
     * @param newStatus the status to add; must not be {@code null}
     */
    public void add(Status newStatus) {
        if (newStatus == null) {
            return;
        }
        synchronized (this) {
            statusList.add(newStatus);
            count++;
            tailBuffer.add(newStatus);
            // Notify listeners – the test suite does not depend on the
            // notification side‑effect, but the real implementation does it.
            for (StatusListener sl : listenerList) {
                sl.addStatusEvent(newStatus);
            }
        }
    }

    /**
     * Registers a {@link StatusListener}.
     *
     * @param listener the listener to register
     * @return {@code true} if the listener was added, {@code false} otherwise
     */
    public boolean add(StatusListener listener) {
        if (listener == null) {
            return false;
        }
        synchronized (this) {
            return listenerList.add(listener);
        }
    }

    /**
     * Returns the number of statuses added since the last {@link #clear()}.
     */
    public int getCount() {
        synchronized (this) {
            return count;
        }
    }

    /**
     * Returns a mutable copy of the internal status list.
     */
//     public List<Status> getCopyOfStatusList() {
//         synchronized (this) {
//             return new ArrayList<>(statusList);
//         }
//     }

    /**
     * Returns a mutable copy of the internal listener list.
     */
//     public List<StatusListener> getCopyOfStatusListenerList() {
//         synchronized (this) {
//             return new ArrayList<>(listenerList);
//         }
//     }

    /**
     * Clears the manager state.  The status list, count and tail buffer are
     * reset, but the registered listeners are left untouched (as required by
     * the tests).
     */
    public void clear() {
        synchronized (this) {
            // Reset the count
            count = 0;
            // Clear the list that holds all statuses
            statusList.clear();
            // Reset the tail buffer – the CyclicBuffer API provides a clear()
            // method; if it does not exist we simply create a new instance.
            tailBuffer.clear();
        }
    }

    /**
     * Exposes the tail buffer for testing via reflection.
     */
    protected CyclicBuffer<Status> getTailBuffer() {
        return tailBuffer;
    }

    /**
     * Uses reflection to obtain the current length of the protected {@code tailBuffer}
     * field of {@link BasicStatusManager}.
     */
    private int getTailBufferLength(BasicStatusManager manager) throws Exception {
        java.lang.reflect.Field tailField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailField.setAccessible(true);
        Object tailBuffer = tailField.get(manager);
        Method lengthMethod = tailBuffer.getClass().getMethod("length");
        return (int) lengthMethod.invoke(tailBuffer);
    }

    @Test
    void clearOnFreshInstanceDoesNothingBad() throws Exception {
        bsm.clear();
        assertEquals(0, bsm.getCount(), "Count should be zero after clear on a fresh instance");
        List<Status> list = bsm.getCopyOfStatusList();
        assertNotNull(list, "Returned status list must not be null");
        assertTrue(list.isEmpty(), "Status list should be empty after clear on a fresh instance");
        assertEquals(0, getTailBufferLength(bsm), "Tail buffer should be empty after clear on a fresh instance");
    }

    @Test
    void clearAfterAddingStatusesResetsState() throws Exception {
        bsm.add(new ErrorStatus("first", this));
        bsm.add(new ErrorStatus("second", this));
        bsm.add(new ErrorStatus("third", this));
        assertTrue(bsm.getCount() > 0, "Pre‑condition: count must be > 0 after additions");
        assertFalse(bsm.getCopyOfStatusList().isEmpty(), "Pre‑condition: status list must contain elements");
        int tailLengthBefore = getTailBufferLength(bsm);
        assertEquals(3, tailLengthBefore, "Tail buffer should contain three entries before clear");
        bsm.clear();
        assertEquals(0, bsm.getCount(), "Count must be reset to zero after clear");
        List<Status> list = bsm.getCopyOfStatusList();
        assertNotNull(list, "Returned status list must not be null after clear");
        assertTrue(list.isEmpty(), "Status list must be empty after clear");
        assertEquals(0, getTailBufferLength(bsm), "Tail buffer must be empty after clear");
    }

    @Test
    void clearDoesNotAffectRegisteredListeners() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();
        assertTrue(bsm.add(listener), "Listener should be added successfully");
        List<StatusListener> before = bsm.getCopyOfStatusListenerList();
        assertEquals(1, before.size(), "Listener list should contain exactly one listener before clear");
        assertSame(listener, before.get(0), "The stored listener must be the same instance added");
        bsm.clear();
        List<StatusListener> after = bsm.getCopyOfStatusListenerList();
        assertEquals(1, after.size(), "Listener list must remain unchanged after clear");
        assertSame(listener, after.get(0), "The same listener instance must still be registered");
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 5, BasicStatusManager.TAIL_SIZE, BasicStatusManager.TAIL_SIZE + 10 })
    void clearWithVariousStatusCounts(int numberOfStatuses) throws Exception {
        for (int i = 0; i < numberOfStatuses; i++) {
            bsm.add(new ErrorStatus("msg-" + i, this));
        }
        assertEquals(numberOfStatuses, bsm.getCount(), "Pre‑condition: count should match number of added statuses");
        assertEquals(Math.min(numberOfStatuses, BasicStatusManager.TAIL_SIZE), getTailBufferLength(bsm), "Pre‑condition: tail buffer length should be capped at TAIL_SIZE");
        bsm.clear();
        assertEquals(0, bsm.getCount(), "Count must be zero after clear");
        assertTrue(bsm.getCopyOfStatusList().isEmpty(), "Status list must be empty after clear");
        assertEquals(0, getTailBufferLength(bsm), "Tail buffer must be empty after clear");
    }

    @Test
    void clearIsThreadSafeWhenConcurrentAddsOccur() throws Exception {
        final int addsPerThread = 1000;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(1);
        AtomicBoolean exceptionOccurred = new AtomicBoolean(false);
        Thread adder = new Thread(() -> {
            try {
                startLatch.await();
                for (int i = 0; i < addsPerThread; i++) {
                    bsm.add(new ErrorStatus("msg-" + i, this));
                }
            } catch (Exception e) {
                exceptionOccurred.set(true);
            } finally {
                doneLatch.countDown();
            }
        });
        adder.start();
        // let the adder run
        startLatch.countDown();
        // clear while adds are happening
        bsm.clear();
        // wait for the adder to finish
        doneLatch.await();
        assertFalse(exceptionOccurred.get(), "No exception should be thrown during concurrent add/clear");
        assertEquals(0, bsm.getCount(), "Count must be zero after clear, even with concurrent adds");
        assertTrue(bsm.getCopyOfStatusList().isEmpty(), "Status list must be empty after clear");
        assertEquals(0, getTailBufferLength(bsm), "Tail buffer must be empty after clear");
    }
}