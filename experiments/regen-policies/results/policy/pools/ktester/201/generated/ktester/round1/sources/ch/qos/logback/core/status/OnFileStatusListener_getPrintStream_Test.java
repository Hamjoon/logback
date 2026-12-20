package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
// <-- added import
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_getPrintStream_Test {

    /**
     * Instance under test.
     */
    private OnFileStatusListener listener;

    /**
     * Mocked PrintStream that will be injected into the listener.
     */
    @Mock
    private PrintStream mockPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test.
        listener = new OnFileStatusListener();
        // Inject the mocked PrintStream so that getPrintStream() returns it.
        // The field is package‑private, so we can set it directly.
        listener.ps = mockPrintStream;
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the listener releases any resources it may have opened.
        listener.stop();
        listener = null;
    }

    /**
     * Supplies arguments for the parameterized start‑scenario test.
     *
     * <ul>
     *   <li>Case 1 – no filename (listener never started): expect null.</li>
     *   <li>Case 2 – valid temporary file: expect non‑null.</li>
     *   <li>Case 3 – invalid path: expect null.</li>
     * </ul>
     */
    private static Stream<Arguments> provideStartScenarios() {
        // The placeholder {tempDir} will be replaced at runtime by the @TempDir value.
        return Stream.of(// never call start()
        Arguments.of(null, false), // valid file in a temporary directory
        Arguments.of("{tempDir}/valid.log", true), // invalid path
        Arguments.of("/invalid/path/does_not_exist.log", false));
    }

    @Test
    void getPrintStream_returnsInjectedPrintStream() {
        // WHEN
        PrintStream result = listener.getPrintStream();
        // THEN
        assertNotNull(result, "The returned PrintStream should not be null");
        assertSame(mockPrintStream, result, "The returned PrintStream must be the same instance that was injected");
    }

    @Test
    void getPrintStream_returnsNullWhenNoPrintStreamSet() {
        // GIVEN
        // Remove the injected stream to simulate the default state.
        listener.ps = null;
        // WHEN
        PrintStream result = listener.getPrintStream();
        // THEN
        assertNull(result, "When no PrintStream is set, getPrintStream() should return null");
    }

    @Test
    void getPrintStream_returnsNullWhenListenerNeverStarted() {
        // GIVEN – a freshly created listener (ps is still null because we cleared it)
        listener.ps = null;
        // WHEN
        PrintStream result = listener.getPrintStream();
        // THEN
        assertNull(result, "Before start() is invoked the internal PrintStream must be null");
    }

    @Test
    void getPrintStream_returnsPrintStreamAfterSuccessfulStart(@TempDir Path tempDir) throws IOException {
        // GIVEN a temporary file that we are allowed to write to
        Path logFile = tempDir.resolve("test-output.log");
        listener.setFilename(logFile.toString());
        // WHEN start() creates the PrintStream
        listener.start();
        // THEN a non‑null PrintStream should be returned
        PrintStream ps = listener.getPrintStream();
        assertNotNull(ps, "After a successful start() the PrintStream must not be null");
        // Verify that the stream actually writes to the expected file
        String testMessage = "Hello, Logback!";
        ps.println(testMessage);
        ps.flush();
        String fileContent = Files.readString(logFile);
        assertTrue(fileContent.contains(testMessage), "The file written by the PrintStream should contain the test message");
    }

    @Test
    void getPrintStream_returnsNullWhenStartFailsDueToInvalidPath() {
        // GIVEN an obviously invalid path (most OSes cannot create a file here)
        String invalidPath = "/this/path/does/not/exist/invalid.log";
        listener.setFilename(invalidPath);
        // Ensure we are not holding the mocked PrintStream from the @BeforeEach setup.
        listener.ps = null;
        // WHEN start() is invoked – it should handle the exception internally
        listener.start();
        // THEN the internal PrintStream stays null
        assertNull(listener.getPrintStream(), "When start() cannot open the file, getPrintStream() must return null");
    }

    @Test
    void getPrintStream_returnsCustomInjectedPrintStream() throws Exception {
        // GIVEN a custom PrintStream (writes to a ByteArrayOutputStream)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customPs = new PrintStream(baos);
        // Inject the custom PrintStream via reflection – the field is package‑private,
        // but we use reflection to illustrate the technique required for private fields.
        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        psField.set(listener, customPs);
        // WHEN we call getPrintStream()
        PrintStream result = listener.getPrintStream();
        // THEN the same instance must be returned
        assertSame(customPs, result, "The returned PrintStream must be the exact instance that was injected");
    }

    @ParameterizedTest(name = "{index} ⇒ filename=''{0}'', expectNonNull={1}")
    @MethodSource("provideStartScenarios")
    void getPrintStream_startScenarios(String filename, boolean expectNonNull, Path tempDir) throws IOException {
        // GIVEN
        if (filename != null) {
            // If the filename contains a placeholder for a temp directory, replace it.
            String resolved = filename.replace("{tempDir}", tempDir.toString());
            listener.setFilename(resolved);
        }
        // WHEN
        listener.start();
        // THEN
        PrintStream ps = listener.getPrintStream();
        if (expectNonNull) {
            assertNotNull(ps, "Expected a non‑null PrintStream for filename: " + filename);
        } else {
            assertNull(ps, "Expected a null PrintStream for filename: " + filename);
        }
    }

    /**
     * JUnit injects the {@code @TempDir} parameter into the parameterized test.
     * The method source does not have access to it, so we overload the test
     * signature to receive the temporary directory as an additional argument.
     */
    @ParameterizedTest
    @MethodSource("provideStartScenarios")
    void getPrintStream_startScenarios_withTempDir(String filename, boolean expectNonNull, Path ignored, @TempDir Path tempDir) throws IOException {
        // Resolve the placeholder if present.
        if (filename != null && filename.contains("{tempDir}")) {
            filename = filename.replace("{tempDir}", tempDir.toString());
        }
        // Set the filename (may be null).
        if (filename != null) {
            listener.setFilename(filename);
        }
        // Invoke start() only when a filename is supplied.
        if (filename != null) {
            listener.start();
        }
        PrintStream ps = listener.getPrintStream();
        if (expectNonNull) {
            assertNotNull(ps, "Expected a non‑null PrintStream for filename: " + filename);
        } else {
            assertNull(ps, "Expected a null PrintStream for filename: " + filename);
        }
    }
}
