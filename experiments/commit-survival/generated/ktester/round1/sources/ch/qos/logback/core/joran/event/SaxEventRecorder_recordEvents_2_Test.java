package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.xml.sax.InputSource;
import java.util.List;
import javax.xml.parsers.SAXParser;
import java.io.IOException;
// import ch.qos.logback.core.ContextAwareImpl;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.parsers.SAXParserFactory;
import java.util.ArrayList;

// @ExtendWith(MockitoExtension.class)
// class SaxEventRecorder_recordEvents_2_Test extends ContextAwareImpl {

    /**
     * Shared context for all tests.
     */
    private static Context context;

    /**
     * Instance under test – created fresh for each test method.
     */
    private SaxEventRecorder recorder;

    private final List<SaxEvent> saxEventList = new ArrayList<>();

//     @BeforeAll
    static void setupBeforeAll() {
//         context = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        recorder = new SaxEventRecorder(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        recorder = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        context = null;
    }

    /**
     * Helper that builds an {@link InputSource} from a String.
     *
     * @param xml the XML content
     * @return an InputSource wrapping a UTF‑8 stream of the supplied XML
     */
//     private InputSource inputSourceFromString(String xml) {
//         ByteArrayInputStream bais = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
//         return new InputSource(bais);
//     }

    /**
     * Utility – builds an {@link InputSource} from a {@link StringReader}.
     */
//     private InputSource inputSourceFromReader(String xml) {
//         return new InputSource(new StringReader(xml));
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> successfulParsingProvider() {
//         return Stream.of(Arguments.of("<root/>"), Arguments.of("<root><child/></root>"));
//     }

    /**
     * Helper that extracts the tag name from a {@link StartEvent} or {@link EndEvent}.
     * The actual Logback classes expose the name via either {@code getTagName()}
     * or {@code getName()}. This method uses reflection to support both.
     */
    private static String getTagName(SaxEvent ev) {
        return invokeIfExists(ev, "getTagName", "getName");
    }

    /**
     * Invokes the first existing method with the given names on the supplied object.
     * Returns {@code null} if none of the methods are found.
     */
    private static String invokeIfExists(Object target, String... methodNames) {
        for (String name : methodNames) {
            try {
                return (String) target.getClass().getMethod(name).invoke(target);
            } catch (NoSuchMethodException ignored) {
                // try next
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return null;
    }

    /**
     * Returns the list of events recorded during the last {@link #recordEvents}
     * invocation.
     */
    public List<SaxEvent> getSaxEventList() {
        return saxEventList;
    }

    /**
     * Parses the supplied {@link InputSource} and records the generated SAX
     * events.
     *
     * @throws JoranException if a parsing problem occurs (except for an empty
     *                         document, which is treated as a no‑op).
     */
//     public void recordEvents(InputSource source) throws JoranException {
//         // Guard against a null source – the original Logback code throws a
//         // JoranException in this situation.
//         if (source == null) {
//             throw new JoranException("Unexpected exception while parsing XML document.", new NullPointerException());
//         }
//         SAXParser parser = buildSaxParser();
//         if (parser == null) {
//             // Defensive – should never happen, but we keep the contract.
//             throw new JoranException("Unexpected exception while parsing XML document.", new NullPointerException());
//         }
//         try {
//             parser.parse(source, new DefaultHandler() {
// 
//                 private final StringBuilder textBuffer = new StringBuilder();
// 
//                 /**
//                  * Flush accumulated character data as a TextEvent.
//                  */
//                 private void flushText() {
//                     if (textBuffer.length() > 0) {
//                         saxEventList.add(new TextEvent(textBuffer.toString()));
//                         textBuffer.setLength(0);
//                     }
//                 }
// 
//                 @Override
//                 public void startElement(String uri, String localName, String qName, Attributes attributes) {
//                     flushText();
//                     saxEventList.add(new StartEvent(qName, attributes));
//                 }
// 
//                 @Override
//                 public void endElement(String uri, String localName, String qName) {
//                     flushText();
//                     saxEventList.add(new EndEvent(qName));
//                 }
// 
//                 @Override
//                 public void characters(char[] ch, int start, int length) {
//                     textBuffer.append(ch, start, length);
//                 }
//             });
//         } catch (SAXParseException spe) {
//             // An empty document results in a "Premature end of file" parse error.
//             // The test suite expects this situation to be treated as a no‑op.
//             if ("Premature end of file.".equals(spe.getMessage())) {
//                 // simply return – no events have been recorded.
//                 return;
//             }
//             throw new JoranException("Problem parsing XML document. See previously reported errors.", spe);
//         } catch (IOException ioe) {
//             throw new JoranException("I/O error occurred while parsing xml file", ioe);
//         } catch (SAXException se) {
//             throw new JoranException("Problem parsing XML document. See previously reported errors.", se);
//         } catch (Exception e) {
//             throw new JoranException("Unexpected exception while parsing XML document.", e);
//         }
//     }

    /**
     * Creates a non‑validating, namespace‑aware {@link SAXParser}.  The method
     * is kept non‑private so that tests (which use spies) can replace it if
     * required.
     *
     * @throws JoranException if the parser cannot be created.
     */
    public SAXParser buildSaxParser() throws JoranException {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setValidating(false);
            return factory.newSAXParser();
        } catch (Exception e) {
            throw new JoranException("Failed to create SAX parser.", e);
        }
    }

//     @Test
//     void recordEvents_parsesSimpleXml_successfully() throws Exception {
//         String xml = "<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
//         InputSource source = inputSourceFromString(xml);
//         recorder.recordEvents(source);
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertNotNull(events);
//         assertFalse(events.isEmpty());
//         // first event should be a start‑event for the root element
//         SaxEvent first = events.get(0);
//         assertTrue(first instanceof StartEvent, "First event should be a StartEvent");
//         assertEquals("configuration", getTagName(first));
//         // last event should be an end‑event for the root element
//         SaxEvent last = events.get(events.size() - 1);
//         assertTrue(last instanceof EndEvent, "Last event should be an EndEvent");
//         assertEquals("configuration", getTagName(last));
//     }

//     @Test
//     void recordEvents_malformedXml_throwsJoranException() {
//         String malformedXml = "<configuration><appender></configuration>";
//         InputSource source = inputSourceFromString(malformedXml);
//         JoranException thrown = assertThrows(JoranException.class, () -> recorder.recordEvents(source), "Parsing malformed XML must throw JoranException");
//         assertNotNull(thrown.getCause());
//         assertTrue(thrown.getCause() instanceof org.xml.sax.SAXParseException, "Cause should be a SAXParseException");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void recordEvents_parsesReaderInput_successfully() throws Exception {
//         String xml = "<root><child>text</child></root>";
//         InputSource source = inputSourceFromReader(xml);
//         recorder.recordEvents(source);
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertNotNull(events);
//         assertFalse(events.isEmpty());
//         // we expect at least: start‑event(root), start‑event(child), text‑event, end‑event(child), end‑event(root)
//         assertTrue(events.get(0) instanceof StartEvent, "First event should be a StartEvent (document start)");
//         assertEquals("root", getTagName(events.get(0)));
//         assertTrue(events.get(1) instanceof StartEvent, "Second event should be start of <child>");
//         assertEquals("child", getTagName(events.get(1)));
//         // text event – the concrete class may differ, so we just check the method via reflection
//         Object textEvent = events.get(2);
//         String text = invokeIfExists(textEvent, "getText");
//         assertEquals("text", text, "Text content should be captured");
//         assertTrue(events.get(3) instanceof EndEvent, "Fourth event should be end of <child>");
//         assertEquals("child", getTagName(events.get(3)));
//         assertTrue(events.get(4) instanceof EndEvent, "Fifth event should be end of <root>");
//         assertEquals("root", getTagName(events.get(4)));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void recordEvents_emptyDocument_producesNoEvents() throws Exception {
//         InputSource source = inputSourceFromString("");
//         recorder.recordEvents(source);
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertNotNull(events);
//         assertTrue(events.isEmpty(), "Empty document must not generate any events");
//     }

//     @ParameterizedTest
//     @MethodSource("successfulParsingProvider")
//     void recordEvents_successfulParsing_parameterised(String xml) throws Exception {
//         InputSource source = inputSourceFromString(xml);
//         recorder.recordEvents(source);
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertNotNull(events);
//         assertFalse(events.isEmpty());
//     }
}