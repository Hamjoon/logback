package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

class OnErrorConsoleStatusListener_getPrintStream_Test {

    private OnErrorConsoleStatusListener listener;

    /**
     * Keep the original System.err so we can restore it after each test.
     */
    private PrintStream originalErr;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original System.err for later restoration.
        originalErr = System.err;
        // Create a fresh listener instance for each test.
        listener = new OnErrorConsoleStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.err to avoid side‑effects on other tests.
        System.setErr(originalErr);
        listener = null;
    }

    @Test
    void getPrintStream_returnsSystemErr() {
        // given – listener is already instantiated in @BeforeEach
        // when
        PrintStream result = listener.getPrintStream();
        // then
        assertSame(System.err, result, "The PrintStream should be System.err");
    }

    @Test
    void getPrintStream_isNotNull() {
        // when
        PrintStream result = listener.getPrintStream();
        // then
        assertNotNull(result, "The returned PrintStream must not be null");
    }

    @Test
    void getPrintStream_returnsSameInstanceOnRepeatedCalls() {
        // when
        PrintStream first = listener.getPrintStream();
        PrintStream second = listener.getPrintStream();
        // then
        assertSame(first, second, "Multiple invocations must return the identical PrintStream instance");
    }

    @Test
    void getPrintStream_returnsCustomPrintStreamAfterSystemErrRedirect() {
        // given – a custom PrintStream backed by a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customStream = new PrintStream(baos);
        // redirect System.err
        System.setErr(customStream);
        // when
        PrintStream result = listener.getPrintStream();
        // then
        assertSame(customStream, result, "After redirecting System.err, getPrintStream() must return the new PrintStream");
    }

    @Test
    void getPrintStream_multipleCallsReturnIdenticalInstanceEvenAfterRedirect() {
        // given – redirect System.err to a custom stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customStream = new PrintStream(baos);
        System.setErr(customStream);
        // when
        PrintStream first = listener.getPrintStream();
        PrintStream second = listener.getPrintStream();
        // then
        assertSame(first, second, "Both calls should return the same PrintStream instance after System.err redirection");
    }

    @Test
    void getPrintStream_printlnWritesToUnderlyingStream() {
        // given – a ByteArrayOutputStream to capture output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customStream = new PrintStream(baos);
        // redirect System.err
        System.setErr(customStream);
        // when – write via the listener‑provided PrintStream
        PrintStream ps = listener.getPrintStream();
        ps.println("test");
        // then – the underlying ByteArrayOutputStream should contain the text plus a line separator
        String expected = "test" + System.lineSeparator();
        assertEquals(expected, baos.toString(), "The printed text must be forwarded to the underlying stream");
    }
}
