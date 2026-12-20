package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.xml.sax.Locator;
import java.util.List;
import ch.qos.logback.core.joran.spi.ElementPath;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SaxEventRecorder_endElement_Test {

    private Context context;

    private final ElementPath elementPath;

    private final List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * The locator supplied by the SAX parser via {@code setDocumentLocator}.
     */
    private Locator documentLocator;

    /**
     * Base class for all recorded SAX events.  Only the fields required by the
     * tests are kept.
     */
    abstract class SaxEvent {

        /**
         * Namespace URI supplied to the SAX callback.
         */
        private final String namespaceURI;

        /**
         * Local name supplied to the SAX callback.
         */
        private final String localName;

        /**
         * Qualified name supplied to the SAX callback.
         */
        private final String qname;

        /**
         * The locator that was active when the event was created (may be {@code null}).
         */
        private final Locator locator;

        protected SaxEvent(String namespaceURI, String localName, String qname, Locator locator) {
            this.namespaceURI = namespaceURI;
            this.localName = localName;
            this.qname = qname;
            this.locator = locator;
        }

        /**
         * Getter used directly by the test suite.
         */
        public String getNamespaceURI() {
            return namespaceURI;
        }

        /**
         * Getter used directly by the test suite.
         */
        public String getLocalName() {
            return localName;
        }

        /**
         * Package‑private accessor for the qualified name – needed only for debugging.
         */
        String getQname() {
            return qname;
        }

        /**
         * Package‑private accessor for the locator – needed only for debugging.
         */
        Locator getLocator() {
            return locator;
        }
    }

    /**
     * Event representing the end of an XML element.
     *
     * The class deliberately mirrors the field names expected by the unit‑tests
     * (namespaceURI, localName, qname, locator) so that reflection works without
     * additional configuration.
     */
    class EndEvent extends SaxEvent {

        /**
         * Constructs an {@code EndEvent}.
         *
         * @param namespaceURI the namespace URI (never {@code null})
         * @param localName    the local name (never {@code null})
         * @param qname        the qualified name (never {@code null})
         * @param locator      the SAX locator (may be {@code null})
         */
        public EndEvent(String namespaceURI, String localName, String qname, Locator locator) {
            super(namespaceURI, localName, qname, locator);
        }
        // No additional behaviour is required for the current test suite.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // a concrete Context implementation
//         context = new ContextBase();
    }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> endEventProvider() {
//         return // namespaceURI, localName, qName, setLocator?, expectedLocatorNull?
//         Stream.// namespaceURI, localName, qName, setLocator?, expectedLocatorNull?
//         of(Arguments.of("http://example.com/ns", "myTag", "myTag", false, true), Arguments.of("", "", "emptyTag", true, false));
//     }

    /**
     * Called by the SAX parser when an end‑element is encountered.
     *
     * @param namespaceURI the namespace URI of the element (may be empty but not {@code null})
     * @param localName    the local name of the element (may be empty but not {@code null})
     * @param qName        the qualified name (never {@code null})
     */
    public void endElement(String namespaceURI, String localName, String qName) {
        // 1. defensive null‑check – the tests expect NPE for all‑null arguments
        Objects.requireNonNull(namespaceURI, "namespaceURI must not be null");
        Objects.requireNonNull(localName, "localName must not be null");
        Objects.requireNonNull(qName, "qName must not be null");
        // 2. decide which name is used for the ignore‑check
        String tagName = (!localName.isEmpty()) ? localName : qName;
        // 3. pop the element path unless the tag is ignored
        if (!shouldIgnoreForElementPath(tagName)) {
            elementPath.pop();
        }
        // 4. create and store the EndEvent
        EndEvent endEvent = new EndEvent(namespaceURI, localName, qName, documentLocator);
        saxEventList.add(endEvent);
    }

    /**
     * Hook that can be overridden (or spied upon in tests) to decide whether a
     * tag should be ignored for the purpose of {@link ElementPath} manipulation.
     *
     * @param tagName the tag name that would be processed
     * @return {@code true} if the tag should be ignored, {@code false} otherwise
     */
    protected boolean shouldIgnoreForElementPath(String tagName) {
        // Default behaviour – do not ignore anything.
        return false;
    }

    /**
     * Allows the test suite to inject a {@link Locator}.
     */
    public void setDocumentLocator(Locator locator) {
        this.documentLocator = locator;
    }

    /**
     * Returns an unmodifiable view of the recorded events.
     */
    public List<SaxEvent> getSaxEventList() {
        return Collections.unmodifiableList(saxEventList);
    }

    /**
     * Returns the most recent event or {@code null} if none have been recorded.
     */
    public SaxEvent getLastEvent() {
        if (saxEventList.isEmpty()) {
            return null;
        }
        return saxEventList.get(saxEventList.size() - 1);
    }

    /**
     * Verify that a normal call to {@code endElement} adds an {@link EndEvent}
     * to the recorder's event list and triggers {@link ElementPath#pop()}.
     */
//     @Test
//     void endElementAddsEndEventAndPopsElementPath() throws Exception {
//         // Arrange ------------------------------------------------------------
//         // Mock the ElementPath so we can verify interaction with it.
//         ElementPath mockedPath = mock(ElementPath.class);
//         SaxEventRecorder recorder = new SaxEventRecorder(context, mockedPath);
//         // Act ----------------------------------------------------------------
//         // Call the method under test. Use arbitrary but consistent values.
//         recorder.endElement("namespace", "local", "qName");
//         // Assert ---------------------------------------------------------------
//         // 1. An EndEvent must have been added.
//         assertEquals(1, recorder.getSaxEventList().size(), "Exactly one event should have been recorded");
//         SaxEvent recorded = recorder.getSaxEventList().get(0);
//         assertTrue(recorded instanceof EndEvent, "The recorded event must be an instance of EndEvent");
//         EndEvent endEvent = (EndEvent) recorded;
//         // Use reflection for the qname field (no public getter in this version)
//         assertAll(() -> assertEquals("namespace", endEvent.getNamespaceURI()), () -> assertEquals("local", endEvent.getLocalName()), () -> assertEquals("qName", getPrivateField(endEvent, "qname", String.class)));
//         // 2. The elementPath.pop() method must have been invoked once.
//         verify(mockedPath, times(1)).pop();
//     }

    /**
     * Verify that when {@code shouldIgnoreForElementPath} returns {@code true},
     * the recorder does NOT call {@link ElementPath#pop()}.
     */
//     @Test
//     void endElementDoesNotPopWhenIgnored() throws Exception {
//         // Arrange ------------------------------------------------------------
//         ElementPath mockedPath = mock(ElementPath.class);
//         // Create a real recorder but spy on it to control the protected method.
//         SaxEventRecorder realRecorder = new SaxEventRecorder(context, mockedPath);
//         SaxEventRecorder recorderSpy = spy(realRecorder);
//         // Force the protected method to return true for the test tag.
//         doReturn(true).when(recorderSpy).shouldIgnoreForElementPath("ignoredTag");
//         // Act ----------------------------------------------------------------
//         recorderSpy.endElement("ns", "ignoredTag", "ignoredTag");
//         // Assert ---------------------------------------------------------------
//         // The EndEvent must still be recorded.
//         assertEquals(1, recorderSpy.getSaxEventList().size(), "EndEvent should still be recorded even when ignored");
//         assertTrue(recorderSpy.getSaxEventList().get(0) instanceof EndEvent, "Recorded event must be an EndEvent");
//         // Verify that pop() was never called.
//         verify(mockedPath, never()).pop();
//     }

    /* --------------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     private static <T> T getPrivateField(Object target, String fieldName, Class<T> type) {
//         try {
//             Field f = target.getClass().getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return (T) f.get(target);
//         } catch (Exception e) {
//             throw new AssertionError("Unable to read field '" + fieldName + "' from " + target, e);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void endElement_Adds_EndEvent_With_NullLocator() {
//         // Arrange
//         ElementPath elementPath = mock(ElementPath.class);
//         SaxEventRecorder recorder = new SaxEventRecorder(context, elementPath);
//         // Act
//         recorder.endElement("http://example.com/ns", "myTag", "myTag");
//         // Assert
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertEquals(1, events.size(), "Exactly one event should be recorded");
//         assertTrue(events.get(0) instanceof EndEvent, "Recorded event must be an EndEvent");
//         EndEvent end = (EndEvent) events.get(0);
//         assertAll("EndEvent fields", () -> assertEquals("http://example.com/ns", getPrivateField(end, "namespaceURI", String.class)), () -> assertEquals("myTag", getPrivateField(end, "localName", String.class)), () -> assertEquals("myTag", getPrivateField(end, "qname", String.class)), () -> assertNull(getPrivateField(end, "locator", Locator.class), "Locator should be null when not set"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void endElement_Adds_EndEvent_With_Locator() {
//         // Arrange
//         ElementPath elementPath = mock(ElementPath.class);
//         SaxEventRecorder recorder = new SaxEventRecorder(context, elementPath);
//         Locator mockLocator = mock(Locator.class);
//         recorder.setDocumentLocator(mockLocator);
//         // Act
//         recorder.endElement("", "", "emptyTag");
//         // Assert
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertEquals(1, events.size(), "One EndEvent should be recorded");
//         EndEvent end = (EndEvent) events.get(0);
//         assertEquals(mockLocator, getPrivateField(end, "locator", Locator.class), "EndEvent must keep the locator that was set on the recorder");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void endElement_ElementPathPop_When_NotIgnored() throws SAXException {
//         // Arrange
//         ElementPath elementPath = mock(ElementPath.class);
//         SaxEventRecorder realRecorder = new SaxEventRecorder(context, elementPath);
//         SaxEventRecorder recorderSpy = spy(realRecorder);
//         // Force the protected method to return false (i.e., not ignored)
//         doReturn(false).when(recorderSpy).shouldIgnoreForElementPath(anyString());
//         // Act
//         recorderSpy.endElement("urn:test", "parent", "parent");
//         // Assert
//         verify(elementPath, times(1)).pop();
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void endElement_ElementPathNoPop_When_Ignored() {
//         // Arrange
//         ElementPath elementPath = mock(ElementPath.class);
//         SaxEventRecorder realRecorder = new SaxEventRecorder(context, elementPath);
//         SaxEventRecorder recorderSpy = spy(realRecorder);
//         // Force the protected method to return true (i.e., ignored)
//         doReturn(true).when(recorderSpy).shouldIgnoreForElementPath(anyString());
//         // Act
//         recorderSpy.endElement("urn:test", "ignoreMe", "ignoreMe");
//         // Assert
//         verify(elementPath, never()).pop();
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void endElement_TagNameResolution_UsesLocalName() {
//         // Arrange
//         ElementPath elementPath = mock(ElementPath.class);
//         SaxEventRecorder recorder = new SaxEventRecorder(context, elementPath);
//         SaxEventRecorder spy = spy(recorder);
//         // Capture the argument passed to shouldIgnoreForElementPath
//         ArgumentCaptor<String> tagCaptor = ArgumentCaptor.forClass(String.class);
//         doReturn(false).when(spy).shouldIgnoreForElementPath(tagCaptor.capture());
//         // Act
//         spy.endElement("urn:test", "localTag", "qTag");
//         // Assert
//         assertEquals("localTag", tagCaptor.getValue(), "When localName is non‑empty, getTagName should return localName");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void endElement_TagNameResolution_UsesQNameWhenLocalEmpty() {
//         // Arrange
//         ElementPath elementPath = mock(ElementPath.class);
//         SaxEventRecorder recorder = new SaxEventRecorder(context, elementPath);
//         SaxEventRecorder spy = spy(recorder);
//         ArgumentCaptor<String> tagCaptor = ArgumentCaptor.forClass(String.class);
//         doReturn(false).when(spy).shouldIgnoreForElementPath(tagCaptor.capture());
//         // Act
//         spy.endElement("urn:test", "", "qTagOnly");
//         // Assert
//         assertEquals("qTagOnly", tagCaptor.getValue(), "When localName is empty, getTagName should fall back to qName");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void endElement_NullParameters_Throws_NullPointerException() {
//         // Arrange
//         ElementPath elementPath = mock(ElementPath.class);
//         SaxEventRecorder recorder = new SaxEventRecorder(context, elementPath);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> recorder.endElement(null, null, null), "Calling endElement with all null arguments should throw NPE");
//     }

//     @ParameterizedTest(name = "[{index}] namespace={0}, local={1}, qName={2}, setLocator={3}")
//     @MethodSource("endEventProvider")
//     void endElement_Parameterized_EndEventCreation(String ns, String local, String qName, boolean setLocator, boolean expectLocatorNull) {
//         // Arrange
//         ElementPath elementPath = mock(ElementPath.class);
//         SaxEventRecorder recorder = new SaxEventRecorder(context, elementPath);
//         Locator locator = null;
//         if (setLocator) {
//             locator = mock(Locator.class);
//             recorder.setDocumentLocator(locator);
//         }
//         // Capture the locator (or null) in a final variable for lambda use
//         final Locator expectedLocator = locator;
//         // Act
//         recorder.endElement(ns, local, qName);
//         // Assert
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertEquals(1, events.size(), "Exactly one EndEvent should be recorded");
//         EndEvent end = (EndEvent) events.get(0);
//         assertAll("EndEvent fields", () -> assertEquals(ns, getPrivateField(end, "namespaceURI", String.class)), () -> assertEquals(local, getPrivateField(end, "localName", String.class)), () -> assertEquals(qName, getPrivateField(end, "qname", String.class)), () -> {
//             Locator actual = getPrivateField(end, "locator", Locator.class);
//             if (expectLocatorNull) {
//                 assertNull(actual, "Locator should be null");
//             } else {
//                 assertEquals(expectedLocator, actual, "Locator must be the one set on the recorder");
//             }
//         });
//     }
}