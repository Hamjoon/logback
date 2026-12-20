package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getLocalName_Test {

    /**
     * Mocked {@link Locator} required by the {@link SaxEvent} constructor.
     */
    @Mock
    Locator mockLocator;

    /**
     * Instance under test.
     */
    SaxEvent saxEvent;

    @BeforeEach
    void setupBeforeEach() {
        // The mockLocator is injected automatically by MockitoExtension.
        // Create a default SaxEvent instance; individual tests can replace it.
        saxEvent = new SaxEvent(// namespaceURI
        "http://example.org/ns", // localName
        "localName", // qName
        "qName", // locator (mock)
        mockLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        saxEvent = null;
    }

    /**
     * Provides a stream of arguments: {@code localName}, {@code expectedResult},
     * and a flag indicating whether the returned reference must be the same
     * instance that was passed to the constructor.
     */
    private static Stream<Arguments> provideLocalNameCases() {
        // 10 000 characters
        String longString = "a".repeat(10_000);
        String builderString = new StringBuilder("builder").toString();
        return Stream.of(// 1. ordinary non‑null name
        Arguments.of("elementName", "elementName", false), // 2. empty string
        Arguments.of("", "", false), // 4. whitespace only
        Arguments.of("   ", "   ", false), // 5. hyphens and underscores
        Arguments.of("name-with-dash_and_underscore", "name-with-dash_and_underscore", false), // 6. Unicode special symbols
        Arguments.of("Ω≈ç√∫˜µ≤≥÷", "Ω≈ç√∫˜µ≤≥÷", false), // 7. embedded newline characters
        Arguments.of("\nLineBreak\n", "\nLineBreak\n", false), // 8. extremely long string (10 000 chars)
        Arguments.of(longString, longString, false), // 9. emoji character
        Arguments.of("emoji-😀-test", "emoji-😀-test", false), // 10. value created via StringBuilder (immutability test)
        Arguments.of(builderString, "builder", false), // 11. reference‑equality test – expect same object back
        Arguments.of("referenceTest", "referenceTest", true), // 12. leading and trailing spaces preserved
        Arguments.of("   leadingAndTrailingSpaces   ", "   leadingAndTrailingSpaces   ", false), // 13. tab characters preserved
        Arguments.of("\t\tTabbed\t", "\t\tTabbed\t", false));
    }

    @Test
    @DisplayName("getLocalName() returns the value supplied to the constructor")
    void getLocalName_returnsConstructorValue() {
        // given – saxEvent is already created in @BeforeEach with localName "localName"
        // when
        String result = saxEvent.getLocalName();
        // then
        assertEquals("localName", result, "The getLocalName() method should return the exact string passed to the constructor");
    }

    @Test
    @DisplayName("getLocalName() correctly returns null when constructed with a null localName")
    void getLocalName_returnsNullWhenConstructedWithNull() {
        // given
        saxEvent = new SaxEvent("http://example.org/ns", // localName is null
        null, "qName", mockLocator);
        // when
        String result = saxEvent.getLocalName();
        // then
        assertNull(result, "When the SaxEvent is constructed with a null localName, getLocalName() should return null");
    }

    @ParameterizedTest(name = "[{index}] getLocalName() with localName=''{0}''")
    @MethodSource("provideLocalNameCases")
    @DisplayName("getLocalName() returns the exact value supplied for a variety of inputs")
    void getLocalName_variousInputs(String localName, String expected, boolean sameInstance) {
        // given – construct a SaxEvent with the supplied localName
        saxEvent = new SaxEvent("http://example.org/ns", localName, "qName", mockLocator);
        // when
        String result = saxEvent.getLocalName();
        // then – either check reference equality or simple value equality
        if (sameInstance) {
            assertSame(localName, result, "For the reference‑equality case the returned String must be the same instance that was passed to the constructor");
        } else {
            assertEquals(expected, result, "The returned local name should match the value supplied to the constructor");
        }
    }
}
