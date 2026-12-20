package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import ch.qos.logback.core.status.StatusListener;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_5_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream ps;

    /**
     * Very small stub of {@link Status}. Only the methods required by
     * {@link StatusPrinter} are implemented.
     */
//     private static class MockStatus implements Status {

        private final int level;

        private final String message;

        MockStatus(int level) {
            this.level = level;
            this.message = "MockStatus level=" + level;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public long getTimestamp() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getOrigin() {
            return this;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

//         @Override
//         public String getThrowableStrRep() {
//             return null;
//         }

        @Override
        public void add(Status status) {
            /* no‑op */
        }

        @Override
        public boolean remove(Status status) {
            throw new UnsupportedOperationException();
        }

//         @Override
//         public int compareTo(Status o) {
//             return Integer.compare(this.level, o.getLevel());
//         }

        @Override
        public Iterator<Status> iterator() {
            // No child statuses in this mock implementation.
            return Collections.emptyIterator();
        }

        @Override
        public String toString() {
            return message;
        }
    }

    /**
     * Minimal {@link StatusManager} implementation that returns a configurable
     * list of {@link Status} objects.
     */
//     private static class MockStatusManager implements StatusManager {

        private final List<Status> statusList;

        MockStatusManager(List<Status> statusList) {
            this.statusList = statusList;
        }

        @Override
        public void add(Status status) {
            if (statusList != null) {
                statusList.add(status);
            }
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return statusList;
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            // No listeners are used in these tests.
            return Collections.emptyList();
        }

        @Override
        public void clear() {
            if (statusList != null) {
                statusList.clear();
            }
        }

//         @Override
//         public boolean remove(StatusListener listener) {
//             // No listeners are stored; simply return false.
//             return false;
//         }

        // The following methods are not required for the tests; they are
        // provided without @Override to avoid compilation issues if the
        // interface signature changes in future Logback versions.
        public void add(Status status, int i) {
            throw new UnsupportedOperationException();
        }

        public void add(Status status, int i, int i1) {
            throw new UnsupportedOperationException();
        }

        public void addError(String s) {
            throw new UnsupportedOperationException();
        }

        public void addInfo(String s) {
            throw new UnsupportedOperationException();
        }

        public void addWarn(String s) {
            throw new UnsupportedOperationException();
        }

        public void addError(String s, Throwable throwable) {
            throw new UnsupportedOperationException();
        }

        public void addInfo(String s, Throwable throwable) {
            throw new UnsupportedOperationException();
        }

        public void addWarn(String s, Throwable throwable) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * {@link StatusManager} that deliberately throws an exception when the
     * status list is requested.
     */
//     private static class ExceptionThrowingStatusManager implements StatusManager {

        @Override
        public List<Status> getCopyOfStatusList() {
            throw new IllegalStateException("forced exception");
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }

        @Override
        public void add(Status status) {
        }

        @Override
        public void clear() {
        }

//         @Override
//         public boolean remove(StatusListener listener) {
//             return false;
//         }

        public void add(Status status, int i) {
        }

        public void add(Status status, int i, int i1) {
        }

        public void addError(String s) {
        }

        public void addInfo(String s) {
        }

        public void addWarn(String s) {
        }

        public void addError(String s, Throwable throwable) {
        }

        public void addInfo(String s, Throwable throwable) {
        }

        public void addWarn(String s, Throwable throwable) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        ps = new PrintStream(outputStream);
        // Redirect the static print stream used by StatusPrinter
        StatusPrinter.setPrintStream(ps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out stream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(System.out);
        ps = null;
        outputStream = null;
    }

    /**
     * Verify that when the threshold is zero (the lowest possible value) all
     * statuses present in the {@link StatusManager} are printed.
     */
    @Test
    void print_AllStatusesWhenThresholdZero() {
        // given
        ContextBase context = new ContextBase();
        StatusManager sm = context.getStatusManager();
        // add a couple of different status objects
        sm.add(new InfoStatus("info message", this));
        sm.add(new ErrorStatus("error message", this));
        // when
        StatusPrinter.print(sm, 0L);
        // then
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Info status should be printed");
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Error status should be printed");
    }

    /**
     * Verify that when a very large threshold is supplied (greater than any
     * status timestamp) nothing is printed.
     */
    @Test
    void print_NoStatusesWhenThresholdVeryHigh() {
        // given
        ContextBase context = new ContextBase();
        StatusManager sm = context.getStatusManager();
        sm.add(new InfoStatus("info message", this));
        sm.add(new ErrorStatus("error message", this));
        // when: use a threshold that is larger than any possible status timestamp
        StatusPrinter.print(sm, Long.MAX_VALUE);
        // then
        String result = outputStream.toString();
        // The output should be empty (or at most contain whitespace/newlines)
        assertTrue(result.trim().isEmpty(), "No statuses should be printed when threshold is excessively high");
    }

    @Test
    void print_NullStatusManager_throwsNPE() {
        // given
        StatusManager sm = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, 0L), "Calling print with a null StatusManager should throw NPE");
    }

    @Test
    void print_EmptyStatusManager_producesNoOutput() {
        // given
        StatusManager sm = new MockStatusManager(Collections.emptyList());
        // when
        StatusPrinter.print(sm, 0L);
        // then
        assertTrue(outputStream.toString().trim().isEmpty(), "No output should be produced for an empty StatusManager");
    }

    @Test
    void print_SingleStatusBelowThreshold_producesNoOutput() {
        // given
        StatusManager sm = new MockStatusManager(new ArrayList<>(Arrays.asList(new MockStatus(100))));
        // when
        StatusPrinter.print(sm, 200L);
        // then
        assertTrue(outputStream.toString().trim().isEmpty(), "Status below threshold must not be printed");
    }

    @Test
    void print_SingleStatusAboveThreshold_isPrinted() {
        // given
        StatusManager sm = new MockStatusManager(new ArrayList<>(Arrays.asList(new MockStatus(300))));
        // when
        StatusPrinter.print(sm, 200L);
        // then
        String out = outputStream.toString();
        assertTrue(out.contains("MockStatus level=300"), "Status above threshold should appear in the output");
    }

    @Test
    void print_MultipleStatusesMixedThreshold_correctSubsetPrinted() {
        // given
        List<Status> list = new ArrayList<>(Arrays.asList(new MockStatus(50), new MockStatus(150), new MockStatus(250)));
        StatusManager sm = new MockStatusManager(list);
        // when
        StatusPrinter.print(sm, 150L);
        // then
        String out = outputStream.toString();
        assertTrue(out.contains("MockStatus level=150"));
        assertTrue(out.contains("MockStatus level=250"));
        assertFalse(out.contains("MockStatus level=50"), "Status below threshold must not be printed");
    }

    @Test
    void print_ThresholdZero_omitsNegativeLevels() {
        // given
        List<Status> list = new ArrayList<>(Arrays.asList(new MockStatus(-10), new MockStatus(0), new MockStatus(10)));
        StatusManager sm = new MockStatusManager(list);
        // when
        StatusPrinter.print(sm, 0L);
        // then
        String out = outputStream.toString();
        assertTrue(out.contains("MockStatus level=0"));
        assertTrue(out.contains("MockStatus level=10"));
        assertFalse(out.contains("MockStatus level=-10"), "Negative level should be omitted when threshold is zero");
    }

    @Test
    void print_NegativeThreshold_allStatusesPrinted() {
        // given
        List<Status> list = new ArrayList<>(Arrays.asList(new MockStatus(-20), new MockStatus(5)));
        StatusManager sm = new MockStatusManager(list);
        // when
        StatusPrinter.print(sm, -15L);
        // then
        String out = outputStream.toString();
        assertTrue(out.contains("MockStatus level=-20"));
        assertTrue(out.contains("MockStatus level=5"));
    }

    @Test
    void print_VeryHighThreshold_producesNoOutput() {
        // given
        List<Status> list = new ArrayList<>(Arrays.asList(new MockStatus(100), new MockStatus(200)));
        StatusManager sm = new MockStatusManager(list);
        // when
        StatusPrinter.print(sm, 1000L);
        // then
        assertTrue(outputStream.toString().trim().isEmpty(), "No output should be produced when threshold exceeds all levels");
    }

    @Test
    void print_PrintStreamRedirection_customStreamReceivesOutput() {
        // given
        StatusManager sm = new MockStatusManager(new ArrayList<>(Arrays.asList(new MockStatus(123))));
        // when
        StatusPrinter.print(sm, 0L);
        // then
        String out = outputStream.toString();
        assertTrue(out.contains("MockStatus level=123"), "Custom PrintStream should receive the printed line");
    }

    @Test
    void print_NullPrintStream_throwsNPE() {
        // given
        StatusPrinter.setPrintStream(null);
        StatusManager sm = new MockStatusManager(new ArrayList<>(Arrays.asList(new MockStatus(10))));
        // when / then
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, 0L), "If the configured PrintStream is null, a NPE should be thrown");
    }

    @Test
    void print_NullStatusList_throwsNPE() {
        // given
        StatusManager sm = new MockStatusManager(null);
        // when / then
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, 0L), "A null status list should cause a NullPointerException");
    }

    @Test
    void print_NullStatusInList_throwsNPE() {
        // given
        List<Status> list = new ArrayList<>(Arrays.asList(new MockStatus(100), null, new MockStatus(200)));
        StatusManager sm = new MockStatusManager(list);
        // when / then
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, 0L), "A null element inside the status list should cause a NullPointerException");
    }

    @Test
    void print_StatusManagerThrowsException_propagatesIllegalStateException() {
        // given
        StatusManager sm = new ExceptionThrowingStatusManager();
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusPrinter.print(sm, 0L), "Exception from StatusManager should propagate");
        assertEquals("forced exception", ex.getMessage());
    }
}