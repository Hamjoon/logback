package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

class InsertFromJNDIModel_getEnvEntryName_Test {

    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the garbage collector in long test suites.
        model = null;
    }

    /**
     * Supplies all test scenarios for {@link #testGetEnvEntryNameParameterized}.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>description – human‑readable text</li>
     *   <li>inputs – list of values to feed to {@code setEnvEntryName}</li>
     *   <li>expected – the value that {@code getEnvEntryName()} should return</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideGetEnvEntryNameCases() {
        return Stream.of(// Default state – never set
        Arguments.of("When a new InsertFromJNDIModel instance is created and envEntryName has never been set, getEnvEntryName() should return null", List.of(), null), // Single set
        Arguments.of("After calling setEnvEntryName(\"java:comp/env/jdbc/MyDB\"), getEnvEntryName() must return the exact string that was set", List.of("java:comp/env/jdbc/MyDB"), "java:comp/env/jdbc/MyDB"), // Empty string
        Arguments.of("Setting envEntryName to an empty string via setEnvEntryName(\"\") should be reflected by getEnvEntryName(), returning an empty string", List.of(""), ""), // Explicit null
        Arguments.of("Explicitly setting envEntryName to null via setEnvEntryName(null) should cause getEnvEntryName() to return null", List.of((String) null), null), // Set twice – last wins
        Arguments.of("When envEntryName is set twice (first to \"first\" then to \"second\"), getEnvEntryName() must return the most recent value (\"second\")", List.of("first", "second"), "second"), // Whitespace preserved
        Arguments.of("Setting envEntryName to a string that contains leading and trailing whitespace should be returned unchanged by getEnvEntryName()", List.of("  myEnv  "), "  myEnv  "), // Unicode characters
        Arguments.of("Setting envEntryName to a Unicode string verifies that the getter correctly handles non‑ASCII characters", List.of("环境入口"), "环境入口"));
    }

    @Test
    @DisplayName("getEnvEntryName() returns the value set via setEnvEntryName()")
    void testGetEnvEntryNameReturnsSetValue() {
        // given
        String expected = "java:comp/env/jdbc/MyDataSource";
        model.setEnvEntryName(expected);
        // when
        String actual = model.getEnvEntryName();
        // then
        assertEquals(expected, actual, "The getter should return the exact value that was set via the setter.");
    }

    @Test
    @DisplayName("getEnvEntryName() returns null when no value has been set")
    void testGetEnvEntryNameWhenNotSetReturnsNull() {
        // given – a fresh model with no envEntryName set
        // when
        String actual = model.getEnvEntryName();
        // then
        assertNull(actual, "The getter should return null when the envEntryName property has not been initialized.");
    }

    /**
     * Parameterized test that covers the exhaustive list of behaviours described
     * in the supplied JSON test cases.
     *
     * @param description a short description of the scenario (used as test name)
     * @param inputs      a list of values to be passed to {@code setEnvEntryName}
     *                     in the order they appear in the test case
     * @param expected    the expected result of {@code getEnvEntryName()}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideGetEnvEntryNameCases")
    @DisplayName("Parameterized getEnvEntryName() behaviour tests")
    void testGetEnvEntryNameParameterized(String description, List<String> inputs, String expected) {
        // Apply each input value in order (including null)
        for (String value : inputs) {
            model.setEnvEntryName(value);
        }
        // Verify the getter returns the expected value
        assertEquals(expected, model.getEnvEntryName(), () -> "Failed case: " + description);
    }
}
