package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;

class SMTPAppenderBase_setPassword_Test {

    private SMTPAppenderBase<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete instance of the abstract class.
        appender = new SMTPAppenderBase<Object>() {

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                return false;
            }

            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
                // No‑op for testing the setter
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
                // Not required for this test
                return null;
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String subjectStr) {
                // Not required for this test
                return null;
            }

            @Override
            protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
                // No‑op for testing the setter
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance after each test
        appender = null;
    }

    /**
     * Supplies password values together with an assertion lambda that checks the
     * expected outcome. Using a lambda keeps the test method generic while still
     * allowing each case to express its own verification logic (e.g. length check).
     */
    private static Stream<Arguments> providePasswordValues() {
        return Stream.of(// Typical non‑empty password
        Arguments.of("mySecretPass123", (java.util.function.Consumer<String>) actual -> assertEquals("mySecretPass123", actual, "Typical password should be stored unchanged")), // Empty string
        Arguments.of("", (java.util.function.Consumer<String>) actual -> assertEquals("", actual, "Empty password should be stored as empty string")), // Whitespace only
        Arguments.of("   ", (java.util.function.Consumer<String>) actual -> assertEquals("   ", actual, "Whitespace‑only password should be stored unchanged")), // Wide range of special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;:',.<>/?`~", (java.util.function.Consumer<String>) actual -> assertEquals("!@#$%^&*()_+-=[]{}|;:',.<>/?`~", actual, "Special‑character password should be stored unchanged")), // Unicode characters including emoji
        Arguments.of("パスワード🔐", (java.util.function.Consumer<String>) actual -> assertEquals("パスワード🔐", actual, "Unicode password should be stored unchanged")), // Extremely long password (10,000 'a' characters)
        Arguments.of(generateLongString(10_000), (java.util.function.Consumer<String>) actual -> {
            assertNotNull(actual, "Long password should not be null");
            assertEquals(10_000, actual.length(), "Long password should have length 10,000");
            assertTrue(actual.chars().allMatch(ch -> ch == 'a'), "Long password should consist solely of 'a' characters");
        }));
    }

    /**
     * Helper to generate a repeated‑character string of the requested length.
     */
    private static String generateLongString(int length) {
        return "a".repeat(length);
    }

    @Test
    void setPassword_shouldStoreProvidedValue() {
        // Given
        String expectedPassword = "s3cr3tP@ss";
        // When
        appender.setPassword(expectedPassword);
        // Then
        assertEquals(expectedPassword, appender.getPassword(), "The password set via setPassword should be returned by getPassword");
    }

    @Test
    void setPassword_withNull_shouldStoreNull() {
        // When
        appender.setPassword(null);
        // Then
        assertNull(appender.getPassword(), "Setting a null password should result in getPassword returning null");
    }

    /* --------------------------------------------------------------
     * Parameterized tests covering the bulk of the JSON cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => password={0}")
    @MethodSource("providePasswordValues")
    void setPassword_variousInputs(String passwordInput, java.util.function.Consumer<String> assertion) {
        // When
        appender.setPassword(passwordInput);
        // Then
        assertion.accept(appender.getPassword());
    }

    /* --------------------------------------------------------------
     * Tests that involve multiple calls to setPassword
     * -------------------------------------------------------------- */
    @Test
    void setPassword_multipleCalls_overwritesPreviousValue() {
        // First call
        appender.setPassword("firstPass");
        assertEquals("firstPass", appender.getPassword(), "After first setPassword, getPassword should return the first value");
        // Second call with a different value
        appender.setPassword("secondPass");
        assertEquals("secondPass", appender.getPassword(), "After second setPassword, getPassword should return the second value");
    }

    @Test
    void setPassword_multipleCalls_sameValue_noChange() {
        // First call
        appender.setPassword("repeatPass");
        assertEquals("repeatPass", appender.getPassword(), "After first setPassword, getPassword should return the value");
        // Second call with the same value
        appender.setPassword("repeatPass");
        assertEquals("repeatPass", appender.getPassword(), "After second setPassword with the same value, getPassword should still return that value");
    }
}