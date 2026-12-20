package ch.qos.logback.core.joran.spi;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startElement_5_SBTest {

    @Test
    public void testStartElement() {
        // ----- arrange -------------------------------------------------------
        // mock the SAX objects that a StartEvent would carry
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Locator mockLocator = Mockito.mock(Locator.class);

        // mock a StartEvent and stub its accessor methods
        StartEvent mockStartEvent = Mockito.mock(StartEvent.class);
        Mockito.when(mockStartEvent.getNamespaceURI()).thenReturn("http://example.com/ns");
        Mockito.when(mockStartEvent.getLocalName()).thenReturn("testElement");
        Mockito.when(mockStartEvent.getQName()).thenReturn("ex:testElement");
        Mockito.when(mockStartEvent.getAttributes()).thenReturn(mockAttributes);
        Mockito.when(mockStartEvent.getLocator()).thenReturn(mockLocator);

        // mock the constructor arguments required by SaxEventInterpreter
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> mockSaxEventList = new ArrayList<>();

        // create a concrete interpreter that records the values it receives
        class RecordingInterpreter extends SaxEventInterpreter {
            String receivedNamespaceURI;
            String receivedLocalName;
            String receivedQName;
            Attributes receivedAttributes;
            Locator receivedLocator;

            RecordingInterpreter(Context context,
                                 RuleStore ruleStore,
                                 ElementPath elementPath,
                                 List<SaxEvent> saxEventList) {
                super(context, ruleStore, elementPath, saxEventList);
            }

            // note: no @Override to avoid signature‑mismatch problems
            protected void startElement(String namespaceURI,
                                        String localName,
                                        String qName,
                                        Attributes attributes) {
                this.receivedNamespaceURI = namespaceURI;
                this.receivedLocalName = localName;
                this.receivedQName = qName;
                this.receivedAttributes = attributes;
            }

            // note: no @Override to avoid signature‑mismatch problems
            public void setDocumentLocator(Locator locator) {
                this.receivedLocator = locator;
            }
        }

        RecordingInterpreter interpreter = new RecordingInterpreter(
                mockContext, mockRuleStore, mockElementPath, mockSaxEventList);

        // ----- act -----------------------------------------------------------
        interpreter.startElement(mockStartEvent);

        // ----- assert --------------------------------------------------------
        // verify that the locator was stored
        assertSame("Locator should be stored via setDocumentLocator",
                mockLocator, interpreter.receivedLocator);

        // verify that the delegated startElement received the exact values
        assertEquals("Namespace URI should be passed through",
                "http://example.com/ns", interpreter.receivedNamespaceURI);
        assertEquals("Local name should be passed through",
                "testElement", interpreter.receivedLocalName);
        assertEquals("Qualified name should be passed through",
                "ex:testElement", interpreter.receivedQName);
        assertSame("Attributes instance should be passed through",
                mockAttributes, interpreter.receivedAttributes);
    }
}
