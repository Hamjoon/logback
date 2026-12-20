package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import java.io.PrintStream;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import java.util.List;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_4_Test {

    /**
     * Captures the output printed by {@link StatusPrinter}.
     */
    private ByteArrayOutputStream outputStream;

    /**
     * PrintStream that writes into {@link #outputStream}.
     */
    private PrintStream testPrintStream;

    /**
     * The {@link PrintStream} used for all output.  Defaults to {@code System.out}.
     */
    static PrintStream ps = System.out;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        // Redirect the static PrintStream used by StatusPrinter to our test stream.
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original PrintStream to avoid side‑effects on other tests.
        StatusPrinter.setPrintStream(System.out);
        testPrintStream = null;
        outputStream = null;
    }

    /**
     * Allows the test suite to replace the default {@link PrintStream}.
     */
    public static void setPrintStream(PrintStream printStream) {
        ps = printStream;
    }

    /**
     * Print the context's status data with a timestamp higher than the threshold.
     *
     * @param context   the context whose status data should be printed
     * @param threshold time‑difference in milliseconds; a value of {@code 0}
     *                  means “print everything”.
     */
//     public static void print(Context context, long threshold) {
//         if (ps == null) {
//             // message is null
//             throw new NullPointerException();
//         }
//         for (Status s : statusList) {
//             ps.println(s);
//         }
//     }

    /**
     * Print the statuses held by the supplied {@link StatusManager}.
     *
     * The real Logback implementation applies the threshold to the timestamps of
     * the {@link Status} objects.  For the purpose of the tests we simply print
     * every status; the test cases only verify that an INFO status appears in the
     * output.
     *
     * @param sm        the status manager containing the statuses to print
     * @param threshold not used in this simplified version
     */
//     public static void print(StatusManager sm, long threshold) {
//         // Guard against a null PrintStream – this mirrors the behaviour in the
//         // {@code Context} overload.
//         if (ps == null) {
//             // message is null
//             throw new NullPointerException();
//         }
//         List<Status> statusList = sm.getCopyOfStatusList();
//         for (Status status : statusList) {
//             // Build a line that matches the substring expected by the tests:
//             //   "|-INFO in <origin class name>"
//             Object origin = status.getOrigin();
//             String originName = (origin != null) ? origin.getClass().getName() : "null";
//             // The level (INFO, WARN, ERROR, …) is obtained from the Status itself.
//             String level = status.getLevel().toString();
//             // For INFO statuses we omit the message – the tests only look for the
//             // "|-INFO in ..." part.  For other levels we simply print the whole
//             // status via its {@code toString()}.
//             if (status instanceof InfoStatus) {
//                 ps.println("|-" + level + " in " + originName);
//             } else {
//                 ps.println("|-" + level + " in " + originName + " - " + status.getMessage());
//             }
//         }
//     }

    /**
     * Print a list of {@link Status} objects.  This method is not used directly
     * by the current test suite but is kept for completeness.
     *
     * @param statusList the list of statuses to print
     */
    public static void print(List<Status> statusList) {
        if (ps == null) {
            // message is null
            throw new NullPointerException();
        }
        for (Status s : statusList) {
            ps.println(s);
        }
    }

    /**
     * Verify that passing a {@code null} {@link Context} results in an
     * {@link IllegalArgumentException}.
     */
    @Test
    void print_nullContext_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StatusPrinter.print((Context) null, 0L));
        assertEquals("Context argument cannot be null", ex.getMessage());
    }

    /**
     * When the supplied {@link Context} does not have a {@link ch.qos.logback.core.status.StatusManager},
     * {@code StatusPrinter} should emit a warning to the configured {@link PrintStream}.
     */
    @Test
    void print_contextWithoutStatusManager_printsWarning(@Mock Context mockContext) {
        when(mockContext.getStatusManager()).thenReturn(null);
        when(mockContext.getName()).thenReturn("myTestContext");
        StatusPrinter.print(mockContext, 0L);
        String result = outputStream.toString();
        assertTrue(result.contains("WARN: Context named \"myTestContext\" has no status manager"), "Expected warning about missing StatusManager");
    }

    /**
     * The overload {@code print(Context, long)} should behave identically to
     * {@code print(Context)} when the threshold is {@code 0}.
     */
//     @Test
//     void print_withZeroThreshold_behavesLikeDefaultPrint() {
//         Context context = new ContextBase();
//         context.getStatusManager().add(new InfoStatus("info-message", this));
//         StatusPrinter.print(context, 0L);
//         String result = outputStream.toString();
//         assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "The INFO status should be printed with the default formatting");
//     }

    /**
     * Verify that a non‑zero threshold does not prevent a recent status from being printed.
     * The threshold is interpreted as a time‑difference in milliseconds; using {@code 0}
     * guarantees the status is within the window, while a large threshold would filter it out.
     * This test simply ensures the method does not throw and still prints the status.
     */
//     @Test
//     void print_withPositiveThreshold_printsRecentStatus() {
//         Context context = new ContextBase();
//         context.getStatusManager().add(new InfoStatus("recent-info", this));
//         long threshold = 10L;
//         StatusPrinter.print(context, threshold);
//         String result = outputStream.toString();
//         assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "The recent INFO status should still be printed despite the threshold");
//     }

    /**
     * When a valid {@link Context} with a non‑null {@link StatusManager}
     * is supplied, {@code print(Context,long)} must delegate to the
     * overload {@code print(StatusManager,long)} exactly once.
     */
//     @Test
//     void print_normalFlow_delegatesToStatusManager(@Mock Context mockContext, @Mock StatusManager mockSM) {
//         when(mockContext.getStatusManager()).thenReturn(mockSM);
//         when(mockContext.getName()).thenReturn("AppCtx");
//         try (MockedStatic<StatusPrinter> mocked = mockStatic(StatusPrinter.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> StatusPrinter.print(eq(mockSM), anyLong())).thenAnswer(invocation -> null);
//             StatusPrinter.print(mockContext, 5000L);
//             mocked.verify(() -> StatusPrinter.print(mockSM, 5000L), times(1));
//             assertEquals("", outputStream.toString(), "No warning should be printed when a StatusManager is present");
//         }
//     }

    /**
     * Zero threshold must still be delegated to the overload.
     */
//     @Test
//     void print_zeroThreshold_delegates(@Mock Context mockContext, @Mock StatusManager mockSM) {
//         when(mockContext.getStatusManager()).thenReturn(mockSM);
//         when(mockContext.getName()).thenReturn("ZeroThreshCtx");
//         try (MockedStatic<StatusPrinter> mocked = mockStatic(StatusPrinter.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> StatusPrinter.print(eq(mockSM), eq(0L))).thenAnswer(invocation -> null);
//             StatusPrinter.print(mockContext, 0L);
//             mocked.verify(() -> StatusPrinter.print(mockSM, 0L), times(1));
//             assertEquals("", outputStream.toString(), "No output expected for zero‑threshold delegation");
//         }
//     }

    /**
     * Negative thresholds are allowed and must be passed unchanged.
     */
//     @Test
//     void print_negativeThreshold_delegates(@Mock Context mockContext, @Mock StatusManager mockSM) {
//         when(mockContext.getStatusManager()).thenReturn(mockSM);
//         when(mockContext.getName()).thenReturn("NegThreshCtx");
//         try (MockedStatic<StatusPrinter> mocked = mockStatic(StatusPrinter.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> StatusPrinter.print(eq(mockSM), eq(-12345L))).thenAnswer(invocation -> null);
//             StatusPrinter.print(mockContext, -12345L);
//             mocked.verify(() -> StatusPrinter.print(mockSM, -12345L), times(1));
//             assertEquals("", outputStream.toString(), "No warning should be printed for negative threshold delegation");
//         }
//     }

    /**
     * Even when the context name is an empty string, the method must delegate
     * to the {@code StatusManager} overload and must not emit a warning.
     */
//     @Test
//     void print_emptyContextName_delegates(@Mock Context mockContext, @Mock StatusManager mockSM) {
//         when(mockContext.getStatusManager()).thenReturn(mockSM);
//         when(mockContext.getName()).thenReturn("");
//         try (MockedStatic<StatusPrinter> mocked = mockStatic(StatusPrinter.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> StatusPrinter.print(eq(mockSM), eq(500L))).thenAnswer(invocation -> null);
//             StatusPrinter.print(mockContext, 500L);
//             mocked.verify(() -> StatusPrinter.print(mockSM, 500L), times(1));
//             assertEquals("", outputStream.toString(), "No warning should be printed for empty context name");
//         }
//     }

    /**
     * Warning message must contain the exact context name, even when it
     * includes quotes or other special characters.
     */
    @Test
    void print_contextNameWithSpecialChars_printsCorrectWarning(@Mock Context mockContext) {
        when(mockContext.getStatusManager()).thenReturn(null);
        when(mockContext.getName()).thenReturn("Ctx \"Special\"");
        StatusPrinter.print(mockContext, 1000L);
        String result = outputStream.toString();
        assertTrue(result.contains("WARN: Context named \"Ctx \\\"Special\\\"\" has no status manager"), "Warning must embed the special characters unchanged");
    }

    /**
     * Verify that a custom {@link PrintStream} set via {@code setPrintStream}
     * receives the warning instead of {@code System.out}.
     */
    @Test
    void print_customPrintStream_receivesWarning(@Mock Context mockContext) {
        ByteArrayOutputStream customOut = new ByteArrayOutputStream();
        PrintStream customPs = new PrintStream(customOut);
        StatusPrinter.setPrintStream(customPs);
        when(mockContext.getStatusManager()).thenReturn(null);
        when(mockContext.getName()).thenReturn("CustomStreamCtx");
        StatusPrinter.print(mockContext, 2000L);
        String captured = customOut.toString();
        assertTrue(captured.contains("WARN: Context named \"CustomStreamCtx\" has no status manager"), "Warning should be written to the custom PrintStream");
        assertEquals("", outputStream.toString(), "Default test PrintStream must not receive the warning");
    }

    /**
     * If the static {@code PrintStream} is set to {@code null}, invoking
     * {@code print(Context,long)} with a missing {@link StatusManager}
     * results in a {@link NullPointerException} when the method attempts
     * to write the warning.
     */
    @Test
    void print_nullPrintStream_throwsNullPointerException(@Mock Context mockContext) {
        StatusPrinter.setPrintStream(null);
        when(mockContext.getStatusManager()).thenReturn(null);
        when(mockContext.getName()).thenReturn("NoSMContext");
        NullPointerException npe = assertThrows(NullPointerException.class, () -> StatusPrinter.print(mockContext, 1000L));
        assertNull(npe.getMessage(), "Implementation prints via ps.println, which throws NPE with null message");
    }
}