package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@code endElement(EndEvent)} method of {@link SaxEventInterpreter}.
 * The method should store the locator from the {@link EndEvent} and delegate
 * to the three‑argument {@code endElement(String, String, String)} method.
 */
public class SaxEventInterpreter_endElement_7_SBTest {

    /**
     * A concrete subclass that records the arguments passed to the
     * three‑argument {@code endElement} method and exposes the protected
     * {@code documentLocator} field for verification.
     */
    private static class RecordingInterpreter extends SaxEventInterpreter {
        String ns;
        String local;
        String qName;
        Locator capturedLocator;

        RecordingInterpreter(Context context) {
            super(context);
        }

        @Override
        protected void endElement(String namespaceURI, String localName, String qName) {
            this.ns = namespaceURI;
            this.local = localName;
            this.qName = qName;
        }

        @Override
        protected void setDocumentLocator(Locator locator) {
            super.setDocumentLocator(locator);
            this.capturedLocator = locator;
        }

        Locator getDocumentLocator() {
            return this.capturedLocator;
        }
    }

    @Test
    public void testEndElement() {
        // Arrange: create a mock Locator and an EndEvent with known values.
        Locator mockLocator = Mockito.mock(Locator.class);
        String ns = "http://example.com/ns";
        String local = "testLocal";
        String qName = "ex:test";

        EndEvent endEvent = new EndEvent(mockLocator, ns, local, qName);

        // Use a dummy Context (null is acceptable for this test because we never touch it).
        RecordingInterpreter interpreter = new RecordingInterpreter(null);

        // Act: invoke the method under test.
        interpreter.endElement(endEvent);

        // Assert: the locator stored in the interpreter must be the same instance.
        assertThat("Document locator should be set from the EndEvent",
                interpreter.getDocumentLocator(), sameInstance(mockLocator));

        // Assert: the three‑argument endElement method must have been called with the
        // exact values supplied in the EndEvent.
        assertThat("Namespace URI should be forwarded correctly",
                interpreter.ns, equalTo(ns));
        assertThat("Local name should be forwarded correctly",
                interpreter.local, equalTo(local));
        assertThat("Qualified name should be forwarded correctly",
                interpreter.qName, equalTo(qName));
    }
}
