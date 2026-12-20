package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;

// @ExtendWith(MockitoExtension.class)
class EndEvent_toString_Test {

    // ---------- Test fixtures ----------
    private static final String NAMESPACE_URI = "http://example.com/ns";

    private static final String LOCAL_NAME = "end";

    private static final String Q_NAME = "endEvent";

//     @Mock
    private Locator // injected by Mockito
    mockLocator;

    private EndEvent endEvent;

    /**
     * Namespace URI of the element (may be {@code null}).
     */
    protected final String namespaceUri;

    /**
     * Local name of the element (may be {@code null}).
     */
    protected final String localName;

    /**
     * Qualified name of the element (may be {@code null}).
     */
    protected final String qName;

    /**
     * The {@link Locator} supplied by the SAX parser – may be {@code null}.
     */
    protected final Locator locator;

//     @BeforeEach
    void setupBeforeEach() {
        // Arrange the mock Locator to return deterministic line/column numbers.
//         when(mockLocator.getLineNumber()).thenReturn(42);
//         when(mockLocator.getColumnNumber()).thenReturn(7);
        // Create the EndEvent instance using the package‑private constructor.
        endEvent = new EndEvent(NAMESPACE_URI, LOCAL_NAME, Q_NAME, mockLocator);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the mock and the instance to avoid cross‑test contamination.
//         reset(mockLocator);
        endEvent = null;
    }

    // -----------------------------------------------------------------
    private EndEvent createEndEvent(String qName, Locator locator) {
        return new EndEvent(NAMESPACE_URI, LOCAL_NAME, qName, locator);
    }

    /**
     * Supplies all cases that only depend on the values of qName,
     * lineNumber and columnNumber (including empty, null and very long strings,
     * Unicode characters, whitespace, etc.).
     */
//     private static Stream<Arguments> normalAndSpecialCases() {
//         return Stream.of(Arguments.of("test", 10, 20, "  EndEvent(test)  [10,20]"), Arguments.of("", 0, 0, "  EndEvent()  [0,0]"), Arguments.of(null, 5, 5, "  EndEvent(null)  [5,5]"), Arguments.of("negativeValues", -1, -2, "  EndEvent(negativeValues)  [-1,-2]"), Arguments.of("max", Integer.MAX_VALUE, Integer.MAX_VALUE, "  EndEvent(max)  [" + Integer.MAX_VALUE + "," + Integer.MAX_VALUE + "]"), Arguments.of("min", Integer.MIN_VALUE, Integer.MIN_VALUE, "  EndEvent(min)  [" + Integer.MIN_VALUE + "," + Integer.MIN_VALUE + "]"), Arguments.of("αβγ", 123, 456, "  EndEvent(αβγ)  [123,456]"), Arguments.of("name with spaces", 1, 2, "  EndEvent(name with spaces)  [1,2]"), Arguments.of("paren(test)", 3, 4, "  EndEvent(paren(test))  [3,4]"), Arguments.of("line1\nline2\tend", 7, 8, "  EndEvent(line1\nline2\tend)  [7,8]"), Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", 9, 10, "  EndEvent(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa)  [9,10]"));
//     }

    /**
     * Returns the stored {@link Locator}.
     */
    public Locator getLocator() {
        return locator;
    }

    /**
     * Returns the qualified name of the element.
     */
    public String getQName() {
        return qName;
    }

    /**
     * Returns the namespace URI of the element.
     */
    public String getNamespaceUri() {
        return namespaceUri;
    }

    /**
     * Returns the local name of the element.
     */
    public String getLocalName() {
        return localName;
    }

    // ---------- Tests ----------
//     @Test
//     void toString_returnsCorrectRepresentation() {
//         // Act
//         String result = endEvent.toString();
//         // Assert
//         String expected = "  EndEvent(" + Q_NAME + ")  [" + 42 + "," + 7 + "]";
//         assertEquals(expected, result, "EndEvent.toString() should compose the string using qName and locator coordinates");
//     }

//     @Test
//     void toString_reflectsLocatorChanges() {
//         // Arrange – change the stubbed values
//         when(mockLocator.getLineNumber()).thenReturn(100);
//         when(mockLocator.getColumnNumber()).thenReturn(200);
//         endEvent = createEndEvent("endEvent", mockLocator);
//         // Act
//         String result = endEvent.toString();
//         // Assert
//         String expected = "  EndEvent(endEvent)  [100,200]";
//         assertEquals(expected, result, "EndEvent.toString() must reflect the current values provided by the Locator");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} ⇒ qName=''{0}'', line={1}, column={2}")
//     @MethodSource("normalAndSpecialCases")
//     void toString_variousInputs(String qName, int lineNumber, int columnNumber, String expected) {
//         // Arrange – customise the mock locator for this case
//         when(mockLocator.getLineNumber()).thenReturn(lineNumber);
//         when(mockLocator.getColumnNumber()).thenReturn(columnNumber);
//         // Act
//         endEvent = createEndEvent(qName, mockLocator);
//         String actual = endEvent.toString();
//         // Assert
//         assertEquals(expected, actual, () -> "Unexpected toString() output for qName='" + qName + "'");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toString_nullLocator_throwsNPE() {
//         // Arrange – EndEvent constructed with a null locator
//         endEvent = createEndEvent("any", null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, endEvent::toString, "Calling toString() with a null locator should throw NullPointerException");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} ⇒ exception={0}")
//     @ValueSource(strings = { "IllegalStateException", "NullPointerException" })
//     void toString_locatorThrowsException_propagates(String exceptionType) {
//         // Arrange – configure the mock to throw the requested exception
//         RuntimeException toThrow;
//         if ("IllegalStateException".equals(exceptionType)) {
//             toThrow = new IllegalStateException("simulated");
//             when(mockLocator.getLineNumber()).thenThrow(toThrow);
//         } else {
//             toThrow = new NullPointerException("simulated");
//             when(mockLocator.getLineNumber()).thenThrow(toThrow);
//         }
//         // Act & Assert
//         endEvent = createEndEvent("any", mockLocator);
//         RuntimeException caught = assertThrows(toThrow.getClass(), endEvent::toString, "Exception from Locator should propagate unchanged");
//         assertSame(toThrow, caught, "The thrown exception instance should be the same as the mock's");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toString_locatorGetLineNumberThrowsNPE_propagates() {
//         // Arrange – only getLineNumber throws NPE, columnNumber works fine
//         when(mockLocator.getLineNumber()).thenThrow(new NullPointerException("line NPE"));
//         when(mockLocator.getColumnNumber()).thenReturn(99);
//         // Act & Assert
//         endEvent = createEndEvent("any", mockLocator);
//         NullPointerException npe = assertThrows(NullPointerException.class, endEvent::toString, "NullPointerException from getLineNumber() must propagate");
//         assertEquals("line NPE", npe.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toString_returnsCorrectRepresentation_defaultSetup() {
//         // Act
//         endEvent = createEndEvent("endEvent", mockLocator);
//         String result = endEvent.toString();
//         // Assert
//         String expected = "  EndEvent(endEvent)  [42,7]";
//         assertEquals(expected, result, "EndEvent.toString() should compose the string using qName and locator coordinates");
//     }
}