package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_addStatusEvent_Test {

    @Mock
    private PrintStream mockPrintStream;

    @Mock
    private Status mockStatus;

    private TestPrintStreamStatusListener listener;

    /**
     * Simple {@link Status} implementation for INFO level.
     */
    static class InfoStatus extends StatusBase {

        public InfoStatus(String msg) {
//             super(Status.INFO, msg);
        }

        @Override
        public int getLevel() {
            return Status.INFO;
        }
    }

    /**
     * Simple {@link Status} implementation for WARN level.
     */
    static class WarnStatus extends StatusBase {

        public WarnStatus(String msg) {
//             super(Status.WARN, msg);
        }

        @Override
        public int getLevel() {
            return Status.WARN;
        }
    }

    /**
     * Simple {@link Status} implementation for ERROR level.
     */
    static class ErrorStatus extends StatusBase {

        public ErrorStatus(String msg) {
//             super(Status.ERROR, msg);
        }

        @Override
        public int getLevel() {
            return Status.ERROR;
        }
    }

    /**
     * Concrete implementation of the abstract base class used only for testing.
     */
    private static class TestPrintStreamStatusListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestPrintStreamStatusListener(PrintStream printStream) {
            this.printStream = printStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    /**
     * Variant that returns {@code null} from {@link #getPrintStream()} – used to
     * verify the NPE behaviour when the stream is missing.
     */
    private static class NullPrintStreamStatusListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            return null;
        }
    }

    /**
     * {@link PrintStream} that deliberately throws a {@link RuntimeException}
     * from every write operation – used to test exception propagation.
     */
    private static class ThrowingPrintStream extends PrintStream {

        ThrowingPrintStream() {
            super(new OutputStream() {

                @Override
                public void write(int b) {
                    /* no‑op */
                }
            });
        }

        @Override
        public void write(byte[] b, int off, int len) {
            throw new RuntimeException("forced exception from PrintStream");
        }

        @Override
        public void println(String x) {
            throw new RuntimeException("forced exception from PrintStream");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh listener for each test.
        listener = new TestPrintStreamStatusListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockPrintStream, mockStatus);
    }

    private static Stream<Arguments> provideStartedNoPrefixCases() {
        return Stream.of(Arguments.of(new InfoStatus("First message"), "First message"), Arguments.of(new WarnStatus("Second message"), "Second message"));
    }

    @Test
    @DisplayName("addStatusEvent does nothing when the listener is not started")
    void whenNotStarted_thenNoPrintOccurs() {
        // Listener is deliberately left in the default (not started) state.
        listener.addStatusEvent(mockStatus);
        // No interaction with the underlying PrintStream should happen.
        verifyNoInteractions(mockPrintStream);
    }

    @Test
    @DisplayName("addStatusEvent prints the status when the listener is started")
    void whenStarted_thenPrintOccurs() {
        // Start the listener – this sets the internal isStarted flag.
        listener.start();
        // Invoke the method under test.
        listener.addStatusEvent(mockStatus);
        /*
         * The private `print(Status)` method ultimately writes to the
         * PrintStream. The exact PrintStream method used by the implementation
         * (println, print, write, etc.) is not part of the public contract,
         * therefore we verify that *some* interaction with the stream happened.
         */
        verify(mockPrintStream, atLeastOnce()).flush();
        verify(mockPrintStream, atLeastOnce()).write(any(byte[].class), anyInt(), anyInt());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("addStatusEvent with null status when not started – no exception, no output")
    void whenNotStarted_andNullStatus_thenNoInteraction() {
        listener.addStatusEvent(null);
        verifyNoInteractions(mockPrintStream);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => status={0}, expectedLine={1}")
    @MethodSource("provideStartedNoPrefixCases")
    @DisplayName("addStatusEvent prints messages sequentially without a prefix")
    void whenStartedNoPrefix_thenSequentialOutput(Status status, String expectedLine) throws IOException {
        // Use a real PrintStream backed by a ByteArrayOutputStream to capture output.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream realStream = new PrintStream(baos, true, StandardCharsets.UTF_8.name());
        TestPrintStreamStatusListener realListener = new TestPrintStreamStatusListener(realStream);
        realListener.start();
        realListener.addStatusEvent(status);
        // Flush to ensure all data is written.
        realStream.flush();
        String output = baos.toString(StandardCharsets.UTF_8.name()).trim();
        Assertions.assertTrue(output.contains(expectedLine), () -> "Expected output to contain \"" + expectedLine + "\" but was \"" + output + "\"");
    }

    @Test
    @DisplayName("addStatusEvent prints two messages sequentially without overwriting")
    void whenStartedNoPrefix_multipleCalls_outputIsAppended() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream realStream = new PrintStream(baos, true, StandardCharsets.UTF_8.name());
        TestPrintStreamStatusListener realListener = new TestPrintStreamStatusListener(realStream);
        realListener.start();
        realListener.addStatusEvent(new InfoStatus("First message"));
        realListener.addStatusEvent(new WarnStatus("Second message"));
        realStream.flush();
        String[] lines = baos.toString(StandardCharsets.UTF_8.name()).split("\\R");
        Assertions.assertEquals(2, lines.length, "Exactly two lines should be printed");
        Assertions.assertEquals("First message", lines[0].trim());
        Assertions.assertEquals("Second message", lines[1].trim());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("addStatusEvent prints with configured prefix")
    void whenStartedWithPrefix_thenOutputStartsWithPrefix() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream realStream = new PrintStream(baos, true, StandardCharsets.UTF_8.name());
        TestPrintStreamStatusListener realListener = new TestPrintStreamStatusListener(realStream);
        String prefix = "[MyApp] ";
        realListener.setPrefix(prefix);
        realListener.start();
        realListener.addStatusEvent(new ErrorStatus("Error occurred"));
        realStream.flush();
        String output = baos.toString(StandardCharsets.UTF_8.name()).trim();
        Assertions.assertTrue(output.startsWith(prefix), () -> "Output should start with prefix \"" + prefix + "\" but was \"" + output + "\"");
        Assertions.assertTrue(output.contains("Error occurred"));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("addStatusEvent respects start‑stop lifecycle")
    void whenStartStopCycle_thenOnlyEventsDuringStartedPhaseArePrinted() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream realStream = new PrintStream(baos, true, StandardCharsets.UTF_8.name());
        TestPrintStreamStatusListener realListener = new TestPrintStreamStatusListener(realStream);
        // start → print → stop → attempt another print
        realListener.start();
        realListener.addStatusEvent(new InfoStatus("During start"));
        realListener.stop();
        realListener.addStatusEvent(new InfoStatus("After stop"));
        realStream.flush();
        String[] lines = baos.toString(StandardCharsets.UTF_8.name()).split("\\R");
        Assertions.assertEquals(1, lines.length, "Only the event added while started should be printed");
        Assertions.assertTrue(lines[0].contains("During start"));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("addStatusEvent with null status while not started – no exception, no output")
    void whenNotStarted_andNullStatus_thenSilentlyIgnored() {
        // Listener is not started.
        listener.addStatusEvent(null);
        verifyNoInteractions(mockPrintStream);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("addStatusEvent with null status while started – NullPointerException")
    void whenStarted_andNullStatus_thenThrowsNPE() {
        listener.start();
        Assertions.assertThrows(NullPointerException.class, () -> listener.addStatusEvent(null));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("addStatusEvent with null PrintStream – NullPointerException propagates")
    void whenStarted_andPrintStreamIsNull_thenThrowsNPE() {
        NullPrintStreamStatusListener nullStreamListener = new NullPrintStreamStatusListener();
        nullStreamListener.start();
        Assertions.assertThrows(NullPointerException.class, () -> nullStreamListener.addStatusEvent(new InfoStatus("NullPrintStream test")));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("addStatusEvent where PrintStream throws RuntimeException – exception propagates")
    void whenStarted_andPrintStreamThrowsRuntimeException_thenExceptionPropagates() {
        ThrowingPrintStream throwingStream = new ThrowingPrintStream();
        TestPrintStreamStatusListener throwingListener = new TestPrintStreamStatusListener(throwingStream);
        throwingListener.start();
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, () -> throwingListener.addStatusEvent(new WarnStatus("RuntimeException test")));
        Assertions.assertEquals("forced exception from PrintStream", thrown.getMessage());
    }
}