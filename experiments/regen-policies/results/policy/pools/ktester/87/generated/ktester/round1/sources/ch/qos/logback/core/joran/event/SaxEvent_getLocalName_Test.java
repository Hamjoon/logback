package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getLocalName_Test {

    // Mocked dependency
    private Locator locatorMock;

    // Instance under test
    private SaxEvent saxEvent;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mock for each test to avoid cross‑test interference
        locatorMock = mock(Locator.class);
        // Initialise the object under test with a non‑null local name
        saxEvent = new SaxEvent(// namespaceURI
        "http://example.com/ns", // localName
        "myLocalName", // qName
        "myQName", // locator (may be null in other tests)
        locatorMock);
    }

    /**
     * Supplies the arguments for {@link #getLocalName_variousInputs}.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>namespaceURI</li>
     *   <li>localName</li>
     *   <li>qName</li>
     *   <li>locator (null in all current cases)</li>
     *   <li>expected result</li>
     *   <li>human‑readable description (used as the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> provideLocalNameCases() {
        return Stream.of(// Standard case: regular non‑empty string
        Arguments.of("http://example.com/ns", "testElement", "ns:testElement", null, "testElement", "Standard case: localName is a regular non‑empty string; getLocalName should return the exact same string."), // Edge case: empty string
        Arguments.of("", "", "", null, "", "Edge case: localName is an empty string; the method must return the empty string without alteration."), // Null case: localName explicitly null
        Arguments.of(null, null, null, null, null, "Null case: localName is explicitly set to null; getLocalName should return null (no NullPointerException)."), // Whitespace case: string of spaces
        Arguments.of("http://example.com/ns", "   ", "ns:   ", null, "   ", "Whitespace case: localName consists only of spaces; the method should return the exact whitespace string."), // Unicode case: non‑ASCII characters
        Arguments.of("urn:unicode:test", "テスト", "urn:unicode:test:テスト", null, "テスト", "Unicode case: localName contains non‑ASCII characters; getLocalName must return the same Unicode string."));
    }

    @Test
    void getLocalName_returnsProvidedLocalName() {
        // when
        String result = saxEvent.getLocalName();
        // then
        assertEquals("myLocalName", result, "getLocalName() should return the local name supplied to the constructor");
    }

    @Test
    void getLocalName_returnsNullWhenLocalNameIsNull() {
        // given
        SaxEvent eventWithNullLocal = new SaxEvent(// namespaceURI
        "http://example.com/ns", // localName is null
        null, "myQName", locatorMock);
        // when
        String result = eventWithNullLocal.getLocalName();
        // then
        assertNull(result, "getLocalName() should return null when the local name supplied to the constructor is null");
    }

    /**
     * Parameterised test that iterates over the exhaustive set of cases
     * defined in the JSON specification.
     *
     * @param namespaceURI the namespace URI passed to the constructor
     * @param localName    the local name passed to the constructor
     * @param qName        the qualified name passed to the constructor
     * @param locator      the locator passed to the constructor (may be {@code null})
     * @param expected     the expected result of {@link SaxEvent#getLocalName()}
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideLocalNameCases")
    void getLocalName_variousInputs(String namespaceURI, String localName, String qName, Locator locator, String expected, String description) {
        // If the test case supplies a null locator we create a dummy mock to avoid NPE
        Locator usedLocator = (locator != null) ? locator : mock(Locator.class);
        // given – create a SaxEvent instance with the supplied parameters.
        SaxEvent event = new SaxEvent(namespaceURI, localName, qName, usedLocator);
        // when
        String result = event.getLocalName();
        // then – verify the result matches the expectation.
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }
}
