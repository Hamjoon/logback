package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileAppender_addErrorForCollision_Test {

    /**
     * Spy of the concrete subclass – allows verification of the {@code addError} call.
     */
    private TestFileAppender appenderSpy;

    /**
     * A concrete subclass that makes the protected {@code addErrorForCollision}
     * method visible for testing.
     */
    static class TestFileAppender extends FileAppender<Object> {

        /**
         * expose the protected method
         */
        void invokeAddErrorForCollision(String optionName, String optionValue, String appenderName) {
            super.addErrorForCollision(optionName, optionValue, appenderName);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        TestFileAppender realAppender = new TestFileAppender();
        // Create a Mockito spy so we can verify the protected addError(String) call.
        appenderSpy = spy(realAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interference between tests.
        appenderSpy = null;
    }

    /**
     * Supplies the arguments for {@link #addErrorForCollision_variousScenarios}.
     */
    private static Stream<Arguments> provideAddErrorForCollisionCases() {
        // a long string (200+ characters) for the large‑input test case
        String longValue = "a".repeat(200);
        return Stream.of(// ----- normal behavior -------------------------------------------------
        Arguments.of("file", "/tmp/log.txt", "FILE", "'file' option has the same value \"/tmp/log.txt\" as that given for appender [FILE] defined earlier."), Arguments.of("path", "C:\\\\logs\\\\app.log", "APPENDER#1", "'path' option has the same value \"C:\\\\logs\\\\app.log\" as that given for appender [APPENDER#1] defined earlier."), // ----- null handling ----------------------------------------------------
        Arguments.of(null, null, null, "'null' option has the same value \"null\" as that given for appender [null] defined earlier."), // ----- empty strings ----------------------------------------------------
        Arguments.of("", "", "", "'' option has the same value \"\" as that given for appender [] defined earlier."), // ----- whitespace -------------------------------------------------------
        Arguments.of(" ", " ", " ", "' ' option has the same value \" \" as that given for appender [ ] defined earlier."), // ----- special characters ------------------------------------------------
        // embedded double‑quote in the option value
        Arguments.of("file", "my\"log.txt", "APP", "'file' option has the same value \"my\\\"log.txt\" as that given for appender [APP] defined earlier."), // single quote inside the option name
        Arguments.of("file'name", "/var/log/app.log", "APP", "'file'name' option has the same value \"/var/log/app.log\" as that given for appender [APP] defined earlier."), // backslashes (already covered above but kept for completeness)
        Arguments.of("path", "C:\\\\logs\\\\app.log", "APPENDER#1", "'path' option has the same value \"C:\\\\logs\\\\app.log\" as that given for appender [APPENDER#1] defined earlier."), // Unicode characters
        Arguments.of("unicode", "日志文件.log", "ユニコード", "'unicode' option has the same value \"日志文件.log\" as that given for appender [ユニコード] defined earlier."), // ----- large input -------------------------------------------------------
        Arguments.of("a", longValue, "b", "'a' option has the same value \"" + longValue + "\" as that given for appender [b] defined earlier."));
    }

    @Test
    void addErrorForCollision_generatesCorrectErrorMessage() {
        // GIVEN
        String optionName = "File";
        String optionValue = "/var/log/app.log";
        String appenderName = "FILE_APPENDER";
        String expectedMessage = "'" + optionName + "' option has the same value \"" + optionValue + "\" as that given for appender [" + appenderName + "] defined earlier.";
        // WHEN
        appenderSpy.invokeAddErrorForCollision(optionName, optionValue, appenderName);
        // THEN
        // Verify that the protected addError(String) method was called exactly once
        // with the expected concatenated message.
        verify(appenderSpy, times(1)).addError(expectedMessage);
    }

    @Test
    void addErrorForCollision_handlesEmptyStrings() {
        // GIVEN
        String optionName = "";
        String optionValue = "";
        String appenderName = "";
        String expectedMessage = "'" + optionName + "' option has the same value \"" + optionValue + "\" as that given for appender [" + appenderName + "] defined earlier.";
        // WHEN
        appenderSpy.invokeAddErrorForCollision(optionName, optionValue, appenderName);
        // THEN
        verify(appenderSpy, times(1)).addError(expectedMessage);
    }

    /**
     * Parameterized test that covers all scenarios described in the JSON test
     * specification: normal values, {@code null}, empty/whitespace strings,
     * special characters, Unicode, and a very long option value.
     */
    @ParameterizedTest(name = "{index}: optionName=''{0}'', optionValue=''{1}'', appenderName=''{2}''")
    @MethodSource("provideAddErrorForCollisionCases")
    void addErrorForCollision_variousScenarios(String optionName, String optionValue, String appenderName, String expectedMessage) {
        // WHEN
        appenderSpy.invokeAddErrorForCollision(optionName, optionValue, appenderName);
        // THEN
        verify(appenderSpy, times(1)).addError(expectedMessage);
    }
}
