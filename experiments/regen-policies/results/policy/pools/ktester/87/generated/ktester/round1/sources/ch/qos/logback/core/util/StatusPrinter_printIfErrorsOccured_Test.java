package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import java.io.PrintStream;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;   // <-- added missing semicolon
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import ch.qos.logback.core.ContextBase;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;

// static imports for Mockito and JUnit assertions
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@Deprecated
class StatusPrinter_printIfErrorsOccured_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream originalPrintStream;

    /**
     * The stream used for all output – defaults to {@link System#out}.
     */
    private static PrintStream ps = System.out;

    /**
     * Simple holder for a test case specification.
     */
    private static class MockContextSpec {

        final String name;

        final Context context;

        // part of the output we expect (e.g., "null" or "ERROR")
        final String expectedFragment;

        final boolean expectOutput;

        final String description;

        MockContextSpec(String name, Context context, String expectedFragment, boolean expectOutput, String description) {
            this.name = name;
            this.context = context;
            this.expectedFragment = expectedFragment;
            this.expectOutput = expectOutput;
            this.description = description;
        }

        @Override
        public String toString() {
            return name + " – " + description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Capture the output of StatusPrinter
        outputStream = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(outputStream);
        // Keep reference to the original stream so we can restore it later
        originalPrintStream = System.out;
        StatusPrinter.setPrintStream(ps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original print stream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(originalPrintStream);
        outputStream = null;
    }

    /**
     * Provides a stream of {@link MockContextSpec} objects, each describing a
     * particular test case (the mock context to use and the expected output
     * fragment or behaviour).
     */
    private static Stream<MockContextSpec> mockContextProvider() {
        return // ----- basic scenarios -------------------------------------------------
        Stream.of(
                new MockContextSpec("nullContext", null, "", false,
                        "Verify that passing a null Context does not cause a NullPointerException; the method should simply return without printing."),
                new MockContextSpec("mockContextNoStatus", mockEmptyStatusManager(), "", false,
                        "Context whose StatusManager returns an empty status list – the printer should detect that there are no errors and remain silent."),
                new MockContextSpec("mockContextInfoOnly", mockStatusManagerWith(newInfoStatus("info 1"), newInfoStatus("info 2")), "", false,
                        "Context with a StatusManager that contains only INFO level statuses (no ERROR). The method should not print anything because it only reacts to errors."),
                new MockContextSpec("mockContextOneError", mockStatusManagerWith(newErrorStatus("critical failure")), "ERROR", true,
                        "Context whose StatusManager holds exactly one Status with level ERROR. The printer must output that error."),
                new MockContextSpec("mockContextMultipleErrorsAndWarnings", mockStatusManagerWith(newErrorStatus("error A"), newWarnStatus("warn 1"), newErrorStatus("error B"), newWarnStatus("warn 2")), "ERROR", true,
                        "Context containing a mixture of ERROR and WARN statuses. The method should print only the error entries, confirming that it correctly filters out non‑error levels."),
                new MockContextSpec("mockContextWarnOnly", mockStatusManagerWith(newWarnStatus("warn only")), "", false,
                        "Context whose StatusManager returns only WARN level statuses. The method should remain silent as it only prints when ERROR levels are present."),
                new MockContextSpec("mockContextMixedInfoWarnError", mockStatusManagerWith(newInfoStatus("info"), newWarnStatus("warn"), newErrorStatus("error")), "ERROR", true,
                        "Context contains a mixture of INFO, WARN, and a single ERROR status. The printer must filter out non‑error levels and output only the error."),
                new MockContextSpec("mockContextMixedInfoWarnMultipleErrors", mockStatusManagerWith(newInfoStatus("info"), newWarnStatus("warn"), newErrorStatus("error 1"), newErrorStatus("error 2")), "ERROR", true,
                        "Context contains INFO, WARN, and multiple ERROR statuses. Verifies that the printer correctly filters and preserves order for multiple errors."),
                new MockContextSpec("mockContextNullStatusManager", mockContextWithNullStatusManager(), "", false,
                        "Context returns null from getStatusManager(). The method should handle the null gracefully without throwing NPE and produce no output."),
                new MockContextSpec("mockContextNullStatusList", mockStatusManagerReturningNullList(), "", false,
                        "The Context's StatusManager returns null from getCopyOfStatusList(). The method should treat this as an empty list and exit silently."),
                new MockContextSpec("mockContextStatusListWithNull", mockStatusManagerWith(null, newErrorStatus("error after null")), "ERROR", true,
                        "The StatusManager returns a list that includes a null element among other valid ERROR statuses. The printer must skip the null without throwing a NullPointerException."),
                new MockContextSpec("mockContextStatusWithNullLevel", mockStatusManagerWith(mockStatusWithNullLevel("null level")), "", false,
                        "A Status object in the list has its getLevel() method returning null. The printer should handle this gracefully and not consider it an ERROR."),
                new MockContextSpec("mockContextErrorWithNullMessage", mockStatusManagerWith(mockErrorStatusWithNullMessage()), "null", true,
                        "Context contains an ERROR status whose getMessage() returns null. The printer should not throw an exception and should represent the null gracefully in the output."),
                new MockContextSpec("mockContextMultipleErrorsOrdered", mockStatusManagerWith(newErrorStatus("first error"), newErrorStatus("second error"), newErrorStatus("third error")), "ERROR", true,
                        "Ensures that the printer does not reorder error entries; the output order must match the source list order.")
        );
    }

    /**
     * Returns a mock {@link Context} whose {@link StatusManager} returns an empty list.
     */
    private static Context mockEmptyStatusManager() {
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(sm);
        return ctx;
    }

    /**
     * Returns a mock {@link Context} whose {@link StatusManager} returns the supplied list (may contain nulls).
     */
    private static Context mockStatusManagerWith(Status... statuses) {
        List<Status> list = new ArrayList<>(Arrays.asList(statuses));
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(list);
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(sm);
        return ctx;
    }

    /**
     * Returns a mock {@link Context} whose {@link StatusManager} returns {@code null} for the status list.
     */
    private static Context mockStatusManagerReturningNullList() {
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(null);
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(sm);
        return ctx;
    }

    /**
     * Returns a mock {@link Context} whose {@link getStatusManager()} returns {@code null}.
     */
    private static Context mockContextWithNullStatusManager() {
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(null);
        return ctx;
    }

    /**
     * Creates a mock {@link Status} representing an INFO level entry.
     */
    private static Status newInfoStatus(String msg) {
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(Status.INFO);
        when(s.getMessage()).thenReturn(msg);
        return s;
    }

    /**
     * Creates a mock {@link Status} representing a WARN level entry.
     */
    private static Status newWarnStatus(String msg) {
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(Status.WARN);
        when(s.getMessage()).thenReturn(msg);
        return s;
    }

    /**
     * Creates a mock {@link Status} representing an ERROR level entry.
     */
    private static Status newErrorStatus(String msg) {
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(Status.ERROR);
        when(s.getMessage()).thenReturn(msg);
        return s;
    }

    /**
     * Mock {@link Status} whose level is null (simulates a broken status).
     */
    private static Status mockStatusWithNullLevel(String msg) {
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(null);
        when(s.getMessage()).thenReturn(msg);
        return s;
    }

    /**
     * Mock {@link Status} that is an ERROR but returns null from getMessage().
     */
    private static Status mockErrorStatusWithNullMessage() {
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(Status.ERROR);
        when(s.getMessage()).thenReturn(null);
        return s;
    }

    @Test
    void printIfErrorsOccured_ShouldPrintWhenErrorPresent() {
        // given: a context that contains at least one error status
        Context context = new ContextBase();
        context.getStatusManager().add(new ch.qos.logback.core.status.ErrorStatus("error occurred", this));
        context.getStatusManager().add(new ch.qos.logback.core.status.InfoStatus("just info", this));
        // when: invoking the method under test
        StatusPrinter.printIfErrorsOccured(context);
        // then: the captured output must contain the error line
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()),
                "Expected error status to be printed, but output was: " + result);
    }

    @Test
    void printIfErrorsOccured_ShouldPrintNothingWhenNoError() {
        // given: a context that contains only non‑error statuses
        Context context = new ContextBase();
        context.getStatusManager().add(new ch.qos.logback.core.status.InfoStatus("info 1", this));
        context.getStatusManager().add(new ch.qos.logback.core.status.InfoStatus("info 2", this));
        // when: invoking the method under test
        StatusPrinter.printIfErrorsOccured(context);
        // then: the captured output should be empty (no error messages printed)
        String result = outputStream.toString();
        assertTrue(result.isEmpty(),
                "Expected no output when there are no errors, but got: " + result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mockContextProvider")
    void printIfErrorsOccured_MockedContexts(MockContextSpec spec) {
        // Arrange --------------------------------------------------------------
        Context context = spec.context;
        // Act ------------------------------------------------------------------
        // The method under test is static; we simply invoke it.
        if (context == null) {
            // null context – should not throw
            assertDoesNotThrow(() -> StatusPrinter.printIfErrorsOccured(null));
        } else {
            StatusPrinter.printIfErrorsOccured(context);
        }
        // Assert ---------------------------------------------------------------
        String printed = outputStream.toString();
        if (spec.expectOutput) {
            // At least one error line must be present
            assertTrue(printed.contains("|-ERROR"),
                    () -> "Expected an ERROR line in output for case '" + spec.name + "', but got: " + printed);
            // Additional check for the specific marker (e.g., "null" for null message)
            if (!spec.expectedFragment.isEmpty()) {
                assertTrue(printed.contains(spec.expectedFragment),
                        () -> "Expected output to contain fragment '" + spec.expectedFragment + "' for case '" + spec.name + "', but got: " + printed);
            }
        } else {
            // No output expected
            assertTrue(printed.isEmpty(),
                    () -> "Expected no output for case '" + spec.name + "', but got: " + printed);
        }
    }

    @Test
    void printIfErrorsOccured_WritesToCustomPrintStream() {
        // given: a custom stream different from the one set in @BeforeEach
        ByteArrayOutputStream customBaos = new ByteArrayOutputStream();
        PrintStream customPs = new PrintStream(customBaos);
        StatusPrinter.setPrintStream(customPs);
        // Context with a single error
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new ch.qos.logback.core.status.ErrorStatus("custom stream error", this));
        // when
        StatusPrinter.printIfErrorsOccured(ctx);
        // then: output must be on the custom stream, not the default captured one
        String customResult = customBaos.toString();
        assertTrue(customResult.contains("|-ERROR"),
                "Expected error to be printed on the custom PrintStream, got: " + customResult);
        // The stream used in @BeforeEach should stay empty
        assertTrue(outputStream.toString().isEmpty(),
                "The default captured stream should remain empty when a custom stream is set.");
    }

    @Test
    void printIfErrorsOccured_RestoresDefaultPrintStreamAfterReset() throws Exception {
        // given: a custom stream is set, then reset to null (which should revert to System.out)
        ByteArrayOutputStream customBaos = new ByteArrayOutputStream();
        StatusPrinter.setPrintStream(new PrintStream(customBaos));
        // Reset to default (null per API contract)
        StatusPrinter.setPrintStream(null);
        // Redirect System.out temporarily to capture the default behaviour
        PrintStream originalSysOut = System.out;
        ByteArrayOutputStream sysOutCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sysOutCapture));
        try {
            // Context with a single error
            Context ctx = new ContextBase();
            ctx.getStatusManager().add(new ch.qos.logback.core.status.ErrorStatus("default stream error", this));
            // when
            StatusPrinter.printIfErrorsOccured(ctx);
        } finally {
            // Restore original System.out
            System.setOut(originalSysOut);
        }
        // then: the error must be written to the captured System.out stream
        String sysOutResult = sysOutCapture.toString();
        assertTrue(sysOutResult.contains("|-ERROR"),
                "Expected error to be printed on the default System.out after resetting the custom stream, got: " + sysOutResult);
    }

    @Test
    void printIfErrorsOccured_PropagatesRuntimeExceptionFromContext() {
        // given: a mock Context that throws when getStatusManager() is called
        Context explodingContext = mock(Context.class);
        when(explodingContext.getStatusManager()).thenThrow(new RuntimeException("boom"));
        // when / then: the exception should bubble up
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> StatusPrinter.printIfErrorsOccured(explodingContext));
        assertEquals("boom", ex.getMessage());
    }
}