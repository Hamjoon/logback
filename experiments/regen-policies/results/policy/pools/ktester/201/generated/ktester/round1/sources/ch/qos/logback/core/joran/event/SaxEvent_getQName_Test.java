package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

// @ExtendWith(MockitoExtension.class)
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
//     @Mock
    private Locator mockLocator;

    private final String namespaceURI;

    private final String localName;

    private final String qName;

    /**
     * A snapshot of the location information supplied by the SAX parser.
     * May be {@code null} if the caller passed a {@code null} locator.
     */
    private final Locator locatorSnapshot;

//     @BeforeEach
    void setupBeforeEach() {
        // Configure the mock locator – the values are irrelevant for getQName()
        // but they are required because the constructor creates a snapshot
        // via {@link org.xml.sax.helpers.LocatorImpl}.
//         when(mockLocator.getLineNumber()).thenReturn(42);
//         when(mockLocator.getColumnNumber()).thenReturn(7);
        // Create the SaxEvent instance that will be used by the simple tests.
        saxEvent = new SaxEvent(SAMPLE_NAMESPACE_URI, SAMPLE_LOCAL_NAME, SAMPLE_QNAME, mockLocator);
    }

//     @AfterEach
    void teardownAfterEach() {
        saxEvent = null;
    }

    /**
     * Provides test cases for {@link SaxEvent#getQName()}.
     *
     * @return a stream of arguments: namespaceURI, localName, qName, locator, expectedResult
     */
//     private static Stream<Arguments> provideGetQNameCases() {
//         // used for the whitespace case
//         LocatorImpl realLocator = new LocatorImpl();
//         return Stream.of(// Typical case: qName contains a prefix and local part.
//         arguments("http://example.com/ns", "element", "ex:element", null, "ex:element"), // Edge case: qName is an empty string.
//         arguments(null, "empty", "", null, ""), // Null case: qName is null.
//         arguments(null, null, null, null, null), // Unicode case: non‑ASCII characters in qName.
//         arguments("urn:example", "unicode", "élément", null, "élément"), // Whitespace case: qName includes spaces; a real LocatorImpl is supplied.
//         arguments("http://example.org/ns", "space", "element with space", realLocator, "element with space"), // Multiple colon case: qName contains more than one colon.
//         arguments("http://example.org/ns", "colon", "ns:elem:sub", null, "ns:elem:sub"));
//     }

    /**
     * Return the qualified name supplied to the constructor.
     *
     * @return the qName, possibly {@code null}
     */
    public String getQName() {
        return qName;
    }

    public String getNamespaceURI() {
        return namespaceURI;
    }

    public String getLocalName() {
        return localName;
    }

    /**
     * Return the snapshot of the locator that was captured at construction time.
     *
     * @return a {@link Locator} snapshot or {@code null} if no locator was supplied
     */
    public Locator getLocator() {
        return locatorSnapshot;
    }

//     @Test
//     @DisplayName("getQName() returns the qName supplied to the constructor")
//     void getQName_returnsSuppliedValue() {
//         // When
//         String actual = saxEvent.getQName();
//         // Then
//         assertEquals(SAMPLE_QNAME, actual, "The qName returned by getQName() should match the value passed to the constructor");
//     }

//     @Test
//     @DisplayName("getQName() returns null when the qName supplied to the constructor is null")
//     void getQName_returnsNullWhenConstructorArgumentIsNull() {
//         // Given a SaxEvent constructed with a null qName
//         SaxEvent eventWithNullQName = new SaxEvent(SAMPLE_NAMESPACE_URI, SAMPLE_LOCAL_NAME, null, mockLocator);
//         // When
//         String actual = eventWithNullQName.getQName();
//         // Then
//         assertNull(actual, "getQName() should return null when the qName field is null");
//     }

//     @ParameterizedTest(name = "{index}: qName=\"{2}\" → expected=\"{4}\"")
//     @MethodSource("provideGetQNameCases")
//     @DisplayName("Parameterized test for SaxEvent.getQName() covering various scenarios")
//     void testGetQName(String namespaceURI, String localName, String qName, Locator locator, String expected) {
//         // Construct a SaxEvent instance for the current parameter set.
//         SaxEvent event = new SaxEvent(namespaceURI, localName, qName, locator);
//         // Invoke the method under test.
//         String actual = event.getQName();
//         // Verify the result matches the expectation.
//         if (expected == null) {
//             assertNull(actual, "Expected getQName() to return null for qName=null");
//         } else {
//             assertEquals(expected, actual, () -> String.format("Expected getQName() to return \"%s\" but got \"%s\"", expected, actual));
//         }
//     }
}