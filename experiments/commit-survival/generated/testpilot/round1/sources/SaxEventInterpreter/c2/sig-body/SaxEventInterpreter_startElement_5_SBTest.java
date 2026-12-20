package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@code startElement(StartEvent)} method of {@link SaxEventInterpreter}.
 * The test verifies that the document locator is stored and that the overloaded
 * {@code startElement(String, String, String, Attributes)} method is invoked with
 * the exact values carried by the {@link StartEvent}.
 */
public class SaxEventInterpreter_startElement_5_SBTest {

    @Test
    public void testStartElement() {
        // ----- arrange -------------------------------------------------------
        // mock the SAX Locator and Attributes
        Locator mockLocator = Mockito.mock(Locator.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // create a StartEvent with known values
        String ns = "http://example.org/ns";
        String local = "testElement";
        String qName = "ex:testElement";
        StartEvent startEvent = new StartEvent(ns, local, qName, mockAttributes, mockLocator);

        // subclass SaxEventInterpreter to capture the call to the protected overload
        class TestInterpreter extends SaxEventInterpreter {
            boolean overloadCalled = false;
            String capturedNs;
            String capturedLocal;
            String capturedQName;
            Attributes capturedAttrs;

            @Override
            protected void startElement(String namespaceURI,
                                         String localName,
                                         String qName,
                                         Attributes attributes) {
                overloadCalled = true;
                capturedNs = namespaceURI;
                capturedLocal = localName;
                capturedQName = qName;
                capturedAttrs = attributes;
            }
        }

        TestInterpreter interpreter = new TestInterpreter();

        // ----- act -----------------------------------------------------------
        interpreter.startElement(startEvent);

        // ----- assert ---------------------------------------------------------
        // 1. the document locator must have been stored
        assertThat("Locator should be stored in interpreter",
                interpreter.getDocumentLocator(),
                sameInstance(mockLocator));

        // 2. the protected overload must have been invoked exactly once
        assertTrue("Protected startElement overload should be called", interpreter.overloadCalled);

        // 3. the parameters passed to the overload must match the event's data
        assertEquals("Namespace URI should be forwarded", ns, interpreter.capturedNs);
        assertEquals("Local name should be forwarded", local, interpreter.capturedLocal);
        assertEquals("Qualified name should be forwarded", qName, interpreter.capturedQName);
        assertThat("Attributes instance should be forwarded",
                interpreter.capturedAttrs,
                sameInstance(mockAttributes));
    }
}
