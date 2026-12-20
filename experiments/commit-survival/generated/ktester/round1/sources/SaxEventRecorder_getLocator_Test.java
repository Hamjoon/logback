package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.JoranException;
import org.xml.sax.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getLocator_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @Mock
    private Locator mockLocator;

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
     * Minimal {@link Attributes} implementation required for {@code startElement}
     * calls in the tests.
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

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh Context and SaxEventRecorder instance
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references to help GC (not strictly necessary)
        recorder = null;
        context = null;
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
        // Act
        recorder.setDocumentLocator(mockLocator);
        // Assert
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
        // First locator
        Locator first = mockLocator;
        recorder.setDocumentLocator(first);
        assertSame(first, recorder.getLocator(), "First locator should be stored correctly");
        // Second (different) locator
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
        // set a non‑null first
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
        // second call with the *exact* same object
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
        // retrieve and mutate
        Locator retrieved = recorder.getLocator();
        assertSame(mutable, retrieved, "Returned locator must be the same instance");
        // change internal state
        mutable.setLineNumber(20);
        mutable.setColumnNumber(8);
        // the change must be reflected when we call getLocator again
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
        // Simulate a typical parsing flow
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
        // No call to setDocumentLocator at all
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
        // The method under test
        recorder.recordEvents(is);
        Locator loc = recorder.getLocator();
        assertNotNull(loc, "Locator must be non‑null after recordEvents parsing");
        // The root element starts on line 2 in the XML string above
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
        // The recorder may log the error, but must not touch the locator
        recorder.error(spe);
        assertSame(locator, recorder.getLocator(), "Locator must stay unchanged after error callback");
    }
}
