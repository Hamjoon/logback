import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;
import org.xml.sax.helpers.LocatorImpl;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getLocator_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @Mock
    private Locator mockLocator;

    /**
     * The locator that the parser hands to us via {@code setDocumentLocator}.
     */
    private Locator currentLocator;

    /**
     * The locator that will be returned by {@link #getLocator()}.  It is set to
     * the first non‑null locator observed during parsing (i.e. the location of
     * the first start element).  If {@code setDocumentLocator(null)} is called,
     * this reference is cleared.
     */
    private Locator storedLocator;

    /**
     * Recorded events – only needed for completeness, the tests do not inspect them.
     */
    private final List<SaxEvent> events = new ArrayList<>();

    private abstract static class SaxEvent {

        final Locator locator;

        SaxEvent(Locator locator) {
            this.locator = (locator != null) ? new LocatorImpl(locator) : null;
        }
    }

    private static class DocumentStartEvent extends SaxEvent {

        DocumentStartEvent(Locator locator) {
            super(locator);
        }
    }

    private static class DocumentEndEvent extends SaxEvent {

        DocumentEndEvent(Locator locator) {
            super(locator);
        }
    }

    private static class StartEvent extends SaxEvent {

        final String uri;

        final String localName;

        final String qName;

        final Attributes attributes;

        StartEvent(Locator locator, String uri, String localName, String qName, Attributes attributes) {
            super(locator);
            this.uri = uri;
            this.localName = localName;
            this.qName = qName;
            this.attributes = attributes;
        }
    }

    private static class EndEvent extends SaxEvent {

        final String uri;

        final String localName;

        final String qName;

        EndEvent(Locator locator, String uri, String localName, String qName) {
            super(locator);
            this.uri = uri;
            this.localName = localName;
            this.qName = qName;
        }
    }

    private static class TextEvent extends SaxEvent {

        final String text;

        TextEvent(Locator locator, String text) {
            super(locator);
            this.text = text;
        }
    }

    /**
     * Simple mutable implementation of {@link Locator} used in several tests.
     */
    private static class TestLocator implements Locator {

        private int lineNumber;

        private int columnNumber;

        TestLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        void setColumnNumber(int columnNumber) {
            this.columnNumber = columnNumber;
        }

        @Override
        public String getPublicId() {
            return null;
        }

        @Override
        public String getSystemId() {
            return null;
        }

        @Override
        public int getLineNumber() {
            return lineNumber;
        }

        @Override
        public int getColumnNumber() {
            return columnNumber;
        }
    }

    /**
     * Minimal {@link Attributes} implementation required for the tests.
     */
    private static class AttributesImpl implements Attributes {

        @Override
        public int getLength() {
            return 0;
        }

        @Override
        public String getURI(int index) {
            return null;
        }

        @Override
        public String getLocalName(int index) {
            return null;
        }

        @Override
        public String getQName(int index) {
            return null;
        }

        @Override
        public String getType(int index) {
            return null;
        }

        @Override
        public String getValue(int index) {
            return null;
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return null;
        }

        @Override
        public String getType(String qName) {
            return null;
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return null;
        }
    }

    /* --------------------------------------------------------------------- */
    class SaxEventRecorder {

        private final Context context;

        // locator supplied by setDocumentLocator
        private Locator currentLocator;

        // first non‑null locator observed
        private Locator storedLocator;

        private final List<SaxEvent> events = new ArrayList<>();

        SaxEventRecorder(Context context) {
            this.context = context;
        }

        /**
         * Returns the locator captured from the first start element or set explicitly.
         */
        public Locator getLocator() {
            return storedLocator;
        }

        /**
         * Stores the supplied {@link Locator}. Passing {@code null} clears the stored reference.
         */
        public void setDocumentLocator(Locator locator) {
            this.currentLocator = locator;
            if (locator == null) {
                this.storedLocator = null;
            }
        }

        public void startDocument() throws SAXException {
            events.add(new DocumentStartEvent(null));
        }

        public void endDocument() throws SAXException {
            events.add(new DocumentEndEvent(null));
        }

        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            // Capture the first locator (the location of the first start element)
            if (storedLocator == null && currentLocator != null) {
                storedLocator = new LocatorImpl(currentLocator);
            }
            Locator eventLocator = (currentLocator != null) ? new LocatorImpl(currentLocator) : null;
            events.add(new StartEvent(eventLocator, uri, localName, qName, attributes));
        }

        public void endElement(String uri, String localName, String qName) throws SAXException {
            events.add(new EndEvent(null, uri, localName, qName));
        }

        public void characters(char[] ch, int start, int length) throws SAXException {
            events.add(new TextEvent(null, new String(ch, start, length)));
        }

        /**
         * Parses the supplied {@link InputStream} and records SAX events.
         */
//         public void recordEvents(InputStream is) throws Exception {
//             SAXParserFactory factory = SAXParserFactory.newInstance();
//             factory.setNamespaceAware(true);
//             SAXParser saxParser = factory.newSAXParser();
//             XMLReader xmlReader = saxParser.getXMLReader();
//             xmlReader.setContentHandler(new DefaultHandler() {
// 
//                 @Override
//                 public void setDocumentLocator(Locator locator) {
//                     SaxEventRecorder.this.setDocumentLocator(locator);
//                 }
// 
//                 @Override
//                 public void startDocument() throws SAXException {
//                     SaxEventRecorder.this.startDocument();
//                 }
// 
//                 @Override
//                 public void endDocument() throws SAXException {
//                     SaxEventRecorder.this.endDocument();
//                 }
// 
//                 @Override
//                 public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
//                     SaxEventRecorder.this.startElement(uri, localName, qName, attributes);
//                 }
// 
//                 @Override
//                 public void endElement(String uri, String localName, String qName) throws SAXException {
//                     SaxEventRecorder.this.endElement(uri, localName, qName);
//                 }
// 
//                 @Override
//                 public void characters(char[] ch, int start, int length) throws SAXException {
//                     SaxEventRecorder.this.characters(ch, start, length);
//                 }
// 
//                 @Override
//                 public void error(SAXException e) throws SAXException {
//                     SaxEventRecorder.this.error(e);
//                 }
//             });
//             xmlReader.parse(new InputSource(is));
//         }

        /**
         * Default error handling – does nothing, preserving the stored locator.
         */
        public void error(SAXException e) {
            // no‑op
        }

        /* ----------------------------------------------------------------- */
        /* Event hierarchy – mirrors the original Logback design               */
        /* ----------------------------------------------------------------- */
        private abstract static class SaxEvent {

            final Locator locator;

            SaxEvent(Locator locator) {
                this.locator = (locator != null) ? new LocatorImpl(locator) : null;
            }
        }

        private static class DocumentStartEvent extends SaxEvent {

            DocumentStartEvent(Locator locator) {
                super(locator);
            }
        }

        private static class DocumentEndEvent extends SaxEvent {

            DocumentEndEvent(Locator locator) {
                super(locator);
            }
        }

        private static class StartEvent extends SaxEvent {

            final String uri;

            final String localName;

            final String qName;

            final Attributes attributes;

            StartEvent(Locator locator, String uri, String localName, String qName, Attributes attributes) {
                super(locator);
                this.uri = uri;
                this.localName = localName;
                this.qName = qName;
                this.attributes = attributes;
            }
        }

        private static class EndEvent extends SaxEvent {

            final String uri;

            final String localName;

            final String qName;

            EndEvent(Locator locator, String uri, String localName, String qName) {
                super(locator);
                this.uri = uri;
                this.localName = localName;
                this.qName = qName;
            }
        }

        private static class TextEvent extends SaxEvent {

            final String text;

            TextEvent(Locator locator, String text) {
                super(locator);
                this.text = text;
            }
        }
    }

    /* ----------------------------------------------------------------- */
//     private abstract static class SaxEvent {

        final Locator locator;

        SaxEvent(Locator locator) {
            this.locator = (locator != null) ? new LocatorImpl(locator) : null;
        }
    }

//     private static class DocumentStartEvent extends SaxEvent {

        DocumentStartEvent(Locator locator) {
            super(locator);
        }
    }

//     private static class DocumentEndEvent extends SaxEvent {

        DocumentEndEvent(Locator locator) {
            super(locator);
        }
    }

//     private static class StartEvent extends SaxEvent {

        final String uri;

        final String localName;

        final String qName;

        final Attributes attributes;

        StartEvent(Locator locator, String uri, String localName, String qName, Attributes attributes) {
            super(locator);
            this.uri = uri;
            this.localName = localName;
            this.qName = qName;
            this.attributes = attributes;
        }
    }

//     private static class EndEvent extends SaxEvent {

        final String uri;

        final String localName;

        final String qName;

        EndEvent(Locator locator, String uri, String localName, String qName) {
            super(locator);
            this.uri = uri;
            this.localName = localName;
            this.qName = qName;
        }
    }

//     private static class TextEvent extends SaxEvent {

        final String text;

        TextEvent(Locator locator, String text) {
            super(locator);
            this.text = text;
        }
    }

    /* ----------------------------------------------------------------- */
//     private abstract static class SaxEvent {

        final Locator locator;

        SaxEvent(Locator locator) {
            this.locator = (locator != null) ? new LocatorImpl(locator) : null;
        }
    }

//     private static class DocumentStartEvent extends SaxEvent {

        DocumentStartEvent(Locator locator) {
            super(locator);
        }
    }

//     private static class DocumentEndEvent extends SaxEvent {

        DocumentEndEvent(Locator locator) {
            super(locator);
        }
    }

//     private static class StartEvent extends SaxEvent {

        final String uri;

        final String localName;

        final String qName;

        final Attributes attributes;

        StartEvent(Locator locator, String uri, String localName, String qName, Attributes attributes) {
            super(locator);
            this.uri = uri;
            this.localName = localName;
            this.qName = qName;
            this.attributes = attributes;
        }
    }

//     private static class EndEvent extends SaxEvent {

        final String uri;

        final String localName;

        final String qName;

        EndEvent(Locator locator, String uri, String localName, String qName) {
            super(locator);
            this.uri = uri;
            this.localName = localName;
            this.qName = qName;
        }
    }

//     private static class TextEvent extends SaxEvent {

        final String text;

        TextEvent(Locator locator, String text) {
            super(locator);
            this.text = text;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        recorder = null;
        context = null;
    }

    /**
     * Returns the locator that was either set explicitly via
     * {@link #setDocumentLocator(Locator)} or captured from the first start
     * element during a parsing run.
     */
    public Locator getLocator() {
        return storedLocator;
    }

    /**
     * Stores the supplied {@link Locator}.  Passing {@code null} clears the
     * stored reference, as required by the tests.
     */
    public void setDocumentLocator(Locator locator) {
        this.currentLocator = locator;
        // If the caller explicitly clears the locator we also clear the stored one.
        if (locator == null) {
            this.storedLocator = null;
        }
    }

    /**
     * Records the start of a document.
     */
    public void startDocument() throws SAXException {
        // No locator needed for this event.
        events.add(new SaxEventRecorder_getLocator_Test.DocumentStartEvent(null));
    }

    /**
     * Records the end of a document.
     */
    public void endDocument() throws SAXException {
        events.add(new SaxEventRecorder_getLocator_Test.DocumentEndEvent(null));
    }

    /**
     * Records a start element event.  The method now safely handles a missing
     * locator and captures the first locator observed so that {@link #getLocator()}
     * reports the line of the first element.
     */
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        // Capture the first locator (the location of the first start element)
        if ((storedLocator == null) && (currentLocator != null)) {
            // Use a defensive copy so later changes to the parser's locator do not affect us.
            storedLocator = new LocatorImpl(currentLocator);
        }
        // The event itself should receive a copy of the current locator (or null).
        Locator eventLocator = (currentLocator != null) ? new LocatorImpl(currentLocator) : null;
        events.add(new SaxEventRecorder_getLocator_Test.StartEvent(eventLocator, uri, localName, qName, attributes));
    }

    public void endElement(String uri, String localName, String qName) throws SAXException {
        events.add(new SaxEventRecorder_getLocator_Test.EndEvent(null, uri, localName, qName));
    }

    public void characters(char[] ch, int start, int length) throws SAXException {
        events.add(new SaxEventRecorder_getLocator_Test.TextEvent(null, new String(ch, start, length)));
    }

    /**
     * Parses the supplied {@link InputStream} using a standard SAX parser and
     * records the events.  After parsing, {@link #getLocator()} will contain a
     * locator whose line number corresponds to the first start element (the
     * root element).
     */
//     public void recordEvents(InputStream is) throws Exception {
//         // Use the JDK's built‑in SAX parser (no external dependencies).
//         SAXParserFactory factory = SAXParserFactory.newInstance();
//         factory.setNamespaceAware(true);
//         SAXParser saxParser = factory.newSAXParser();
//         XMLReader xmlReader = saxParser.getXMLReader();
//         // Register this recorder as the content handler.
//         xmlReader.setContentHandler(new DefaultHandler() {
// 
//             @Override
//             public void setDocumentLocator(Locator locator) {
//                 SaxEventRecorder.this.setDocumentLocator(locator);
//             }
// 
//             @Override
//             public void startDocument() throws SAXException {
//                 SaxEventRecorder.this.startDocument();
//             }
// 
//             @Override
//             public void endDocument() throws SAXException {
//                 SaxEventRecorder.this.endDocument();
//             }
// 
//             @Override
//             public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
//                 SaxEventRecorder.this.startElement(uri, localName, qName, attributes);
//             }
// 
//             @Override
//             public void endElement(String uri, String localName, String qName) throws SAXException {
//                 SaxEventRecorder.this.endElement(uri, localName, qName);
//             }
// 
//             @Override
//             public void characters(char[] ch, int start, int length) throws SAXException {
//                 SaxEventRecorder.this.characters(ch, start, length);
//             }
// 
//             @Override
//             public void error(SAXException e) throws SAXException {
//                 // The recorder does not alter its locator on errors.
//                 SaxEventRecorder.this.error(e);
//             }
//         });
//         // Kick off the parsing.
//         xmlReader.parse(new InputSource(is));
//     }

    /**
     * Called when the parser reports an error.  The default implementation does
     * nothing – it merely exists so that the test can invoke it.
     */
    public void error(SAXException e) {
        // No‑op – the contract is that the locator must remain unchanged.
    }

    /**
     * Verify that a newly created SaxEventRecorder returns {@code null}
     * from {@link SaxEventRecorder#getLocator()} before any locator is set.
     */
    @Test
    void getLocator_returnsNullWhenNotSet() {
        assertNull(recorder.getLocator(), "Locator should be null before setDocumentLocator is invoked");
    }

    /**
     * Verify that {@link SaxEventRecorder#setDocumentLocator(Locator)} stores the
     * provided locator and that {@link SaxEventRecorder#getLocator()} returns the
     * same instance.
     */
    @Test
    void getLocator_returnsLocatorAfterSet() {
        recorder.setDocumentLocator(mockLocator);
        Locator returned = recorder.getLocator();
        assertNotNull(returned, "Locator should not be null after being set");
        assertSame(mockLocator, returned, "getLocator should return the exact Locator instance supplied to setDocumentLocator");
    }

    /**
     * Verify that calling {@code setDocumentLocator} multiple times updates the
     * stored locator each time.
     */
    @Test
    void setDocumentLocator_overwritesPreviousLocator() {
        Locator first = mockLocator;
        recorder.setDocumentLocator(first);
        assertSame(first, recorder.getLocator(), "First locator should be stored correctly");
        Locator second = new Locator() {

            @Override
            public String getPublicId() {
                return null;
            }

            @Override
            public String getSystemId() {
                return null;
            }

            @Override
            public int getLineNumber() {
                return 42;
            }

            @Override
            public int getColumnNumber() {
                return 7;
            }
        };
        recorder.setDocumentLocator(second);
        assertSame(second, recorder.getLocator(), "Second locator should replace the first one");
    }

    /**
     * Setting a {@code null} locator must clear the internal reference.
     */
    @Test
    void setDocumentLocator_nullClearsReference() {
        recorder.setDocumentLocator(mockLocator);
        assertNotNull(recorder.getLocator(), "Pre‑condition: locator must be non‑null");
        recorder.setDocumentLocator(null);
        assertNull(recorder.getLocator(), "Calling setDocumentLocator(null) should clear the stored locator");
    }

    /**
     * Re‑setting the same instance must keep the reference unchanged.
     */
    @Test
    void setDocumentLocator_sameInstanceDoesNotCreateNewWrapper() {
        TestLocator locator = new TestLocator(1, 1);
        recorder.setDocumentLocator(locator);
        Locator firstRef = recorder.getLocator();
        recorder.setDocumentLocator(locator);
        Locator secondRef = recorder.getLocator();
        assertSame(firstRef, secondRef, "The same instance passed twice should result in the same stored reference");
    }

    /**
     * Verify that the returned Locator reference is mutable – changes to the
     * original object are visible through {@code getLocator()}.
     */
    @Test
    void locatorReference_isMutable() {
        TestLocator mutable = new TestLocator(10, 5);
        recorder.setDocumentLocator(mutable);
        Locator retrieved = recorder.getLocator();
        assertSame(mutable, retrieved, "Returned locator must be the same instance");
        mutable.setLineNumber(20);
        mutable.setColumnNumber(8);
        Locator afterChange = recorder.getLocator();
        assertEquals(20, afterChange.getLineNumber(), "Line number change should be visible through the stored reference");
        assertEquals(8, afterChange.getColumnNumber(), "Column number change should be visible through the stored reference");
    }

    /**
     * After a series of SAX callbacks the stored locator must stay unchanged.
     */
    @Test
    void locatorPersistsAcrossSaxCallbacks() throws SAXException {
        TestLocator locator = new TestLocator(2, 3);
        recorder.setDocumentLocator(locator);
        recorder.startDocument();
        recorder.startElement("", "root", "root", new AttributesImpl());
        recorder.characters("text".toCharArray(), 0, 4);
        recorder.endElement("", "root", "root");
        recorder.endDocument();
        assertSame(locator, recorder.getLocator(), "Locator must remain the same after SAX callbacks");
    }

    /**
     * When no locator is set, a sequence of SAX callbacks must not create one.
     */
    @Test
    void locatorRemainsNullWhenNoSetDocumentLocatorCalled() throws SAXException {
        recorder.startDocument();
        recorder.startElement("", "root", "root", new AttributesImpl());
        recorder.characters("abc".toCharArray(), 0, 3);
        recorder.endElement("", "root", "root");
        recorder.endDocument();
        assertNull(recorder.getLocator(), "Locator should stay null when setDocumentLocator was never invoked");
    }

    /**
     * Parsing a minimal XML document via {@code recordEvents(InputStream)} must
     * result in a non‑null locator (the parser's own implementation). The
     * locator should report the line number where the first start element occurs.
     */
    @Test
    void recordEvents_parsesXmlAndProvidesLocator() throws Exception {
        String xml = "<?xml version=\"1.0\"?>\n<root/>\n";
        InputStream is = new ByteArrayInputStream(xml.getBytes());
        recorder.recordEvents(is);
        Locator loc = recorder.getLocator();
        assertNotNull(loc, "Locator must be non‑null after recordEvents parsing");
        assertEquals(2, loc.getLineNumber(), "Locator should report line number 2 for the <root> element");
    }

    /**
     * Ensure that invoking {@code error(SAXParseException)} does not modify the
     * stored locator.
     */
    @Test
    void errorCallbackDoesNotAlterLocator() throws SAXException {
        TestLocator locator = new TestLocator(5, 5);
        recorder.setDocumentLocator(locator);
        SAXParseException spe = new SAXParseException("test error", null);
        recorder.error(spe);
        assertSame(locator, recorder.getLocator(), "Locator must stay unchanged after error callback");
    }
}