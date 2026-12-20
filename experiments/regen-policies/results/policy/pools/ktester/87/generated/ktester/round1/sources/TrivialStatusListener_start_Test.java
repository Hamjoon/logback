package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.status.Status;
import java.util.Collections;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_start_Test {

    private TrivialStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        listener = null;
    }

    /**
     * Helper that uses reflection to read the package‑private {@code start} field.
     */
    private static boolean getStartFlag(TrivialStatusListener l) throws Exception {
        Field f = TrivialStatusListener.class.getDeclaredField("start");
        f.setAccessible(true);
        return f.getBoolean(l);
    }

    @Test
    void start_shouldMarkListenerAsStarted() {
        // Given: a newly created listener (already set up in @BeforeEach)
        assertFalse(listener.isStarted(), "Listener should not be started before calling start()");
        // When: start() is invoked
        listener.start();
        // Then: the listener reports it is started
        assertTrue(listener.isStarted(), "Listener should be started after calling start()");
    }

    @Test
    @DisplayName("start() sets start flag to true and leaves list unchanged (empty)")
    void start_shouldMarkListenerAsStartedAndLeaveListUnchanged() throws Exception {
        // Pre‑condition: freshly created listener is not started and list is empty
        assertFalse(listener.isStarted(), "Listener should not be started before calling start()");
        assertTrue(listener.list.isEmpty(), "List should be empty before calling start()");
        // When: start() is invoked
        listener.start();
        // Then: internal start flag is true
        assertTrue(getStartFlag(listener), "Internal 'start' flag must be true after start()");
        // And: public API reports started
        assertTrue(listener.isStarted(), "Listener should report started after start()");
        // And: list remains empty
        assertTrue(listener.list.isEmpty(), "List must remain unchanged (empty) after start()");
    }

    @Test
    @DisplayName("start() is idempotent – multiple invocations keep start flag true and list unchanged")
    void start_idempotentMultipleCalls() throws Exception {
        // First call
        listener.start();
        assertTrue(getStartFlag(listener), "First call should set start flag to true");
        assertTrue(listener.isStarted(), "First call should make listener started");
        assertTrue(listener.list.isEmpty(), "List should still be empty after first start");
        // Capture current list reference to ensure it is not replaced
        List<Status> listReference = listener.list;
        // Second call – should not change anything
        listener.start();
        // Verify flag still true
        assertTrue(getStartFlag(listener), "Second call must keep start flag true");
        assertTrue(listener.isStarted(), "Listener should still report started after second start");
        // Verify list reference unchanged and still empty
        assertSame(listReference, listener.list, "List reference must remain the same after second start");
        assertTrue(listener.list.isEmpty(), "List must remain unchanged after second start");
    }

//     @Test
//     @DisplayName("start() preserves pre‑existing Status elements in the list")
//     void start_preservesExistingListElements() throws Exception {
//         // Arrange: add a dummy Status object to the list before calling start()
//         Status dummyStatus = new Status() {
// 
//             @Override
//             public String getMessage() {
//                 return "dummy";
//             }
// 
//             @Override
//             public int getLevel() {
//                 return 0;
//             }
// 
//             @Override
//             public long getTimestamp() {
//                 return System.currentTimeMillis();
//             }
// 
//             @Override
//             public Throwable getThrowable() {
//                 return null;
//             }
// 
//             // Status extends Iterable<Status>
//             @Override
//             public Iterator<Status> iterator() {
//                 return Collections.emptyIterator();
//             }
// 
//             // The Status interface also defines add/remove – provide no‑op implementations
//             @Override
//             public void add(Status status) {
//                 // no‑op for test dummy
//             }
// 
//             @Override
//             public void remove(Status status) {
//                 // no‑op for test dummy
//             }
//         };
//         listener.list.add(dummyStatus);
//         assertEquals(1, listener.list.size(), "Pre‑condition: list should contain one element");
//         // When: start() is invoked
//         listener.start();
//         // Then: start flag is true
//         assertTrue(getStartFlag(listener), "Start flag must be true after start()");
//         assertTrue(listener.isStarted(), "Listener should report started after start()");
//         // And: list still contains the original element
//         assertEquals(1, listener.list.size(), "List size must remain unchanged after start()");
//         assertSame(dummyStatus, listener.list.get(0), "Existing element must be the same instance after start()");
//     }
}