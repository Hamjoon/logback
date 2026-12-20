package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class FileAppender_getFile_Test {

    // Using Object as the generic type is sufficient for the test
    private FileAppender<Object> fileAppender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        fileAppender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() was called
        if (fileAppender != null) {
            fileAppender.stop();
        }
    }

    /**
     * Supplies arguments for {@link #getFile_ParameterizedScenarios(String, String, boolean, String)}.
     *
     * @return a stream of arguments representing each test case.
     */
    private static Stream<Arguments> provideGetFileScenarios() {
        // description,   fileToSet,          callStart, expectedResult
        return Stream.of(arguments("Empty string file name should be returned as‑is", "", false, ""), arguments("Setting file name to null should make getFile() return null", null, false, null), arguments("File name remains unchanged after start()", "/tmp/test.log", true, "/tmp/test.log"));
    }

    @Test
    @DisplayName("getFile() returns null when no file name has been set")
    void getFile_ReturnsNull_ByDefault() {
        // When
        String result = fileAppender.getFile();
        // Then
        assertNull(result, "Expected getFile() to return null when no file name is configured");
    }

    @Test
    @DisplayName("getFile() returns the value previously set via setFile(String)")
    void getFile_ReturnsValue_AfterSetFile() {
        // Given
        String expectedFileName = "logs/application.log";
        fileAppender.setFile(expectedFileName);
        // When
        String actualFileName = fileAppender.getFile();
        // Then
        assertEquals(expectedFileName, actualFileName, "getFile() should return the file name that was set via setFile(String)");
    }

    /**
     * Parameterized test that covers the remaining scenarios described in the JSON test cases:
     *
     * <ul>
     *   <li>empty string as file name</li>
     *   <li>null as file name (after calling setFile(null))</li>
     *   <li>value remains unchanged after start()</li>
     * </ul>
     *
     * @param description   human‑readable description for the test case
     * @param fileToSet      argument passed to {@code setFile(...)} (may be {@code null})
     * @param callStart      whether {@code start()} should be invoked after setting the file
     * @param expectedResult the value we expect {@code getFile()} to return
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideGetFileScenarios")
    @DisplayName("Parameterized getFile() scenarios")
    void getFile_ParameterizedScenarios(String description, String fileToSet, boolean callStart, String expectedResult) throws Exception {
        // -------------------------------------------------
        // Arrange – we need a spy so that start() does not perform real I/O.
        // -------------------------------------------------
        FileAppender<Object> realAppender = new FileAppender<>();
        FileAppender<Object> spyAppender = Mockito.spy(realAppender);
        // Stub out the potentially dangerous openFile(...) call.
        Mockito.doNothing().when(spyAppender).openFile(Mockito.anyString());
        // Attach a mock Context so that start() (which checks for file collisions)
        // does not hit a null pointer.
        Context mockContext = Mockito.mock(Context.class);
        // Any call to getObject(...) should simply return null – this mimics a clean
        // context without previously registered appenders.
        Mockito.when(mockContext.getObject(Mockito.anyString())).thenReturn(null);
        spyAppender.setContext(mockContext);
        // Apply the file name (may be null or empty)
        spyAppender.setFile(fileToSet);
        // Optionally invoke start() – this will call the stubbed openFile()
        if (callStart) {
            spyAppender.start();
        }
        // -------------------------------------------------
        // Act
        // -------------------------------------------------
        String actual = spyAppender.getFile();
        // -------------------------------------------------
        // Assert
        // -------------------------------------------------
        assertEquals(expectedResult, actual, () -> "After setFile(" + (fileToSet == null ? "null" : "\"" + fileToSet + "\"") + ")" + (callStart ? " and start()" : "") + " expected getFile() to return " + (expectedResult == null ? "null" : "\"" + expectedResult + "\""));
    }
}
