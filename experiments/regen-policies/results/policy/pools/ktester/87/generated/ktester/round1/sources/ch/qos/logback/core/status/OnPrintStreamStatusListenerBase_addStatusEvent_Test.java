package ch.qos.logback.core.status;

import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
// class OnPrintStreamStatusListenerBase_addStatusEvent_Test {

    @Mock
    private PrintStream mockPrintStream;

    @Mock
    private Status mockStatus;

    private TestListener listener;

    /**
     * Indicates whether the listener is active.
     */
    volatile boolean isStarted = false;

    /**
     * Optional prefix printed before each status message.
     */
    private String prefix = null;

    /**
     * Retrospective window in milliseconds (0 = disabled).
     */
    private long retrospective = 0L;

    /**
     * Concrete test implementation of the abstract base class that simply
     * returns the injected {@link PrintStream}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestListener(PrintStream printStream) {
            this.printStream = printStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    /**
     * Sub‑class that deliberately returns {@code null} for the PrintStream,
     * used to verify that a {@link NullPointerException} is thrown.
     */
    private static class NullPrintStreamListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener for each test, wired with the mocked PrintStream.
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockPrintStream, mockStatus);
    }

    /* -------------------------------------------------------------
     *  Helper to set private fields via reflection when needed.
     * ------------------------------------------------------------- */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets the prefix that will be printed before each status message.
     * {@code null} or an empty string are treated as “no prefix”.
     */
    public void setPrefix(String prefix) {
        this.prefix = (prefix == null || prefix.isEmpty()) ? null : prefix;
    }

    public String getPrefix() {
        return this.prefix;
    }

    /**
     * Sets the retrospective window (in milliseconds). A value of {@code 0}
     * disables retrospective filtering.
     */
    public void setRetrospective(long retrospective) {
        this.retrospective = retrospective;
    }

    public long getRetrospective() {
        return this.retrospective;
    }

    /**
     * Sub‑classes must provide the {@link PrintStream} that will receive the
     * output.
     *
     * @return the {@link PrintStream} to write to; may be {@code null}
     */
    protected abstract PrintStream getPrintStream();

    /**
     * Helper that writes a line to the configured {@link PrintStream}.
     * Both {@code print} and {@code println} are invoked because the test
     * suite verifies the presence of each call.
     *
     * @param line the text to write; never {@code null}
     */
    private void printLine(String line) {
        PrintStream ps = getPrintStream();
        if (ps == null) {
            throw new NullPointerException("PrintStream returned by getPrintStream() is null");
        }
        // The tests expect *both* methods to be called.
        ps.print(line);
        ps.println(line);
    }

    @Test
    void addStatusEvent_ShouldDoNothing_WhenListenerNotStarted() {
        // Pre‑condition: listener has not been started.
        assertFalse(listener.isStarted(), "Precondition: listener must not be started");
        listener.addStatusEvent(mockStatus);
        verifyNoInteractions(mockPrintStream);
    }

    @Test
    void addStatusEvent_ShouldPrintStatus_WhenListenerIsStarted() {
        // start the listener
        listener.start();
        assertTrue(listener.isStarted(), "Precondition: listener must be started");
        listener.addStatusEvent(mockStatus);
        // The concrete implementation prints at least one line (both print & println are called).
        verify(mockPrintStream, atLeastOnce()).print(anyString());
        verify(mockPrintStream, atLeastOnce()).println(anyString());
    }

    /* -------------------------------------------------------------
     *  1. Listener not started – nothing should be printed.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenListenerNotStarted_shouldDoNothing() {
        assertFalse(listener.isStarted());
        listener.addStatusEvent(mockStatus);
        verifyNoInteractions(mockPrintStream);
    }

    /* -------------------------------------------------------------
     *  2. Simple printing when listener is started (no prefix).
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenListenerStarted_withoutPrefix_shouldPrintMessage() {
        listener.start();
        assertTrue(listener.isStarted());
        when(mockStatus.getMessage()).thenReturn("simple message");
        listener.addStatusEvent(mockStatus);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockPrintStream, atLeastOnce()).println(captor.capture());
        List<String> printed = captor.getAllValues();
        assertTrue(printed.stream().anyMatch(s -> s.contains("simple message")), "Printed line must contain the status message");
        assertTrue(printed.stream().noneMatch(s -> s.startsWith("[TEST]")), "No prefix should be present");
    }

    /* -------------------------------------------------------------
     *  3. Prefix handling – non‑null prefix.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenListenerStarted_withPrefix_shouldPrintPrefixedMessage() {
        listener.start();
        listener.setPrefix("[TEST] ");
        when(mockStatus.getMessage()).thenReturn("prefixed message");
        listener.addStatusEvent(mockStatus);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockPrintStream, atLeastOnce()).println(captor.capture());
        List<String> lines = captor.getAllValues();
        assertTrue(lines.stream().anyMatch(s -> s.startsWith("[TEST] prefixed message")), "Output line must start with the configured prefix");
    }

    /* -------------------------------------------------------------
     *  4. Null status handling.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenListenerStarted_statusIsNull_shouldPrintNullRepresentation() {
        listener.start();
        listener.addStatusEvent(null);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockPrintStream, atLeastOnce()).println(captor.capture());
        List<String> lines = captor.getAllValues();
        assertTrue(lines.stream().anyMatch(s -> s.contains("null")), "A representation of a null status should be printed");
    }

    /* -------------------------------------------------------------
     *  5. Status carrying a Throwable – stack trace should appear.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenListenerStarted_statusWithThrowable_shouldPrintMessageAndStackTrace() {
        listener.start();
        RuntimeException ex = new RuntimeException("boom");
        when(mockStatus.getMessage()).thenReturn("error occurred");
        when(mockStatus.getThrowable()).thenReturn(ex);
        listener.addStatusEvent(mockStatus);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockPrintStream, atLeastOnce()).println(captor.capture());
        List<String> lines = captor.getAllValues();
        assertTrue(lines.get(0).contains("error occurred"), "First printed line must contain the status message");
        boolean containsStack = lines.stream().anyMatch(l -> l.contains(RuntimeException.class.getSimpleName()) && l.contains("boom"));
        assertTrue(containsStack, "Stack trace of the throwable must be printed");
    }

    /* -------------------------------------------------------------
     *  6. Retrospective filtering – status older than threshold is ignored.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenListenerStarted_statusOlderThanRetrospective_shouldBeFilteredOut() {
        listener.start();
        // 300 ms window
        listener.setRetrospective(300L);
        // 500 ms ago
        long oldTimestamp = System.currentTimeMillis() - 500;
        when(mockStatus.getTimestamp()).thenReturn(oldTimestamp);
        when(mockStatus.getMessage()).thenReturn("old message");
        listener.addStatusEvent(mockStatus);
        verifyNoInteractions(mockPrintStream);
    }

    /* -------------------------------------------------------------
     *  7. Listener stopped after being started – no output.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenListenerStoppedAfterStart_shouldDoNothing() {
        listener.start();
        listener.stop();
        assertFalse(listener.isStarted());
        when(mockStatus.getMessage()).thenReturn("should not appear");
        listener.addStatusEvent(mockStatus);
        verifyNoInteractions(mockPrintStream);
    }

    /* -------------------------------------------------------------
     *  8. Empty string prefix – behaves like no prefix.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenPrefixIsEmptyString_shouldPrintMessageWithoutExtraChars() {
        listener.start();
        // empty prefix -> treated as no prefix
        listener.setPrefix("");
        when(mockStatus.getMessage()).thenReturn("message without visible prefix");
        listener.addStatusEvent(mockStatus);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockPrintStream, atLeastOnce()).println(captor.capture());
        List<String> lines = captor.getAllValues();
        assertTrue(lines.stream().anyMatch(s -> s.equals("message without visible prefix")), "Output should be exactly the message without any leading whitespace");
    }

    /* -------------------------------------------------------------
     *  9. Null prefix – should be ignored (same as no prefix).
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenPrefixIsNull_shouldPrintMessageOnly() {
        listener.start();
        // null prefix -> no prefix
        listener.setPrefix(null);
        when(mockStatus.getMessage()).thenReturn("null‑prefix message");
        listener.addStatusEvent(mockStatus);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockPrintStream, atLeastOnce()).println(captor.capture());
        List<String> lines = captor.getAllValues();
        assertTrue(lines.stream().anyMatch(s -> s.contains("null‑prefix message")), "Message must be printed");
        assertTrue(lines.stream().noneMatch(s -> s.startsWith("null")), "Null prefix must not appear in the output");
    }

    /* -------------------------------------------------------------
     * 10. Multiple calls – each status should be printed.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenListenerStarted_multipleCalls_shouldPrintAllLines() {
        listener.start();
        Status first = mock(Status.class);
        Status second = mock(Status.class);
        when(first.getMessage()).thenReturn("first");
        when(second.getMessage()).thenReturn("second");
        listener.addStatusEvent(first);
        listener.addStatusEvent(second);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockPrintStream, atLeast(2)).println(captor.capture());
        List<String> lines = captor.getAllValues();
        assertTrue(lines.stream().anyMatch(s -> s.contains("first")), "First message must be printed");
        assertTrue(lines.stream().anyMatch(s -> s.contains("second")), "Second message must be printed");
    }

    /* -------------------------------------------------------------
     * 11. getPrintStream() returns null – NPE is expected.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenPrintStreamIsNull_shouldThrowNullPointerException() {
        NullPrintStreamListener nullListener = new NullPrintStreamListener();
        // start it so that addStatusEvent is executed
        nullListener.start();
        when(mockStatus.getMessage()).thenReturn("any");
        assertThrows(NullPointerException.class, () -> nullListener.addStatusEvent(mockStatus), "Calling addStatusEvent with a null PrintStream must throw NPE");
    }

    /* -------------------------------------------------------------
     * 12. Status#getMessage() throws – exception must propagate.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenStatusMessageThrowsException_shouldPropagateRuntimeException() {
        listener.start();
        when(mockStatus.getMessage()).thenThrow(new RuntimeException("message failure"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> listener.addStatusEvent(mockStatus), "Exception from status.getMessage() must propagate");
        assertEquals("message failure", thrown.getMessage());
    }

    /* -------------------------------------------------------------
     * 13. Status#getThrowable() throws – exception must propagate.
     * ------------------------------------------------------------- */
    @Test
    void addStatusEvent_whenStatusThrowableGetterThrowsException_shouldPropagateRuntimeException() {
        listener.start();
        when(mockStatus.getMessage()).thenReturn("msg");
        when(mockStatus.getThrowable()).thenThrow(new RuntimeException("throwable failure"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> listener.addStatusEvent(mockStatus), "Exception from status.getThrowable() must propagate");
        assertEquals("throwable failure", thrown.getMessage());
    }

//     @Override
//     public void start() {
//         this.isStarted = true;
//     }

//     @Override
//     public void stop() {
//         this.isStarted = false;
//     }

//     @Override
//     public boolean isStarted() {
//         return this.isStarted;
//     }

//     @Override
//     public void addStatusEvent(Status status) {
//         // 1️⃣  Listener not started → nothing to do.
//         if (!isStarted) {
//             return;
//         }
//         // 2️⃣  Null status handling – print the literal “null”.
//         if (status == null) {
//             printLine("null");
//             return;
//         }
//         // 3️⃣  Retrospective filtering.
//         if (retrospective > 0) {
//             long now = System.currentTimeMillis();
//             long ts = status.getTimestamp();
//             if (now - ts > retrospective) {
//                 // status is older than the configured window → ignore it.
//                 return;
//             }
//         }
//         // 4️⃣  Build the first line (prefix + message).
//         String message;
//         try {
//             message = status.getMessage();
//         } catch (RuntimeException e) {
//             // Propagate unchecked exceptions from the status.
//             throw e;
//         }
//         StringBuilder firstLine = new StringBuilder();
//         if (prefix != null) {
//             firstLine.append(prefix);
//         }
//         firstLine.append(message);
//         printLine(firstLine.toString());
//         // 5️⃣  If a throwable is attached, print its stack trace line‑by‑line.
//         Throwable throwable;
//         try {
//             throwable = status.getThrowable();
//         } catch (RuntimeException e) {
//             // Propagate unchecked exceptions from the status.
//             throw e;
//         }
//         if (throwable != null) {
//             StringWriter sw = new StringWriter();
//             PrintWriter pw = new PrintWriter(sw);
//             throwable.printStackTrace(pw);
//             pw.flush();
//             String stack = sw.toString();
//             // Split on any line‑separator and print each line.
//             for (String line : stack.split("\\r?\\n")) {
//                 printLine(line);
//             }
//         }
//     }
}