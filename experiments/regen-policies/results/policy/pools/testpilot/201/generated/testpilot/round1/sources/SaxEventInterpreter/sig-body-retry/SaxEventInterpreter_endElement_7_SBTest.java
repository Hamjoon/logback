package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.spi.DefaultRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Locator;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_endElement_7_SBTest {

    /**
     * Verify that {@link SaxEventInterpreter#endElement(EndEvent)} correctly forwards the
     * namespace URI, local name and qualified name to the protected {@code endElement(String,String,String)}
     * method and that the document locator is stored.
     */
    @Test
    public void testEndElement() throws Exception {
        // --- arrange ---------------------------------------------------------
        // a dummy locator (could be a mock, but a simple stub works as well)
        Locator locator = new Locator() {
            @Override public String getPublicId() { return null; }
            @Override public String getSystemId() { return null; }
            @Override public int getLineNumber() { return 42; }
            @Override public int getColumnNumber() { return 7; }
        };

        // create an EndEvent with known values via reflection (its constructor is not public)
        String ns = "http://example.com/ns";
        String local = "localName";
        String qName = "prefix:localName";

        Constructor<EndEvent> ctor = EndEvent.class.getDeclaredConstructor(
                String.class, String.class, String.class, Locator.class);
        ctor.setAccessible(true);
        EndEvent endEvent = ctor.newInstance(ns, local, qName, locator);

        // a test interpreter that records the arguments passed to the protected method
        TestInterpreter interpreter = new TestInterpreter(new ContextBase());

        // --- act -------------------------------------------------------------
        interpreter.endElement(endEvent);

        // --- assert ----------------------------------------------------------
        // the protected endElement(String,String,String) must have been called with the same values
        assertEquals("Namespace URI not forwarded correctly", ns, interpreter.capturedNamespaceURI);
        assertEquals("Local name not forwarded correctly", local, interpreter.capturedLocalName);
        assertEquals("Qualified name not forwarded correctly", qName, interpreter.capturedQName);

        // the document locator must have been stored
        assertSame("Document locator not stored correctly", locator, interpreter.getDocumentLocator());
    }

    /**
     * Subclass of {@link SaxEventInterpreter} that captures the arguments passed to the
     * protected {@code endElement(String,String,String)} method and exposes the document locator.
     */
    private static class TestInterpreter extends SaxEventInterpreter {
        String capturedNamespaceURI;
        String capturedLocalName;
        String capturedQName;

        TestInterpreter(ch.qos.logback.core.Context context) {
            super(context,
                  new DefaultRuleStore(),
                  new ElementPath(),
                  new ArrayList<SaxEvent>());
        }

        @Override
        protected void endElement(String namespaceURI, String localName, String qName) {
            // capture the arguments for verification
            this.capturedNamespaceURI = namespaceURI;
            this.capturedLocalName = localName;
            this.capturedQName = qName;
        }

        Locator getDocumentLocator() {
            return this.documentLocator;
        }
    }
}
