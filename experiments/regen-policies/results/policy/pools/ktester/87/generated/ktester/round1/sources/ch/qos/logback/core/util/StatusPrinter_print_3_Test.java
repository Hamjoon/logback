package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.StatusManager;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_3_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream ps;

    private ContextBase context;

    private StatusManager statusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Capture printed output
        outputStream = new ByteArrayOutputStream();
        ps = new PrintStream(outputStream);
        StatusPrinter.setPrintStream(ps);
        // Create a fresh context and obtain its StatusManager
        context = new ContextBase();
        statusManager = context.getStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore default print stream
        StatusPrinter.setPrintStream(System.out);
        // Clean up local resources
        ps.close();
        ps = null;
        outputStream = null;
        context = null;
        statusManager = null;
    }

    @Test
    void testBasicPrintStatusManager() {
        // given
        statusManager.add(new InfoStatus("basic test", this));
        // when
        StatusPrinter.print(statusManager);
        String result = outputStream.toString();
        // then
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain INFO status line");
    }

    @Test
    void testNestedPrintStatusManager() {
        // given – create a hierarchy of statuses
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
        statusManager.add(s0);
        statusManager.add(s1);
        statusManager.add(s2);
        // when
        StatusPrinter.print(statusManager);
        String result = outputStream.toString();
        // then – verify that nesting and levels are rendered correctly
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Top‑level INFO should be prefixed with '+'");
        assertTrue(result.contains("+ WARN in " + this.getClass().getName()), "Nested WARN should be prefixed with '+'");
        assertTrue(result.contains("    |-WARN in " + this.getClass().getName()), "Deeply nested WARN should be indented");
    }

    @Test
    void testPrintWithExceptionStatusManager() {
        // given – status containing an exception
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
        statusManager.add(s0);
        statusManager.add(s1);
        statusManager.add(s2);
        // when
        StatusPrinter.print(statusManager);
        String result = outputStream.toString();
        // then – ensure error line, info line and stack‑trace reference appear
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Error status line should be present");
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Info status line should be present");
        assertTrue(result.contains("StatusPrinter_print_3_Test.testPrintWithExceptionStatusManager"), "Exception stack trace should contain the test method name");
    }

    @Test
    void testPrintNullStatusManagerThrowsNPE() {
        // given: a null StatusManager
        StatusManager nullManager = null;
        // when/then: invoking print(null) must throw NullPointerException
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(nullManager), "Calling print(null) should raise a NullPointerException");
    }

    @Test
    void testPrintStatusManagerExceptionPropagation(@Mock StatusManager mockStatusManager) {
        // given – the mock throws IllegalStateException when its status list is requested
        // The concrete method invoked by StatusPrinter2 is getCopyOfStatusList()
        // (the real implementation uses this method). We stub it accordingly.
        when(mockStatusManager.getCopyOfStatusList()).thenThrow(new IllegalStateException("forced failure"));
        // when/then – the exception must propagate unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> StatusPrinter.print(mockStatusManager), "StatusPrinter.print should propagate IllegalStateException from StatusManager");
        assertEquals("forced failure", thrown.getMessage(), "Exception message should be preserved");
    }
}