package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

class DummyEncoder_setFileHeader_Test {

    /**
     * Instance under test, created before each test method.
     */
    private DummyEncoder<Object> encoder;

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor; the default value of {@code fileHeader} is null.
        encoder = new DummyEncoder<>();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        encoder = null;
    }

    /**
     * -----------------------------------------------------------------------
     *  Helper method to read the package‑private {@code val} field via reflection.
     *  --------------------------------------------------------------------
     */
    private static String getInternalVal(DummyEncoder<?> enc) {
        try {
            Field f = DummyEncoder.class.getDeclaredField("val");
            f.setAccessible(true);
            return (String) f.get(enc);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideSimpleHeaders() {
        return Stream.of(// empty string
        Arguments.of("", ""), // newline inside string
        Arguments.of("Header\nWithNewLine", "Header\nWithNewLine"), // leading/trailing spaces preserved
        Arguments.of("   spaced   ", "   spaced   "), // Unicode snowman character
        Arguments.of("\u2603", "\u2603"));
    }

    /**
     * Verify that a non‑null header string is stored and retrieved correctly.
     */
    @Test
    void setFileHeader_storesProvidedHeader() {
        // given
        String expectedHeader = "MyHeader" + System.lineSeparator();
        // when
        encoder.setFileHeader(expectedHeader);
        // then
        assertEquals(expectedHeader, encoder.getFileHeader(), "The file header returned by getFileHeader() should match the value set via setFileHeader()");
    }

    /**
     * Verify that setting a {@code null} header results in a {@code null} value being stored.
     */
    @Test
    void setFileHeader_withNull_clearsHeader() {
        // given
        // ensure a previous value exists
        encoder.setFileHeader("initial");
        // when
        encoder.setFileHeader(null);
        // then
        assertNull(encoder.getFileHeader(), "Calling setFileHeader(null) should result in a null file header");
    }

    /**
     * Ensure that calling setFileHeader does not affect other unrelated fields.
     */
    @Test
    void setFileHeader_doesNotAlterOtherFields() {
        // given
        String header = "Header";
        String footer = "Footer";
        encoder.setFileFooter(footer);
        // charset is optional; we keep it null for this test
        encoder.setCharset(null);
        // when
        encoder.setFileHeader(header);
        // then
        assertEquals(header, encoder.getFileHeader(), "Header should be set correctly");
        assertEquals(footer, encoder.getFileFooter(), "Footer must remain unchanged");
        assertNull(encoder.getCharset(), "Charset must remain unchanged (null)");
    }

    /**
     * -----------------------------------------------------------------------
     *  4‑8. Parameterised tests for empty string, newline, whitespace and Unicode.
     *  --------------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: setFileHeader(\"{0}\")")
    @MethodSource("provideSimpleHeaders")
    void setFileHeader_variousInputs(String input, String expected) {
        // arrange – make sure other fields start as null
        encoder.setFileFooter(null);
        encoder.setCharset(null);
        // act
        encoder.setFileHeader(input);
        // assert header is stored exactly
        assertEquals(expected, encoder.getFileHeader(), "Header should be stored exactly as supplied");
        // assert no side‑effects
        assertNull(encoder.getFileFooter(), "fileFooter must stay null");
        assertNull(encoder.getCharset(), "charset must stay null");
        assertEquals(DummyEncoder.DUMMY, getInternalVal(encoder), "internal val field must stay at its default constant");
    }

    /**
     * -----------------------------------------------------------------------
     *  9. Very long header (1024 characters) – ensure no truncation.
     *  --------------------------------------------------------------------
     */
    @Test
    void setFileHeader_longString_isStoredWithoutTruncation() {
        // given – build a 1024‑character string
        StringBuilder sb = new StringBuilder(1024);
        for (int i = 0; i < 1024; i++) {
            sb.append('a');
        }
        String longHeader = sb.toString();
        // when
        encoder.setFileHeader(longHeader);
        // then
        assertEquals(longHeader, encoder.getFileHeader(), "A very long header should be stored unchanged");
        assertNull(encoder.getFileFooter(), "fileFooter must stay null");
        assertNull(encoder.getCharset(), "charset must stay null");
        assertEquals(DummyEncoder.DUMMY, getInternalVal(encoder), "internal val field must stay at default");
    }

    /**
     * -----------------------------------------------------------------------
     *  10. Header after charset has been set – charset must stay unchanged.
     *  --------------------------------------------------------------------
     */
    @Test
    void setFileHeader_afterSettingCharset_doesNotOverwriteCharset() {
        // given
        encoder.setCharset(StandardCharsets.UTF_8);
        String header = "HeaderAfterCharset";
        // when
        encoder.setFileHeader(header);
        // then
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset(), "Charset should remain the one that was set before the header");
        assertEquals(header, encoder.getFileHeader(), "Header should be stored correctly");
        assertNull(encoder.getFileFooter(), "fileFooter must stay null");
    }

    /**
     * -----------------------------------------------------------------------
     *  11. Multiple calls – the last call wins.
     *  --------------------------------------------------------------------
     */
    @Test
    void setFileHeader_multipleCalls_lastOneWins() {
        encoder.setFileHeader("FirstHeader");
        encoder.setFileHeader("SecondHeader");
        assertEquals("SecondHeader", encoder.getFileHeader(), "The second call should overwrite the first header value");
        assertNull(encoder.getFileFooter(), "fileFooter must stay null");
        assertNull(encoder.getCharset(), "charset must stay null");
        assertEquals(DummyEncoder.DUMMY, getInternalVal(encoder), "internal val field must stay unchanged");
    }

    /**
     * -----------------------------------------------------------------------
     *  12. Store the class‑wide DUMMY constant – should be treated like any other string.
     *  --------------------------------------------------------------------
     */
    @Test
    void setFileHeader_canStoreDummyConstant() {
        encoder.setFileHeader(DummyEncoder.DUMMY);
        assertEquals(DummyEncoder.DUMMY, encoder.getFileHeader(), "Header should be exactly the DUMMY constant");
        assertNull(encoder.getFileFooter(), "fileFooter must stay null");
        assertNull(encoder.getCharset(), "charset must stay null");
        assertEquals(DummyEncoder.DUMMY, getInternalVal(encoder), "internal val field must stay unchanged");
    }
}
