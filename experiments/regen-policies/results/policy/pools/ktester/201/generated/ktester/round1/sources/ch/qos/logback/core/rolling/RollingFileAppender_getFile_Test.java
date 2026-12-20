package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_getFile_Test {

    /**
     * Instance under test.
     */
    private RollingFileAppender<Object> appender;

    /**
     * Mocked RollingPolicy that will be injected into the appender.
     */
    @Mock
    private RollingPolicy rollingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and inject the mocked RollingPolicy.
        appender = new RollingFileAppender<>();
        appender.setRollingPolicy(rollingPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    /**
     * Provides a stream of test data where the rolling policy returns a regular
     * {@code String} (including empty and {@code null}).
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideFileNames() {
        return Stream.of(// Standard behaviour
        arguments("application.log", "RollingPolicy returns a typical file name."), arguments("", "RollingPolicy returns an empty string."), arguments(null, "RollingPolicy returns null."), // Special file name scenarios
        arguments("logs/2023/12/15/app.log.gz", "Complex path with directories and compression suffix."), arguments("a_very_long_file_name_...........................................................................................................log", "Unusually long file name (>200 characters)."), // Unicode / Internationalisation
        arguments("日志/应用.log", "Unicode characters in the file name."), // Whitespace handling
        arguments("  leading_and_trailing_spaces.log  ", "Leading and trailing whitespace."), // Special characters
        arguments("weird!@#$%^&*()_+=-[]{};'.log", "File name containing a variety of special characters."), // Windows style path
        arguments("C:\\logs\\app.log", "Windows style absolute path with backslashes."), // Relative path with parent directories
        arguments("../logs/app.log", "Relative path that navigates up one directory."), // Directory path (no file name)
        arguments("/var/logs/", "Path ending with a directory separator."));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> providePolicyExceptions() {
        return Stream.of(arguments(new IllegalStateException("illegal state"), IllegalStateException.class, "RollingPolicy throws IllegalStateException"), arguments(new RuntimeException("unexpected"), RuntimeException.class, "RollingPolicy throws generic RuntimeException"), arguments(new NullPointerException("policy NPE"), NullPointerException.class, "RollingPolicy throws NullPointerException"));
    }

    @Test
    @DisplayName("getFile() should return the active file name supplied by RollingPolicy")
    void testGetFileDelegatesToRollingPolicy() {
        // GIVEN
        String expectedFileName = "application-2023-09-01.log";
        when(rollingPolicy.getActiveFileName()).thenReturn(expectedFileName);
        // WHEN
        String actualFileName = appender.getFile();
        // THEN
        assertEquals(expectedFileName, actualFileName, "RollingFileAppender#getFile() must return the value from RollingPolicy#getActiveFileName()");
        verify(rollingPolicy, times(1)).getActiveFileName();
    }

    @Test
    @DisplayName("getFile() should return null when RollingPolicy returns null")
    void testGetFileReturnsNullWhenPolicyReturnsNull() {
        // GIVEN
        when(rollingPolicy.getActiveFileName()).thenReturn(null);
        // WHEN
        String actualFileName = appender.getFile();
        // THEN
        assertNull(actualFileName, "RollingFileAppender#getFile() should propagate a null value from RollingPolicy#getActiveFileName()");
        verify(rollingPolicy, times(1)).getActiveFileName();
    }

    @Test
    @DisplayName("getFile() throws NullPointerException if RollingPolicy is not set")
    void testGetFileThrowsWhenRollingPolicyIsNull() {
        // GIVEN
        RollingFileAppender<Object> appenderWithoutPolicy = new RollingFileAppender<>();
        // WHEN / THEN
        assertThrows(NullPointerException.class, appenderWithoutPolicy::getFile, "Calling getFile() without a RollingPolicy should result in NPE (as per current implementation)");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideFileNames")
    @DisplayName("getFile() forwards the exact string returned by RollingPolicy")
    void testGetFileForVariousFileNames(String returnedFileName, String description) {
        // GIVEN
        when(rollingPolicy.getActiveFileName()).thenReturn(returnedFileName);
        // WHEN
        String actual = appender.getFile();
        // THEN
        assertEquals(returnedFileName, actual, () -> "Expected getFile() to return the exact string supplied by RollingPolicy: " + description);
        verify(rollingPolicy, times(1)).getActiveFileName();
    }

    @Test
    @DisplayName("Dynamic change of RollingPolicy is reflected by subsequent getFile() calls")
    void testDynamicPolicyChange() {
        // First policy returns "first.log"
        RollingPolicy firstPolicy = mock(RollingPolicy.class);
        when(firstPolicy.getActiveFileName()).thenReturn("first.log");
        appender.setRollingPolicy(firstPolicy);
        assertEquals("first.log", appender.getFile(), "Initial call should reflect the first policy's file name.");
        // Replace with a second policy returning "second.log"
        RollingPolicy secondPolicy = mock(RollingPolicy.class);
        when(secondPolicy.getActiveFileName()).thenReturn("second.log");
        appender.setRollingPolicy(secondPolicy);
        assertEquals("second.log", appender.getFile(), "After policy replacement, getFile() must return the new policy's file name.");
        // Verify interactions
        verify(firstPolicy, times(1)).getActiveFileName();
        verify(secondPolicy, times(1)).getActiveFileName();
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("providePolicyExceptions")
    @DisplayName("getFile() propagates unchecked exceptions thrown by RollingPolicy")
    void testExceptionPropagation(Exception toThrow, Class<? extends Exception> expectedType, String description) {
        // GIVEN
        when(rollingPolicy.getActiveFileName()).thenThrow(toThrow);
        // WHEN / THEN
        Exception ex = assertThrows(expectedType, appender::getFile, () -> "Expected getFile() to propagate the exception: " + description);
        assertSame(toThrow, ex, "The propagated exception instance should be the same as the one thrown by the policy.");
        verify(rollingPolicy, times(1)).getActiveFileName();
    }
}
