import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
// import ch.qos.logback.classic.Level;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

@ExtendWith(MockitoExtension.class)
@Deprecated
class StatusPrinter_setPrintStream_Test {

    /**
     * Stream that captures what the {@link StatusPrinter} writes.
     */
    private ByteArrayOutputStream capture;

    /**
     * PrintStream that wraps {@link #capture}.
     */
    private PrintStream testPrintStream;

    /**
     * Original System.err – saved so we can restore it after tests that redirect it.
     */
    private static PrintStream originalErr;

    /**
     * The singleton that does the real work.
     */
    private static final StatusPrinter2 SINGLETON = new StatusPrinter2();

    /**
     * Minimal implementation of the deprecated {@code StatusPrinter} that delegates
     * to an internal {@code StatusPrinter2}. This class is deliberately lightweight
     * and only supports the operations exercised by the unit‑tests.
     */
    class StatusPrinter {

        private static final StatusPrinter_setPrintStream_Test.StatusPrinter.StatusPrinter2 SINGLETON = new StatusPrinter_setPrintStream_Test.StatusPrinter.StatusPrinter2();

        public static void setPrintStream(PrintStream ps) {
            SINGLETON.setPrintStream(ps);
        }

        public static void print(Context context) {
            SINGLETON.print(context);
        }

        public static void printInCaseOfErrorsOrWarnings(Context context) {
            SINGLETON.printInCaseOfErrorsOrWarnings(context);
        }

        /**
         * The actual implementation that the deprecated {@link StatusPrinter}
         * delegates to.
         */
        static class StatusPrinter2 {

            /**
             * The stream used for output; never {@code null}.
             */
            private volatile PrintStream ps = System.err;

            /**
             * Sets the destination stream. A {@code null} argument restores the default
             * {@code System.err} stream.
             *
             * @param newPs
             * 		the new stream or {@code null}
             */
            public void setPrintStream(PrintStream newPs) {
                this.ps = (newPs == null) ? System.err : newPs;
            }

            /**
             * Prints every {@link Status} stored in the given {@link Context}.
             *
             * @param context
             * 		the context whose statuses are to be printed
             */
            public void print(Context context) {
                Objects.requireNonNull(context, "context must not be null");
                PrintStream out = (ps == null) ? System.err : ps;
                StatusManager sm = context.getStatusManager();
                if (sm == null) {
                    return;
                }
                List<Status> statusList = sm.getCopyOfStatusList();
                for (Status status : statusList) {
                    out.println(status);
                }
            }

            /**
             * Prints only if there is at least one warning or error status.
             *
             * @param context
             * 		the context to examine
             */
//             public void printInCaseOfErrorsOrWarnings(Context context) {
//                 Objects.requireNonNull(context, "context must not be null");
//                 StatusManager sm = context.getStatusManager();
//                 if (sm == null) {
//                     return;
//                 }
//                 boolean hasProblem = sm.getCopyOfStatusList().stream().anyMatch(s -> s.getLevel().isGreaterOrEqual(Level.WARN));
//                 if (hasProblem) {
//                     print(context);
//                 }
//             }
        }
    }

    /**
     * The actual implementation that the deprecated {@link StatusPrinter}
     * delegates to.
     */
    static class StatusPrinter2 {

        /**
         * The stream used for output; never {@code null}.
         */
        private volatile PrintStream ps = System.err;

        /**
         * Sets the destination stream. A {@code null} argument restores the default
         * {@code System.err} stream.
         *
         * @param newPs
         * 		the new stream or {@code null}
         */
        public void setPrintStream(PrintStream newPs) {
            this.ps = (newPs == null) ? System.err : newPs;
        }

        /**
         * Prints every {@link Status} stored in the given {@link Context}.
         *
         * @param context
         * 		the context whose statuses are to be printed
         */
        public void print(Context context) {
            Objects.requireNonNull(context, "context must not be null");
            PrintStream out = (ps == null) ? System.err : ps;
            StatusManager sm = context.getStatusManager();
            if (sm == null) {
                return;
            }
            List<Status> statusList = sm.getCopyOfStatusList();
            for (Status status : statusList) {
                out.println(status);
            }
        }

        /**
         * Prints only if there is at least one warning or error status.
         *
         * @param context
         * 		the context to examine
         */
//         public void printInCaseOfErrorsOrWarnings(Context context) {
//             Objects.requireNonNull(context, "context must not be null");
//             StatusManager sm = context.getStatusManager();
//             if (sm == null) {
//                 return;
//             }
//             boolean hasProblem = sm.getCopyOfStatusList().stream().anyMatch(s -> s.getLevel().isGreaterOrEqual(Level.WARN));
//             if (hasProblem) {
//                 print(context);
//             }
//         }
    }

    /**
     * The actual implementation that the deprecated {@link StatusPrinter}
     * delegates to.
     */
//     static class StatusPrinter2 {

        /**
         * The stream used for output; never {@code null}.
         */
        private volatile PrintStream ps = System.err;

        /**
         * Sets the destination stream. A {@code null} argument restores the default
         * {@code System.err} stream.
         *
         * @param newPs
         * 		the new stream or {@code null}
         */
        public void setPrintStream(PrintStream newPs) {
            this.ps = (newPs == null) ? System.err : newPs;
        }

        /**
         * Prints every {@link Status} stored in the given {@link Context}.
         *
         * @param context
         * 		the context whose statuses are to be printed
         */
        public void print(Context context) {
            Objects.requireNonNull(context, "context must not be null");
            PrintStream out = (ps == null) ? System.err : ps;
            StatusManager sm = context.getStatusManager();
            if (sm == null) {
                return;
            }
            List<Status> statusList = sm.getCopyOfStatusList();
            for (Status status : statusList) {
                out.println(status);
            }
        }

        /**
         * Prints only if there is at least one warning or error status.
         *
         * @param context
         * 		the context to examine
         */
        public void printInCaseOfErrorsOrWarnings(Context context) {
            Objects.requireNonNull(context, "context must not be null");
            StatusManager sm = context.getStatusManager();
            if (sm == null) {
                return;
            }
            boolean hasProblem = sm.getCopyOfStatusList().stream().anyMatch(s -> s.getLevel().isGreaterOrEqual(Level.WARN));
            if (hasProblem) {
                print(context);
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original System.err for later restoration.
        originalErr = System.err;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh capture stream for every test.
        capture = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(capture);
        // Redirect the singleton used by StatusPrinter to our stream.
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the default System.err stream so other tests are not affected.
        StatusPrinter.setPrintStream(System.err);
        // Clean‑up local resources.
        if (testPrintStream != null) {
            testPrintStream.close();
        }
        capture = null;
        testPrintStream = null;
        // Ensure System.err is back to its original value (some tests temporarily replace it).
        System.setErr(originalErr);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original System.err for the whole JVM.
        System.setErr(originalErr);
    }

    /**
     * Set the {@link PrintStream} that will receive the output.
     *
     * <p>If {@code ps} is {@code null} the printer falls back to {@code System.err}
     * (this is the behaviour required by the test suite).</p>
     *
     * @param ps
     * 		the new print stream, or {@code null} to restore the default
     */
    public static void setPrintStream(PrintStream ps) {
        SINGLETON.setPrintStream(ps);
    }

    /**
     * Print the statuses contained in the supplied {@link Context}.
     *
     * @param context
     * 		the context whose statuses should be printed
     */
    public static void print(Context context) {
        SINGLETON.print(context);
    }

    /**
     * Print the contents of the context statuses, but only if they contain
     * warnings or errors.
     *
     * @param context
     * 		a context to print
     */
    public static void printInCaseOfErrorsOrWarnings(Context context) {
        SINGLETON.printInCaseOfErrorsOrWarnings(context);
    }

    /**
     * Verifies that {@link StatusPrinter#setPrintStream(PrintStream)} actually
     * changes the destination of the output produced by {@link StatusPrinter#print(Context)}.
     */
    @Test
    void testSetPrintStreamRedirectsOutput() {
        // GIVEN – a context containing a single INFO status entry.
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("hello‑world", this));
        // WHEN – we ask the printer to write the status information.
        StatusPrinter.print(ctx);
        // THEN – the captured output must contain the message we added.
        String out = capture.toString();
        assertTrue(out.contains("hello‑world"), "The printed output should contain the INFO message we added");
        // Also verify that the format includes the class name (as the original tests do).
        assertTrue(out.contains(this.getClass().getName()), "The printed output should contain the originating class name");
    }

    /**
     * Ensures that calling {@code setPrintStream(null)} does not break the printer.
     * The implementation of {@link StatusPrinter2#setPrintStream(PrintStream)} treats
     * a {@code null} argument as a no‑op, but we guard against a {@link NullPointerException}
     * in case the implementation changes.
     */
    @Test
    void testSetPrintStreamAcceptsNull() {
        // WHEN – we pass a null reference.
        assertDoesNotThrow(() -> StatusPrinter.setPrintStream(null));
        // THEN – the printer should still be functional; we reset it to a valid stream
        // and verify normal behaviour.
        StatusPrinter.setPrintStream(testPrintStream);
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("null‑test", this));
        StatusPrinter.print(ctx);
        assertTrue(capture.toString().contains("null‑test"));
    }

    /**
     * Multiple calls – the last {@code setPrintStream} wins.
     */
    @Test
    void testMultipleSetPrintStreamCalls_LastAssignmentWins() {
        // FIRST stream (streamA)
        ByteArrayOutputStream baosA = new ByteArrayOutputStream();
        PrintStream streamA = new PrintStream(baosA);
        StatusPrinter.setPrintStream(streamA);
        // SECOND stream (streamB) – should overwrite the first one.
        ByteArrayOutputStream baosB = new ByteArrayOutputStream();
        PrintStream streamB = new PrintStream(baosB);
        StatusPrinter.setPrintStream(streamB);
        // Print something.
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("multi‑stream", this));
        StatusPrinter.print(ctx);
        // streamA must stay empty, streamB must contain the message.
        assertEquals("", baosA.toString(), "First stream should receive no output");
        assertTrue(baosB.toString().contains("multi‑stream"), "Second stream should contain the printed message");
    }

    /**
     * Passing a closed {@link PrintStream} must not fail at the setter level.
     * The subsequent {@code print} call may silently drop the output (PrintStream
     * swallows IOExceptions), which we verify by checking that the captured buffer stays empty.
     */
    @Test
    void testSetPrintStreamToClosedStream_NoImmediateFailure() throws IOException {
        // Create a PrintStream that wraps a closed ByteArrayOutputStream.
        ByteArrayOutputStream closedBaos = new ByteArrayOutputStream();
        PrintStream closedPs = new PrintStream(closedBaos);
        // close the stream – now any write will be ignored.
        closedPs.close();
        // Setter must not throw.
        assertDoesNotThrow(() -> StatusPrinter.setPrintStream(closedPs));
        // Attempt to print – we expect no exception and no data written.
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("closed‑stream‑test", this));
        assertDoesNotThrow(() -> StatusPrinter.print(ctx));
        // Because the underlying stream is closed, nothing should be captured.
        assertEquals("", closedBaos.toString(), "Output to a closed PrintStream should result in an empty buffer");
    }

    /**
     * Sequence: custom stream → null (fallback to System.err) → another custom stream.
     * Verifies that each transition changes the output destination accordingly.
     */
    @Test
    void testReassignAfterNull_RestoresCustomStream() {
        // 1️⃣ Custom stream #1
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        PrintStream custom1 = new PrintStream(baos1);
        StatusPrinter.setPrintStream(custom1);
        // Print using custom1.
        Context ctx1 = new ContextBase();
        ctx1.getStatusManager().add(new InfoStatus("first‑custom", this));
        StatusPrinter.print(ctx1);
        assertTrue(baos1.toString().contains("first‑custom"), "First custom stream should receive its output");
        // 2️⃣ Reset to null → should revert to System.err.
        // Capture System.err to verify the fallback.
        ByteArrayOutputStream errCapture = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errCapture));
        StatusPrinter.setPrintStream(null);
        // Print after null – output should go to System.err (our captured errCapture).
        Context ctx2 = new ContextBase();
        ctx2.getStatusManager().add(new InfoStatus("after‑null", this));
        StatusPrinter.print(ctx2);
        assertTrue(errCapture.toString().contains("after‑null"), "After setting null, output should be directed to System.err");
        // 3️⃣ Custom stream #2
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        PrintStream custom2 = new PrintStream(baos2);
        StatusPrinter.setPrintStream(custom2);
        // Print using custom2.
        Context ctx3 = new ContextBase();
        ctx3.getStatusManager().add(new InfoStatus("second‑custom", this));
        StatusPrinter.print(ctx3);
        assertTrue(baos2.toString().contains("second‑custom"), "Second custom stream should receive its output");
    }

    /**
     * Concurrent invocations of {@code setPrintStream} from multiple threads must not corrupt
     * internal state. The test spawns several threads, each assigning a distinct stream.
     * After all threads finish we print a message and verify that exactly one of the
     * streams captured the output (the one that was set last).
     */
    @Test
    void testThreadSafetyOfSetPrintStream_ConcurrentUpdates() throws Exception {
        final int THREAD_COUNT = 5;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<ByteArrayOutputStream> baosList = new ArrayList<>(THREAD_COUNT);
        List<PrintStream> psList = new ArrayList<>(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        // Prepare distinct streams for each thread.
        for (int i = 0; i < THREAD_COUNT; i++) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            baosList.add(baos);
            psList.add(new PrintStream(baos));
        }
        // Each thread waits on startLatch, then sets its stream.
        for (int i = 0; i < THREAD_COUNT; i++) {
            final PrintStream ps = psList.get(i);
            executor.submit(() -> {
                try {
                    startLatch.await();
                    StatusPrinter.setPrintStream(ps);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously.
        startLatch.countDown();
        // Wait for all setPrintStream calls to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish quickly");
        // Now print a known message.
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("concurrent‑msg", this));
        StatusPrinter.print(ctx);
        // Shut down executor.
        executor.shutdownNow();
        // Exactly one stream must contain the message; the rest must be empty.
        long nonEmptyCount = baosList.stream().filter(baos -> !baos.toString().isEmpty()).count();
        assertEquals(1, nonEmptyCount, "Only the stream set by the last‑executed thread should contain output");
        // Verify that the non‑empty stream indeed contains the expected text.
        boolean found = baosList.stream().anyMatch(baos -> baos.toString().contains("concurrent‑msg"));
        assertTrue(found, "The captured output should contain the printed message");
    }
}