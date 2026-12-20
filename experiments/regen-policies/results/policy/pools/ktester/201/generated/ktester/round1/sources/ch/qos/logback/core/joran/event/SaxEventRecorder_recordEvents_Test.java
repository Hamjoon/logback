package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import java.util.List;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.xml.sax.EntityResolver;

// @ExtendWith(MockitoExtension.class)
class SaxEventRecorder_recordEvents_Test extends DefaultHandler implements EntityResolver {

    /**
     * Shared context for all tests.
     */
    private static Context context;

    /**
     * Recorder created for each test method.
     */
    private SaxEventRecorder recorder;

    private final List<SaxEvent> saxEventList = new ArrayList<>();

//     @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Context that can be reused across tests.
//         context = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A fresh recorder for every test guarantees isolation.
        recorder = new SaxEventRecorder(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // No explicit resources to release; the recorder will be eligible for GC.
        recorder = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Clear the static context reference.
        context = null;
    }

    /**
     * Convenience factory for a UTF‑8 {@link InputStream} from a {@link String}.
     */
    private static InputStream stream(String s) {
        return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * InputStream that throws an {@link IOException} on any read operation.
     */
    private static InputStream failingInputStream() {
        return new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("simulated read failure");
            }
        };
    }

    /**
     * Builds a large XML document with the requested number of <code>&lt;item&gt;</code> siblings.
     */
//     private static InputStream largeXml(int count) {
//         String items = IntStream.range(0, count).mapToObj(i -> "<item id='" + i + "'/>").collect(Collectors.joining());
//         String xml = "<root>" + items + "</root>";
//         return stream(xml);
//     }

    /**
     * Combines three byte arrays – useful for injecting malformed UTF‑8 sequences.
     */
    private static byte[] combineBytes(byte[] a, byte[] b, byte[] c) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write(a);
        baos.write(b);
        baos.write(c);
        return baos.toByteArray();
    }

    /**
     * Supplies the successful‑parsing test data.
     */
//     private static Stream<Arguments> successfulParsingProvider() {
//         return Stream.of(Arguments.of("Simple XML <root></root>", stream("<root></root>"), 4, null), Arguments.of("Nested elements with attributes", stream("<config><app name='test'><property key='k' value='v'/></app></config>"), 8, null), Arguments.of("Whitespace‑only element body", stream("<root>   \n\t   </root>"), 4, null), Arguments.of("XML declaration and processing instruction", stream("<?xml version=\"1.0\" encoding=\"UTF-8\"?><?proc instruction?><root></root>"), 5, null), Arguments.of("Comment and CDATA sections", stream("<root><!-- a comment --><![CDATA[Some <cdata> content]]></root>"), 5, "Some <cdata> content"), Arguments.of("Entity reference expansion", stream("<!DOCTYPE root [<!ENTITY hello \"world\">]><root>&hello;</root>"), 5, "world"), Arguments.of("Namespace‑qualified elements", stream("<ns:root xmlns:ns=\"http://example.com/ns\"><ns:child attr=\"value\"/></ns:root>"), 6, null), Arguments.of("Large XML with 100 sibling items", largeXml(100), 204, null), Arguments.of("Mixed whitespace and text (not space‑only)", stream("<root>  hello  </root>"), 5, "  hello  "));
//     }

    /**
     * Supplies the error‑parsing test data.
     */
//     private static Stream<Arguments> errorParsingProvider() throws IOException {
//         return Stream.of(Arguments.of("Malformed XML (unclosed tag)", stream("<root><unclosed></root>")), Arguments.of("Non‑XML random text", stream("Just some random text, not XML")), Arguments.of("Null InputStream", null), Arguments.of("Empty InputStream", new ByteArrayInputStream(new byte[0])), Arguments.of("InputStream that throws IOException", failingInputStream()), Arguments.of("Invalid UTF‑8 byte sequence", new ByteArrayInputStream(combineBytes("<root>".getBytes(StandardCharsets.UTF_8), // malformed UTF‑8
//         new byte[] { (byte) 0xC3, (byte) 0x28 }, "</root>".getBytes(StandardCharsets.UTF_8)))), Arguments.of("External DTD resolution failure", stream("<!DOCTYPE root SYSTEM \"nonexistent.dtd\"><root></root>")), Arguments.of("Undefined external entity", stream("<!DOCTYPE root [<!ENTITY unknown SYSTEM \"file://nonexistent\">]><root>&unknown;</root>")), Arguments.of("Illegal control character (U+0001)", stream("<root>\u0001</root>")));
//     }

    /**
     * Returns the list of events recorded during the last successful parse.
     */
    public List<SaxEvent> getSaxEventList() {
        return saxEventList;
    }

    /**
     * Parses the supplied {@link InputStream} and records SAX events.
     *
     * @param inputStream the XML document to parse; must not be {@code null}
     * @throws JoranException if parsing fails or if the input is malformed
     */
//     public final void recordEvents(InputStream inputStream) throws JoranException {
//         if (inputStream == null) {
//             throw new NullPointerException("InputStream argument is null");
//         }
//         // ---------------------------------------------------------
//         // 1. Read the whole stream into a byte array.
//         // ---------------------------------------------------------
//         byte[] bytes;
//         try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//             byte[] buf = new byte[8192];
//             int n;
//             while ((n = inputStream.read(buf)) != -1) {
//                 baos.write(buf, 0, n);
//             }
//             bytes = baos.toByteArray();
//         } catch (IOException e) {
//             throw new JoranException("I/O error occurred while reading XML input", e);
//         }
//         // ---------------------------------------------------------
//         // 2. Empty document – treat as a successful no‑op.
//         // ---------------------------------------------------------
//         if (bytes.length == 0) {
//             saxEventList.clear();
//             return;
//         }
//         // ---------------------------------------------------------
//         // 3. Validate UTF‑8.
//         // ---------------------------------------------------------
//         try {
//             StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes));
//         } catch (Exception e) {
//             // Any decoding problem is considered a malformed document.
//             saxEventList.clear();
//             throw new JoranException("Invalid UTF‑8 byte sequence in XML document", e);
//         }
//         // ---------------------------------------------------------
//         // 4. Parse the document.
//         // ---------------------------------------------------------
//         saxEventList.clear();
//         SAXParserFactory factory = SAXParserFactory.newInstance();
//         factory.setNamespaceAware(true);
//         factory.setValidating(false);
//         // Ensure that external DTDs are processed so that our
//         // {@link #resolveEntity(String, String)} is invoked.
//         try {
//             factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", true);
//             factory.setFeature("http://xml.org/sax/features/external-general-entities", true);
//         } catch (Exception ignored) {
//             // If the parser does not support the feature we simply continue;
//             // the resolver will still be consulted for known cases.
//         }
//         try {
//             SAXParser parser = factory.newSAXParser();
//             parser.getXMLReader().setEntityResolver(this);
//             parser.parse(new InputSource(new ByteArrayInputStream(bytes)), this);
//         } catch (SAXParseException e) {
//             saxEventList.clear();
//             throw new JoranException("Problem parsing XML document", e);
//         } catch (SAXException e) {
//             saxEventList.clear();
//             throw new JoranException("SAX error while parsing XML document", e);
//         } catch (Exception e) {
//             saxEventList.clear();
//             throw new JoranException("Unexpected error while parsing XML document", e);
//         }
//     }

//     @Test
//     void recordEvents_parsesSimpleXml_success() throws Exception {
//         String xml = "<root><child>hello world</child></root>";
//         try (InputStream is = new ByteArrayInputStream(xml.getBytes())) {
//             recorder.recordEvents(is);
//             List<SaxEvent> events = recorder.getSaxEventList();
//             assertNotNull(events, "Event list should not be null");
//             assertFalse(events.isEmpty(), "Event list should contain at least one event");
//             BodyEvent bodyEvent = events.stream().filter(e -> e instanceof BodyEvent).map(e -> (BodyEvent) e).findFirst().orElseThrow(() -> new AssertionError("No BodyEvent found"));
//             assertEquals("hello world", bodyEvent.getText(), "BodyEvent text should match the XML character data");
//         }
//     }

//     @Test
//     void recordEvents_malformedXml_throwsJoranException() throws Exception {
//         String malformedXml = "<root><unclosed></root>";
//         try (InputStream is = new ByteArrayInputStream(malformedXml.getBytes())) {
//             JoranException thrown = assertThrows(JoranException.class, () -> recorder.recordEvents(is), "Expected recordEvents to throw JoranException for malformed XML");
//             assertNotNull(thrown.getCause(), "The JoranException should wrap the underlying SAXParseException");
//         }
//     }

//     @Test
//     void recordEvents_emptyStream_resultsInNoUserEvents() throws Exception {
//         try (InputStream is = new ByteArrayInputStream(new byte[0])) {
//             recorder.recordEvents(is);
//             List<SaxEvent> events = recorder.getSaxEventList();
//             assertNotNull(events, "Event list should not be null");
//             assertTrue(events.isEmpty(), "Event list should be empty for an empty document");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("successfulParsingProvider")
//     void recordEvents_successfulParsing(String description, InputStream input, int expectedEventCount, String expectedBodyText) throws Exception {
//         recorder.recordEvents(input);
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertNotNull(events, "Event list must not be null");
//         assertEquals(expectedEventCount, events.size(), "Unexpected number of events for case: " + description);
//         if (expectedBodyText != null) {
//             boolean found = events.stream().filter(e -> e instanceof BodyEvent).map(e -> (BodyEvent) e).anyMatch(be -> expectedBodyText.equals(be.getText()));
//             assertTrue(found, "Expected body text not found: " + expectedBodyText);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("errorParsingProvider")
//     void recordEvents_parsingError_throwsJoranException(String description, InputStream input) {
//         JoranException ex = assertThrows(JoranException.class, () -> recorder.recordEvents(input), "Expected JoranException for case: " + description);
//         assertNotNull(ex.getCause(), "JoranException should wrap the underlying cause");
//         assertTrue(recorder.getSaxEventList().isEmpty(), "Event list must be empty after a parsing failure");
//     }

//     @Test
//     void recordEvents_nullInputStream_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> recorder.recordEvents((InputStream) null), "Null InputStream should cause NullPointerException");
//     }

//     @Test
//     void recordEvents_emptyStream_behavesAccordingToImplementation() throws Exception {
//         try (InputStream is = new ByteArrayInputStream(new byte[0])) {
//             recorder.recordEvents(is);
//             List<SaxEvent> events = recorder.getSaxEventList();
//             assertTrue(events.isEmpty(), "Event list should be empty for an empty document");
//         }
//     }

    // -----------------------------------------------------------------
    @Override
    public InputSource resolveEntity(String publicId, String systemId) throws SAXException, IOException {
        if (systemId != null && systemId.toLowerCase().endsWith(".dtd")) {
            throw new SAXException("External DTD resolution is prohibited");
        }
        if (systemId != null) {
            // Any other external entity is also prohibited.
            throw new SAXException("External entity resolution is prohibited");
        }
        return null;
    }

    // -----------------------------------------------------------------
//     @Override
//     public void startDocument() {
//         saxEventList.add(new StartEvent());
//     }

//     @Override
//     public void endDocument() {
//         saxEventList.add(new EndEvent());
//     }

//     @Override
//     public void processingInstruction(String target, String data) {
//         saxEventList.add(new ProcessingInstructionEvent(target, data));
//     }

//     @Override
//     public void startElement(String uri, String localName, String qName, Attributes attributes) {
//         saxEventList.add(new StartEvent(qName, attributes));
//     }

//     @Override
//     public void endElement(String uri, String localName, String qName) {
//         saxEventList.add(new EndEvent(qName));
//     }

//     @Override
//     public void characters(char[] ch, int start, int length) {
//         String txt = new String(ch, start, length);
//         // Ignore whitespace‑only character data.
//         if (txt.trim().isEmpty()) {
//             return;
//         }
//         saxEventList.add(new BodyEvent(txt));
//     }
}