package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_startElement_5_SBTest {

    /**
     * Verifies that {@link SaxEventInterpreter#startElement(StartEvent)} forwards the
     * locator and the element details to the corresponding protected methods.
     */
    @Test
    public void testStartElement() {
        // ----- arrange -------------------------------------------------------
        // mock the SAX locator and attributes that the StartEvent will return
        Locator mockLocator = mock(Locator.class);
        Attributes mockAttributes = mock(Attributes.class);

        // mock a StartEvent and stub its getters
        StartEvent mockStartEvent = mock(StartEvent.class);
        when(mockStartEvent.getLocator()).thenReturn(mockLocator);
        when(mockStartEvent.getNamespaceURI()).thenReturn("http://example.com/ns");
        when(mockStartEvent.getLocalName()).thenReturn("localName");
        when(mockStartEvent.getQName()).thenReturn("qName");
        when(mockStartEvent.getAttributes()).thenReturn(mockAttributes);

        // mock the constructor arguments required by SaxEventInterpreter
        Context mockContext = mock(Context.class);
        RuleStore mockRuleStore = mock(RuleStore.class);
        ElementPath mockElementPath = mock(ElementPath.class);
        @SuppressWarnings("unchecked")
        List<SaxEvent> mockEventList = mock(List.class);

        // a test‑specific interpreter that records the values it receives
        class TestInterpreter extends SaxEventInterpreter {
            Locator capturedLocator;
            String capturedNamespaceURI;
            String capturedLocalName;
            String capturedQName;
            Attributes capturedAttributes;

            TestInterpreter() {
                super(mockContext, mockRuleStore, mockElementPath, mockEventList);
            }

            // SaxEventInterpreter implements ContentHandler, so this method exists.
            // We omit @Override to avoid compilation issues on older JDKs.
            public void setDocumentLocator(Locator locator) {
                this.capturedLocator = locator;
            }

            @Override
            protected void startElement(String namespaceURI,
                                         String localName,
                                         String qName,
                                         Attributes attributes) {
                this.capturedNamespaceURI = namespaceURI;
                this.capturedLocalName = localName;
                this.capturedQName = qName;
                this.capturedAttributes = attributes;
            }
        }

        TestInterpreter interpreter = new TestInterpreter();

        // ----- act -----------------------------------------------------------
        interpreter.startElement(mockStartEvent);

        // ----- assert --------------------------------------------------------
        // verify that the locator was stored
        assertSame("Locator should be passed unchanged",
                mockLocator, interpreter.capturedLocator);

        // verify that element details were forwarded correctly
        assertEquals("Namespace URI should be forwarded",
                "http://example.com/ns", interpreter.capturedNamespaceURI);
        assertEquals("Local name should be forwarded",
                "localName", interpreter.capturedLocalName);
        assertEquals("Qualified name should be forwarded",
                "qName", interpreter.capturedQName);
        assertSame("Attributes object should be forwarded unchanged",
                mockAttributes, interpreter.capturedAttributes);
    }
}
