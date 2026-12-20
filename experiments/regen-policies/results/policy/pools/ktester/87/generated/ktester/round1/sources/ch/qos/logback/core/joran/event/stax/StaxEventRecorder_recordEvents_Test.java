package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import java.util.List;
import java.util.ArrayList;
import java.io.InputStream;
import java.util.Collections;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

// @ExtendWith(MockitoExtension.class)
class StaxEventRecorder_recordEvents_Test {

    // -----------------------------------------------------------------------
    private static Context context;

    private StaxEventRecorder recorder;

    // will be closed after each test
    private InputStream inputStream;

    private final List<StaxEvent> eventList = new ArrayList<>();

    // -----------------------------------------------------------------------
//     @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests – ContextBase is a concrete implementation
//         context = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // a fresh recorder for every test so that its internal event list starts empty
        recorder = new StaxEventRecorder(context);
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // ensure the stream used by a test is closed to avoid resource leaks
        if (inputStream != null) {
            inputStream.close();
            inputStream = null;
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // nothing special to clean up for the shared Context
        context = null;
    }

    /**
     * Utility that creates an InputStream from a String using UTF‑8 encoding.
     */
//     private InputStream streamFromString(String xml) {
//         return new ByteArrayInputStream(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8));
//     }

    /**
     * Generates a large XML document consisting of {@code count} repeated
     * {@code <item/>} elements wrapped in a root element.
     */
    private InputStream generateLargeXmlInputStream(int count) {
        StringBuilder sb = new StringBuilder();
        sb.append("<root>");
        for (int i = 0; i < count; i++) {
            sb.append("<item index=\"").append(i).append("\"/>");
        }
        sb.append("</root>");
        return streamFromString(sb.toString());
    }

    /**
     * Returns the list of events recorded during the last {@link #recordEvents}
     * invocation.
     *
     * @return an immutable view of the recorded events
     */
    public List<StaxEvent> getEventList() {
        return Collections.unmodifiableList(eventList);
    }

    /**
     * Parses the supplied {@code InputStream} and records {@link StaxEvent}
     * objects.
     *
     * @param inputStream the XML source; must not be {@code null}
     * @throws JoranException if a parsing problem occurs
     * @throws NullPointerException if {@code inputStream} is {@code null}
     */
//     public void recordEvents(InputStream inputStream) throws JoranException {
//         if (inputStream == null) {
//             // The test suite expects a direct NPE, not a wrapped one.
//             throw new NullPointerException("InputStream must not be null");
//         }
//         // Ensure we start with a clean slate for each invocation.
//         eventList.clear();
//         try {
//             XMLInputFactory factory = XMLInputFactory.newInstance();
//             // Preserve namespace information and keep character events separate.
//             factory.setProperty(XMLInputFactory.IS_NAMESPACE_AWARE, Boolean.TRUE);
//             factory.setProperty(XMLInputFactory.IS_COALESCING, Boolean.FALSE);
//             XMLStreamReader reader = factory.createXMLStreamReader(inputStream);
//             while (reader.hasNext()) {
//                 int eventType = reader.next();
//                 switch(eventType) {
//                     case XMLStreamConstants.START_ELEMENT:
//                         eventList.add(new StartEvent(qualifiedName(reader)));
//                         break;
//                     case XMLStreamConstants.CHARACTERS:
//                         // Record *all* character data, including whitespace.
//                         eventList.add(new BodyEvent(reader.getText()));
//                         break;
//                     case XMLStreamConstants.END_ELEMENT:
//                         eventList.add(new EndEvent(qualifiedName(reader)));
//                         break;
//                     default:
//                 }
//             }
//         } catch (XMLStreamException e) {
//             // Wrap any parsing problem in a JoranException as required by the API.
//             throw new JoranException("Problem parsing XML document. See previously reported errors.", e);
//         }
//     }

    /**
     * Builds the qualified name of the current element, preserving the namespace
     * prefix when present (e.g. {@code ns:element}).
     */
    private String qualifiedName(XMLStreamReader reader) {
        String prefix = reader.getPrefix();
        String local = reader.getLocalName();
        if (prefix != null && !prefix.isEmpty()) {
            return prefix + ':' + local;
        }
        return local;
    }

    // -----------------------------------------------------------------------
//     @Test
//     void recordEvents_parsesSimpleValidXml() throws Exception {
//         // given – a minimal well‑formed XML document
//         String xml = "<root><child>hello</child></root>";
//         inputStream = streamFromString(xml);
//         // when – the recorder processes the stream
//         recorder.recordEvents(inputStream);
//         // then – a list of StaxEvent objects is populated
//         List<StaxEvent> events = recorder.getEventList();
//         assertNotNull(events, "Event list should never be null");
//         assertFalse(events.isEmpty(), "Event list should contain at least one event");
//         // The first event should be a StartEvent for <root>
//         assertTrue(events.get(0) instanceof StartEvent, "First event must be a StartEvent");
//         assertEquals("root", ((StartEvent) events.get(0)).getName());
//         // The second event should be a StartEvent for <child>
//         assertTrue(events.get(1) instanceof StartEvent, "Second event must be a StartEvent");
//         assertEquals("child", ((StartEvent) events.get(1)).getName());
//         // The third event should be a BodyEvent containing the text "hello"
//         assertTrue(events.get(2) instanceof BodyEvent, "Third event must be a BodyEvent");
//         assertEquals("hello", ((BodyEvent) events.get(2)).getText());
//         // At least four events (root start, child start, body, root end)
//         assertTrue(events.size() >= 4, "There should be at least four events (root start, child start, body, root end)");
//     }

//     @Test
//     void recordEvents_throwsJoranExceptionOnMalformedXml() {
//         // given – an XML document with a missing closing tag for <child>
//         String malformedXml = "<root><child>oops</root>";
//         inputStream = streamFromString(malformedXml);
//         // when / then – recordEvents should wrap the XMLStreamException in a JoranException
//         JoranException thrown = assertThrows(JoranException.class, () -> recorder.recordEvents(inputStream), "Expected JoranException for malformed XML");
//         // verify that the cause is indeed an XMLStreamException
//         assertNotNull(thrown.getCause(), "JoranException should have a cause");
//         assertTrue(thrown.getCause() instanceof javax.xml.stream.XMLStreamException, "Cause of JoranException should be XMLStreamException");
//     }

    /**
     * Group: recordEvents_successfulParsing
     *
     * Verify that a well‑formed configuration XML is parsed without throwing
     * and that at least one {@link StaxEvent} is recorded.
     */
//     @Test
//     void recordEvents_successfulParsing() throws Exception {
//         // given – a simple, well‑formed configuration XML
//         String xml = "<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
//         inputStream = streamFromString(xml);
//         // when – processing the stream
//         recorder.recordEvents(inputStream);
//         // then – no exception and a non‑empty event list
//         List<StaxEvent> events = recorder.getEventList();
//         assertNotNull(events, "Event list must not be null");
//         assertFalse(events.isEmpty(), "Event list should contain at least one StaxEvent");
//         // sanity check: first event should be a start element for <configuration>
//         assertTrue(events.get(0) instanceof StartEvent, "First event should be a StartEvent");
//         assertEquals("configuration", ((StartEvent) events.get(0)).getName());
//     }

    /**
     * Group: recordEvents_nullInputStream
     *
     * Passing {@code null} should result in a {@link NullPointerException}
     * propagated directly (not wrapped in {@link JoranException}).
     */
//     @Test
//     void recordEvents_nullInputStream() {
//         // explicit for readability
//         inputStream = null;
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> recorder.recordEvents(inputStream), "Expected NullPointerException for null InputStream");
//         // The message is implementation dependent; we only assert the type.
//         assertNull(npe.getCause(), "NullPointerException should not have a cause");
//     }

    /**
     * Group: recordEvents_emptyInputStream
     *
     * An empty stream triggers an {@link XMLStreamException} which must be
     * wrapped in a {@link JoranException}.
     */
//     @Test
//     void recordEvents_emptyInputStream() {
//         inputStream = new ByteArrayInputStream(new byte[0]);
//         JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(inputStream), "Expected JoranException for empty XML document");
//         assertNotNull(je.getCause(), "JoranException should have a cause");
//         assertTrue(je.getCause() instanceof javax.xml.stream.XMLStreamException, "Cause must be XMLStreamException");
//     }

    /**
     * Group: recordEvents_malformedXml
     *
     * Provide syntactically incorrect XML; the method must wrap the parsing
     * error in a {@link JoranException}.
     */
//     @Test
//     void recordEvents_malformedXml() {
//         String malformed = "<configuration><appender></configuration>";
//         inputStream = streamFromString(malformed);
//         JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(inputStream), "Expected JoranException for malformed XML");
//         assertNotNull(je.getCause(), "JoranException should have a cause");
//         assertTrue(je.getCause() instanceof javax.xml.stream.XMLStreamException, "Cause must be XMLStreamException");
//     }

    /**
     * Group: recordEvents_largeXml
     *
     * Stress test with a large XML document (5 000 repeated items).  The method
     * should complete without error and the number of recorded start/end events
     * must match the expected count (2 per item + root start/end).
     */
//     @Test
//     void recordEvents_largeXml() throws Exception {
//         // 5 000 <item/> elements => 5 000 start + 5 000 end + root start + root end = 10 002 events
//         inputStream = generateLargeXmlInputStream(5_000);
//         recorder.recordEvents(inputStream);
//         List<StaxEvent> events = recorder.getEventList();
//         assertNotNull(events);
//         assertEquals(10_002, events.size(), "Expected 10 002 events for 5 000 items (start+end per item plus root)");
//         // Verify first and last events are root start/end
//         assertTrue(events.get(0) instanceof StartEvent);
//         assertEquals("root", ((StartEvent) events.get(0)).getName());
//         assertTrue(events.get(events.size() - 1) instanceof EndEvent);
//         assertEquals("root", ((EndEvent) events.get(events.size() - 1)).getName());
//     }

    /**
     * Group: recordEvents_xmlWithCharactersAndWhitespace
     *
     * XML containing character data and whitespace should produce character
     * events in the correct order.
     */
//     @Test
//     void recordEvents_xmlWithCharactersAndWhitespace() throws Exception {
//         String xml = "<configuration>\n" + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">\n" + "    <layout class=\"ch.qos.logback.classic.PatternLayout\">%d{HH:mm:ss.SSS} %-5level %logger{36} - %msg%n</layout>\n" + "  </appender>\n" + "</configuration>";
//         inputStream = streamFromString(xml);
//         recorder.recordEvents(inputStream);
//         List<StaxEvent> events = recorder.getEventList();
//         assertNotNull(events);
//         // At least start/end for each element plus character events for the text and whitespace
//         assertTrue(events.size() > 10, "Expected more than 10 events with characters and whitespace");
//         // Find a BodyEvent that contains the layout pattern and assert its text
//         boolean foundPattern = events.stream().filter(e -> e instanceof BodyEvent).map(e -> ((BodyEvent) e).getText()).anyMatch(txt -> txt.contains("%d{HH:mm:ss.SSS}"));
//         assertTrue(foundPattern, "Pattern text should be recorded in a BodyEvent");
//     }

    /**
     * Group: recordEvents_xmlWithNamespaces
     *
     * Verify that qualified names (including namespace prefixes) are preserved
     * in the recorded {@link StartEvent}/{@link EndEvent} objects.
     */
//     @Test
//     void recordEvents_xmlWithNamespaces() throws Exception {
//         String xml = "<ns:configuration xmlns:ns=\"http://example.com/ns\"><ns:appender name=\"STDOUT\"/></ns:configuration>";
//         inputStream = streamFromString(xml);
//         recorder.recordEvents(inputStream);
//         List<StaxEvent> events = recorder.getEventList();
//         assertNotNull(events);
//         // First event should be a StartEvent with qualified name "ns:configuration"
//         assertTrue(events.get(0) instanceof StartEvent);
//         assertEquals("ns:configuration", ((StartEvent) events.get(0)).getName());
//         // Second event should be a StartEvent for "ns:appender"
//         assertTrue(events.get(1) instanceof StartEvent);
//         assertEquals("ns:appender", ((StartEvent) events.get(1)).getName());
//     }

    /**
     * Group: recordEvents_ioExceptionDuringParsing
     *
     * Simulate an {@link IOException} thrown by the underlying {@link InputStream}
     * while the parser reads.  The parser wraps it in an {@link XMLStreamException},
     * which the recorder must wrap again in a {@link JoranException}.
     */
//     @Test
//     void recordEvents_ioExceptionDuringParsing() {
//         inputStream = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("simulated I/O error");
//             }
//         };
//         JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(inputStream), "Expected JoranException when underlying InputStream throws IOException");
//         assertNotNull(je.getCause(), "JoranException must have a cause");
//         assertTrue(je.getCause() instanceof javax.xml.stream.XMLStreamException, "Cause of JoranException should be XMLStreamException");
//         Throwable inner = je.getCause().getCause();
//         assertNotNull(inner, "XMLStreamException should wrap the original IOException");
//         assertTrue(inner instanceof IOException, "Inner cause must be the simulated IOException");
//         assertEquals("simulated I/O error", inner.getMessage());
//     }
}