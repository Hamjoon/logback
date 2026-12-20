package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_printIfErrorsOccured_Test {

    private static ByteArrayOutputStream outputStream;

    private static PrintStream testPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // restore the original print stream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(System.out);
        testPrintStream = null;
        outputStream = null;
    }

    @Test
    void whenContextIsNull_thenThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StatusPrinter.printIfErrorsOccured(null));
        assertEquals("Context argument cannot be null", ex.getMessage());
    }

    @Test
    void whenContextHasNoStatusManager_thenPrintsWarning() {
        // Mock a Context that returns null for getStatusManager()
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(null);
        when(mockContext.getName()).thenReturn("myMockContext");
        StatusPrinter.printIfErrorsOccured(mockContext);
        String result = outputStream.toString();
        assertTrue(result.contains("WARN: Context named \"myMockContext\" has no status manager"));
    }

    @Test
    void whenNoErrorStatus_thenPrintsNothing() {
        ContextBase context = new ContextBase();
        // only an INFO status – highest level is not ERROR
        context.getStatusManager().add(new InfoStatus("just info", this));
        StatusPrinter.printIfErrorsOccured(context);
        String result = outputStream.toString();
        // No output expected because there is no error status
        assertTrue(result.isEmpty(), "Expected no output when there is no error status");
    }

    @Test
    void whenErrorStatusPresent_thenPrintsErrorInformation() {
        ContextBase context = new ContextBase();
        // add an error status – this should trigger the printing logic
        context.getStatusManager().add(new ErrorStatus("something went wrong", this));
        StatusPrinter.printIfErrorsOccured(context);
        String result = outputStream.toString();
        // The printed line for an error status contains "|-ERROR"
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Expected error line to be printed");
    }

    /**
     * Parameterized test for the warning message when the {@link Context}
     * has a {@code null} {@link StatusManager}. The context name may be a
     * regular string or {@code null}; the warning must still be emitted.
     */
    @ParameterizedTest(name = "[{index}] contextName=''{0}''")
    @CsvSource({ "'AppContext'", // literal string "null" – we will mock getName() to return null
    "'null'" })
    void whenStatusManagerIsNull_thenPrintsWarningWithContextName(String nameLiteral) {
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(null);
        // If the CSV value is the literal word "null", we return a real null.
        // Otherwise we return the provided string.
        when(mockContext.getName()).thenReturn("null".equals(nameLiteral) ? null : nameLiteral);
        StatusPrinter.printIfErrorsOccured(mockContext);
        String result = outputStream.toString();
        // Expected message must contain the literal "null" when name is null.
        String expectedName = (nameLiteral.equals("null")) ? "null" : nameLiteral;
        assertTrue(result.contains("WARN: Context named \"" + expectedName + "\" has no status manager"), "Warning should contain the context name '" + expectedName + "'");
    }

    /**
     * Verifies that when the {@link StatusManager} contains mixed levels
     * (INFO, WARN, ERROR) the printer outputs *all* stored statuses because
     * the highest level is {@code ERROR}.
     */
    @Test
    void whenMixedStatusesIncludingError_thenPrintsAllLines() {
        ContextBase context = new ContextBase();
        // add a variety of statuses
        context.getStatusManager().add(new InfoStatus("info message", this));
        context.getStatusManager().add(new WarnStatus("warn message", this));
        context.getStatusManager().add(new ErrorStatus("boom", this));
        StatusPrinter.printIfErrorsOccured(context);
        String result = outputStream.toString();
        // Verify each message appears; the exact timestamp format is not asserted.
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "INFO line should be printed");
        assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "WARN line should be printed");
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "ERROR line should be printed");
        // Also verify the custom messages are present.
        assertTrue(result.contains("info message"));
        assertTrue(result.contains("warn message"));
        assertTrue(result.contains("boom"));
    }

    /**
     * Demonstrates that a custom {@link PrintStream} supplied via
     * {@link StatusPrinter#setPrintStream(PrintStream)} is honoured.
     * The test creates its own stream, sets it, invokes the method and then
     * checks the captured output.
     */
    @Test
    void whenUsingCustomPrintStream_thenOutputIsCapturedCorrectly() {
        // Create a fresh capture stream (different from the one created in @BeforeEach)
        ByteArrayOutputStream customBaos = new ByteArrayOutputStream();
        PrintStream customPs = new PrintStream(customBaos);
        StatusPrinter.setPrintStream(customPs);
        // Build a context that contains a single error status
        ContextBase context = new ContextBase();
        context.getStatusManager().add(new ErrorStatus("oops", this));
        // Invoke the method under test
        StatusPrinter.printIfErrorsOccured(context);
        // Restore the default stream (teardown will also do this)
        StatusPrinter.setPrintStream(System.out);
        String captured = customBaos.toString();
        assertTrue(captured.contains("|-ERROR in " + this.getClass().getName()), "Captured output must contain the error line with message \"oops\"");
        assertTrue(captured.contains("oops"));
    }
}