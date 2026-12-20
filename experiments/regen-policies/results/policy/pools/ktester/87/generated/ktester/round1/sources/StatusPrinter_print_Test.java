package ch.qos.logback.core.util;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.*;
// <-- static import for Mockito.when
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_Test {

    /**
     * Captures the output produced by {@link StatusPrinter}.
     */
    private ByteArrayOutputStream outputStream;

    /**
     * PrintStream that writes into {@link #outputStream}.
     */
    private PrintStream capturePrintStream;

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        capturePrintStream = new PrintStream(outputStream);
        // Redirect the static print stream used by StatusPrinter.
        StatusPrinter.setPrintStream(capturePrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original PrintStream to avoid side‑effects on other tests.
        StatusPrinter.setPrintStream(System.out);
        capturePrintStream = null;
        outputStream = null;
    }

    @Test
    void basicStatusIsPrinted() {
        // given
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("basic test", this));
        // when
        StatusPrinter.print(context);
        // then
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain the INFO line with the correct class name");
    }

    @Test
    void nestedStatusesArePrintedWithIndentation() {
        // given – build a small status tree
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
        // then
        String result = outputStream.toString();
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Top‑level INFO entries should be prefixed with '+'");
        assertTrue(result.contains("+ WARN in " + this.getClass().getName()), "WARN entries should be present");
        assertTrue(result.contains("    |-WARN in " + this.getClass().getName()), "Nested WARN should be indented correctly");
    }

    @Test
    void statusWithExceptionIsPrintedIncludingStackTrace() {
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
        // then
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "ERROR line should be present");
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "INFO line should be present");
        // The printed stack trace must contain the exception message we supplied.
        assertTrue(result.contains("testEx"), "Exception stack trace should contain the exception message");
    }

    /**
     * Passing {@code null} as the context must raise {@link NullPointerException}.
     */
    @Test
    void print_nullContext_throwsNPE() {
        // StatusPrinter now throws IllegalArgumentException for a null context.
        assertThrows(IllegalArgumentException.class, () -> StatusPrinter.print((Context) null), "Calling print(null) should throw IllegalArgumentException");
    }
}
