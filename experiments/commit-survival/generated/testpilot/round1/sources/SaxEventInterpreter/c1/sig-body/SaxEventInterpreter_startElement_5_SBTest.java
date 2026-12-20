package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

/**
 * Tests the {@code startElement(StartEvent)} method of {@link SaxEventInterpreter}.
 * The test verifies that the method forwards the locator and the SAX element
 * details to the overloaded {@code startElement(String, String, String, Attributes)}
 * implementation.
 */
public class SaxEventInterpreter_startElement_5_SBTest {

    /**
     * A thin subclass of {@link SaxEventInterpreter} that records the arguments
     * received by the overloaded {@code startElement(...)} method and the
     * locator set via {@code setDocumentLocator(...)}.
     */
    private static class RecordingInterpreter extends SaxEventInterpreter {
        // captured values
        Locator recordedLocator;
        String recordedNamespaceURI;
        String recordedLocalName;
        String recordedQName;
        Attributes recordedAttributes;

        RecordingInterpreter(Context context) {
            // SaxEventInterpreter requires a Context; a mock is sufficient.
            super(context);
        }

        @Override
        public void setDocumentLocator(Locator locator) {
            this.recordedLocator = locator;
            // still call super in case the base class does something important
            super.setDocumentLocator(locator);
        }

        @Override
        public void startElement(String namespaceURI,
                                 String localName,
                                 String qName,
                                 Attributes attributes) {
            this.recordedNamespaceURI = namespaceURI;
            this.recordedLocalName = localName;
            this.recordedQName = qName;
            this.recordedAttributes = attributes;
            // No further processing – we only want to record the call.
        }
    }

    @Test
    public void testStartElement() {
        // ----- Arrange -------------------------------------------------------
        // Mock objects for the SAX data
        Locator mockLocator = Mockito.mock(Locator.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Values that will be embedded in the StartEvent
        String nsURI = "http://example.com/ns";
        String localName = "testElement";
        String qName = "ex:testElement";

        // Build the StartEvent that the interpreter will receive
        StartEvent startEvent = new StartEvent(nsURI, localName, qName, mockAttributes, mockLocator);

        // Create a RecordingInterpreter with a dummy Context
        Context mockContext = Mockito.mock(Context.class);
        RecordingInterpreter interpreter = new RecordingInterpreter(mockContext);

        // ----- Act -----------------------------------------------------------
        interpreter.startElement(startEvent);

        // ----- Assert --------------------------------------------------------
        // Verify that the locator from the event was stored
        assertSame("Locator should be forwarded to setDocumentLocator",
                mockLocator, interpreter.recordedLocator);

        // Verify that the element details were forwarded unchanged
        assertEquals("Namespace URI should be forwarded", nsURI, interpreter.recordedNamespaceURI);
        assertEquals("Local name should be forwarded", localName, interpreter.recordedLocalName);
        assertEquals("Qualified name should be forwarded", qName, interpreter.recordedQName);
        assertSame("Attributes object should be forwarded", mockAttributes, interpreter.recordedAttributes);
    }
}
