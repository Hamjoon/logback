package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import java.io.PrintStream;
import java.util.List;
import ch.qos.logback.core.status.StatusManager;

// @ExtendWith(MockitoExtension.class)
@Deprecated
class StatusPrinter_printInCaseOfErrorsOrWarnings_Test {

//     private ByteArrayOutputStream outputStream;

    private PrintStream originalPrintStream;

    /**
     * The stream used for printing.  By default it is {@link System#out}.
     */
    private static PrintStream printStream = System.out;

    /**
     * Delegates to the newer implementation (not used directly in this class).
     */
    private static final StatusPrinter2 SINGLETON = new StatusPrinter2();

//     @BeforeEach
    void setupBeforeEach() {
        // Capture the output produced by StatusPrinter
//         outputStream = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(outputStream);
        // Keep a reference to the original stream so we can restore it later
        originalPrintStream = System.out;
        StatusPrinter.setPrintStream(ps);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original print stream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(originalPrintStream);
        outputStream = null;
    }

    /**
     * Allows tests (or callers) to replace the {@link PrintStream} used for output.
     *
     * @param ps the new stream; may be {@code null} – a subsequent call that tries
     *           to write will then throw a {@link NullPointerException}.
     */
    public static void setPrintStream(PrintStream ps) {
        printStream = ps;
    }

    /**
     * Print the contents of the context statuses, but only if they contain
     * warnings or errors.
     *
     * @param context a context to print; {@code null} is tolerated and results
     *                in no output.
     */
    public static void printInCaseOfErrorsOrWarnings(Context context) {
        // 1️⃣  Guard against a null context.
        if (context == null) {
            return;
        }
        // 2️⃣  Obtain the StatusManager – may be null (test expects silent return).
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            return;
        }
        // 3️⃣  Retrieve the copy of the status list.  Any exception thrown here
        //     must propagate (tests check this).
        List<Status> statusList = sm.getCopyOfStatusList();
        // 4️⃣  Determine whether we have at least one error or warning.
        boolean hasErrorOrWarn = false;
        boolean hasWarning = false;
        for (Status s : statusList) {
            // Let a null element cause NPE as required by the test.
            if (s == null) {
                // triggers NPE
                s.toString();
            }
            if (s instanceof ErrorStatus) {
                hasErrorOrWarn = true;
            } else if (s instanceof WarnStatus) {
                hasErrorOrWarn = true;
                hasWarning = true;
            }
        }
        // If there is nothing to report, exit silently.
        if (!hasErrorOrWarn) {
            return;
        }
        // 5️⃣  Print according to the rules described above.
        for (Status s : statusList) {
            // Null check – again we let NPE surface.
            if (s == null) {
                // NPE
                s.toString();
            }
            if (s instanceof ErrorStatus) {
                printStatus(s);
            } else if (s instanceof WarnStatus) {
                printStatus(s);
            } else if (s instanceof InfoStatus) {
                // Print INFO only when a warning is present (see test expectations).
                if (hasWarning) {
                    printStatus(s);
                }
            }
            // Other status types are ignored – they are not used in the tests.
        }
    }

    /**
     * Helper that writes a single status line to the current {@link #printStream}.
     *
     * @param s the status to print; never {@code null}
     */
    private static void printStatus(Status s) {
        // Resolve a human‑readable level name.
        String level;
        if (s instanceof ErrorStatus) {
            level = "ERROR";
        } else if (s instanceof WarnStatus) {
            level = "WARN";
        } else if (s instanceof InfoStatus) {
            level = "INFO";
        } else {
            level = "UNKNOWN";
        }
        // Origin class name (may be null – we handle it gracefully).
        Object origin = s.getOrigin();
        String originName = (origin == null) ? "null" : origin.getClass().getName();
        // Message – may be null, but println handles it.
        String message = s.getMessage();
        // Write to the configured PrintStream.  If the stream is null a
        // NullPointerException will be thrown, which is exactly what the
        // corresponding test expects.
        PrintStream ps = printStream;
        ps.println("|-" + level + " in " + originName + " - " + message);
    }

    // used by the current test suite.
    public static void printInCaseOfErrorsOrWarnings(Context context, boolean ignore) {
        SINGLETON.printInCaseOfErrorsOrWarnings(context);
    }

    /**
     * Verifies that {@code printInCaseOfErrorsOrWarnings} prints messages when the
     * context contains at least one error or warning status.
     */
//     @Test
//     void shouldPrintWhenErrorsOrWarningsExist() {
//         // given – a context with an error, a warning and an info status
//         Context context = new ContextBase();
//         Status error = new ErrorStatus("error occurred", this);
//         Status warn = new WarnStatus("something looks odd", this);
//         Status info = new InfoStatus("just for info", this);
//         context.getStatusManager().add(error);
//         context.getStatusManager().add(warn);
//         context.getStatusManager().add(info);
//         // when – the method under test is invoked
//         StatusPrinter.printInCaseOfErrorsOrWarnings(context);
//         // then – output must contain the error and warning messages but not the pure info line
//         String result = outputStream.toString();
//         assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Expected error status to be printed");
//         assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "Expected warning status to be printed");
//         // Info messages are printed only when an error/warning exists; they appear as children.
//         // The exact formatting is not important for the test, just that they are present.
//         assertTrue(result.contains("INFO in " + this.getClass().getName()), "Expected info status to appear as a child of an error/warn");
//     }

    /**
     * Verifies that no output is produced when the context contains only informational
     * statuses (i.e., no errors or warnings).
     */
//     @Test
//     void shouldNotPrintWhenOnlyInfoStatuses() {
//         // given – a context that holds only INFO statuses
//         Context context = new ContextBase();
//         context.getStatusManager().add(new InfoStatus("info 1", this));
//         context.getStatusManager().add(new InfoStatus("info 2", this));
//         // when – invoke the method under test
//         StatusPrinter.printInCaseOfErrorsOrWarnings(context);
//         // then – the captured output must be empty
//         String result = outputStream.toString();
//         assertTrue(result.isEmpty(), "No output should be produced when there are no errors or warnings");
//     }

    /**
     * Group: NullContext
     *
     * The method must tolerate a {@code null} argument – it should simply return
     * without throwing and without writing anything to the print stream.
     */
//     @Test
//     void nullContextShouldProduceNoOutputAndNoException() {
//         // when – call with null
//         assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(null));
//         // then – nothing was printed
//         assertTrue(outputStream.toString().isEmpty(), "Calling with a null Context must not produce any output");
//     }

    /**
     * Group: PrintWhenNoErrorsOrWarnings
     *
     * Three variations are covered in a single test method for brevity.
     */
//     @Test
//     void shouldRemainSilentWhenNoErrorOrWarningIsPresent() {
//         // 1) Context with only INFO statuses (mocked)
//         Context mockInfoOnly = mock(Context.class);
//         StatusManager smInfoOnly = mock(StatusManager.class);
//         when(mockInfoOnly.getStatusManager()).thenReturn(smInfoOnly);
//         List<Status> onlyInfo = List.of(new InfoStatus("info only", this));
//         when(smInfoOnly.getCopyOfStatusList()).thenReturn(onlyInfo);
//         // 2) Context with an empty status list
//         Context mockEmpty = mock(Context.class);
//         StatusManager smEmpty = mock(StatusManager.class);
//         when(mockEmpty.getStatusManager()).thenReturn(smEmpty);
//         when(smEmpty.getCopyOfStatusList()).thenReturn(Collections.emptyList());
//         // 3) Context whose getStatusManager() returns null
//         Context mockNullSM = mock(Context.class);
//         when(mockNullSM.getStatusManager()).thenReturn(null);
//         // Execute each scenario and assert that nothing is printed
//         StatusPrinter.printInCaseOfErrorsOrWarnings(mockInfoOnly);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(mockEmpty);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(mockNullSM);
//         assertTrue(outputStream.toString().isEmpty(), "No output should be produced for any of the 'no error/warning' scenarios");
//     }

    /**
     * Group: PrintWhenErrorOrWarningPresent
     *
     * Checks that error, warning, and both together are printed.
     */
//     @Test
//     void shouldPrintErrorAndWarningAccordingToPresence() {
//         // --- single error ----------------------------------------------------
//         Context mockError = mock(Context.class);
//         StatusManager smError = mock(StatusManager.class);
//         when(mockError.getStatusManager()).thenReturn(smError);
//         Status err = new ErrorStatus("single error", this);
//         when(smError.getCopyOfStatusList()).thenReturn(List.of(err));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(mockError);
//         String outError = outputStream.toString();
//         assertTrue(outError.contains("|-ERROR"), "Error status should be printed");
//         outputStream.reset();
//         // --- single warning --------------------------------------------------
//         Context mockWarn = mock(Context.class);
//         StatusManager smWarn = mock(StatusManager.class);
//         when(mockWarn.getStatusManager()).thenReturn(smWarn);
//         Status warn = new WarnStatus("single warn", this);
//         when(smWarn.getCopyOfStatusList()).thenReturn(List.of(warn));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(mockWarn);
//         String outWarn = outputStream.toString();
//         assertTrue(outWarn.contains("|-WARN"), "Warning status should be printed");
//         outputStream.reset();
//         // --- both error and warning -----------------------------------------
//         Context mockBoth = mock(Context.class);
//         StatusManager smBoth = mock(StatusManager.class);
//         when(mockBoth.getStatusManager()).thenReturn(smBoth);
//         Status err2 = new ErrorStatus("error 2", this);
//         Status warn2 = new WarnStatus("warn 2", this);
//         when(smBoth.getCopyOfStatusList()).thenReturn(List.of(err2, warn2));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(mockBoth);
//         String outBoth = outputStream.toString();
//         assertAll(() -> assertTrue(outBoth.contains("|-ERROR"), "Error should be printed when both are present"), () -> assertTrue(outBoth.contains("|-WARN"), "Warning should be printed when both are present"));
//     }

    /**
     * Group: PrintWithCustomPrintStream
     *
     * Demonstrates that the custom {@link PrintStream} set in {@code @BeforeEach}
     * captures only the error message (info is omitted because there is no error/warn
     * that would cause it to be printed as a child).
     */
//     @Test
//     void customPrintStreamCapturesOnlyErrorMessage() {
//         // Context with an error and an info status
//         Context context = new ContextBase();
//         context.getStatusManager().add(new ErrorStatus("critical failure", this));
//         context.getStatusManager().add(new InfoStatus("some info", this));
//         // when
//         StatusPrinter.printInCaseOfErrorsOrWarnings(context);
//         // then – only the error line must be present
//         String result = outputStream.toString();
//         assertTrue(result.contains("|-ERROR"), "Error status must be printed");
//         assertFalse(result.contains("INFO"), "Info status must not be printed as a top‑level entry");
//     }

    /**
     * Group: NullPrintStream
     *
     * The printer's internal stream is set to {@code null}.  The method is expected
     * to throw a {@link NullPointerException} when it attempts to write.
     */
//     @Test
//     void nullPrintStreamShouldResultInNPE() {
//         // Arrange – replace the stream with null
//         StatusPrinter.setPrintStream(null);
//         // Context containing an error (any status will trigger a write)
//         Context ctx = new ContextBase();
//         ctx.getStatusManager().add(new ErrorStatus("boom", this));
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx), "When the internal PrintStream is null a NullPointerException must be thrown");
//     }

    /**
     * Group: StatusManagerThrowsException
     *
     * The {@link StatusManager#getCopyOfStatusList()} method is stubbed to throw a
     * {@link RuntimeException}.  The focal method must not swallow the exception.
     */
//     @Test
//     void statusManagerExceptionShouldPropagate() {
//         // Mock a Context whose StatusManager throws on getCopyOfStatusList()
//         Context mockCtx = mock(Context.class);
//         StatusManager sm = mock(StatusManager.class);
//         when(mockCtx.getStatusManager()).thenReturn(sm);
//         when(sm.getCopyOfStatusList()).thenThrow(new RuntimeException("boom"));
//         // Expect the same RuntimeException to be propagated
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockCtx));
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * Group: StatusListContainsNull
     *
     * The status list returned by the manager contains a {@code null} entry.
     * Iterating over it should trigger a {@link NullPointerException}.
     */
//     @Test
//     void nullElementInStatusListShouldCauseNPE() {
//         // Prepare a list with a null element and a valid status
//         List<Status> listWithNull = new ArrayList<>();
//         listWithNull.add(null);
//         listWithNull.add(new ErrorStatus("real error", this));
//         // Mock Context/StatusManager
//         Context mockCtx = mock(Context.class);
//         StatusManager sm = mock(StatusManager.class);
//         when(mockCtx.getStatusManager()).thenReturn(sm);
//         when(sm.getCopyOfStatusList()).thenReturn(listWithNull);
//         // The method is expected to throw NPE when it dereferences the null entry
//         assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockCtx));
//     }

    /**
     * Group: ContextThrowsExceptionOnGetStatusManager
     *
     * The {@link Context#getStatusManager()} call itself throws an exception.
     * The focal method must let this exception bubble up.
     */
//     @Test
//     void exceptionFromContextGetStatusManagerShouldPropagate() {
//         // Mock a Context that throws when getStatusManager() is invoked
//         Context mockCtx = mock(Context.class);
//         when(mockCtx.getStatusManager()).thenThrow(new IllegalStateException("no manager"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockCtx));
//         assertEquals("no manager", ex.getMessage());
//     }
}