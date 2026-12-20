package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream originalPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        // Capture the output of StatusPrinter.
        outputStream = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(outputStream);
        // Keep a reference to the original stream so we can restore it later.
        // just a placeholder; real stream is stored by StatusPrinter
        originalPrintStream = System.out;
        StatusPrinter.setPrintStream(ps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original PrintStream to avoid side‑effects on other tests.
        StatusPrinter.setPrintStream(System.out);
        outputStream = null;
        originalPrintStream = null;
    }

    @Test
    void basicPrintShouldContainInfoMessage() {
        // given
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("basic test", this));
        // when
        StatusPrinter.print(context);
        String result = outputStream.toString();
        // then
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain the INFO status line");
    }

    @Test
    void nestedStatusesShouldBeFormattedCorrectly() {
        // given – build a hierarchy of statuses
        Status s0 = new ErrorStatus("error0", this);
        Status s1 = new InfoStatus("info1", this);
        Status s11 = new InfoStatus("info11", this);
        Status s12 = new InfoStatus("info12", this);
        s1.add(s11);
        s1.add(s12);
        Status s2 = new InfoStatus("info2", this);
        Status s21 = new InfoStatus("info21", this);
        Status s211 = new WarnStatus("warn211", this);
        Status s22 = new InfoStatus("info22", this);
        s2.add(s21);
        s2.add(s22);
        s21.add(s211);
        Context context = new ContextBase();
        context.getStatusManager().add(s0);
        context.getStatusManager().add(s1);
        context.getStatusManager().add(s2);
        // when
        StatusPrinter.print(context);
        String result = outputStream.toString();
        // then – verify a few representative lines
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Top‑level INFO should be prefixed with '+'.");
        assertTrue(result.contains("+ WARN in " + this.getClass().getName()), "Nested WARN should be prefixed with '+'.");
        assertTrue(result.contains("    |-WARN in " + this.getClass().getName()), "Deeply nested WARN should be indented correctly.");
    }

    @Test
    void statusWithExceptionShouldPrintStackTraceInfo() {
        // given – a status that carries an exception
        Status s0 = new ErrorStatus("error0", this);
        Status s1 = new InfoStatus("info1", this, new Exception("testEx"));
        Status s11 = new InfoStatus("info11", this);
        Status s12 = new InfoStatus("info12", this);
        s1.add(s11);
        s1.add(s12);
        Status s2 = new InfoStatus("info2", this);
        Status s21 = new InfoStatus("info21", this);
        Status s211 = new WarnStatus("warn211", this);
        Status s22 = new InfoStatus("info22", this);
        s2.add(s21);
        s2.add(s22);
        s21.add(s211);
        Context context = new ContextBase();
        context.getStatusManager().add(s0);
        context.getStatusManager().add(s1);
        context.getStatusManager().add(s2);
        // when
        StatusPrinter.print(context);
        String result = outputStream.toString();
        // then – ensure the exception message appears in the output
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "ERROR line should be present.");
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "INFO line should be present.");
        assertTrue(result.contains("testEx"), "Exception message should be printed.");
        // also verify that the stack‑trace element referencing this test method appears
        assertTrue(result.contains("StatusPrinter_print_Test.testStatusWithExceptionShouldPrintStackTraceInfo"), "Stack trace should include the test method name.");
    }

    @Test
    void print_NullContext_ShouldDoNothing() {
        // given a null context
        Context nullContext = null;
        // when – no exception should be thrown
        assertDoesNotThrow(() -> StatusPrinter.print(nullContext));
        // then – output must be empty because the printer should return early
        assertEquals("", outputStream.toString(), "Printing a null Context must not produce any output.");
    }

    @Test
    void print_EmptyStatusManager_ShouldProduceNoOutput() {
        // given a real Context with an empty StatusManager
        // no statuses added
        Context context = new ContextBase();
        // when
        StatusPrinter.print(context);
        String result = outputStream.toString();
        // then – nothing should be printed
        assertEquals("", result.trim(), "When the StatusManager is empty the printer must not write anything.");
    }

    @Test
    void print_WithStatuses_DefaultThreshold_ShouldPrintAll() {
        // given a Context containing two INFO statuses
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("msg0", this));
        context.getStatusManager().add(new InfoStatus("msg1", this));
        // when
        StatusPrinter.print(context);
        String result = outputStream.toString();
        // then – both messages must appear in the output in the order they were added
        int idx0 = result.indexOf("msg0");
        int idx1 = result.indexOf("msg1");
        assertTrue(idx0 >= 0 && idx1 >= 0, "Both messages should be present");
        assertTrue(idx0 < idx1, "msg0 should appear before msg1");
    }

    @Test
    void print_WithStatuses_OnlyAboveThreshold_ShouldPrintAllBecauseThresholdIsZero() {
        // given a Context with statuses of different (simulated) levels.
        // In Logback the level is derived from the concrete Status subclass.
        // Using INFO (level 0) and ERROR (level 2) demonstrates the threshold behaviour.
        Context context = new ContextBase();
        // level 0
        context.getStatusManager().add(new InfoStatus("msg0", this));
        // level 2 (>=0)
        context.getStatusManager().add(new ErrorStatus("msg5", this));
        // when
        StatusPrinter.print(context);
        String result = outputStream.toString();
        // then – both messages must be printed because the default threshold is 0
        assertTrue(result.contains("msg0"), "INFO message should be printed");
        assertTrue(result.contains("msg5"), "ERROR message should be printed");
    }

    @Test
    void print_WithCustomPrintStream_ShouldWriteToProvidedStream() {
        // given a Context with a single status
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("custom", this));
        // when – the print stream has already been redirected in @BeforeEach
        StatusPrinter.print(context);
        String result = outputStream.toString();
        // then – the custom message must be present in the captured stream
        assertTrue(result.contains("custom"), "The message \"custom\" should be written to the custom PrintStream.");
    }

    @Test
    void print_MultipleCalls_IdempotentBehavior() {
        // given a Context with a single status
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("first", this));
        // when – call print twice
        StatusPrinter.print(context);
        StatusPrinter.print(context);
        String result = outputStream.toString();
        // then – the output must contain the line twice (no internal caching)
        int firstIdx = result.indexOf("first");
        int secondIdx = result.indexOf("first", firstIdx + 1);
        assertTrue(firstIdx >= 0 && secondIdx >= 0, "The status line should appear at least twice.");
        assertTrue(secondIdx > firstIdx, "The second occurrence must be after the first one.");
    }

    @Test
    void print_NullStatusManager_ThrowsNPE() {
        // given a mock Context that returns null for getStatusManager()
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(null);
        // when / then – a NullPointerException is expected
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(mockContext), "Calling print with a Context whose StatusManager is null should throw NPE.");
    }
}
