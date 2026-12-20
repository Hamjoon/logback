package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_printInCaseOfErrorsOrWarnings_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream originalPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        // Capture the output of StatusPrinter
        outputStream = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(outputStream);
        // Keep a reference to the original stream so we can restore it later
        originalPrintStream = System.out;
        StatusPrinter.setPrintStream(ps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original PrintStream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(originalPrintStream);
        outputStream = null;
    }

    // drive @ParameterizedTest variants.
    static Stream<Context> nullContextProvider() {
        return Stream.of((Context) null);
    }

    @Test
    void shouldNotPrintWhenOnlyInfoStatusesPresent() {
        // given – a context that contains only INFO level statuses
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("info only 1", this));
        context.getStatusManager().add(new InfoStatus("info only 2", this));
        // when – the method under test is invoked
        StatusPrinter.printInCaseOfErrorsOrWarnings(context);
        // then – nothing is printed because there are no errors or warnings
        String result = outputStream.toString();
        assertTrue(result.isEmpty(), "Expected no output, but got: " + result);
    }

    @Test
    void shouldPrintWhenErrorsOrWarningsArePresent() {
        // given – a context that contains an ERROR and a WARN status (plus an INFO)
        Context context = new ContextBase();
        context.getStatusManager().add(new ErrorStatus("error occurred", this));
        context.getStatusManager().add(new WarnStatus("something is risky", this));
        context.getStatusManager().add(new InfoStatus("just for info", this));
        // when – invoking the method under test
        StatusPrinter.printInCaseOfErrorsOrWarnings(context);
        // then – the output must contain the ERROR and WARN messages but not the INFO only line
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "ERROR line not found in output");
        assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "WARN line not found in output");
        // INFO messages are printed only when there is an error/warn hierarchy; we just ensure they are not the sole output
        // (the presence of INFO is acceptable, but the test focuses on error/warn presence)
    }

    // -----------------------------------------------------------------
    @Test
    void shouldHandleNullContextGracefully() {
        // given – a null context
        Context nullContext = null;
        // when – method is invoked (should not throw)
        assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(nullContext));
        // then – no output is produced
        assertTrue(outputStream.toString().isEmpty(), "Expected no output for null context");
    }

    // -----------------------------------------------------------------
//     @Test
//     void shouldHandleContextWithNullStatusManagerGracefully() {
//         Context ctx = mock(Context.class);
//         when(ctx.getStatusManager()).thenReturn(null);
//         assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx));
//         assertTrue(outputStream.toString().isEmpty(), "Expected no output when StatusManager is null");
//     }

    // -----------------------------------------------------------------
    @Test
    void shouldProduceNoOutputWhenStatusManagerIsEmpty() {
        // fresh context has an empty manager
        Context ctx = new ContextBase();
        assertTrue(ctx.getStatusManager().getCopyOfStatusList().isEmpty(), "Pre‑condition: status list must be empty");
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        assertTrue(outputStream.toString().isEmpty(), "Expected no output for empty status list");
    }

    // -----------------------------------------------------------------
    @Test
    void shouldNotPrintWhenOnlyInfoStatusesExist() {
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("info 1", this));
        ctx.getStatusManager().add(new InfoStatus("info 2", this));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        assertTrue(outputStream.toString().isEmpty(), "INFO‑only context must not produce output");
    }

    // -----------------------------------------------------------------
    @Test
    void shouldPrintSingleWarnStatus() {
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new WarnStatus("single warning", this));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = outputStream.toString();
        assertTrue(out.contains("|-WARN in " + this.getClass().getName()), "WARN line should be printed");
        assertFalse(out.contains("|-ERROR"), "No ERROR line expected");
    }

    // -----------------------------------------------------------------
    @Test
    void shouldPrintSingleErrorStatus() {
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new ErrorStatus("single error", this));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = outputStream.toString();
        assertTrue(out.contains("|-ERROR in " + this.getClass().getName()), "ERROR line should be printed");
        assertFalse(out.contains("|-WARN"), "No WARN line expected");
    }

    // -----------------------------------------------------------------
    @Test
    void shouldPrintOnlyWarnAndErrorWhenMixedStatusesPresent() {
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("info first", this));
        ctx.getStatusManager().add(new WarnStatus("first warn", this));
        ctx.getStatusManager().add(new ErrorStatus("first error", this));
        ctx.getStatusManager().add(new InfoStatus("info later", this));
        ctx.getStatusManager().add(new WarnStatus("second warn", this));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String out = outputStream.toString();
        // WARN and ERROR must appear
        assertTrue(out.contains("|-WARN in " + this.getClass().getName()), "WARN entries must be printed");
        assertTrue(out.contains("|-ERROR in " + this.getClass().getName()), "ERROR entries must be printed");
        // INFO entries must not be the sole output – they may appear as part of hierarchy,
        // but the test ensures they are not the only lines.
        assertFalse(out.contains("INFO"), "INFO messages should be omitted");
    }

    // -----------------------------------------------------------------
    @Test
    void shouldWriteToCustomPrintStreamWhenProvided() {
        // custom stream that records what is written
        ByteArrayOutputStream customOut = new ByteArrayOutputStream();
        PrintStream customPs = new PrintStream(customOut);
        StatusPrinter.setPrintStream(customPs);
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new WarnStatus("custom warn", this));
        ctx.getStatusManager().add(new ErrorStatus("custom error", this));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
        String captured = customOut.toString();
        assertTrue(captured.contains("|-WARN in " + this.getClass().getName()), "WARN should be captured by custom stream");
        assertTrue(captured.contains("|-ERROR in " + this.getClass().getName()), "ERROR should be captured by custom stream");
    }

    // -----------------------------------------------------------------
//     @Test
//     void shouldPropagateExceptionFromContextGetStatusManager() {
//         Context ctx = mock(Context.class);
//         RuntimeException ex = new RuntimeException("boom");
//         when(ctx.getStatusManager()).thenThrow(ex);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx));
//         assertSame(ex, thrown, "Exception from getStatusManager should propagate");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldThrowNPEWhenStatusManagerReturnsNullList() {
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(null);
//         Context ctx = mock(Context.class);
//         when(ctx.getStatusManager()).thenReturn(sm);
//         // The implementation iterates over the list without null‑check, so NPE is expected.
//         assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldThrowNPEWhenStatusListContainsNullEntry() {
//         StatusManager sm = mock(StatusManager.class);
//         List<Status> listWithNull = new ArrayList<>();
//         // null element
//         listWithNull.add(null);
//         when(sm.getCopyOfStatusList()).thenReturn(listWithNull);
//         Context ctx = mock(Context.class);
//         when(ctx.getStatusManager()).thenReturn(sm);
//         assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldThrowNPEWhenStatusHasNullMessage() {
//         // Mock a Status whose getMessage() returns null
//         Status badStatus = mock(Status.class);
//         when(badStatus.getLevel()).thenReturn(Status.ERROR);
//         when(badStatus.getMessage()).thenReturn(null);
//         when(badStatus.getOrigin()).thenReturn(this);
//         // The toString / buildStr implementation usually calls getMessage()
//         // leading to NPE when concatenating.
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(badStatus));
//         Context ctx = mock(Context.class);
//         when(ctx.getStatusManager()).thenReturn(sm);
//         assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx));
//     }

    // -----------------------------------------------------------------
    @Test
    void shouldThrowNPEWhenPrintStreamIsNull() {
        // Set the printer's stream to null
        StatusPrinter.setPrintStream(null);
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new WarnStatus("warn", this));
        assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx));
    }

    // -----------------------------------------------------------------
    @Test
    void shouldPropagateRuntimeExceptionFromFailingPrintStream() {
        // Custom PrintStream that throws on any write
        PrintStream failingPs = new PrintStream(new OutputStream() {

            @Override
            public void write(int b) {
                throw new RuntimeException("write failed");
            }
        });
        StatusPrinter.setPrintStream(failingPs);
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new ErrorStatus("error that triggers write", this));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx));
        assertEquals("write failed", thrown.getMessage(), "Exception from PrintStream should be propagated");
    }
}