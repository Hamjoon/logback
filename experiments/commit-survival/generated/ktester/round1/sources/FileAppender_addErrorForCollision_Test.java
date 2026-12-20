package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileAppender_addErrorForCollision_Test {

    private TestableFileAppender<Object> appender;

    /**
     * Simple concrete subclass that makes the protected method callable
     *  and captures the error message passed to {@code addError}.
     */
    private static class TestableFileAppender<E> extends FileAppender<E> {

        private String capturedErrorMessage;

        @Override
        public void addError(String msg) {
            // changed visibility to public
            // capture instead of delegating to the real implementation
            this.capturedErrorMessage = msg;
            // still call super so that any internal bookkeeping (if any) is performed
            super.addError(msg);
        }

        /**
         * Expose the protected {@code addErrorForCollision} for testing.
         */
        void invokeAddErrorForCollision(String optionName, String optionValue, String appenderName) {
            addErrorForCollision(optionName, optionValue, appenderName);
        }

        String getCapturedErrorMessage() {
            return capturedErrorMessage;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestableFileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify to help GC and to ensure no accidental reuse.
        appender = null;
    }

    /**
     * Supplies all test cases defined in the specification.
     */
    private static Stream<Arguments> provideCollisionErrorCases() {
        // Very long strings used in a few test cases
        // 200 'A's
        String longOptionName = "A".repeat(200);
        // 500 'B's
        String longAppenderName = "B".repeat(500);
        String quotedOptionName = "\"Quoted\"";
        return Stream.of(// 1. Standard case
        arguments("File", "/var/log/app.log", "FILE1", "'" + "File" + "' option has the same value \"" + "/var/log/app.log" + "\" as that given for appender [" + "FILE1" + "] defined earlier."), // 2. Empty optionName
        arguments("", "/tmp/log.txt", "FILE2", "'" + "" + "' option has the same value \"" + "/tmp/log.txt" + "\" as that given for appender [" + "FILE2" + "] defined earlier."), // 3. Empty optionValue
        arguments("Path", "", "FILE3", "'" + "Path" + "' option has the same value \"" + "" + "\" as that given for appender [" + "FILE3" + "] defined earlier."), // 4. Null optionName
        arguments(null, "log.txt", "FILE4", "'" + null + "' option has the same value \"" + "log.txt" + "\" as that given for appender [" + "FILE4" + "] defined earlier."), // 5. Null optionValue
        arguments("File", null, "FILE5", "'" + "File" + "' option has the same value \"" + null + "\" as that given for appender [" + "FILE5" + "] defined earlier."), // 6. Value containing quotes and backslashes
        arguments("File", "/path/with/\"quotes\"/and\\backslashes", "FILE6", "'" + "File" + "' option has the same value \"" + "/path/with/\"quotes\"/and\\backslashes" + "\" as that given for appender [" + "FILE6" + "] defined earlier."), // 7. Very long optionValue
        arguments("File", "aVeryLongString.........................................................end", "FILE7", "'" + "File" + "' option has the same value \"" + "aVeryLongString.........................................................end" + "\" as that given for appender [" + "FILE7" + "] defined earlier."), // 8. Null appenderName
        arguments("File", "/var/log/app.log", null, "'" + "File" + "' option has the same value \"" + "/var/log/app.log" + "\" as that given for appender [" + null + "] defined earlier."), // 9. All three arguments null
        arguments(null, null, null, "'" + null + "' option has the same value \"" + null + "\" as that given for appender [" + null + "] defined earlier."), // 10. Control characters in optionName
        arguments("Opt\nName\t", "/tmp/file.log", "APP", "'" + "Opt\nName\t" + "' option has the same value \"" + "/tmp/file.log" + "\" as that given for appender [" + "APP" + "] defined earlier."), // 11. Unicode characters in optionValue
        arguments("File", "路径/日志.log", "APP", "'" + "File" + "' option has the same value \"" + "路径/日志.log" + "\" as that given for appender [" + "APP" + "] defined earlier."), // 12. Empty appenderName
        arguments("File", "/tmp/file.log", "", "'" + "File" + "' option has the same value \"" + "/tmp/file.log" + "\" as that given for appender [" + "" + "] defined earlier."), // 13. OptionName containing double‑quotes
        arguments(quotedOptionName, "value", "APP", "'" + quotedOptionName + "' option has the same value \"" + "value" + "\" as that given for appender [" + "APP" + "] defined earlier."), // 14. Very long optionName (200+ characters)
        arguments(longOptionName, "/tmp/file.log", "APP", "'" + longOptionName + "' option has the same value \"" + "/tmp/file.log" + "\" as that given for appender [" + "APP" + "] defined earlier."), // 15. Very long appenderName (500+ characters)
        arguments("File", "/tmp/file.log", longAppenderName, "'" + "File" + "' option has the same value \"" + "/tmp/file.log" + "\" as that given for appender [" + longAppenderName + "] defined earlier."));
    }

    @Test
    void addErrorForCollision_generatesCorrectMessage() {
        // GIVEN
        String optionName = "File";
        String optionValue = "/var/log/app.log";
        String appenderName = "FILE_APPENDER";
        // WHEN
        appender.invokeAddErrorForCollision(optionName, optionValue, appenderName);
        // THEN
        String expected = "'" + optionName + "' option has the same value \"" + optionValue + "\" as that given for appender [" + appenderName + "] defined earlier.";
        assertEquals(expected, appender.getCapturedErrorMessage(), "The error message generated by addErrorForCollision is not as expected.");
    }

    @Test
    void addErrorForCollision_handlesSpecialCharacters() {
        // GIVEN
        String optionName = "FileNamePattern";
        String optionValue = "logs-%d{yyyy-MM-dd}.%i.log.gz";
        String appenderName = "ROLLING_FILE_APPENDER";
        // WHEN
        appender.invokeAddErrorForCollision(optionName, optionValue, appenderName);
        // THEN
        String expected = "'" + optionName + "' option has the same value \"" + optionValue + "\" as that given for appender [" + appenderName + "] defined earlier.";
        assertEquals(expected, appender.getCapturedErrorMessage(), "The error message should correctly include special characters and formatting.");
    }

    /**
     * Parameterised test that exercises the method with a comprehensive set of
     * inputs (nulls, empty strings, control characters, Unicode, long strings,
     * etc.).
     */
    @ParameterizedTest(name = "[{index}] optionName=''{0}'' value=''{1}'' appender=''{2}''")
    @MethodSource("provideCollisionErrorCases")
    void addErrorForCollision_parameterised(String optionName, String optionValue, String appenderName, String expectedMessage) {
        // WHEN
        appender.invokeAddErrorForCollision(optionName, optionValue, appenderName);
        // THEN
        assertEquals(expectedMessage, appender.getCapturedErrorMessage(), "Formatted error message does not match the expected value.");
    }
}
