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
import org.xml.sax.helpers.LocatorImpl;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getQName_Test {

    /**
     * Sample values used for constructing a {@link SaxEvent}.
     */
    private static final String SAMPLE_NAMESPACE_URI = "http://example.org/ns";

    private static final String SAMPLE_LOCAL_NAME = "local";

    private static final String SAMPLE_QNAME = "ex:local";

    /**
     * The {@link SaxEvent} instance under test.
     */
    private SaxEvent saxEvent;

    /**
     * Mocked {@link Locator} that is passed to the constructor.
     */
    @Mock
    private Locator mockLocator;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock locator – the values are irrelevant for getQName()
        // but they are required because the constructor creates a snapshot
        // via {@link org.xml.sax.helpers.LocatorImpl}.
        when(mockLocator.getLineNumber()).thenReturn(42);
        when(mockLocator.getColumnNumber()).thenReturn(7);
        // Create the SaxEvent instance that will be used by the simple tests.
        saxEvent = new SaxEvent(SAMPLE_NAMESPACE_URI, SAMPLE_LOCAL_NAME, SAMPLE_QNAME, mockLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to help the garbage collector; not strictly needed.
        saxEvent = null;
    }

    /**
     * Provides all test cases described in the JSON specification.
     *
     * @return a stream of arguments: namespaceURI, localName, qName, locator, expectedResult
     */
    private static Stream<Arguments> provideGetQNameCases() {
        // A real LocatorImpl instance is used for the whitespace case to demonstrate
        // that the presence of a concrete locator does not influence the result.
        LocatorImpl realLocator = new LocatorImpl();
        return Stream.of(// Typical case: qName contains a prefix and local part.
        arguments("http://example.com/ns", "element", "ex:element", null, "ex:element"), // Edge case: qName is an empty string.
        arguments(null, "empty", "", null, ""), // Null case: qName is null.
        arguments(null, null, null, null, null), // Unicode case: non‑ASCII characters in qName.
        arguments("urn:example", "unicode", "élément", null, "élément"), // Whitespace case: qName includes spaces; a real LocatorImpl is supplied.
        arguments("http://example.org/ns", "space", "element with space", realLocator, "element with space"), // Multiple colon case: qName contains more than one colon.
        arguments("http://example.org/ns", "colon", "ns:elem:sub", null, "ns:elem:sub"));
    }

    @Test
    @DisplayName("getQName() returns the qName supplied to the constructor")
    void getQName_returnsSuppliedValue() {
        // When
        String actual = saxEvent.getQName();
        // Then
        assertEquals(SAMPLE_QNAME, actual, "The qName returned by getQName() should match the value passed to the constructor");
    }

    @Test
    @DisplayName("getQName() returns null when the qName supplied to the constructor is null")
    void getQName_returnsNullWhenConstructorArgumentIsNull() {
        // Given a SaxEvent constructed with a null qName
        SaxEvent eventWithNullQName = new SaxEvent(SAMPLE_NAMESPACE_URI, SAMPLE_LOCAL_NAME, null, mockLocator);
        // When
        String actual = eventWithNullQName.getQName();
        // Then
        assertNull(actual, "getQName() should return null when the qName field is null");
    }

    @ParameterizedTest(name = "{index}: qName=\"{2}\" → expected=\"{4}\"")
    @MethodSource("provideGetQNameCases")
    @DisplayName("Parameterized test for SaxEvent.getQName() covering typical, edge, null, Unicode, whitespace and multiple‑colon scenarios")
    void testGetQName(String namespaceURI, String localName, String qName, Locator locator, String expected) {
        // Construct a SaxEvent instance for the current parameter set.
        SaxEvent event = new SaxEvent(namespaceURI, localName, qName, locator);
        // Invoke the method under test.
        String actual = event.getQName();
        // Verify the result matches the expectation.
        if (expected == null) {
            assertNull(actual, "Expected getQName() to return null for qName=null");
        } else {
            assertEquals(expected, actual, () -> String.format("Expected getQName() to return \"%s\" but got \"%s\"", expected, actual));
        }
    }
}
