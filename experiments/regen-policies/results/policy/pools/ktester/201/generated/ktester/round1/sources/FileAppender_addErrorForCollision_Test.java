package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileAppender_addErrorForCollision_Test {

    // The spy that will let us verify the protected addError(...) call
    private FileAppender<Object> appenderSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real FileAppender instance and wrap it with a Mockito spy.
        // The generic type is irrelevant for the behaviour we are testing.
        FileAppender<Object> realAppender = new FileAppender<>();
        appenderSpy = spy(realAppender);
        // Stub the protected addError method so that the real implementation
        // (which would try to log to the StatusManager) does not interfere with the test.
        doNothing().when(appenderSpy).addError(anyString());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test to avoid cross‑test interference.
        reset(appenderSpy);
    }

    /**
     * Supplies test arguments for {@link #addErrorForCollision_ShouldCreateCorrectErrorMessage}.
     *
     * @return a stream of arguments: optionName, optionValue, appenderName, expectedMessage
     */
    private static Stream<Arguments> provideCollisionErrorCases() {
        return Stream.of(// Typical non‑null case
        Arguments.of("file", "/tmp/log.txt", "FA1", "'file' option has the same value \"/tmp/log.txt\" as that given for appender [FA1] defined earlier."), // All arguments are null – the string "null" should appear in the message
        Arguments.of(null, null, null, "'null' option has the same value \"null\" as that given for appender [null] defined earlier."));
    }

    @Test
    void addErrorForCollision_ShouldCreateCorrectErrorMessage() {
        // GIVEN
        String optionName = "File";
        String optionValue = "/tmp/log.txt";
        String appenderName = "myAppender";
        String expectedMessage = "'" + optionName + "' option has the same value \"" + optionValue + "\" as that given for appender [" + appenderName + "] defined earlier.";
        // WHEN
        appenderSpy.addErrorForCollision(optionName, optionValue, appenderName);
        // THEN
        // Verify that the protected addError method was invoked with the exact message.
        verify(appenderSpy, times(1)).addError(expectedMessage);
    }
}