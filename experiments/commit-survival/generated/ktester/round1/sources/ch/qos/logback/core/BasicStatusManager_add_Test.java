package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.StatusBase;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
// import ch.qos.logback.core.status.DebugStatus;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_add_Test {

    private BasicStatusManager bsm;

    @Mock
    private StatusListener // Mockito will initialise this
    mockListener;

    /**
     * a DEBUG level that may not be present in the used Logback version
     */
    private static final int DEBUG = Status.INFO - 1;

    /* --------------------------------------------------------------------- */
    private static class TestStatus extends StatusBase {

        TestStatus(int level, String message) {
            // StatusBase constructor: (int level, String message, Object origin)
//             super(level, message, null);
        }

//         @Override
//         public int getLevel() {
//             return level;
//         }

//         @Override
//         public String getMessage() {
//             return message;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
        // mockListener is injected by MockitoExtension
    }

    /**
     * Utility to obtain the current size of the private {@code tailBuffer}.
     */
    private int getTailBufferSize(BasicStatusManager manager) throws Exception {
        Field tailField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tail = (CyclicBuffer<Status>) tailField.get(manager);
        // CyclicBuffer exposes a public size() method
        return (int) tail.getClass().getMethod("size").invoke(tail);
    }

    @Test
    void addsStatusUpdatesCountAndLevel() {
        // initially empty
        assertEquals(0, bsm.getCount());
        assertEquals(Status.INFO, bsm.getLevel());
        // add an INFO level status
        Status infoStatus = new InfoStatus("info", this);
        bsm.add(infoStatus);
        assertEquals(1, bsm.getCount());
        assertEquals(Status.INFO, bsm.getLevel());
        // add a higher level (ERROR) status – level should bump up
        Status error = new ErrorStatus("error", this);
        bsm.add(error);
        assertEquals(2, bsm.getCount());
        assertEquals(Status.ERROR, bsm.getLevel());
    }

    @Test
    void headerAndTailBuffersAreHonoured() {
        int margin = 300;
        int total = BasicStatusManager.MAX_HEADER_COUNT + BasicStatusManager.TAIL_SIZE + margin;
        // keep a witness list that contains the expected order:
        // first MAX_HEADER_COUNT entries, then the last TAIL_SIZE entries
        List<Status> witness = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            Status s = new ErrorStatus(String.valueOf(i), this);
            bsm.add(s);
            if (i < BasicStatusManager.MAX_HEADER_COUNT) {
                witness.add(s);
            }
            if (i >= BasicStatusManager.MAX_HEADER_COUNT + margin) {
                witness.add(s);
            }
        }
        List<Status> result = bsm.getCopyOfStatusList();
        assertNotNull(result);
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + BasicStatusManager.TAIL_SIZE, result.size(), "Result list size should equal header + tail size");
        // verify order and equality
        assertEquals(witness.size(), result.size(), "Witness size must match result size");
        for (int i = 0; i < witness.size(); i++) {
            assertEquals(witness.get(i).getMessage(), result.get(i).getMessage(), "Message at index " + i + " differs");
        }
    }

    @Test
    void listenersAreNotifiedWhenStatusIsAdded() {
        // register the mock listener – add returns true for the first registration
        assertTrue(bsm.add(mockListener));
        // create a status and add it
        Status status = new ErrorStatus("listener test", this);
        bsm.add(status);
        // verify that the listener received exactly one event with the same status instance
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(status);
    }

    @Test
    void duplicateListenerInstallationIsRejected() {
        // first installation succeeds
        assertTrue(bsm.add(mockListener));
        // second installation of the same mock should be rejected
        assertFalse(bsm.add(mockListener));
        // only one listener should be present
        List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void add_HeaderStorage_LevelUnchanged() throws Exception {
        // register listener
        assertTrue(bsm.add(mockListener));
        InfoStatus status = new InfoStatus("header1", this);
        bsm.add(status);
        // expectations
        assertEquals(1, bsm.getCount(), "count must be incremented");
        assertEquals(Status.INFO, bsm.getLevel(), "level stays INFO");
        assertEquals(1, bsm.getCopyOfStatusList().size(), "status stored in header");
        assertEquals(0, getTailBufferSize(bsm), "tail buffer remains empty");
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(status);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void add_HeaderStorage_LevelIncreased() throws Exception {
        assertTrue(bsm.add(mockListener));
        ErrorStatus status = new ErrorStatus("error1", this);
        bsm.add(status);
        assertEquals(1, bsm.getCount());
        assertEquals(Status.ERROR, bsm.getLevel(), "level should bump to ERROR");
        assertEquals(1, bsm.getCopyOfStatusList().size());
        assertEquals(0, getTailBufferSize(bsm));
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(status);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void add_TailStorage_AfterHeaderFull() throws Exception {
        assertTrue(bsm.add(mockListener));
        // pre‑populate header with MAX_HEADER_COUNT entries
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            bsm.add(new InfoStatus("h" + i, this));
        }
        // now add a WARN status – should go to tail buffer
        WarnStatus tailStatus = new WarnStatus("tail1", this);
        bsm.add(tailStatus);
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, bsm.getCount());
        assertEquals(Status.WARN, bsm.getLevel(), "WARN > INFO");
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, bsm.getCopyOfStatusList().size(), "header size stays at MAX_HEADER_COUNT");
        assertEquals(1, getTailBufferSize(bsm), "tail buffer contains the new status");
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(tailStatus);
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void add_TailStorage_LevelNotHigher() throws Exception {
//         assertTrue(bsm.add(mockListener));
//         // fill header
//         for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
//             bsm.add(new InfoStatus("h" + i, this));
//         }
//         // manager level is still INFO
//         DebugStatus debugStatus = new DebugStatus("tail2", this);
//         bsm.add(debugStatus);
//         assertEquals(BasicStatusManager.MAX_HEADER_COUNT + 1, bsm.getCount());
//         assertEquals(Status.INFO, bsm.getLevel(), "level stays INFO because DEBUG < INFO");
//         assertEquals(BasicStatusManager.MAX_HEADER_COUNT, bsm.getCopyOfStatusList().size());
//         assertEquals(1, getTailBufferSize(bsm));
//         Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(debugStatus);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void add_HeaderStorage_AtBoundary() throws Exception {
        assertTrue(bsm.add(mockListener));
        // pre‑populate with MAX_HEADER_COUNT‑1 entries
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT - 1; i++) {
            bsm.add(new InfoStatus("h" + i, this));
        }
        InfoStatus boundaryStatus = new InfoStatus("boundaryHeader", this);
        bsm.add(boundaryStatus);
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, bsm.getCount());
        assertEquals(Status.INFO, bsm.getLevel());
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, bsm.getCopyOfStatusList().size(), "header should now be full");
        assertEquals(0, getTailBufferSize(bsm));
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(boundaryStatus);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void add_TailBuffer_WrapAround() throws Exception {
        assertTrue(bsm.add(mockListener));
        // fill header
        for (int i = 0; i < BasicStatusManager.MAX_HEADER_COUNT; i++) {
            bsm.add(new InfoStatus("h" + i, this));
        }
        // fill tail buffer completely (TAIL_SIZE entries)
        for (int i = 0; i < BasicStatusManager.TAIL_SIZE; i++) {
            bsm.add(new WarnStatus("t" + i, this));
        }
        // now add one more status – should overwrite the oldest tail entry
        ErrorStatus wrapStatus = new ErrorStatus("wrapAround", this);
        bsm.add(wrapStatus);
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT + BasicStatusManager.TAIL_SIZE + 1, bsm.getCount(), "total count after wrap‑around");
        assertEquals(Status.ERROR, bsm.getLevel(), "level updates to ERROR");
        assertEquals(BasicStatusManager.MAX_HEADER_COUNT, bsm.getCopyOfStatusList().size(), "header size unchanged");
        assertEquals(BasicStatusManager.TAIL_SIZE, getTailBufferSize(bsm), "tail buffer size stays at its max after wrap‑around");
        Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(wrapStatus);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void add_NoListenersRegistered() throws Exception {
        // deliberately do NOT register any listener
        InfoStatus status = new InfoStatus("noListener", this);
        bsm.add(status);
        assertEquals(1, bsm.getCount());
        assertEquals(Status.INFO, bsm.getLevel());
        assertEquals(1, bsm.getCopyOfStatusList().size());
        assertEquals(0, getTailBufferSize(bsm));
        // No interaction with mockListener because it was never added
        Mockito.verifyNoInteractions(mockListener);
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void add_FireEventBeforeCountIncrement() throws Exception {
//         assertTrue(bsm.add(mockListener));
//         // Capture the count value seen inside the listener callback
//         AtomicInteger countSeenInListener = new AtomicInteger(-1);
//         Mockito.doAnswer(invocation -> {
//             // count should still be 0 at this moment
//             countSeenInListener.set(bsm.getCount());
//             return null;
//         }).when(mockListener).addStatusEvent(Mockito.any(Status.class));
//         DebugStatus debugStatus = new DebugStatus("orderCheck", this);
//         bsm.add(debugStatus);
//         // Verify order: listener saw count 0, afterwards manager count is 1
//         assertEquals(0, countSeenInListener.get(), "listener must observe count before it is incremented");
//         assertEquals(1, bsm.getCount(), "final count after add()");
//         // DEBUG < INFO, so level stays INFO
//         assertEquals(Status.INFO, bsm.getLevel());
//         // status stored in header
//         assertEquals(1, bsm.getCopyOfStatusList().size());
//         assertEquals(0, getTailBufferSize(bsm));
//         Mockito.verify(mockListener, Mockito.times(1)).addStatusEvent(debugStatus);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void add_NullStatus_ThrowsNullPointerException() {
        // cast null to Status to avoid the overloaded add(StatusListener) method
        assertThrows(NullPointerException.class, () -> bsm.add((Status) null), "add(null) should throw NullPointerException");
        // Ensure nothing was changed
        assertEquals(0, bsm.getCount());
        assertEquals(Status.INFO, bsm.getLevel());
        assertTrue(bsm.getCopyOfStatusList().isEmpty());
    }
}