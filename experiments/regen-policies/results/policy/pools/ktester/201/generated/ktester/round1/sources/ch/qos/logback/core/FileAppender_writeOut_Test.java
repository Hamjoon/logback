package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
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
import org.junit.jupiter.params.provider.Arguments;
// import ch.qos.logback.classic.LoggerContext;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
// import ch.qos.logback.classic.LoggerContext;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class FileAppender_writeOut_Test {

    //     @TempDir
    static Path tempDir;

    /**
     * The appender under test.
     */
    private FileAppender<String> appender;

    /**
     * A temporary file used as the target of the appender.
     */
    private Path tempFile;

    //     @Mock
    private Encoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // one fresh file per test
        tempFile = Files.createTempFile(tempDir, "logback-test", ".log");
        // spy the appender so we can stub sub‑methods if needed
        appender = spy(new FileAppender<>());
        // Logback appenders need a Context; a plain LoggerContext is sufficient for tests
//         appender.setContext(new LoggerContext());
        // default encoder behaviour – return UTF‑8 bytes for any (including null) string
        when(encoder.encode(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            String s = (arg == null) ? null : arg.toString();
            return s == null ? null : s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        });
        appender.setEncoder(encoder);
        appender.setFile(tempFile.toAbsolutePath().toString());
        // start with a clean file
        appender.setAppend(false);
        // default; individual tests may change
        appender.setPrudent(false);
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Parameters for the branch‑coverage group.
     */
    static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// prudent = true → safeWriteOut should be used
        Arguments.of(true, "MockEvent", null, "MockEvent"), // prudent = false → super.writeOut should be used
        Arguments.of(false, "MockEvent", null, "MockEvent"));
    }

    /**
     * Parameters for the exception‑propagation group.
     */
    static Stream<Arguments> exceptionProvider() {
        return Stream.of(// prudent true, IOException from encoder.encode (simulated)
        Arguments.of(true, "MockEventThatCausesIOException", IOException.class), // prudent false, IOException from encoder.encode (simulated)
        Arguments.of(false, "MockEventThatCausesIOException", IOException.class), // prudent true, NullPointerException (null event)
        Arguments.of(true, null, NullPointerException.class), // prudent false, NullPointerException (null event)
        Arguments.of(false, null, NullPointerException.class), // prudent true, IllegalStateException from encoder.encode (simulated)
        Arguments.of(true, "MockEventThatThrowsIllegalStateException", IllegalStateException.class), // prudent false, IllegalStateException from encoder.encode (simulated)
        Arguments.of(false, "MockEventThatThrowsIllegalStateException", IllegalStateException.class));
    }

    @Test
    void writeOut_whenPrudentIsFalse_delegatesToSuperWriteOut() throws Exception {
        appender.setPrudent(false);
        appender.start();
        appender.writeOut("event-1");
        appender.stop();
        assertEquals("event-1", Files.readString(tempFile));
    }

    @Test
    void writeOut_whenPrudentIsTrue_usesSafeWriteOut() throws Exception {
        appender.setPrudent(true);
        appender.start();
        appender.writeOut("event-2");
        appender.stop();
        assertEquals("event-2", Files.readString(tempFile));
    }

    @Test
    void writeOut_multipleEvents_appendsCorrectlyInNonPrudentMode() throws Exception {
        appender.setPrudent(false);
        appender.start();
        appender.writeOut("first");
        appender.writeOut("second");
        appender.stop();
        assertEquals("firstsecond", Files.readString(tempFile));
    }

    @Test
    void writeOut_multipleEvents_appendsCorrectlyInPrudentMode() throws Exception {
        appender.setPrudent(true);
        appender.start();
        appender.writeOut("alpha");
        appender.writeOut("beta");
        appender.stop();
        assertEquals("alphabeta", Files.readString(tempFile));
    }

    @ParameterizedTest(name = "prudent={0}, event=''{1}'' → expected content ''{3}''")
    @MethodSource("branchCoverageProvider")
    void writeOut_branches(boolean prudent, String event, Class<? extends Throwable> ignored, String expectedFileContent) throws Exception {
        appender.setPrudent(prudent);
        appender.start();
        appender.writeOut(event);
        appender.stop();
        assertEquals(expectedFileContent, Files.readString(tempFile), () -> "File content does not match expected when prudent=" + prudent);
    }

    @ParameterizedTest(name = "prudent={0}, event=''{1}'' → throws {2}")
    @MethodSource("exceptionProvider")
    void writeOut_exceptions(boolean prudent, String event, Class<? extends Throwable> expectedException) throws Exception {
        // Stub the encoder to throw the required exception for the given event.
        if (event != null && expectedException != null) {
            if (expectedException == IOException.class) {
                doThrow(new IOException("simulated IO error")).when(encoder).encode(event);
            } else if (expectedException == IllegalStateException.class) {
                doThrow(new IllegalStateException("simulated illegal state")).when(encoder).encode(event);
            }
        }
        appender.setPrudent(prudent);
        appender.start();
        if (expectedException != null) {
            assertThrows(expectedException, () -> appender.writeOut(event), () -> "Expected exception " + expectedException.getSimpleName() + " was not thrown for prudent=" + prudent);
        } else {
            assertDoesNotThrow(() -> appender.writeOut(event));
        }
        if (appender.isStarted()) {
            appender.stop();
        }
    }
}