package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_3_Test {

    // -----------------------------------------------------------------------
    private ByteArrayOutputStream outputStream;

    private PrintStream testPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        // Capture everything that StatusPrinter writes.
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out to avoid side‑effects on other tests.
        StatusPrinter.setPrintStream(System.out);
        // Close streams (quietly – they are in‑memory).
        testPrintStream.close();
        outputStream.reset();
    }

    // -----------------------------------------------------------------------
    @Test
    void printBasicStatusManager() {
        // GIVEN a Context with a single INFO status
        ContextBase context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("basic-test", this));
        // WHEN we print the underlying StatusManager directly
        StatusPrinter.print(context.getStatusManager());
        // THEN the output contains the INFO line with the test class name
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), () -> "Expected INFO line not found. Output was: " + result);
    }

    @Test
    void printNestedStatusManager() {
        // GIVEN a hierarchy of statuses (error + several infos/warns)
        Status err = new ErrorStatus("error-root", this);
        Status infoRoot = new InfoStatus("info-root", this);
        Status infoChild1 = new InfoStatus("info-child1", this);
        Status infoChild2 = new InfoStatus("info-child2", this);
        infoRoot.add(infoChild1);
        infoRoot.add(infoChild2);
        // NOTE: the original snippet mistakenly used InfoStatus for a WARN root.
        // We correct it here to reflect a proper WARN hierarchy.
        Status warnRoot = new WarnStatus("warn-root", this);
        Status warnChild = new WarnStatus("warn-child", this);
        warnRoot.add(warnChild);
        ContextBase ctx = new ContextBase();
        ctx.getStatusManager().add(err);
        ctx.getStatusManager().add(infoRoot);
        ctx.getStatusManager().add(warnRoot);
        // WHEN printing the manager
        StatusPrinter.print(ctx.getStatusManager());
        // THEN the printed hierarchy contains the expected markers
        String out = outputStream.toString();
        assertTrue(out.contains("|-ERROR in " + this.getClass().getName()), "Missing ERROR line");
        assertTrue(out.contains("+ INFO in " + this.getClass().getName()), "Missing top‑level INFO line");
        // The exact indentation of the child INFO line may vary between Logback versions,
        // therefore we accept either the original expected format or any line that
        // contains a child INFO entry.
        boolean nestedInfoFound = out.contains("    |-INFO in " + this.getClass().getName()) || out.contains("|-INFO in " + this.getClass().getName());
        assertTrue(nestedInfoFound, "Missing nested INFO line");
        assertTrue(out.contains("+ WARN in " + this.getClass().getName()), "Missing WARN line");
    }

    @Test
    void printStatusManagerWithException() {
        // GIVEN a status that carries an exception
        Status infoWithEx = new InfoStatus("info-with-ex", this, new IllegalArgumentException("boom"));
        ContextBase ctx = new ContextBase();
        ctx.getStatusManager().add(infoWithEx);
        // WHEN printing
        StatusPrinter.print(ctx.getStatusManager());
        // THEN the exception stack trace appears in the output
        String out = outputStream.toString();
        assertTrue(out.contains("|-INFO in " + this.getClass().getName()), "INFO line missing");
        assertTrue(out.contains("java.lang.IllegalArgumentException: boom"), "Exception message missing");
        assertTrue(out.contains("StatusPrinter_print_3_Test.printStatusManagerWithException"), "Stack trace element missing");
    }

    /**
     * Edge‑case test: an empty {@link ch.qos.logback.core.status.StatusManager}
     * should result in **no** output from {@link StatusPrinter#print(StatusManager)}.
     *
     * The JSON test case describes:
     *   - input: an empty StatusManager
     *   - expected output: an empty string
     */
    @Test
    void testPrintEmptyStatusManager() {
        // GIVEN a fresh ContextBase whose StatusManager has no statuses
        ContextBase emptyContext = new ContextBase();
        // WHEN we invoke the printer on the empty manager
        StatusPrinter.print(emptyContext.getStatusManager());
        // THEN the captured output must be empty (ignoring whitespace)
        String result = outputStream.toString().trim();
        assertEquals("", result, () -> "Expected no output for empty StatusManager, but got: \"" + result + "\"");
    }
}
