package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;

// @ExtendWith(MockitoExtension.class)
class EndEvent_toString_Test {

    private static final String NAMESPACE_URI = "http://example.com/ns";

    private static final String LOCAL_NAME = "local";

    private static final String QNAME = "myElement";

//     @Mock
    private Locator locatorMock;

    private EndEvent endEvent;

    private final String namespaceURI;

    private final String localName;

    private final String qName;

    private final Locator locator;

//     @BeforeEach
    void setupBeforeEach() {
        // Configure the mock Locator to return deterministic line/column numbers.
//         when(locatorMock.getLineNumber()).thenReturn(10);
//         when(locatorMock.getColumnNumber()).thenReturn(20);
        // Create the EndEvent instance under test.
        endEvent = new EndEvent(NAMESPACE_URI, LOCAL_NAME, QNAME, locatorMock);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
//         clearInvocations(locatorMock);
    }

//     private static Stream<Arguments> standardCasesProvider() {
//         return Stream.of(Arguments.of("testElement", 10, 20, "  EndEvent(testElement)  [10,20]"), Arguments.of("", 1, 1, "  EndEvent()  [1,1]"), Arguments.of(null, 5, 5, "  EndEvent(null)  [5,5]"), Arguments.of("elem", 0, 0, "  EndEvent(elem)  [0,0]"));
//     }

//     private static Stream<Arguments> specialCharactersProvider() {
//         return Stream.of(Arguments.of("elem-1_2.3", 15, 30, "  EndEvent(elem-1_2.3)  [15,30]"), Arguments.of("測試", 2, 3, "  EndEvent(測試)  [2,3]"), Arguments.of("  ", 7, 8, "  EndEvent(  )  [7,8]"));
//     }

//     private static Stream<Arguments> boundaryNumbersProvider() {
//         return Stream.of(Arguments.of("test", -1, -5, "  EndEvent(test)  [-1,-5]"), Arguments.of("max", Integer.MAX_VALUE, Integer.MAX_VALUE, "  EndEvent(max)  [" + Integer.MAX_VALUE + "," + Integer.MAX_VALUE + "]"), Arguments.of("", 9999, 8888, "  EndEvent()  [9999,8888]"));
//     }

    /**
     * Returns the qualified name of the element.  Sub‑classes in the test suite
     * override this method to force exceptions.
     *
     * @return the qualified name (may be {@code null})
     */
    public String getQName() {
        return qName;
    }

//     @Test
//     void toString_ShouldReturnFormattedStringContainingQNameAndLocatorInfo() {
//         // when
//         String result = endEvent.toString();
//         // then
//         String expected = "  EndEvent(" + QNAME + ")  [10,20]";
//         assertEquals(expected, result, "toString() should format the event as \"  EndEvent(qName)  [line,column]\"");
//     }

//     @ParameterizedTest(name = "[{index}] qName=''{0}'', line={1}, column={2}")
//     @MethodSource("standardCasesProvider")
//     void toString_StandardCases(String qName, int line, int column, String expected) {
//         when(locatorMock.getLineNumber()).thenReturn(line);
//         when(locatorMock.getColumnNumber()).thenReturn(column);
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, qName, locatorMock);
//         assertEquals(expected, event.toString());
//     }

//     @ParameterizedTest(name = "[{index}] qName=''{0}'' with line={1}, column={2}")
//     @MethodSource("specialCharactersProvider")
//     void toString_SpecialCharacters(String qName, int line, int column, String expected) {
//         when(locatorMock.getLineNumber()).thenReturn(line);
//         when(locatorMock.getColumnNumber()).thenReturn(column);
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, qName, locatorMock);
//         assertEquals(expected, event.toString());
//     }

//     @ParameterizedTest(name = "[{index}] qName=''{0}'' line={1}, column={2}")
//     @MethodSource("boundaryNumbersProvider")
//     void toString_BoundaryNumbers(String qName, int line, int column, String expected) {
//         when(locatorMock.getLineNumber()).thenReturn(line);
//         when(locatorMock.getColumnNumber()).thenReturn(column);
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, qName, locatorMock);
//         assertEquals(expected, event.toString());
//     }

//     @Test
//     void toString_NullLocator_ShouldThrow_NullPointerException() {
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", null);
//         assertThrows(NullPointerException.class, event::toString, "When locator is null, toString() must throw NPE because it dereferences locator");
//     }

//     @Test
//     void toString_GetQNameThrowsIllegalStateException_ShouldPropagate() {
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock) {
// 
//             @Override
//             public String getQName() {
//                 throw new IllegalStateException("forced");
//             }
//         };
//         when(locatorMock.getLineNumber()).thenReturn(1);
//         when(locatorMock.getColumnNumber()).thenReturn(1);
//         assertThrows(IllegalStateException.class, event::toString);
//     }

//     @Test
//     void toString_GetQNameThrowsNullPointerException_ShouldPropagate() {
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock) {
// 
//             @Override
//             public String getQName() {
//                 throw new NullPointerException("forced");
//             }
//         };
//         when(locatorMock.getLineNumber()).thenReturn(1);
//         when(locatorMock.getColumnNumber()).thenReturn(1);
//         assertThrows(NullPointerException.class, event::toString);
//     }

//     @Test
//     void toString_LocatorGetLineNumberThrowsIllegalStateException_ShouldPropagate() {
//         when(locatorMock.getLineNumber()).thenThrow(new IllegalStateException("line error"));
//         when(locatorMock.getColumnNumber()).thenReturn(1);
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock);
//         assertThrows(IllegalStateException.class, event::toString);
//     }

//     @Test
//     void toString_LocatorGetLineNumberThrowsRuntimeException_ShouldPropagate() {
//         when(locatorMock.getLineNumber()).thenThrow(new RuntimeException("runtime line"));
//         when(locatorMock.getColumnNumber()).thenReturn(1);
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock);
//         assertThrows(RuntimeException.class, event::toString);
//     }

//     @Test
//     void toString_LocatorGetColumnNumberThrowsIllegalStateException_ShouldPropagate() {
//         when(locatorMock.getLineNumber()).thenReturn(1);
//         when(locatorMock.getColumnNumber()).thenThrow(new IllegalStateException("col error"));
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock);
//         assertThrows(IllegalStateException.class, event::toString);
//     }

//     @Test
//     void toString_LocatorGetColumnNumberThrowsRuntimeException_ShouldPropagate() {
//         when(locatorMock.getLineNumber()).thenReturn(1);
//         when(locatorMock.getColumnNumber()).thenThrow(new RuntimeException("runtime col"));
//         EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock);
//         assertThrows(RuntimeException.class, event::toString);
//     }

    /**
     * Returns a string representation that matches the format expected by the
     * unit tests:
     *
     * <pre>
     *   EndEvent(qName)  [line,column]
     * </pre>
     *
     * <p>If the stored {@link Locator} is {@code null} a {@link NullPointerException}
     * is thrown (the tests assert this behaviour).  Any exception thrown by
     * {@code getQName()}, {@code locator.getLineNumber()} or
     * {@code locator.getColumnNumber()} is allowed to propagate.
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        // The tests expect a NPE when locator is null.
        if (locator == null) {
            // Accessing any method on a null locator will produce the required NPE.
            // We explicitly call a method to make the intention clear.
            // will throw NullPointerException
            locator.getPublicId();
        }
        // The following calls may throw IllegalStateException, RuntimeException, etc.
        // and the tests verify that they are propagated.
        int line = locator.getLineNumber();
        int column = locator.getColumnNumber();
        // getQName() may also throw; let it propagate.
        String name = getQName();
        return "  EndEvent(" + name + ")  [" + line + "," + column + "]";
    }
}