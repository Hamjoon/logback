package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import java.io.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import javax.xml.parsers.SAXParser;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_recordEvents_2_Test {

    private Context context;

    /* ---------------------------------------------------------------------- */
    private static class TestableSaxEventRecorder extends SaxEventRecorder {

        private final SAXParser parserToReturn;

        private final JoranException exceptionToThrow;

        TestableSaxEventRecorder(Context ctx, SAXParser parser) {
            super(ctx);
            this.parserToReturn = parser;
            this.exceptionToThrow = null;
        }

        TestableSaxEventRecorder(Context ctx, JoranException je) {
            super(ctx);
            this.parserToReturn = null;
            this.exceptionToThrow = je;
        }

        // The original SaxEventRecorder does not declare a method named buildSaxParser()
        // with the same signature, so we simply provide this helper without @Override.
        protected SAXParser buildSaxParser() throws JoranException {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return parserToReturn;
        }
    }

    /* ---------------------------------------------------------------------- */
    private static class FailingInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("forced failure for test");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test
        context = new ContextBase();
    }

    /**
     * Simple happy‑path test: a well‑formed XML document should be parsed and at least one
     * {@link SaxEvent} should be recorded.
     */
    @Test
    void recordEvents_successfulParse() throws Exception {
        // given
        String xml = "<root><child/></root>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes()));
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // when
        recorder.recordEvents(source);
        // then
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events, "event list must not be null");
        assertFalse(events.isEmpty(), "event list should contain at least one event");
    }

    /**
     * When the underlying {@link InputStream} throws an {@link IOException},
     * {@link SaxEventRecorder#recordEvents(InputSource)} must wrap it into a {@link JoranException}
     * with an appropriate message.
     */
    @Test
    void recordEvents_ioException_isWrapped() throws Exception {
        // given
        InputSource source = new InputSource(new FailingInputStream());
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(source), "Expected JoranException because the InputStream fails");
        assertTrue(je.getMessage().contains("I/O error occurred while parsing xml file"));
        assertTrue(je.getCause() instanceof IOException);
    }

    /**
     * When the XML is malformed, the SAX parser throws a {@link SAXParseException}.
     * The recorder should translate it into a {@link JoranException} with a specific message.
     */
    @Test
    void recordEvents_malformedXml_throwsJoranException() throws Exception {
        // given: missing closing tag for <child>
        String malformedXml = "<root><child></root>";
        InputSource source = new InputSource(new ByteArrayInputStream(malformedXml.getBytes()));
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(source), "Expected JoranException because XML is malformed");
        assertTrue(je.getMessage().contains("Problem parsing XML document"));
        assertTrue(je.getCause() instanceof SAXParseException);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void recordEvents_saxException_isWrapped() throws Exception {
        // given
        SAXParser mockParser = mock(SAXParser.class);
        doThrow(new SAXException("forced SAXException")).when(mockParser).parse(any(InputSource.class), any(DefaultHandler.class));
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder(context, mockParser);
        InputSource source = new InputSource(new ByteArrayInputStream("<root/>".getBytes()));
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(source));
        assertTrue(je.getMessage().contains("Problem parsing XML document"));
        assertTrue(je.getCause() instanceof SAXException);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void recordEvents_genericException_isWrapped() throws Exception {
        // given
        SAXParser mockParser = mock(SAXParser.class);
        doThrow(new RuntimeException("forced runtime")).when(mockParser).parse(any(InputSource.class), any(DefaultHandler.class));
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder(context, mockParser);
        InputSource source = new InputSource(new ByteArrayInputStream("<root/>".getBytes()));
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(source));
        assertTrue(je.getMessage().contains("Unexpected exception while parsing XML document"));
        assertTrue(je.getCause() instanceof RuntimeException);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void recordEvents_nullInputSource_isWrapped() throws Exception {
        // given
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents((InputSource) null));
        assertTrue(je.getCause() instanceof NullPointerException);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void recordEvents_eventListIsPopulated() throws Exception {
        // given
        String xml = "<root><child>text</child></root>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes()));
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // when
        recorder.recordEvents(source);
        // then
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events, "event list must not be null");
        assertTrue(events.size() >= 5, "expected at least five events (start/end document + elements)");
        // Simple sanity check – the first event should be START_DOCUMENT and the last END_DOCUMENT.
        // The concrete SaxEvent class provides a toString that contains the event type;
        // we rely on that representation for the assertions.
        String first = events.get(0).toString().toUpperCase();
        String last = events.get(events.size() - 1).toString().toUpperCase();
        assertTrue(first.contains("START_DOCUMENT"), "first event should be START_DOCUMENT");
        assertTrue(last.contains("END_DOCUMENT"), "last event should be END_DOCUMENT");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void recordEvents_buildSaxParserThrows_propagates() throws Exception {
        // given
        JoranException jeFromBuilder = new JoranException("parser configuration failed");
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder(context, jeFromBuilder);
        InputSource source = new InputSource(new ByteArrayInputStream("<root/>".getBytes()));
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(source));
        assertEquals("parser configuration failed", je.getMessage());
        assertNull(je.getCause(), "cause should be null because it is propagated directly");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void recordEvents_saxParseException_isWrapped() throws Exception {
        // given
        SAXParser mockParser = mock(SAXParser.class);
        SAXParseException spe = new SAXParseException("parse error", null);
        doThrow(spe).when(mockParser).parse(any(InputSource.class), any(DefaultHandler.class));
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder(context, mockParser);
        InputSource source = new InputSource(new ByteArrayInputStream("<root/>".getBytes()));
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(source));
        assertTrue(je.getMessage().contains("Problem parsing XML document"));
        assertTrue(je.getCause() instanceof SAXParseException);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void recordEvents_illegalArgumentException_isWrapped() throws Exception {
        // given
        SAXParser mockParser = mock(SAXParser.class);
        doThrow(new IllegalArgumentException("illegal arg")).when(mockParser).parse(any(InputSource.class), any(DefaultHandler.class));
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder(context, mockParser);
        InputSource source = new InputSource(new ByteArrayInputStream("<root/>".getBytes()));
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> recorder.recordEvents(source));
        assertTrue(je.getMessage().contains("Unexpected exception while parsing XML document"));
        assertTrue(je.getCause() instanceof IllegalArgumentException);
    }
}
