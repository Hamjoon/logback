package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_getFileNamePattern_Test {

    /**
     * Instance under test – a partial mock that calls real methods.
     */
    private RollingPolicyBase rollingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a partial mock that invokes the real methods of RollingPolicyBase.
        // All other (abstract) methods will return default values or do nothing.
        rollingPolicy = mock(RollingPolicyBase.class, CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the mock reference – helps the garbage collector.
        rollingPolicy = null;
    }

    private static Stream<Arguments> providePatterns() {
        return Stream.of(// Empty pattern – allowed and should be returned unchanged
        Arguments.of(""), // Pattern with a compression suffix – getter must not strip it
        Arguments.of("archive-%d{yyyy-MM-dd}.log.gz"), // A regular pattern without compression
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log"));
    }

    @Test
    @DisplayName("getFileNamePattern() returns null when no pattern has been set")
    void returnsNullWhenPatternNotSet() {
        // Given – a freshly created RollingPolicyBase mock (no pattern set)
        // When
        String result = rollingPolicy.getFileNamePattern();
        // Then
        assertNull(result, "Expected fileNamePatternStr to be null before any pattern is set");
    }

    @Test
    @DisplayName("getFileNamePattern() returns the pattern that was set via setFileNamePattern")
    void returnsPatternSetViaSetter() {
        // Given
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log";
        // When
        rollingPolicy.setFileNamePattern(expectedPattern);
        String actualPattern = rollingPolicy.getFileNamePattern();
        // Then
        assertEquals(expectedPattern, actualPattern, "getFileNamePattern() should return the exact string supplied to setFileNamePattern()");
    }

    /**
     * Parameterized test that verifies the getter returns exactly the value
     * supplied to the setter for a variety of legitimate patterns, including
     * empty strings and patterns that already contain a compression suffix.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("providePatterns")
    @DisplayName("getFileNamePattern() returns the exact string set via setFileNamePattern")
    void getFileNamePattern_returnsExactString(String pattern) {
        // When
        rollingPolicy.setFileNamePattern(pattern);
        String result = rollingPolicy.getFileNamePattern();
        // Then
        assertEquals(pattern, result, "The getter must return the same string that was passed to the setter");
    }

    @Test
    @DisplayName("Calling start() after setFileNamePattern does not modify the stored pattern")
    void startDoesNotAlterPattern() {
        // Given
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        rollingPolicy.setFileNamePattern(pattern);
        // When
        // start() is a mock – does nothing
        rollingPolicy.start();
        String afterStart = rollingPolicy.getFileNamePattern();
        // Then
        assertEquals(pattern, afterStart, "start() must not change the value returned by getFileNamePattern()");
    }

    @Test
    @DisplayName("Repeated calls to getFileNamePattern() are idempotent")
    void repeatedCallsAreIdempotent() {
        // Given
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        rollingPolicy.setFileNamePattern(pattern);
        // When
        String firstCall = rollingPolicy.getFileNamePattern();
        String secondCall = rollingPolicy.getFileNamePattern();
        String thirdCall = rollingPolicy.getFileNamePattern();
        // Then
        assertAll(() -> assertEquals(pattern, firstCall, "First call should return the set pattern"), () -> assertEquals(pattern, secondCall, "Second call should return the same pattern"), () -> assertEquals(pattern, thirdCall, "Third call should also return the same pattern"));
    }
}
