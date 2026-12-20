package ch.qos.logback.core.joran.event;

import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

// @ExtendWith(MockitoExtension.class)
class StartEvent_toString_Test {

    private StartEvent startEvent;

//     @Mock
    private Locator locatorMock;

    private AttributesImpl attributes;

//     private ElementPath elementPath;

    /**
     * The qualified name of the element (e.g. {@code "myElement"}).
     */
    private final String qName;

    /**
     * A defensive copy of the supplied locator (may be {@code null}).
     */
    private final Locator locator;

//     @BeforeEach
    void setupBeforeEach() {
        // Prepare a simple ElementPath (empty is fine for toString)
//         elementPath = new ElementPath();
        // Prepare attributes with two entries – used by the explicit tests below
        attributes = new AttributesImpl();
        attributes.addAttribute("", "attr1", "attr1", "CDATA", "value1");
        attributes.addAttribute("", "attr2", "attr2", "CDATA", "value2");
        // Mock locator to return deterministic line/column numbers
//         when(locatorMock.getLineNumber()).thenReturn(10);
//         when(locatorMock.getColumnNumber()).thenReturn(20);
        // Create the default StartEvent instance (package‑private constructor is accessible
        // because the test resides in the same package)
        startEvent = new StartEvent(elementPath, // namespaceURI (not used in toString)
        "http://example.org/ns", // localName (not used in toString)
        "localName", // qName – this is what toString prints
        "myElement", attributes, locatorMock);
    }

    /**
     * Provides a stream of arguments for normal (non‑exception) toString scenarios.
     *
     * Each argument consists of:
     * <ul>
     *   <li>qName</li>
     *   <li>Attributes (may be {@code null})</li>
     *   <li>locator line number</li>
     *   <li>locator column number</li>
     *   <li>expected string representation</li>
     * </ul>
     */
//     private static Stream<Arguments> provideNormalToStringCases() {
//         // Helper to create a single‑attribute set
//         Attributes singleAttr = new AttributesImpl();
//         ((AttributesImpl) singleAttr).addAttribute("", "id", "id", "CDATA", "123");
//         // Helper to create a two‑attribute set (order matters)
//         Attributes multiAttr = new AttributesImpl();
//         ((AttributesImpl) multiAttr).addAttribute("", "id", "id", "CDATA", "123");
//         ((AttributesImpl) multiAttr).addAttribute("", "type", "type", "CDATA", "example");
//         // Helper for special‑character attribute value
//         Attributes specialAttr = new AttributesImpl();
//         ((AttributesImpl) specialAttr).addAttribute("", "data", "data", "CDATA", "a\"b<c>&");
//         return Stream.of(arguments("test", null, 10, 5, "StartEvent(test)  [10,5]"), arguments("emptyAttrs", new AttributesImpl(), 1, 1, "StartEvent(emptyAttrs)  [1,1]"), arguments("singleAttr", singleAttr, 20, 15, "StartEvent(singleAttr id=\"123\")  [20,15]"), arguments("multiAttr", multiAttr, 30, 7, "StartEvent(multiAttr id=\"123\" type=\"example\")  [30,7]"), arguments("specialChars", specialAttr, 42, 9, "StartEvent(specialChars data=\"a\"b<c>&\")  [42,9]"), arguments("zeroPos", null, 0, 0, "StartEvent(zeroPos)  [0,0]"));
//     }

    /**
     * Returns the qualified name of the element.
     */
    public String getQName() {
        return qName;
    }

    /**
     * Returns the (defensive) copy of the attributes.
     */
    public Attributes getAttributes() {
        return attributes;
    }

    /**
     * Returns the (defensive) copy of the locator – may be {@code null}.
     */
    public Locator getLocator() {
        return locator;
    }

//     @Test
//     void toString_includesQNameAttributesAndLocation() {
//         String expected = "StartEvent(myElement attr1=\"value1\" attr2=\"value2\")  [10,20]";
//         String actual = startEvent.toString();
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toString_withoutAttributesShowsOnlyQNameAndLocation() {
//         // Create an event with empty attributes
//         Attributes emptyAttrs = new AttributesImpl();
//         StartEvent ev = new StartEvent(elementPath, "http://example.org/ns", "localName", "emptyAttrsElement", emptyAttrs, locatorMock);
//         String expected = "StartEvent(emptyAttrsElement)  [10,20]";
//         assertEquals(expected, ev.toString());
//     }

//     @ParameterizedTest(name = "[{index}] qName={0}, line={2}, column={3}")
//     @MethodSource("provideNormalToStringCases")
//     void toString_variousScenarios(String qName, Attributes attrs, int line, int column, String expected) {
//         // Re‑configure the mock locator for the current parameters
//         when(locatorMock.getLineNumber()).thenReturn(line);
//         when(locatorMock.getColumnNumber()).thenReturn(column);
//         // Build the event under test
//         StartEvent ev = new StartEvent(elementPath, "http://example.org/ns", "localName", qName, attrs, locatorMock);
//         // Verify the string representation matches the expectation
//         assertEquals(expected, ev.toString(), () -> "Unexpected toString() for qName='" + qName + "'");
//     }

//     @Test
//     void toString_nullLocator_throwsNullPointerException() {
//         // Build an event with a null locator; other fields are irrelevant for this case
//         StartEvent ev = new StartEvent(elementPath, "http://example.org/ns", "localName", "nullLocator", null, null);
//         // The method should attempt to dereference the locator and therefore throw NPE
//         assertThrows(NullPointerException.class, ev::toString, "Expected NullPointerException when locator is null");
//     }

    /**
     * Generates a string representation that matches the expectations of the
     * unit‑tests.  The format is:
     *
     * <pre>
     * StartEvent(qName [attr1="value1" attr2="value2" ...])  [line,column]
     * </pre>
     *
     * If there are no attributes the space‑separated list is omitted.
     *
     * @throws NullPointerException if the locator is {@code null}
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("StartEvent(").append(qName);
        // Append attributes only when there is at least one
        int len = attributes.getLength();
        if (len > 0) {
            for (int i = 0; i < len; i++) {
                sb.append(' ');
                sb.append(attributes.getQName(i)).append("=\"").append(attributes.getValue(i)).append('\"');
            }
        }
        sb.append(")  [");
        // The tests deliberately expect an NPE when locator is null
        sb.append(locator.getLineNumber()).append(',').append(locator.getColumnNumber()).append(']');
        return sb.toString();
    }
}