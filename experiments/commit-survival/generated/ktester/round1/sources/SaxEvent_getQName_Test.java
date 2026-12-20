package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.xml.sax.helpers.LocatorImpl;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getQName_Test {

    // -------------------------------------------------------------------------
    private static final String NS_URI = "http://example.com/ns";

    private static final String LOCAL_NAME = "element";

    private static final String QNAME = "ns:element";

    @Mock
    private Locator // supplied to the constructor
    mockLocator;

    // object under test
    private SaxEvent saxEvent;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor creates a defensive copy of the supplied Locator,
        // therefore a simple mock is sufficient for our purpose.
        saxEvent = new SaxEvent(NS_URI, LOCAL_NAME, QNAME, mockLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        saxEvent = null;
    }

    /**
     * Supplies the test data for {@link #getQName_variousScenarios(...)}.
     */
    private static Stream<Arguments> provideGetQNameTestData() {
        // 1. Typical case – non‑empty qualified name
        Arguments typical = Arguments.of("http://example.com/ns", "element", "ex:element", new LocatorImpl(), "ex:element", false, "Typical case – the qName field is a non‑empty qualified name; getQName() should return exactly that string.");
        // 2. Edge case – empty string
        Arguments emptyString = Arguments.of(null, "element", "", null, "", false, "Edge case – qName is an empty string; getQName() must return the empty string, not null or throw an exception.");
        // 3. Edge case – null qName
        Arguments nullQName = Arguments.of("http://example.com/ns", "element", null, new LocatorImpl(), null, false, "Edge case – qName field is null; getQName() should return null, mirroring the field's value.");
        // 4. Whitespace case – leading/trailing spaces
        Arguments whitespace = Arguments.of("http://example.com/ns", "elem", "  ex:elem  ", new LocatorImpl(), "  ex:elem  ", false, "Whitespace case – qName contains leading and trailing spaces; getQName() must return the exact string including those spaces.");
        // 5. Unicode case – Cyrillic and CJK characters
        Arguments unicode = Arguments.of(null, null, "привет:元素", null, "привет:元素", false, "Unicode case – qName includes Cyrillic and CJK characters; the method should return the string unchanged.");
        // 6. Very long string case – 10,000 characters
        String longString = "L".repeat(10_000);
        Arguments veryLong = Arguments.of("urn:long", "longElement", longString, new LocatorImpl(), longString, false, "Very long string case – qName is a 10,000‑character string; getQName() must return the full string without truncation.");
        // 7. Reference‑equality case – same object should be returned
        String referenceString = "my:element";
        Arguments referenceEquality = Arguments.of("http://example.com/ns", "elem", referenceString, new LocatorImpl(), // expected value is not used for reference equality
        null, // we want to check that the same object is returned
        true, "Reference‑equality case – the qName string object supplied at construction is the exact object returned by getQName().");
        return Stream.of(typical, emptyString, nullQName, whitespace, unicode, veryLong, referenceEquality);
    }

    @Test
    @DisplayName("getQName() returns the qName supplied to the constructor")
    void getQName_returnsSuppliedValue() {
        // given – the fixture is prepared in @BeforeEach
        // when
        String result = saxEvent.getQName();
        // then
        assertEquals(QNAME, result, "The getQName() method should return the exact qName that was passed to the constructor");
    }

    @Test
    @DisplayName("getQName() returns null when the qName supplied is null")
    void getQName_returnsNullWhenSuppliedNull() {
        // given
        SaxEvent eventWithNullQName = new SaxEvent(NS_URI, LOCAL_NAME, null, mockLocator);
        // when
        String result = eventWithNullQName.getQName();
        // then
        assertNull(result, "When the constructor receives a null qName, getQName() must return null");
    }

    /**
     * Parameterised test that covers the exhaustive list of scenarios supplied in the
     * JSON test‑case description.  Each {@link Arguments} entry contains:
     * <ul>
     *   <li>namespaceURI</li>
     *   <li>localName</li>
     *   <li>qName (the value passed to the constructor)</li>
     *   <li>Locator instance (may be {@code null})</li>
     *   <li>expected string result (ignored for the reference‑equality case)</li>
     *   <li>boolean flag indicating whether we should assert reference equality</li>
     *   <li>human‑readable description for the assertion message</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {6}")
    @MethodSource("provideGetQNameTestData")
    void getQName_variousScenarios(String namespaceURI, String localName, String qName, Locator locator, String expected, boolean checkReferenceEquality, String description) {
        // when
        SaxEvent event = new SaxEvent(namespaceURI, localName, qName, locator);
        String result = event.getQName();
        // then
        if (checkReferenceEquality) {
            // The contract for this case is that the exact same String object is returned.
            assertSame(qName, result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }
}
