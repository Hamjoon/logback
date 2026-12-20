package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SerializeModelModel_setFile_Test {

    /**
     * Instance of the class under test.
     */
    private SerializeModelModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new SerializeModelModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but makes
        // the intent clear and mirrors typical teardown patterns.
        model = null;
    }

    /**
     * Supplies the arguments for {@link #setFile_variousInputs(String, String)}.
     *
     * @return a stream of {@link Arguments} where the first element is the
     *         argument passed to {@code setFile} and the second element is the
     *         expected result of {@code getFile}.
     */
    private static Stream<Arguments> provideFileValues() {
        return Stream.of(// typical non‑empty file name
        Arguments.of("config.xml", "config.xml"), // empty string
        Arguments.of("", ""), // whitespace‑only string
        Arguments.of("   ", "   "), // null value (JUnit passes null directly)
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("setFile should store the provided file name")
    void setFile_storesFileName() {
        // given
        String expectedFile = "myLogFile.log";
        // when
        model.setFile(expectedFile);
        // then
        assertEquals(expectedFile, model.getFile(), "The file name set via setFile should be returned by getFile");
    }

    @Test
    @DisplayName("setFile should accept null values")
    void setFile_acceptsNull() {
        // given
        String expectedFile = null;
        // when
        model.setFile(expectedFile);
        // then
        assertNull(model.getFile(), "When null is passed to setFile, getFile should return null");
    }

    /**
     * Parameterized test that covers the majority of the scenarios described
     * in the JSON test cases:
     * <ul>
     *   <li>regular non‑empty string</li>
     *   <li>empty string</li>
     *   <li>whitespace‑only string</li>
     *   <li>null value</li>
     * </ul>
     *
     * The expected result is simply the value that {@code getFile()} should
     * return after the call to {@code setFile}.
     */
    @ParameterizedTest(name = "[{index}] setFile({0}) → expected {1}")
    @MethodSource("provideFileValues")
    @DisplayName("setFile behavior with various inputs")
    void setFile_variousInputs(String input, String expected) {
        // when
        model.setFile(input);
        // then
        assertEquals(expected, model.getFile(), () -> "After invoking setFile, getFile() should return " + expected);
    }

    /**
     * Confirms that a second call to {@code setFile} overwrites the previous
     * value, as required by the “subsequent calls overwrite the previous value”
     * test case.
     */
    @Test
    @DisplayName("setFile overwrites previous value on subsequent calls")
    void setFile_overwritesPreviousValue() {
        // first call
        model.setFile("first.txt");
        assertEquals("first.txt", model.getFile(), "After first setFile, getFile should return the first value");
        // second call – should replace the previous value
        model.setFile("second.txt");
        assertEquals("second.txt", model.getFile(), "After the second setFile, getFile should return the latest value");
    }
}
