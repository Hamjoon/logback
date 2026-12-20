package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IncludeModel_setFile_Test {

    /**
     * Instance under test.
     */
    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh IncludeModel before each test.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference (helpful for memory‑leak detection tools).
        includeModel = null;
    }

    /**
     * Supplies the arguments for {@link #setFileBehavior(String, String)}.
     */
    private static Stream<Arguments> setFileBehaviorProvider() {
        return Stream.of(Arguments.of("config.xml", "config.xml"), // empty string case
        Arguments.of("", ""), // null case
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("setFile should store the provided file path")
    void setFileStoresValue() {
        // given
        String expectedFile = "config/logback.xml";
        // when
        includeModel.setFile(expectedFile);
        // then
        assertEquals(expectedFile, includeModel.getFile(), "The file property should be set to the value passed to setFile");
    }

    @Test
    @DisplayName("setFile should accept null values")
    void setFileAcceptsNull() {
        // given
        String expectedFile = null;
        // when
        includeModel.setFile(expectedFile);
        // then
        assertNull(includeModel.getFile(), "The file property should be null when setFile is called with null");
    }

    @Test
    @DisplayName("setFile should overwrite previous value")
    void setFileOverwritesPreviousValue() {
        // given
        includeModel.setFile("first.xml");
        String newFile = "second.xml";
        // when
        includeModel.setFile(newFile);
        // then
        assertEquals(newFile, includeModel.getFile(), "The file property should be overwritten by the latest setFile call");
        assertNull(includeModel.getOptional(), "Optional property should remain null");
        assertNull(includeModel.getResource(), "Resource property should remain null");
        assertNull(includeModel.getUrl(), "Url property should remain null");
    }

    /**
     * Parameterized test that verifies {@code setFile} stores the provided value
     * and that the other fields remain {@code null}.
     *
     * <p>Cases covered:
     * <ul>
     *   <li>Standard non‑empty file name.</li>
     *   <li>Empty string.</li>
     *   <li>Null value.</li>
     * </ul>
     */
    @ParameterizedTest(name = "setFile({0}) → getFile() = {1}")
    @MethodSource("setFileBehaviorProvider")
    @DisplayName("setFile stores the provided value and leaves other fields unchanged")
    void setFileBehavior(String input, String expected) {
        // when
        includeModel.setFile(input);
        // then
        assertEquals(expected, includeModel.getFile(), "The file property should match the value passed to setFile");
        assertNull(includeModel.getOptional(), "Optional property should remain null");
        assertNull(includeModel.getResource(), "Resource property should remain null");
        assertNull(includeModel.getUrl(), "Url property should remain null");
    }

    /**
     * Test that a very large string can be stored without truncation or errors.
     *
     * <p>The JSON test case provides a string with thousands of 'a' characters.
     * Here we generate a similar large string programmatically.
     */
    @Test
    @DisplayName("setFile should correctly store a very large string")
    void setFileWithLargeString() {
        // given: a string of 10,000 'a' characters
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String largeString = sb.toString();
        // when
        includeModel.setFile(largeString);
        // then
        assertEquals(largeString, includeModel.getFile(), "The file property should contain the large string unchanged");
        assertNull(includeModel.getOptional(), "Optional property should remain null after setting a large file");
        assertNull(includeModel.getResource(), "Resource property should remain null after setting a large file");
        assertNull(includeModel.getUrl(), "Url property should remain null after setting a large file");
    }

    /**
     * Interaction test: after setting other properties, {@code setFile} must only affect
     * the {@code file} field and leave {@code optional}, {@code resource} and {@code url}
     * unchanged.
     */
    @Test
    @DisplayName("setFile does not affect other fields")
    void setFileDoesNotAffectOtherFields() {
        // given: set other properties first
        includeModel.setOptional("true");
        includeModel.setResource("myResource");
        includeModel.setUrl("http://example.com");
        // when
        includeModel.setFile("config.xml");
        // then
        assertEquals("config.xml", includeModel.getFile(), "File should be set to the provided value");
        assertEquals("true", includeModel.getOptional(), "Optional should retain the value set before setFile");
        assertEquals("myResource", includeModel.getResource(), "Resource should retain the value set before setFile");
        assertEquals("http://example.com", includeModel.getUrl(), "Url should retain the value set before setFile");
    }
}
