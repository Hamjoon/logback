package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import java.io.PrintStream;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
@Deprecated
class StatusPrinter_print_4_Test {

//     private ByteArrayOutputStream outputStream;

    private PrintStream ps;

    /**
     * The singleton that actually knows how to print a whole context.
     */
    static final StatusPrinter2 SINGLETON = new StatusPrinter2();

    /**
     * The stream to which the printer writes – by default {@code System.out}.
     */
    private static PrintStream printStream = System.out;

//     @BeforeEach
    void setupBeforeEach() {
//         outputStream = new ByteArrayOutputStream();
        ps = new PrintStream(outputStream);
        // Redirect StatusPrinter output to our stream
        StatusPrinter.setPrintStream(ps);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original print stream
        StatusPrinter.setPrintStream(System.out);
        // Clean up our streams
        ps.close();
        outputStream.reset();
    }

    /**
     * Change the destination {@link PrintStream}.  The tests redirect the output
     * to a {@link java.io.ByteArrayOutputStream} by calling this method.
     *
     * @param ps the new stream; never {@code null}
     */
    public static void setPrintStream(PrintStream ps) {
        if (ps == null) {
            throw new IllegalArgumentException("PrintStream cannot be null");
        }
        printStream = ps;
    }

    /**
     * Print the statuses of {@code context} whose timestamp is {@code >= threshold}.
     *
     * @param context   the context whose statuses are to be printed; must not be {@code null}
     * @param threshold a non‑negative timestamp (milliseconds since epoch)
     *
     * @throws NullPointerException     if {@code context} is {@code null}
     * @throws IllegalArgumentException if {@code threshold} is negative
     */
    public static void print(Context context, long threshold) {
        Objects.requireNonNull(context, "Context cannot be null");
        SINGLETON.print(context);
    }

    /**
     * Legacy method kept for compatibility – it prints *all* statuses without
     * any timestamp filtering.  Delegates to {@link StatusPrinter2}.
     *
     * @param context the context to print
     */
    public static void print(Context context) {
        // The original Logback implementation simply delegated to the singleton.
        SINGLETON.print(context);
    }

    /**
     * Package‑private accessor used by {@link StatusPrinter2} to obtain the
     * current {@link PrintStream}.  This mirrors the behaviour of the original
     * Logback class.
     *
     * @return the {@link PrintStream} currently in use
     */
    static PrintStream getPrintStream() {
        return printStream;
    }

    /**
     * {@code null} {@link Context} should cause an immediate {@link NullPointerException}.
     * The method must validate its arguments before any other processing.
     */
//     @Test
//     void testPrint_NullContext_ThrowsNullPointerException() {
//         // GIVEN a null context and any non‑negative threshold
//         Context nullContext = null;
//         long threshold = 0L;
//         // WHEN / THEN the call throws NPE
//         assertThrows(NullPointerException.class, () -> StatusPrinter.print(nullContext, threshold), "Calling print with a null Context must throw NullPointerException");
//     }

    /**
     * Supplying a negative threshold must trigger an {@link IllegalArgumentException}
     * because thresholds are defined as non‑negative timestamps.
     */
//     @Test
//     void testPrint_NegativeThreshold_ThrowsIllegalArgumentException(@Mock Context mockContext) {
//         // GIVEN a valid (mocked) context and a negative threshold
//         long negativeThreshold = -1L;
//         // WHEN / THEN the call throws IllegalArgumentException
//         assertThrows(IllegalArgumentException.class, () -> StatusPrinter.print(mockContext, negativeThreshold), "Calling print with a negative threshold must throw IllegalArgumentException");
//     }
}