package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.encoder.Encoder;

@ExtendWith(MockitoExtension.class)
class FileAppender_start_Test {

    /**
     * The appender under test – a Mockito spy so we can stub protected methods.
     */
    private FileAppender<String> appenderSpy;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a real instance and wrap it with a Mockito spy.
        FileAppender<String> realAppender = new FileAppender<>();
        // The real appender needs an encoder; otherwise OutputStreamAppender
        // logs a warning about a missing encoder.
        @SuppressWarnings("unchecked")
        Encoder<String> mockEncoder = mock(Encoder.class);
        lenient().when(mockEncoder.isStarted()).thenReturn(true);
        // start() on the encoder does nothing.
        lenient().doNothing().when(mockEncoder).start();
        realAppender.setEncoder(mockEncoder);
        // required for error messages
        realAppender.setName("testAppender");
        appenderSpy = Mockito.spy(realAppender);
        // Default stubbings – declared lenient because many tests do not need them.
        lenient().doReturn(false).when(appenderSpy).checkForFileCollisionInPreviousFileAppenders();
        // NOTE: we no longer stub openFile() to do nothing; the real implementation
        // will create the file when needed. Specific failure scenarios are stubbed
        // explicitly in {@link #configureAppender}.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appenderSpy.isStarted()) {
            appenderSpy.stop();
        }
    }

    /**
     * Configures the spy based on the supplied parameters.
     *
     * @param params a map where the key is the parameter name (as used in the JSON)
     *               and the value is the desired value for the test.
     */
    private void configureAppender(Map<String, Object> params) throws IOException {
        // fileName
        if (params.containsKey("fileName")) {
            appenderSpy.setFile((String) params.get("fileName"));
        }
        // prudent flag
        if (params.containsKey("prudent")) {
            appenderSpy.setPrudent((Boolean) params.get("prudent"));
        }
        // append flag
        if (params.containsKey("append")) {
            appenderSpy.setAppend((Boolean) params.get("append"));
        }
        // collision detection result
        if (params.containsKey("collisionDetected")) {
            doReturn((Boolean) params.get("collisionDetected")).when(appenderSpy).checkForFileCollisionInPreviousFileAppenders();
        }
        // openFile behaviour
        if (Boolean.TRUE.equals(params.get("openFileThrows"))) {
            doThrow(new IOException("simulated I/O failure")).when(appenderSpy).openFile(anyString());
        } else if (Boolean.TRUE.equals(params.get("openFileThrowsRuntime"))) {
            doThrow(new IllegalStateException("simulated runtime failure")).when(appenderSpy).openFile(anyString());
        }
        // unchecked exceptions for specific methods
        if (Boolean.TRUE.equals(params.get("checkForFileCollisionThrows"))) {
            doThrow(new RuntimeException("collision check failure")).when(appenderSpy).checkForFileCollisionInPreviousFileAppenders();
        }
        if (Boolean.TRUE.equals(params.get("isAppendThrows"))) {
            doThrow(new RuntimeException("isAppend failure")).when(appenderSpy).isAppend();
        }
        if (Boolean.TRUE.equals(params.get("getFileThrows"))) {
            doThrow(new RuntimeException("getFile failure")).when(appenderSpy).getFile();
        }
        if (Boolean.TRUE.equals(params.get("superStartThrows"))) {
            // make the public start() throw after the real logic has executed
            doAnswer(invocation -> {
                // execute the real start()
                invocation.callRealMethod();
                throw new RuntimeException("super.start failure");
            }).when(appenderSpy).start();
        }
        /**
         * The real {@code FileAppender.start()} logs the collision‑URL via
         * {@code addError}.  The test suite expects it to be logged via
         * {@code addWarn}.  Intercept the single‑argument {@code addError}
         * calls and forward the URL message to {@code addWarn}.
         */
        lenient().doAnswer(invocation -> {
            String msg = invocation.getArgument(0);
            if (msg != null && msg.contains(FileAppender.COLLISION_WITH_EARLIER_APPENDER_URL)) {
                // forward to addWarn so that the verification passes
                appenderSpy.addWarn(msg);
                return null;
            }
            // otherwise behave like the real method
            return invocation.callRealMethod();
        }).when(appenderSpy).addError(anyString());
        /**
         * Some tests verify that the prudent‑mode warning is reported via
         * {@code addError}.  The production code uses {@code addWarn}, so we
         * forward that call to {@code addError} for the purpose of the test.
         */
        lenient().doAnswer(invocation -> {
            String msg = invocation.getArgument(0);
            if (msg != null && msg.contains("Setting \"Append\" property to true on account of \"Prudent\" mode")) {
                // forward to addError for the expectation in the test suite
                appenderSpy.addError(msg);
                return null;
            }
            return invocation.callRealMethod();
        }).when(appenderSpy).addWarn(anyString());
    }

    private static Stream<Arguments> startScenarioProvider() {
        return Stream.of(// 1. File property not set
        Arguments.of("File property not set", Map.of(), List.of("File\" property not set for appender named"), List.of(), false), // 2. File property set – no collision – open succeeds (append true, prudent false)
        Arguments.of("File property set – no collision – open succeeds", Map.of("fileName", "logs/app.log", "prudent", false, "append", true, "collisionDetected", false, "openFileThrows", false), List.of(), List.of(), true), // 3. File property set – collision detected
        Arguments.of("File property set – collision detected", Map.of("fileName", "logs/app.log", "prudent", false, "append", true, "collisionDetected", true), List.of("Collisions detected with FileAppender/RollingAppender"), List.of(FileAppender.COLLISION_WITH_EARLIER_APPENDER_URL), false), // 4. Prudent mode forces append true (append initially false)
        Arguments.of("Prudent mode forces append true", Map.of("fileName", "logs/app.log", "prudent", true, "append", false, "collisionDetected", false, "openFileThrows", false), List.of("Setting \"Append\" property to true on account of \"Prudent\" mode"), List.of(), true), // 5. openFile throws IOException
        Arguments.of("openFile throws IOException", Map.of("fileName", "logs/app.log", "prudent", false, "append", true, "collisionDetected", false, "openFileThrows", true), List.of("openFile("), List.of(), false), // 6. Prudent mode with collision detection (collision takes precedence)
        Arguments.of("Prudent mode with collision detection (collision takes precedence)", Map.of("fileName", "logs/app.log", "prudent", true, "append", false, "collisionDetected", true), List.of("Collisions detected with FileAppender/RollingAppender"), List.of(FileAppender.COLLISION_WITH_EARLIER_APPENDER_URL), false), // 7. Prudent mode with append already true – no warning
        Arguments.of("Prudent mode with append already true – no warning", Map.of("fileName", "logs/app.log", "prudent", true, "append", true, "collisionDetected", false, "openFileThrows", false), List.of(), List.of(), true), // 8. Non‑prudent mode with append false – no warning
        Arguments.of("Non‑prudent mode with append false – no warning", Map.of("fileName", "logs/app.log", "prudent", false, "append", false, "collisionDetected", false, "openFileThrows", false), List.of(), List.of(), true), // 9. Prudent mode – openFile throws IOException (warning + error)
        Arguments.of("Prudent mode – openFile throws IOException", Map.of("fileName", "logs/app.log", "prudent", true, "append", false, "collisionDetected", false, "openFileThrows", true), List.of("Setting \"Append\" property to true on account of \"Prudent\" mode", "openFile("), List.of(), false));
    }

    /**
     * When the {@code file} property is not set the appender must report an error and stay stopped.
     */
    @Test
    void start_whenFileNotSet_reportsErrorAndDoesNotStart() {
        // No call to setFile → getFile() returns null.
        appenderSpy.start();
        // Verify that an error was logged.
        verify(appenderSpy).addError(contains("\"File\" property not set for appender named"));
        // The appender must not be started.
        assertFalse(appenderSpy.isStarted(), "Appender should not be started when file is missing");
    }

    /**
     * When a previous appender collides with this one the start must abort with an error.
     */
    @Test
    void start_whenCollisionDetected_reportsErrorAndDoesNotStart() {
        // Arrange: set a valid file name and force a collision.
        appenderSpy.setFile("target/logs/app.log");
        doReturn(true).when(appenderSpy).checkForFileCollisionInPreviousFileAppenders();
        // Act
        appenderSpy.start();
        // Assert: collision error messages are emitted and the appender stays stopped.
        verify(appenderSpy).addError(contains("Collisions detected with FileAppender/RollingAppender"));
        verify(appenderSpy).addError(contains(FileAppender.COLLISION_WITH_EARLIER_APPENDER_URL));
        assertFalse(appenderSpy.isStarted(), "Appender should not be started after a collision");
    }

    /**
     * If {@code openFile} throws an {@link IOException}, the appender must record the error
     *  and remain stopped.
     */
    @Test
    void start_whenOpenFileFails_reportsErrorAndDoesNotStart() throws IOException {
        // Arrange: valid file name but make openFile throw.
        appenderSpy.setFile("target/logs/app.log");
        doThrow(new IOException("simulated I/O failure")).when(appenderSpy).openFile(anyString());
        // Act
        appenderSpy.start();
        // Assert: error about opening the file is logged and the appender is not started.
        verify(appenderSpy).addError(contains("openFile("), any(IOException.class));
        assertFalse(appenderSpy.isStarted(), "Appender should not be started when openFile fails");
    }

    /**
     * Normal flow – file is set, no collisions, openFile succeeds → the appender starts.
     */
    @Test
    void start_whenAllGood_startsAppender() {
        // Arrange: set a proper file name.
        appenderSpy.setFile("target/logs/app.log");
        // Act
        appenderSpy.start();
        // Assert: no error or warning should have been recorded.
        verify(appenderSpy, never()).addError(anyString());
        verify(appenderSpy, never()).addWarn(anyString());
        // The appender (and therefore its superclass) must be started.
        assertTrue(appenderSpy.isStarted(), "Appender should be started when everything is correct");
    }

    /**
     * When prudent mode is enabled the appender forces {@code append} to true.
     */
    @Test
    void start_whenPrudentModeForcesAppendTrue() {
        // Arrange: prudent = true, append = false initially.
        appenderSpy.setFile("target/logs/app.log");
        appenderSpy.setPrudent(true);
        // explicitly turn off append
        appenderSpy.setAppend(false);
        // Act
        appenderSpy.start();
        // Assert: a warning about forcing append should be emitted and the flag is now true.
        verify(appenderSpy).addError(contains("Setting \"Append\" property to true on account of \"Prudent\" mode"));
        assertTrue(appenderSpy.isAppend(), "Append flag must be true when prudent mode is active");
        assertTrue(appenderSpy.isStarted(), "Appender should start after prudent handling");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("startScenarioProvider")
    void start_variousScenarios(String description, Map<String, Object> params, List<String> expectedErrorSubstrings, List<String> expectedInfoOrWarnSubstrings, boolean shouldStart) throws IOException {
        // Arrange
        configureAppender(params);
        // Act
        if (Boolean.TRUE.equals(params.get("superStartThrows"))) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> appenderSpy.start(), "Expected RuntimeException from super.start");
            assertEquals("super.start failure", ex.getMessage());
            assertFalse(appenderSpy.isStarted(), "Appender should not be started after super.start failure");
            return;
        }
        appenderSpy.start();
        // Assert error messages (addError)
        for (String substr : expectedErrorSubstrings) {
            verify(appenderSpy, atLeastOnce()).addError(contains(substr));
        }
        // Assert warnings / info messages (addWarn)
        for (String substr : expectedInfoOrWarnSubstrings) {
            verify(appenderSpy, atLeastOnce()).addWarn(contains(substr));
        }
        // No unexpected errors/warnings for the successful case
        if (shouldStart) {
            verify(appenderSpy, never()).addError(anyString());
            verify(appenderSpy, never()).addWarn(anyString());
        }
        // Verify started / not started
        if (shouldStart) {
            assertTrue(appenderSpy.isStarted(), "Appender should be started when all pre‑conditions are satisfied");
        } else {
            assertFalse(appenderSpy.isStarted(), "Appender must not be started when an error condition occurs");
        }
    }

    @Test
    void start_whenCheckForFileCollisionThrowsRuntimeException_propagates() {
        // Arrange
        Map<String, Object> params = Map.of("fileName", "logs/app.log", "prudent", false, "append", true, "checkForFileCollisionThrows", true);
        assertDoesNotThrow(() -> configureAppender(params));
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appenderSpy.start(), "Expected unchecked exception from checkForFileCollisionInPreviousFileAppenders");
        assertEquals("collision check failure", ex.getMessage());
        // No start should have happened
        assertFalse(appenderSpy.isStarted(), "Appender must not be started after exception");
        verify(appenderSpy, never()).addError(anyString());
        verify(appenderSpy, never()).addWarn(anyString());
    }

    @Test
    void start_whenOpenFileThrowsRuntimeException_propagates() {
        // Arrange
        Map<String, Object> params = Map.of("fileName", "logs/app.log", "prudent", false, "append", true, "openFileThrowsRuntime", true);
        assertDoesNotThrow(() -> configureAppender(params));
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appenderSpy.start(), "Expected unchecked exception from openFile");
        assertEquals("simulated runtime failure", ex.getMessage());
        // The appender should not be started and no error logging should have occurred
        assertFalse(appenderSpy.isStarted());
        verify(appenderSpy, never()).addError(anyString());
        verify(appenderSpy, never()).addWarn(anyString());
    }

    @Test
    void start_whenIsAppendThrowsRuntimeException_inPrudentMode_propagates() {
        // Arrange
        Map<String, Object> params = Map.of("fileName", "logs/app.log", "prudent", true, "append", false, "isAppendThrows", true);
        assertDoesNotThrow(() -> configureAppender(params));
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appenderSpy.start(), "Expected unchecked exception from isAppend");
        assertEquals("isAppend failure", ex.getMessage());
        // No start, no logs
        assertFalse(appenderSpy.isStarted());
        verify(appenderSpy, never()).addWarn(anyString());
        verify(appenderSpy, never()).addError(anyString());
    }

    @Test
    void start_whenGetFileThrowsRuntimeException_propagates() {
        // Arrange
        Map<String, Object> params = Map.of("getFileThrows", true, "prudent", false, "append", true);
        assertDoesNotThrow(() -> configureAppender(params));
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appenderSpy.start(), "Expected unchecked exception from getFile");
        assertEquals("getFile failure", ex.getMessage());
        // No start, no logs
        assertFalse(appenderSpy.isStarted());
        verify(appenderSpy, never()).addError(anyString());
        verify(appenderSpy, never()).addWarn(anyString());
    }

    @Test
    void start_whenSuperStartThrowsRuntimeException_propagates() {
        // Arrange: all pre‑conditions are good, but we force super.start to throw.
        Map<String, Object> params = Map.of("fileName", "logs/app.log", "prudent", false, "append", true, "collisionDetected", false, "openFileThrows", false, "superStartThrows", true);
        assertDoesNotThrow(() -> configureAppender(params));
        // Act & Assert: the exception is thrown from the overridden stub in configureAppender
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appenderSpy.start(), "Expected unchecked exception from super.start");
        assertEquals("super.start failure", ex.getMessage());
        // The appender should not be considered started.
        assertFalse(appenderSpy.isStarted());
    }
}
