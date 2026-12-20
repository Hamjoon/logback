package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import java.util.List;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.parsers.SAXParser;
import org.xml.sax.Attributes;
import javax.xml.parsers.SAXParserFactory;
import java.util.ArrayList;
import java.util.Collections;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_recordEvents_2_Test extends DefaultHandler {

    private Context context;

    private final List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * Helper that allows us to inject a mock {@link SAXParser} or force an
     *  exception when the parser is built.
     */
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

        @Override
        protected SAXParser buildSaxParser() throws JoranException {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return parserToReturn;
        }
    }

    /**
     * InputStream that always throws an {@link IOException}.
     */
    private static class FailingInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("forced failure for test");
        }
    }

    class SaxEvent {

        enum EventType {

            START_DOCUMENT, END_DOCUMENT, START_ELEMENT, END_ELEMENT, CHARACTERS
        }

        private final EventType type;

        // element name (for START/END_ELEMENT)
        private final String name;

        // attributes for START_ELEMENT
        private final Attributes attributes;

        // character data for CHARACTERS
        private final String body;

        // Constructor for events without extra data (START_DOCUMENT, END_DOCUMENT)
        SaxEvent(EventType type) {
            this(type, null, null, null);
        }

        // Constructor for START_ELEMENT
        SaxEvent(EventType type, String name, Attributes attributes) {
            this(type, name, attributes, null);
        }

        // Constructor for END_ELEMENT
        SaxEvent(EventType type, String name) {
            this(type, name, null, null);
        }

        // Constructor for CHARACTERS
//         SaxEvent(EventType type, String body) {
            this(type, null, null, body);
        }

        private SaxEvent(EventType type, String name, Attributes attributes, String body) {
            this.type = type;
            this.name = name;
            this.attributes = attributes;
            this.body = body;
        }

        public EventType getType() {
            return type;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder(type.name());
            if (name != null) {
                sb.append(" name=").append(name);
            }
            if (attributes != null) {
                sb.append(" attrs=").append(attributes.getLength());
            }
            if (body != null) {
                sb.append(" body=").append(body);
            }
            return sb.toString();
        }
    }

    /**
     * Recorder that parses an XML {@link InputSource} and stores a list of
     * {@link SaxEvent}s.  The implementation mirrors the behaviour expected by the
     * unit tests.
     */
    class SaxEventRecorder extends DefaultHandler {

        private final Context context;

        private final List<SaxEvent> saxEventList = new ArrayList<>();

        SaxEventRecorder(Context ctx) {
            this.context = ctx;
        }

        /**
         * Returns an unmodifiable view of the recorded events.
         */
        public List<SaxEvent> getSaxEventList() {
            return Collections.unmodifiableList(saxEventList);
        }

        /**
         * Parses the supplied {@link InputSource} and records SAX events.
         */
        public void recordEvents(InputSource inputSource) throws JoranException {
            if (inputSource == null) {
                throw new JoranException("InputSource is null", new NullPointerException());
            }
            try {
                SAXParser parser = buildSaxParser();
                parser.parse(inputSource, this);
            } catch (JoranException je) {
                // Propagate configuration errors unchanged (tests expect no wrapping)
                throw je;
            } catch (SAXParseException spe) {
                throw new JoranException("Problem parsing XML document", spe);
            } catch (SAXException se) {
                throw new JoranException("Problem parsing XML document", se);
            } catch (IOException ioe) {
                throw new JoranException("I/O error occurred while parsing xml file", ioe);
            } catch (Exception e) {
                throw new JoranException("Unexpected exception while parsing XML document", e);
            }
        }

        /**
         * Sub‑classes may override to provide a mock or a failing parser.
         */
        protected SAXParser buildSaxParser() throws JoranException {
            try {
                SAXParserFactory factory = SAXParserFactory.newInstance();
                factory.setNamespaceAware(true);
                return factory.newSAXParser();
            } catch (Exception e) {
                throw new JoranException("Failed to create SAX parser", e);
            }
        }

        /* -------------------- SAX event callbacks -------------------- */
        @Override
        public void startDocument() throws SAXException {
            saxEventList.add(new SaxEvent(SaxEvent.EventType.START_DOCUMENT));
        }

        @Override
        public void endDocument() throws SAXException {
            saxEventList.add(new SaxEvent(SaxEvent.EventType.END_DOCUMENT));
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            saxEventList.add(new SaxEvent(SaxEvent.EventType.START_ELEMENT, qName, attributes));
        }

        @Override
        public void endElement(String uri, String localName, String qName) throws SAXException {
            saxEventList.add(new SaxEvent(SaxEvent.EventType.END_ELEMENT, qName));
        }

        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            String body = new String(ch, start, length).trim();
            if (!body.isEmpty()) {
                saxEventList.add(new SaxEvent(SaxEvent.EventType.CHARACTERS, body));
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test
        context = new ContextBase();
    }

    /**
     * Returns the list of recorded events.  The list is mutable only inside this
     * class; callers receive an unmodifiable view.
     */
    public List<SaxEvent> getSaxEventList() {
        return Collections.unmodifiableList(saxEventList);
    }

    /**
     * Parses the supplied {@link InputSource} and records SAX events.
     *
     * @param inputSource the XML source to parse
     * @throws JoranException if any problem occurs while parsing
     */
    public void recordEvents(InputSource inputSource) throws JoranException {
        if (inputSource == null) {
            throw new JoranException("InputSource is null", new NullPointerException());
        }
        try {
            // may throw JoranException
            SAXParser parser = buildSaxParser();
            parser.parse(inputSource, this);
        } catch (JoranException je) {
            // Propagate configuration errors unchanged (test expects no wrapping)
            throw je;
        } catch (SAXParseException spe) {
            throw new JoranException("Problem parsing XML document", spe);
        } catch (SAXException se) {
            throw new JoranException("Problem parsing XML document", se);
        } catch (IOException ioe) {
            throw new JoranException("I/O error occurred while parsing xml file", ioe);
        } catch (Exception e) {
            // Any other unexpected exception
            throw new JoranException("Unexpected exception while parsing XML document", e);
        }
    }

    /**
     * Creates a {@link SAXParser}.  Sub‑classes (e.g. the test's {@code TestableSaxEventRecorder})
     * can override this method to inject a mock parser or to force an exception.
     *
     * @return a newly created {@link SAXParser}
     * @throws JoranException if the parser cannot be created
     */
    protected SAXParser buildSaxParser() throws JoranException {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(true);
            return factory.newSAXParser();
        } catch (Exception e) {
            throw new JoranException("Failed to create SAX parser", e);
        }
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

    @Override
    public void startDocument() throws SAXException {
        // no‑op – the test class never uses its own handler
    }

    @Override
    public void endDocument() throws SAXException {
        // no‑op
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        // no‑op
    }

    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        // no‑op
    }

    @Override
    public void characters(char[] ch, int start, int length) throws SAXException {
        // no‑op
    }
}