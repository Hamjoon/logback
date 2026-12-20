package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.Encoder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;
// <-- added import
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class FileAppender_writeOut_Test {

    /**
     * Temporary directory provided by JUnit 5.
     */
    @TempDir
    static Path tempDir;

    /**
     * The appender under test.
     */
    private FileAppender<String> appender;

    /**
     * A temporary file used as the target of the appender.
     */
    private Path tempFile;

    /**
     * Mocked encoder that converts a String event into a byte array.
     */
    @Mock
    private Encoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary file for each test.
        tempFile = Files.createTempFile(tempDir, "logback-test", ".log");
        // Initialise the appender.
        appender = new FileAppender<>();
        // Configure the mocked encoder – it simply returns the UTF‑8 bytes of the
        // supplied string.
        when(encoder.encode(anyString())).thenAnswer(invocation -> {
            String s = invocation.getArgument(0);
            return s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        });
        // Basic configuration required for the appender to operate.
        appender.setEncoder(encoder);
        appender.setFile(tempFile.toAbsolutePath().toString());
        // start with a clean file
        appender.setAppend(false);
        // default; individual tests may change
        appender.setPrudent(false);
        // Create a fresh temporary file for each test.
        tempFile = Files.createTempFile(tempDir, "logback-test", ".log");
        // deliberately stub (subAppend).
        appender = spy(new FileAppender<>());
        // Basic configuration required for the appender to operate.
        when(encoder.encode(anyString())).thenAnswer(invocation -> {
            String s = invocation.getArgument(0);
            return s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        });
        appender.setEncoder(encoder);
        appender.setFile(tempFile.toAbsolutePath().toString());
        // start with a clean file
        appender.setAppend(false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that file handles are released.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        // Ensure the appender is stopped so that file handles are released.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Parameters for the branch‑coverage group.
     */
    static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// prudent = true  → safeWriteOut should be used (behavioural check)
        Arguments.of(true, "MockEvent", null, "MockEvent"), // prudent = false → super.writeOut should be used (behavioural check)
        Arguments.of(false, "MockEvent", null, "MockEvent"));
    }

    /**
     * Parameters for the exception‑propagation group.
     */
    static Stream<Arguments> exceptionProvider() {
        return Stream.of(// prudent true, IOException from safeWriteOut (simulated via subAppend)
        Arguments.of(true, "MockEventThatCausesIOException", IOException.class), // prudent false, IOException from super.writeOut (simulated via subAppend)
        Arguments.of(false, "MockEventThatCausesIOException", IOException.class), // prudent true, NullPointerException (null event)
        Arguments.of(true, null, NullPointerException.class), // prudent false, NullPointerException (null event)
        Arguments.of(false, null, NullPointerException.class), // prudent true, IllegalStateException from safeWriteOut
        Arguments.of(true, "MockEventThatThrowsIllegalStateException", IllegalStateException.class), // prudent false, IllegalStateException from super.writeOut
        Arguments.of(false, "MockEventThatThrowsIllegalStateException", IllegalStateException.class));
    }

    @Test
    void writeOut_whenPrudentIsFalse_delegatesToSuperWriteOut() throws Exception {
        // GIVEN – the appender is configured for non‑prudent mode
        appender.setPrudent(false);
        appender.start();
        // WHEN – an event is written
        appender.writeOut("event-1");
        // THEN – the encoded bytes are written to the file
        // flushing & closing the underlying stream
        appender.stop();
        String fileContent = Files.readString(tempFile);
        assertEquals("event-1", fileContent);
    }

    @Test
    void writeOut_whenPrudentIsTrue_usesSafeWriteOut() throws Exception {
        // GIVEN – the appender is switched to prudent mode
        appender.setPrudent(true);
        appender.start();
        // WHEN – an event is written
        appender.writeOut("event-2");
        // THEN – the encoded bytes are still written to the file (safeWriteOut
        //        should ultimately perform the same write)
        appender.stop();
        String fileContent = Files.readString(tempFile);
        assertEquals("event-2", fileContent);
    }

    @Test
    void writeOut_multipleEvents_appendsCorrectlyInNonPrudentMode() throws Exception {
        // GIVEN
        appender.setPrudent(false);
        appender.start();
        // WHEN
        appender.writeOut("first");
        appender.writeOut("second");
        // THEN
        appender.stop();
        String fileContent = Files.readString(tempFile);
        assertEquals("firstsecond", fileContent);
    }

    @Test
    void writeOut_multipleEvents_appendsCorrectlyInPrudentMode() throws Exception {
        // GIVEN
        appender.setPrudent(true);
        appender.start();
        // WHEN
        appender.writeOut("alpha");
        appender.writeOut("beta");
        // THEN
        appender.stop();
        String fileContent = Files.readString(tempFile);
        assertEquals("alphabeta", fileContent);
    }

    @ParameterizedTest(name = "prudent={0}, event=''{1}'' → expected content ''{3}''")
    @MethodSource("branchCoverageProvider")
    void writeOut_branches(boolean prudent, String event, Class<? extends Throwable> ignored, String expectedFileContent) throws Exception {
        // GIVEN – configure the appender for the required mode and start it
        appender.setPrudent(prudent);
        appender.start();
        // WHEN – write a single event
        appender.writeOut(event);
        // THEN – the event is correctly persisted to the file
        // flush & close underlying stream
        appender.stop();
        String fileContent = Files.readString(tempFile);
        assertEquals(expectedFileContent, fileContent, () -> "File content does not match expected when prudent=" + prudent);
    }

    @ParameterizedTest(name = "prudent={0}, event=''{1}'' → throws {2}")
    @MethodSource("exceptionProvider")
    void writeOut_exceptions(boolean prudent, String event, Class<? extends Throwable> expectedException) throws Exception {
        // GIVEN – stub subAppend to throw the required exception for the
        // specific event value.  subAppend is the hook used by both the
        // superclass implementation and the private safeWriteOut implementation.
        if (event != null) {
            if (expectedException == IOException.class) {
                doThrow(new IOException("simulated IO error")).when(appender).subAppend(eq(event));
            } else if (expectedException == IllegalStateException.class) {
                doThrow(new IllegalStateException("simulated illegal state")).when(appender).subAppend(eq(event));
            }
        } else {
            // For a null event we let the real code run – it will naturally
            // throw a NullPointerException inside subAppend or elsewhere.
        }
        appender.setPrudent(prudent);
        appender.start();
        // WHEN / THEN – verify that the expected exception propagates.
        if (expectedException != null) {
            assertThrows(expectedException, () -> appender.writeOut(event), () -> "Expected exception " + expectedException.getSimpleName() + " was not thrown for prudent=" + prudent);
        } else {
            // No exception expected – just ensure the call succeeds.
            assertDoesNotThrow(() -> appender.writeOut(event));
        }
        // Cleanup – stop the appender if it was started.
        if (appender.isStarted()) {
            appender.stop();
        }
    }
}
