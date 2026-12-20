package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_getAs_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new model for every test to guarantee isolation.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in large test suites.
        model = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> basicGetterProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(null, null), org.junit.jupiter.params.provider.Arguments.of("myAsValue", "myAsValue"), org.junit.jupiter.params.provider.Arguments.of("", ""), org.junit.jupiter.params.provider.Arguments.of("   spaced   ", "   spaced   "));
    }

    @Test
    @DisplayName("getAs() returns the value previously set via setAs(String)")
    void testGetAsReturnsSetValue() {
        // given
        String expected = "myJndiKey";
        model.setAs(expected);
        // when
        String actual = model.getAs();
        // then
        assertEquals(expected, actual, "The getter should return the exact value that was set by setAs()");
    }

    @Test
    @DisplayName("getAs() returns null when no value has been set")
    void testGetAsReturnsNullWhenUnset() {
        // given – nothing is set; the model is freshly instantiated
        // when
        String actual = model.getAs();
        // then
        assertNull(actual, "A freshly created InsertFromJNDIModel should return null for getAs() when no value has been set");
    }

    @Test
    @DisplayName("getAs() returns empty string when setAs(\"\") is used")
    void testGetAsReturnsEmptyString() {
        // given
        model.setAs("");
        // when
        String actual = model.getAs();
        // then
        assertEquals("", actual, "The getter should return an empty string when an empty string is set");
    }

    @Test
    @DisplayName("getAs() preserves leading/trailing whitespace")
    void testGetAsPreservesWhitespace() {
        // given
        String spaced = "   spaced   ";
        model.setAs(spaced);
        // when
        String actual = model.getAs();
        // then
        assertEquals(spaced, actual, "Whitespace should be preserved exactly as it was set");
    }

    @Test
    @DisplayName("getAs() returns the most recent value after multiple setAs calls")
    void testGetAsReturnsMostRecentValue() {
        // given
        model.setAs("first");
        model.setAs("secondValue");
        // when
        String actual = model.getAs();
        // then
        assertEquals("secondValue", actual, "The getter should return the latest value after multiple assignments");
    }

    @Test
    @DisplayName("getAs() returns null after explicit setAs(null) call")
    void testGetAsReturnsNullAfterExplicitNull() {
        // given
        model.setAs(null);
        // when
        String actual = model.getAs();
        // then
        assertNull(actual, "Explicitly setting null should make getAs() return null");
    }

    @Test
    @DisplayName("getAs() correctly returns Unicode characters")
    void testGetAsReturnsUnicodeString() {
        // given
        String unicode = "漢字テスト🌟";
        model.setAs(unicode);
        // when
        String actual = model.getAs();
        // then
        assertEquals(unicode, actual, "Unicode characters (including emoji) must be returned unchanged");
    }

    @Test
    @DisplayName("getAs() correctly handles a very long string")
    void testGetAsReturnsVeryLongString() {
        // given
        StringBuilder sb = new StringBuilder();
        // create a string of 10,000 'a' characters
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        model.setAs(longString);
        // when
        String actual = model.getAs();
        // then
        assertEquals(longString, actual, "The getter should correctly return very long strings without truncation");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "{index} => set=''{0}'', expected=''{1}''")
    @MethodSource("basicGetterProvider")
    @DisplayName("Parameterized basic getter behavior")
    void testParameterizedBasicGetter(String toSet, String expected) {
        // given
        model.setAs(toSet);
        // when
        String actual = model.getAs();
        // then
        assertEquals(expected, actual);
    }
}