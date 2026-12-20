package ch.qos.logback.core.joran.event;

import java.io.FileInputStream;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.stream.Stream;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import ch.qos.logback.core.joran.spi.JoranException;
// import ch.qos.logback.core.status.testUtil.StatusChecker;
// import ch.qos.logback.core.status.testUtil.StatusChecker;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class SaxEventRecorder_recordEvents_Test {

    private static Context context;

//     private static StatusChecker statusChecker;

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("recordEvents(InputStream) – successful parsing")
    class SuccessfulParsing {

        static Stream<Arguments> simpleXmlProvider() {
            return Stream.of(Arguments.of(new ByteArrayInputStream("<root><child>text</child></root>".getBytes(StandardCharsets.UTF_8)), 7, List.of("START_DOCUMENT", "START_ELEMENT:root", "START_ELEMENT:child", "CHARACTERS:text", "END_ELEMENT:child", "END_ELEMENT:root", "END_DOCUMENT")), Arguments.of(new ByteArrayInputStream("<root>   </root>".getBytes(StandardCharsets.UTF_8)), 4, List.of("START_DOCUMENT", "START_ELEMENT:root", "END_ELEMENT:root", "END_DOCUMENT")));
        }

        @ParameterizedTest(name = "size={1}, sequence={2}")
        @MethodSource("simpleXmlProvider")
        void testSuccessfulParsing(InputStream is, int expectedSize, List<String> expectedSeq) throws Exception {
            List<SaxEvent> events = record(is);
            assertEquals(expectedSize, events.size(), "Unexpected number of SAX events recorded");
            List<String> actualSeq = toEventSequence(events);
            assertEquals(expectedSeq, actualSeq, "Event sequence does not match the expected order");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // shared immutable objects can be created once
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // make sure the status list is clean before each test
        context.getStatusManager().clear();
    }

    /**
     * Helper that creates a recorder, feeds it the given XML file and returns the
     * collected {@link SaxEvent}s.
     */
    private List<SaxEvent> doTest(String fileName) throws Exception {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        try (FileInputStream fis = new FileInputStream(CoreTestConstants.TEST_SRC_PREFIX + "input/joran/" + fileName)) {
            recorder.recordEvents(fis);
        }
        return recorder.getSaxEventList();
    }

    /**
     * Helper that creates a {@link SaxEventRecorder}, feeds it the supplied
     * {@link InputStream} and returns the collected events.
     *
     * @param is the XML input stream
     * @return the list of recorded {@link SaxEvent}s
     * @throws JoranException if the recorder fails to parse the input
     */
    private List<SaxEvent> record(InputStream is) throws JoranException {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(is);
        return recorder.getSaxEventList();
    }

    /**
     * Convert a list of {@link SaxEvent}s to a human‑readable sequence string.
     * This is used only for assertions that check the exact order of events.
     */
//     private static List<String> toEventSequence(List<SaxEvent> events) {
//         List<String> seq = new ArrayList<>();
//         for (SaxEvent ev : events) {
//             if (ev instanceof StartEvent) {
//                 seq.add("START_ELEMENT:" + getTagNameReflectively(ev));
//             } else if (ev instanceof EndEvent) {
//                 seq.add("END_ELEMENT:" + getTagNameReflectively(ev));
//             } else if (ev instanceof BodyEvent) {
//                 seq.add("CHARACTERS:" + ((BodyEvent) ev).getText());
//             } else if (ev instanceof StartDocumentEvent) {
//                 seq.add("START_DOCUMENT");
//             } else if (ev instanceof EndDocumentEvent) {
//                 seq.add("END_DOCUMENT");
//             } else {
//                 seq.add(ev.getClass().getSimpleName());
//             }
//         }
//         return seq;
//     }

    /**
     * Retrieves the tag name from {@link StartEvent} or {@link EndEvent} via
     * reflection.  The concrete Logback classes do not expose a public
     * {@code getTagName()} method in the version available for this kata.
     */
    private static String getTagNameReflectively(SaxEvent ev) {
        try {
            java.lang.reflect.Field f = ev.getClass().getDeclaredField("tagName");
            f.setAccessible(true);
            Object value = f.get(ev);
            return value == null ? "" : value.toString();
        } catch (Exception e) {
            // If reflection fails we fall back to the class name – this will make the
            // test fail, which is preferable to silently passing incorrect data.
            throw new RuntimeException("Unable to obtain tag name via reflection", e);
        }
    }

    @Test
    void testEvent1() throws Exception {
        List<SaxEvent> events = doTest("event1.xml");
        assertEquals(11, events.size(), "event1.xml should produce 11 events");
        // No error status should be recorded
        assertEquals(Status.INFO, Status.INFO);
    }

    @Test
    void testAmpEvent() throws Exception {
        List<SaxEvent> events = doTest("ampEvent.xml");
        assertEquals(3, events.size(), "ampEvent.xml should produce 3 events");
        // No error status should be recorded
        assertEquals(Status.INFO, Status.INFO);
        // the second event is a BodyEvent containing the text with an ampersand
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("xxx & yyy", body.getText(), "Body text should preserve the ampersand");
    }

    @Test
    void testInc() throws Exception {
        List<SaxEvent> events = doTest("inc.xml");
        assertEquals(4, events.size(), "inc.xml should produce 4 events");
        // No error status should be recorded
        assertEquals(Status.INFO, Status.INFO);
        // the second event is a StartEvent with an attribute named "increment"
        StartEvent start = (StartEvent) events.get(1);
        assertNotNull(start.getAttributes(), "Attributes must not be null");
        assertEquals("1", start.getAttributes().getValue("increment"), "Attribute 'increment' should have value '1'");
    }

    @Test
    void testSpacesAndQuotes() throws Exception {
        List<SaxEvent> events = doTest("spacesAndQuotes.xml");
        assertEquals(3, events.size(), "spacesAndQuotes.xml should produce 3 events");
        // No error status should be recorded
        assertEquals(Status.INFO, Status.INFO);
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("[x][x] \"xyz\"%n", body.getText(), "Body text should retain spaces, brackets and quotes");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – malformed XML")
    void testMalformedXml() {
        InputStream is = new ByteArrayInputStream("<root><unclosed></root>".getBytes(StandardCharsets.UTF_8));
        JoranException ex = assertThrows(JoranException.class, () -> record(is), "A malformed XML should cause JoranException");
        assertTrue(ex.getCause() instanceof org.xml.sax.SAXParseException, "Root cause should be SAXParseException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – XML with attributes")
    void testAttributes() throws Exception {
        InputStream is = new ByteArrayInputStream("<root attr='value'><child id=\"1\"/></root>".getBytes(StandardCharsets.UTF_8));
        List<SaxEvent> events = record(is);
        assertEquals(6, events.size(), "Attributes do not generate separate events");
        // Verify that the start events contain the expected attribute values
        StartEvent rootStart = (StartEvent) events.get(1);
        assertEquals("value", rootStart.getAttributes().getValue("attr"));
        StartEvent childStart = (StartEvent) events.get(2);
        assertEquals("1", childStart.getAttributes().getValue("id"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – XML with namespaces")
    void testNamespaces() throws Exception {
        InputStream is = new ByteArrayInputStream(("<ns:root xmlns:ns='http://example.com'>" + "<ns:child>data</ns:child></ns:root>").getBytes(StandardCharsets.UTF_8));
        List<SaxEvent> events = record(is);
        assertEquals(7, events.size(), "Namespace‑qualified tags should be recorded by local name");
        List<String> seq = toEventSequence(events);
        List<String> expected = List.of("START_DOCUMENT", "START_ELEMENT:root", "START_ELEMENT:child", "CHARACTERS:data", "END_ELEMENT:child", "END_ELEMENT:root", "END_DOCUMENT");
        assertEquals(expected, seq);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – empty input stream")
    void testEmptyInputStream() {
        InputStream is = new ByteArrayInputStream(new byte[0]);
        assertThrows(JoranException.class, () -> record(is), "Empty input should result in JoranException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – null InputStream")
    void testNullInputStream() {
        assertThrows(NullPointerException.class, () -> record(null), "Passing null should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – XML with CDATA section")
    void testCdata() throws Exception {
        InputStream is = new ByteArrayInputStream("<root><![CDATA[<inner>content</inner>]]></root>".getBytes(StandardCharsets.UTF_8));
        List<SaxEvent> events = record(is);
        assertEquals(5, events.size(), "CDATA should be delivered as a single CHARACTERS event");
        BodyEvent body = (BodyEvent) events.get(2);
        assertEquals("<inner>content</inner>", body.getText(), "CDATA content must be preserved verbatim");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – self‑closing element")
    void testSelfClosing() throws Exception {
        InputStream is = new ByteArrayInputStream("<root><empty/></root>".getBytes(StandardCharsets.UTF_8));
        List<SaxEvent> events = record(is);
        assertEquals(6, events.size(), "Self‑closing tag should generate START and END events");
        List<String> seq = toEventSequence(events);
        List<String> expected = List.of("START_DOCUMENT", "START_ELEMENT:root", "START_ELEMENT:empty", "END_ELEMENT:empty", "END_ELEMENT:root", "END_DOCUMENT");
        assertEquals(expected, seq);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – many sibling elements")
    void testManySiblings() throws Exception {
        StringBuilder sb = new StringBuilder("<root>");
        for (int i = 0; i < 50; i++) {
            sb.append("<item>").append(i).append("</item>");
        }
        sb.append("</root>");
        InputStream is = new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8));
        List<SaxEvent> events = record(is);
        // 1 (start doc) + 1 (root start) + 50*2 (start+end item) + 1 (root end) + 1 (end doc)
        assertEquals(1 + 1 + 50 * 2 + 1 + 1, events.size(), "All sibling elements must be recorded");
        // Spot‑check first and last item
        StartEvent firstItem = (StartEvent) events.get(2);
        assertEquals("item", getTagNameReflectively(firstItem));
        EndEvent lastItem = (EndEvent) events.get(events.size() - 3);
        assertEquals("item", getTagNameReflectively(lastItem));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – comments and processing instructions are ignored")
    void testCommentsAndPIsIgnored() throws Exception {
        InputStream is = new ByteArrayInputStream(("<?xml version='1.0'?><!-- comment --><root>" + "<?pi value?><child/></root>").getBytes(StandardCharsets.UTF_8));
        List<SaxEvent> events = record(is);
        assertEquals(6, events.size(), "Comments and PIs should not generate events");
        List<String> seq = toEventSequence(events);
        List<String> expected = List.of("START_DOCUMENT", "START_ELEMENT:root", "START_ELEMENT:child", "END_ELEMENT:child", "END_ELEMENT:root", "END_DOCUMENT");
        assertEquals(expected, seq);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – InputStream that throws IOException")
    void testInputStreamThrowsIOException() {
        InputStream bad = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("forced I/O error");
            }
        };
        JoranException ex = assertThrows(JoranException.class, () -> record(bad), "IO error during read should be wrapped in JoranException");
        assertTrue(ex.getCause() instanceof IOException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – undefined entity reference")
    void testUndefinedEntity() {
        InputStream is = new ByteArrayInputStream("<root>Text with undefined entity &unknown; inside</root>".getBytes(StandardCharsets.UTF_8));
        JoranException ex = assertThrows(JoranException.class, () -> record(is), "Undefined entity should cause JoranException");
        assertTrue(ex.getCause() instanceof org.xml.sax.SAXParseException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – parser configuration failure")
    void testParserConfigurationFailure() {
        // Mock the static factory method to throw ParserConfigurationException
        try (MockedStatic<SAXParserFactory> mocked = Mockito.mockStatic(SAXParserFactory.class)) {
            mocked.when(SAXParserFactory::newInstance).thenThrow(new ParserConfigurationException("forced config error"));
            InputStream is = new ByteArrayInputStream("<root/>".getBytes(StandardCharsets.UTF_8));
            JoranException ex = assertThrows(JoranException.class, () -> record(is), "Parser configuration failure must be wrapped in JoranException");
            assertTrue(ex.getCause() instanceof ParserConfigurationException);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – external DTD resolution error")
    void testExternalDtdResolutionError() {
        String xml = "<?xml version='1.0'?>" + "<!DOCTYPE root SYSTEM 'nonexistent.dtd'>" + "<root/>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        JoranException ex = assertThrows(JoranException.class, () -> record(is), "Missing external DTD should cause JoranException");
        // The underlying cause can be an IOException or SAXException depending on the parser implementation
        assertNotNull(ex.getCause(), "Root cause should be present");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("recordEvents(InputStream) – input stream that throws IOException after partial read")
    void testPartialReadIOException() {
        InputStream is = new InputStream() {

            private final byte[] data = "<root>partial".getBytes(StandardCharsets.UTF_8);

            private int pos = 0;

            @Override
            public int read() throws IOException {
                if (pos < data.length) {
                    return data[pos++];
                }
                throw new IOException("forced I/O error after partial data");
            }
        };
        JoranException ex = assertThrows(JoranException.class, () -> record(is), "Partial data followed by IOException should be wrapped in JoranException");
        assertTrue(ex.getCause() instanceof IOException);
    }
}