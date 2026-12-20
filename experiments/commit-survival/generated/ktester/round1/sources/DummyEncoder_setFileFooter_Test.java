package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.CoreConstants;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_setFileFooter_Test {

    // use a generic type, Object is sufficient
    private DummyEncoder<Object> encoder;

    /**
     * Runs before each test method. Creates a fresh instance of {@link DummyEncoder}
     * using the no‑arg constructor so that each test works with a clean object.
     */
    @BeforeEach
    void setupBeforeEach() {
        encoder = new DummyEncoder<>();
    }

    /**
     * Runs after each test method. Clears the reference to help the garbage collector
     * and to ensure no test accidentally re‑uses state from a previous test.
     */
    @AfterEach
    void teardownAfterEach() {
        encoder = null;
    }

    /**
     * Provides a stream of arguments: {input footer, description}.
     * The expected behaviour (footer stored, other fields unchanged) is verified
     * inside the test method.
     */
    private static Stream<Arguments> footerProvider() {
        return Stream.of(// Typical non‑null footer
        Arguments.of("My Footer", "Typical case: non‑null footer"), // Empty string
        Arguments.of("", "Edge case: empty footer"), // Null footer – represented by a special marker; we will handle it in the test
        Arguments.of(null, "Null handling"), // Footer containing a line‑feed character
        Arguments.of("Line1\nLine2", "Footer with newline characters"), // Very long footer (10 000 'a')
        Arguments.of("a".repeat(10_000), "Stress test with long footer"), // Unicode characters
        Arguments.of("フッター", "Unicode footer"), // Dummy constant value
        Arguments.of(DummyEncoder.DUMMY, "Footer equal to DummyEncoder.DUMMY"));
    }

    /**
     * Verifies that {@code setFileFooter(String)} stores the supplied value and that
     * {@code getFileFooter()} returns exactly the same value.
     */
    @Test
    void setFileFooter_storesValueCorrectly() {
        // given
        String expectedFooter = "myFooterLine" + CoreConstants.LINE_SEPARATOR;
        // when
        encoder.setFileFooter(expectedFooter);
        // then
        assertEquals(expectedFooter, encoder.getFileFooter(), "The fileFooter retrieved via getFileFooter() should match the value set.");
    }

    /**
     * Checks that setting a {@code null} footer does not throw and that the getter
     * subsequently returns {@code null}. This guards against accidental NPEs in
     * client code that may deliberately clear the footer.
     */
    @Test
    void setFileFooter_allowsNull() {
        // given
        String nullFooter = null;
        // when
        encoder.setFileFooter(nullFooter);
        // then
        assertNull(encoder.getFileFooter(), "After setting a null footer, getFileFooter() should return null.");
    }

    /**
     * Ensures that the footer value does not interfere with other encoder state.
     * The encoder has a default {@code val} field; we verify it remains unchanged.
     */
    @Test
    void setFileFooter_doesNotAffectOtherFields() {
        // given
        String newFooter = "footer";
        // accessible because it's package‑private in the same package
        String originalVal = encoder.val;
        // when
        encoder.setFileFooter(newFooter);
        // then
        assertEquals(originalVal, encoder.val, "Setting the file footer must not modify the 'val' field.");
        assertEquals(newFooter, encoder.getFileFooter(), "The file footer should be set correctly.");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("footerProvider")
    void setFileFooter_variousInputs_storesCorrectly(String footer, String _description) {
        // Preserve original values of fields that must stay unchanged
        String originalHeader = encoder.fileHeader;
        Charset originalCharset = encoder.charset;
        String originalVal = encoder.val;
        // Act
        encoder.setFileFooter(footer);
        // Assert footer value
        assertEquals(footer, encoder.getFileFooter(), "getFileFooter() should return the value that was set.");
        // Assert other fields unchanged
        assertEquals(originalHeader, encoder.fileHeader, "fileHeader must remain unchanged.");
        assertEquals(originalCharset, encoder.charset, "charset must remain unchanged.");
        assertEquals(originalVal, encoder.val, "'val' field must remain unchanged.");
    }

    @Test
    void setFileFooter_doesNotOverwriteExistingFileHeader() {
        // Arrange
        encoder.setFileHeader("Header");
        String footer = "SideEffect Footer";
        // Act
        encoder.setFileFooter(footer);
        // Assert
        assertEquals("Header", encoder.getFileHeader(), "Existing fileHeader should stay unchanged after setting footer.");
        assertEquals(footer, encoder.getFileFooter(), "Footer should be stored correctly.");
        assertNull(encoder.charset, "Charset should stay null (unchanged).");
    }

    @Test
    void setFileFooter_doesNotChangeCharset() {
        // Arrange
        encoder.setCharset(StandardCharsets.UTF_8);
        String footer = "Charset Footer";
        // Act
        encoder.setFileFooter(footer);
        // Assert
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset(), "Charset must remain UTF‑8 after setting footer.");
        assertEquals(footer, encoder.getFileFooter(), "Footer should be stored correctly.");
        assertNull(encoder.fileHeader, "fileHeader should stay null (unchanged).");
    }

    @Test
    void setFileFooter_multipleCallsOverwritePreviousValue() {
        // First assignment
        encoder.setFileFooter("First Footer");
        assertEquals("First Footer", encoder.getFileFooter(), "First footer should be stored.");
        // Overwrite with second assignment
        encoder.setFileFooter("Second Footer");
        assertEquals("Second Footer", encoder.getFileFooter(), "Second footer should overwrite the first one.");
    }

    @Test
    void setFileFooter_nullThenNonNull_overwritesCorrectly() {
        // First assign null
        encoder.setFileFooter(null);
        assertNull(encoder.getFileFooter(), "Footer should be null after first assignment.");
        // Then assign a real value
        encoder.setFileFooter("After Null Footer");
        assertEquals("After Null Footer", encoder.getFileFooter(), "Non‑null footer should overwrite previous null value.");
    }

    @Test
    void setFileFooter_sameValueTwice_noUnexpectedStateChange() {
        // First call
        encoder.setFileFooter("Repeated Footer");
        String afterFirst = encoder.getFileFooter();
        // Second identical call
        encoder.setFileFooter("Repeated Footer");
        String afterSecond = encoder.getFileFooter();
        // Verify both are equal and no other fields changed
        assertEquals("Repeated Footer", afterFirst, "First call should store the footer.");
        assertEquals(afterFirst, afterSecond, "Second identical call must not change the stored value.");
        // Ensure other fields stayed at their defaults
        assertNull(encoder.fileHeader, "fileHeader should remain null.");
        assertNull(encoder.charset, "charset should remain null.");
        assertEquals(DummyEncoder.DUMMY, encoder.val, "'val' field should stay at its default value.");
    }
}