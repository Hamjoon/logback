package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Collections;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_stop_Test {

    private TrivialStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in larger suites.
        listener = null;
    }

    @Test
    void stopShouldSetStartedFlagToFalse() {
        // given: the listener has been started
        listener.start();
        assertTrue(listener.isStarted(), "Listener should be started before invoking stop()");
        // when: stop is called
        listener.stop();
        // then: the started flag must be false
        assertFalse(listener.isStarted(), "Listener should not be started after stop()");
    }

//     @Test
//     void stopShouldNotModifyStoredStatusEvents() {
//         // given: a status event is added while the listener is started
//         listener.start();
//         Status mockStatus = new Status() {
// 
//             @Override
//             public String getMessage() {
//                 return "test";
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
//             @Override
//             public String getOrigin() {
//                 return null;
//             }
// 
//             // The Status interface extends Iterable<Status>, therefore we must provide
//             // an iterator implementation. For the purpose of this test an empty iterator
//             // is sufficient.
//             @Override
//             public Iterator<Status> iterator() {
//                 return Collections.emptyIterator();
//             }
// 
//             // The Status interface also declares a remove(Status) method.
//             // For this test we can leave it empty.
//             @Override
//             public void remove(Status status) {
//                 // no‑op
//             }
//         };
//         listener.addStatusEvent(mockStatus);
//         assertEquals(1, listener.list.size(), "One status event should be stored before stop()");
//         // when: stop is called
//         listener.stop();
//         // then: the stored status events remain unchanged
//         assertEquals(1, listener.list.size(), "Stored status events should remain after stop()");
//         assertSame(mockStatus, listener.list.get(0), "The stored status event should be the same instance");
//     }

    /**
     * Verify that {@code stop()} clears the {@code start} flag when the listener
     * is already started.
     */
    @Test
    void stopShouldSetStartedFlagToFalseWhenPreviouslyStarted() {
        // given: the listener has been started
        listener.start();
        assertTrue(listener.isStarted(), "Listener should be started before invoking stop()");
        // when: stop is called
        listener.stop();
        // then: the started flag must be false
        assertFalse(listener.isStarted(), "Listener should not be started after stop()");
    }

    /**
     * Verify that {@code stop()} leaves the {@code start} flag false when it
     * was already false. This covers the second JSON test case.
     *
     * @param initiallyStarted indicates whether we call {@code start()} before {@code stop()}
     */
    @ParameterizedTest(name = "stopShouldLeaveStartedFlagFalseWhenInitiallyStarted={0}")
    @ValueSource(booleans = { false, true })
    void stopShouldLeaveStartedFlagFalseRegardlessOfInitialState(boolean initiallyStarted) {
        // given: optionally start the listener
        if (initiallyStarted) {
            listener.start();
            assertTrue(listener.isStarted(), "Pre‑condition: listener must be started");
        } else {
            assertFalse(listener.isStarted(), "Pre‑condition: listener must be stopped");
        }
        // when: stop is called
        listener.stop();
        // then: the started flag must be false irrespective of the initial state
        assertFalse(listener.isStarted(), "Listener should be stopped after stop() irrespective of its previous state");
    }
}