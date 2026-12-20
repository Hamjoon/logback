package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_getFileNamePattern_Test {

    private TestRollingPolicy policy;

    /**
     * Minimal concrete implementation of the abstract class under test.
     * Only the methods required by {@link RollingPolicyBase} are overridden.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // -----------------------------------------------------------------
        // RollingPolicy abstract method that must be provided.
        // -----------------------------------------------------------------
        @Override
        public void rollover() {
            // no‑op for this test
        }

        // -----------------------------------------------------------------
        // RollingPolicy abstract methods that are not needed for the tests.
        // They are implemented as simple stubs returning null.
        // -----------------------------------------------------------------
        @Override
        public String getActiveFileName() {
            return null;
        }

//         @Override
//         public String getCurrentFileName() {
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new TestRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly necessary but clarifies intent.
        policy = null;
    }

    private static Stream<Arguments> simplePatternProvider() {
        return Stream.of(// normal pattern
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log"), // empty string (allowed)
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // special characters and compression suffix
        Arguments.of("logs/backup-2023_01_01.log.gz"), // Unicode characters (Chinese + emoji)
        Arguments.of("日志/应用-📅-%d{yyyyMMdd}.log"), // escaped percent sign
        Arguments.of("logs/escaped-\\%d{yyyy-MM-dd}.log"));
    }

    @Test
    void getFileNamePattern_ReturnsNull_WhenNotSet() {
        // Given: a freshly created RollingPolicyBase (no pattern set)
        // When
        String result = policy.getFileNamePattern();
        // Then
        assertNull(result, "Expected fileNamePatternStr to be null before any pattern is set");
    }

    @Test
    void getFileNamePattern_ReturnsSameString_AsSetBySetFileNamePattern() {
        // Given
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(expectedPattern);
        // When
        String actualPattern = policy.getFileNamePattern();
        // Then
        assertEquals(expectedPattern, actualPattern, "getFileNamePattern() should return the exact string supplied to setFileNamePattern()");
    }

    @Test
    void getFileNamePattern_ReturnsNull_WhenSetFileNamePatternIsCalledWithNull() {
        // Given
        policy.setFileNamePattern(null);
        // When
        String result = policy.getFileNamePattern();
        // Then
        assertNull(result, "Setting a null pattern should result in getFileNamePattern() returning null");
    }

    @ParameterizedTest(name = "[{index}] set pattern \"{0}\" → expect \"{0}\"")
    @MethodSource("simplePatternProvider")
    void getFileNamePattern_ReturnsExactString_WhenSet(String pattern) {
        // Given
        policy.setFileNamePattern(pattern);
        // When
        String actual = policy.getFileNamePattern();
        // Then
        assertEquals(pattern, actual, "Getter should return the exact string supplied to setFileNamePattern()");
    }

    @Test
    void getFileNamePattern_ReturnsNull_AfterSettingNull() {
        // Given: a non‑null pattern first to ensure the field is changed
        policy.setFileNamePattern("some/pattern.log");
        // When: reset to null
        policy.setFileNamePattern(null);
        // Then
        assertNull(policy.getFileNamePattern(), "Setting a null pattern should result in getFileNamePattern() returning null");
    }

    @Test
    void getFileNamePattern_OverwritesPreviousValue() {
        // Given: first pattern
        policy.setFileNamePattern("logs/first-%d{HH}.log");
        // And: second pattern
        policy.setFileNamePattern("logs/second-%d{mm}.log");
        // When
        String result = policy.getFileNamePattern();
        // Then
        assertEquals("logs/second-%d{mm}.log", result, "The getter should return the most recent pattern, not the first one");
    }

    @Test
    void getFileNamePattern_HandlesVeryLongString() {
        // Build a 10 000‑character pattern (all 'a')
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longPattern = sb.toString();
        // When
        policy.setFileNamePattern(longPattern);
        String result = policy.getFileNamePattern();
        // Then
        assertEquals(10_000, result.length(), "The length of the returned pattern should match the length set");
        assertEquals(longPattern, result, "The getter should return the exact long pattern without truncation");
    }
}