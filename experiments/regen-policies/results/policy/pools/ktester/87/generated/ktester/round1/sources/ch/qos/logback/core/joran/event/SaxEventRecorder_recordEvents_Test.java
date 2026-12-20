package ch.qos.logback.core.joran.event;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.stream.Stream;
import javax.xml.parsers.ParserConfigurationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.joran.spi.JoranException;
import javax.xml.validation.Schema;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_recordEvents_Test {

    /**
     * Shared context for all tests.
     */
    private static Context staticContext;

    /**
     * Instance fields created before each test.
     */
    private Context context;

//     private StatusChecker statusChecker;

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Valid XML Parsing")
    class ValidXmlParsing {

        private static Stream<Arguments> validXmlProvider() {
            return Stream.of(Arguments.of("<configuration><appender name='STDOUT' class='ch.qos.logback.core.ConsoleAppender'><layout class='ch.qos.logback.classic.PatternLayout'><pattern>%msg%n</pattern></layout></appender></configuration>", 7), Arguments.of("<?xml version='1.0'?><root/>", 3));
        }

        @ParameterizedTest(name = "well‑formed XML should produce {1} events")
        @MethodSource("validXmlProvider")
        void shouldParseWellFormedXml(String xml, int expectedEventCount) throws Exception {
            try (InputStream is = xmlStream(xml)) {
                List<SaxEvent> events = recordAndReturnEvents(is);
                assertEquals(expectedEventCount, events.size(), "Unexpected number of SaxEvents recorded");
            }
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Malformed XML Handling")
    class MalformedXmlHandling {

        private static Stream<Arguments> malformedXmlProvider() {
            return Stream.of(Arguments.of("<root><unclosed></root>"), Arguments.of("<root><child></root>"));
        }

        @ParameterizedTest(name = "malformed XML should throw JoranException")
        @MethodSource("malformedXmlProvider")
        void shouldWrapSaxParseException(String xml) {
            InputStream is = xmlStream(xml);
            Exception ex = assertThrows(JoranException.class, () -> recordAndReturnEvents(is));
            assertTrue(ex.getCause() instanceof org.xml.sax.SAXParseException, "Cause should be a SAXParseException");
        }
    }

    /**
     * A minimal {@link javax.xml.parsers.SAXParserFactory} implementation that
     * throws {@link ParserConfigurationException} when {@code newSAXParser()}
     * is invoked.  Used solely for the parser‑configuration‑failure test.
     */
    public static class FailingSAXParserFactory extends javax.xml.parsers.SAXParserFactory {

        @Override
        public javax.xml.parsers.SAXParser newSAXParser() throws ParserConfigurationException {
            throw new ParserConfigurationException("forced failure for testing");
        }

        @Override
        public void setFeature(String name, boolean value) {
            /* no‑op */
        }

        @Override
        public boolean getFeature(String name) {
            return false;
        }

        @Override
        public void setNamespaceAware(boolean awareness) {
            /* no‑op */
        }

        @Override
        public boolean isNamespaceAware() {
            return false;
        }

        @Override
        public void setValidating(boolean validating) {
            /* no‑op */
        }

        @Override
        public boolean isValidating() {
            return false;
        }

        @Override
        public Schema getSchema() {
            return null;
        }

        @Override
        public void setSchema(Schema schema) {
            /* no‑op */
        }

        @Override
        public void setXIncludeAware(boolean state) {
            /* no‑op */
        }

        @Override
        public boolean isXIncludeAware() {
            return false;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A single static context is sufficient for the whole suite.
        staticContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh Context for each test to avoid cross‑test contamination.
        context = new ContextBase();
//         statusChecker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no lingering state.
        context = null;
        statusChecker = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        staticContext = null;
    }

    /**
     * Helper that creates a {@link SaxEventRecorder}, feeds it the XML file
     * identified by {@code filename} (relative to {@code CoreTestConstants.TEST_SRC_PREFIX}),
     * and returns the recorded events.
     */
    private List<SaxEvent> doTest(String filename) throws Exception {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        try (InputStream is = new FileInputStream(CoreTestConstants.TEST_SRC_PREFIX + "input/joran/" + filename)) {
            recorder.recordEvents(is);
        }
        return recorder.getSaxEventList();
    }

    /**
     * Creates a new {@link SaxEventRecorder} bound to the current {@code context},
     * feeds it with the supplied {@code InputStream} and returns the recorded
     * events.
     */
    private List<SaxEvent> recordAndReturnEvents(InputStream is) throws Exception {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(is);
        return recorder.getSaxEventList();
    }

    /**
     * Returns a normal {@link InputStream} containing the given XML string.
     */
    private static InputStream xmlStream(String xml) {
        return new ByteArrayInputStream(xml.getBytes());
    }

    /**
     * Returns an {@link InputStream} that throws an {@link IOException}
     * on any read operation – used to simulate I/O failures.
     */
    private static InputStream failingInputStream() {
        return new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("simulated I/O error");
            }
        };
    }

    @Test
    void testEvent1() throws Exception {
        List<SaxEvent> events = doTest("event1.xml");
        // The original test expects INFO level as the highest status.
        assertEquals(Status.INFO, statusChecker.getHighestLevel(0));
        assertEquals(11, events.size());
    }

    @Test
    void testAmpEvent() throws Exception {
        List<SaxEvent> events = doTest("ampEvent.xml");
        assertEquals(Status.INFO, statusChecker.getHighestLevel(0));
        assertEquals(3, events.size());
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("xxx & yyy", body.getText());
    }

    @Test
    void testInc() throws Exception {
        List<SaxEvent> events = doTest("inc.xml");
        assertEquals(Status.INFO, statusChecker.getHighestLevel(0));
        assertEquals(4, events.size());
        StartEvent start = (StartEvent) events.get(1);
        Attributes attrs = start.getAttributes();
        assertNotNull(attrs);
        assertEquals("1", attrs.getValue("increment"));
    }

    @Test
    void bodyWithSpacesAndQuotes() throws Exception {
        List<SaxEvent> events = doTest("spacesAndQuotes.xml");
        assertEquals(3, events.size());
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("[x][x] \"xyz\"%n", body.getText());
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Empty InputStream should result in JoranException wrapping IOException")
    void emptyInputShouldThrow() {
        InputStream empty = xmlStream("");
        Exception ex = assertThrows(JoranException.class, () -> recordAndReturnEvents(empty));
        assertTrue(ex.getCause() instanceof IOException, "Cause should be an IOException for empty input");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Whitespace‑only content should be treated as malformed XML")
    void whitespaceOnlyShouldThrow() {
        InputStream ws = xmlStream("   \n\t  ");
        Exception ex = assertThrows(JoranException.class, () -> recordAndReturnEvents(ws));
        assertTrue(ex.getCause() instanceof org.xml.sax.SAXParseException, "Cause should be a SAXParseException for whitespace‑only input");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Include element is recorded but special handling is ignored")
    void includeElementIsRecorded() throws Exception {
        String xml = "<configuration><include file='other.xml'/></configuration>";
        try (InputStream is = xmlStream(xml)) {
            List<SaxEvent> events = recordAndReturnEvents(is);
            // startDocument + startElement(configuration) + startElement(include) + endElement(include) + endElement(configuration) + endDocument
            assertEquals(6, events.size(), "Expected 6 events when an <include> element is present");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("CDATA sections should be recorded as character events")
    void cdataSectionIsHandled() throws Exception {
        String xml = "<root><![CDATA[Some <cdata> content]]></root>";
        try (InputStream is = xmlStream(xml)) {
            List<SaxEvent> events = recordAndReturnEvents(is);
            assertEquals(5, events.size(), "CDATA should result in a single characters event");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Comments are ignored and do not generate SaxEvents")
    void commentsAreIgnored() throws Exception {
        String xml = "<root><!-- This is a comment --><child/></root>";
        try (InputStream is = xmlStream(xml)) {
            List<SaxEvent> events = recordAndReturnEvents(is);
            // startDocument, startElement(root), startElement(child), endElement(child), endElement(root), endDocument
            assertEquals(6, events.size(), "Comments should not produce any SaxEvent");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Qualified names with namespaces are recorded correctly")
    void namespaceQualifiedElements() throws Exception {
        String xml = "<ns:root xmlns:ns='http://example.com'><ns:child/></ns:root>";
        try (InputStream is = xmlStream(xml)) {
            List<SaxEvent> events = recordAndReturnEvents(is);
            assertEquals(6, events.size(), "Namespace‑qualified elements should be recorded");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("IOException from InputStream should be wrapped in JoranException")
    void ioExceptionFromStreamIsWrapped() {
        InputStream bad = failingInputStream();
        Exception ex = assertThrows(JoranException.class, () -> recordAndReturnEvents(bad));
        assertTrue(ex.getCause() instanceof IOException, "Cause should be the simulated IOException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Passing null InputStream should raise NullPointerException")
    void nullInputStreamThrowsNPE() {
        assertThrows(NullPointerException.class, () -> recordAndReturnEvents(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Recorder should clear previous events on subsequent calls")
    void multipleCallsResetState() throws Exception {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // First call
        try (InputStream first = xmlStream("<first/>")) {
            recorder.recordEvents(first);
            List<SaxEvent> firstEvents = recorder.getSaxEventList();
            assertEquals(3, firstEvents.size(), "First document should produce 3 events");
        }
        // Second call – the internal list must be cleared before recording
        try (InputStream second = xmlStream("<second><inner/></second>")) {
            recorder.recordEvents(second);
            List<SaxEvent> secondEvents = recorder.getSaxEventList();
            assertEquals(6, secondEvents.size(), "Second document should produce 6 events after reset");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Entity references are resolved in character data")
    void entityReferenceIsResolved() throws Exception {
        String xml = "<root>Tom &amp; Jerry</root>";
        try (InputStream is = xmlStream(xml)) {
            List<SaxEvent> events = recordAndReturnEvents(is);
            assertEquals(4, events.size(), "Entity reference should be resolved to a single characters event");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Mixed content (text + child elements) is handled correctly")
    void mixedContentIsHandled() throws Exception {
        String xml = "<root>Start<child/>Middle</root>";
        try (InputStream is = xmlStream(xml)) {
            List<SaxEvent> events = recordAndReturnEvents(is);
            assertEquals(7, events.size(), "Mixed content should generate separate character events around child element");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("ParserConfigurationException should be wrapped in JoranException")
    void parserConfigurationFailureIsWrapped() {
        // Force the SAXParserFactory to throw a ParserConfigurationException.
        // This is achieved by setting a custom factory via the system property.
        String originalFactory = System.getProperty("javax.xml.parsers.SAXParserFactory");
        System.setProperty("javax.xml.parsers.SAXParserFactory", FailingSAXParserFactory.class.getName());
        try {
            InputStream is = xmlStream("<root/>");
            Exception ex = assertThrows(JoranException.class, () -> recordAndReturnEvents(is));
            assertTrue(ex.getCause() instanceof ParserConfigurationException, "Cause should be ParserConfigurationException");
        } finally {
            // Restore original property to avoid side‑effects for other tests.
            if (originalFactory != null) {
                System.setProperty("javax.xml.parsers.SAXParserFactory", originalFactory);
            } else {
                System.clearProperty("javax.xml.parsers.SAXParserFactory");
            }
        }
    }
}