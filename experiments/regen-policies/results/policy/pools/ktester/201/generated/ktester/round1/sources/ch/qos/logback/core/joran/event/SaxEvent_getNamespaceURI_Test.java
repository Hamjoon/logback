package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getNamespaceURI_Test {

    private static final String TEST_NAMESPACE = "http://example.com/ns";

    private static final String TEST_LOCAL_NAME = "localName";

    private static final String TEST_QNAME = "qName";

    @Mock
    Locator // injected by Mockito
    mockLocator;

    private SaxEvent saxEvent;

    @BeforeEach
    void setupBeforeEach() {
        // The mockLocator is already created by the @Mock annotation.
        // No specific behaviour is required for the current tests.
        saxEvent = new SaxEvent(TEST_NAMESPACE, TEST_LOCAL_NAME, TEST_QNAME, mockLocator);
    }

    /**
     * Provides a stream of arguments: each argument consists of
     * <ul>
     *   <li>the {@code namespaceURI} value passed to the constructor (may be {@code null})</li>
     *   <li>the expected value returned by {@link SaxEvent#getNamespaceURI()}</li>
     *   <li>a description used only for readability in the test source</li>
     * </ul>
     */
    private static Stream<Arguments> namespaceProvider() {
        // Very long string (> 5,000 characters)
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 6000; i++) {
            longBuilder.append('a');
        }
        String veryLongString = longBuilder.toString();
        return Stream.of(// Standard non‑empty namespace URI
        arguments("http://example.com/ns", "http://example.com/ns", "Standard non‑empty namespace URI"), // Empty string namespace URI
        arguments("", "", "Empty string namespace URI"), // Null namespace URI
        arguments(null, null, "Null namespace URI"), // Unicode characters (including CJK)
        arguments("urn:example:特殊字符", "urn:example:特殊字符", "Unicode characters in the namespace URI"), // Whitespace‑only string (three spaces)
        arguments("   ", "   ", "Namespace URI consisting only of whitespace characters"), // Very long namespace URI (over 5,000 characters)
        arguments(veryLongString, veryLongString, "Very long namespace URI (over 5,000 characters)"), // Percent‑encoded characters
        arguments("http://example.com/ns%20with%20spaces", "http://example.com/ns%20with%20spaces", "Namespace URI containing percent‑encoded characters"), // Control characters (newline and tab)
        arguments("http://example.com/ns\n\t", "http://example.com/ns\n\t", "Namespace URI with control characters (newline and tab)"), // Emoji / surrogate pair characters
        arguments("http://example.com/🚀", "http://example.com/🚀", "Namespace URI containing Unicode surrogate pairs (emoji)"));
    }

    @Test
    void getNamespaceURI_returnsNamespaceProvidedInConstructor() {
        // given – saxEvent is prepared in @BeforeEach
        // when
        String result = saxEvent.getNamespaceURI();
        // then
        assertEquals("http://example.com/ns", result, "getNamespaceURI() should return the namespace URI supplied to the constructor");
    }

    @Test
    void getNamespaceURI_returnsNullWhenNamespaceIsNull() {
        // given
        SaxEvent eventWithNullNamespace = new SaxEvent(null, TEST_LOCAL_NAME, TEST_QNAME, mockLocator);
        // when
        String result = eventWithNullNamespace.getNamespaceURI();
        // then
        assertNull(result, "getNamespaceURI() should return null when the namespace URI supplied to the constructor is null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("namespaceProvider")
    void getNamespaceURI_variousInputs(String namespaceURI, String expected, String description) {
        // given – create a SaxEvent with the supplied namespaceURI
        SaxEvent event = new SaxEvent(namespaceURI, TEST_LOCAL_NAME, TEST_QNAME, mockLocator);
        // when
        String result = event.getNamespaceURI();
        // then
        assertEquals(expected, result, () -> "Failed for case: " + description + ". Expected: " + expected + ", got: " + result);
    }
}
