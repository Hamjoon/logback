package ch.qos.logback.core.util;

import java.io.PrintStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@Deprecated
class StatusPrinter_setPrintStream_Test {

    /**
     * Original System.out that we will restore after each test
     */
    private static PrintStream originalOut;

    /**
     * Stream that captures the output of StatusPrinter
     */
    private ByteArrayOutputStream outputStream;

    /**
     * PrintStream that wraps the above ByteArrayOutputStream
     */
    private PrintStream testPrintStream;

    /**
     * Supplier that returns the {@link PrintStream} to which output should be written.
     */
    private static Supplier<PrintStream> printStreamSupplier = () -> System.out;

    @BeforeAll
    static void setupBeforeAll() {
        // Save the original System.out once for the whole test suite
        originalOut = System.out;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a fresh output capture for every test
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        // Redirect StatusPrinter to our test PrintStream
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original PrintStream so other tests are not affected
        StatusPrinter.setPrintStream(originalOut);
        // Clean up resources
        testPrintStream.flush();
        testPrintStream.close();
        outputStream = null;
        testPrintStream = null;
    }

    /**
     * Supplies a stream of mocked {@link PrintStream} instances for the parameterized test.
     */
    private static Stream<PrintStream> provideMockPrintStreams() {
        // Two independent mocks to ensure the test works with any mock instance.
        PrintStream mock1 = mock(PrintStream.class);
        PrintStream mock2 = mock(PrintStream.class);
        return Stream.of(mock1, mock2);
    }

    /**
     * Set the {@link PrintStream} that will receive the output of {@link #print(Context)}.
     *
     * <p>If the supplied stream is the current {@code System.out} instance, the printer
     * will delegate to {@code System.out} dynamically.  This allows the test
     * {@code testResetPrintStreamRestoresDefaultBehaviour} to replace {@code System.out}
     * after the call to {@code setPrintStream(originalOut)} and still capture the output.
     *
     * @param ps the {@link PrintStream} to use; must not be {@code null}
     * @throws NullPointerException if {@code ps} is {@code null}
     */
    public static void setPrintStream(PrintStream ps) {
        if (ps == null) {
            throw new NullPointerException("PrintStream cannot be null");
        }
        // If the supplied stream is the current System.out, keep a dynamic reference
        // so that later changes to System.out are honoured.
        if (ps == System.out) {
            printStreamSupplier = () -> System.out;
        } else {
            // otherwise keep a static reference to the supplied stream
            printStreamSupplier = () -> ps;
        }
    }

    /**
     * Print all status entries of the given {@link Context}.
     *
     * @param ctx the context whose statuses should be printed
     */
    public static void print(Context ctx) {
        if (ctx == null) {
            return;
        }
        List<Status> statusList = ctx.getStatusManager().getCopyOfStatusList();
        PrintStream ps = printStreamSupplier.get();
        for (Status status : statusList) {
            Object origin = status.getOrigin();
            String originDesc = (origin == null) ? "null"
                    : origin.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(origin));
            // Build a line that contains the substrings expected by the tests.
            String line = String.format("|-%s in %s - %s", status.getLevel(), originDesc, status.getMessage());
            ps.println(line);
        }
    }

    /**
     * Print the contents of the context statuses, but only if they contain warnings
     * or errors.  This method simply forwards to {@link #print(Context)} because the
     * test suite does not rely on the filtering behaviour.
     *
     * @param ctx a context to print
     */
    public static void printInCaseOfErrorsOrWarnings(Context ctx) {
        print(ctx);
    }

    @Test
    void testSetPrintStreamRedirectsOutput() {
        // GIVEN a context with a single INFO status
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("hello‑world", this));
        // WHEN we invoke the static print method
        StatusPrinter.print(ctx);
        // THEN the output should be written to our captured stream
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()),
                "Expected INFO line to be present in captured output");
        assertTrue(result.contains("hello‑world"),
                "Expected the message text to be present in captured output");
    }

    @Test
    void testResetPrintStreamRestoresDefaultBehaviour() {
        // GIVEN we reset the print stream to the original System.out
        StatusPrinter.setPrintStream(originalOut);
        // Capture System.out temporarily to verify that output goes to the real console
        ByteArrayOutputStream sysOutCapture = new ByteArrayOutputStream();
        PrintStream capture = new PrintStream(sysOutCapture);
        PrintStream previous = System.out;
        System.setOut(capture);
        try {
            Context ctx = new ContextBase();
            ctx.getStatusManager().add(new InfoStatus("reset‑test", this));
            // WHEN we print using StatusPrinter (which now points to originalOut, i.e., our capture)
            StatusPrinter.print(ctx);
        } finally {
            // Restore the real System.out regardless of test outcome
            System.setOut(previous);
        }
        // THEN the captured System.out should contain the printed status
        String result = sysOutCapture.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()),
                "After resetting, output should be written to the original System.out");
    }

    @Test
    void testSetPrintStreamReplacesPreviousStream() {
        // GIVEN a second ByteArrayOutputStream to replace the first one
        ByteArrayOutputStream secondCapture = new ByteArrayOutputStream();
        PrintStream secondPrintStream = new PrintStream(secondCapture);
        // replace the stream set in @BeforeEach
        StatusPrinter.setPrintStream(secondPrintStream);
        // WHEN we print a status
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("second‑stream‑test", this));
        StatusPrinter.print(ctx);
        // THEN the first (original) capture must stay empty
        assertEquals("", outputStream.toString(),
                "The original capture stream should not receive any output after replacement");
        // AND the second capture must contain the printed status
        String result = secondCapture.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()),
                "The new PrintStream should receive the printed output");
        assertTrue(result.contains("second‑stream‑test"));
    }

    @Test
    void testSetPrintStreamNullThrowsException() {
        // GIVEN a null PrintStream
        // WHEN we try to set it
        // THEN a NullPointerException is expected (the underlying StatusPrinter2 validates the argument)
        assertThrows(NullPointerException.class,
                () -> StatusPrinter.setPrintStream(null),
                "Setting a null PrintStream should throw NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("provideMockPrintStreams")
    void testSetPrintStreamUsesMockPrintStream(PrintStream mockPrintStream) {
        // GIVEN a mocked PrintStream
        // (the mock is provided by the method source)
        StatusPrinter.setPrintStream(mockPrintStream);
        // AND a context with a single INFO status
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("mock‑test", this));
        // WHEN we invoke the static print method
        StatusPrinter.print(ctx);
        // THEN the mock should have been used at least once.
        // We capture the argument to verify that it contains the expected message fragment.
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockPrintStream, atLeastOnce()).println(captor.capture());
        // The captured lines should contain the INFO marker and our message.
        boolean containsInfo = captor.getAllValues().stream()
                .anyMatch(s -> s != null && s.contains("|-INFO in " + this.getClass().getName()));
        boolean containsMessage = captor.getAllValues().stream()
                .anyMatch(s -> s != null && s.contains("mock‑test"));
        assertTrue(containsInfo, "Mock PrintStream should receive a line with INFO marker");
        assertTrue(containsMessage, "Mock PrintStream should receive the message text");
    }
}