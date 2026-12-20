package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@code endElement(EndEvent)} method of {@link SaxEventInterpreter}.
 * The method should delegate to the three‑argument {@code endElement(String, String, String)} method.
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

        RecordingInterpreter(Context context,
                              RuleStore ruleStore,
                              ElementPath elementPath,
                              List<SaxEvent> eventList) {
            super(context, ruleStore, elementPath, eventList);
        }

        @Override
        protected void endElement(String namespaceURI, String localName, String qName) {
            this.ns = namespaceURI;
            this.local = localName;
            this.qName = qName;
        }

        @Override
        public void setDocumentLocator(Locator locator) {
            super.setDocumentLocator(locator);
            this.capturedLocator = locator;
        }

        Locator getDocumentLocator() {
            return this.capturedLocator;
        }
    }

    @Test
    public void testEndElement() {
        // Arrange: create a mock Locator (even though EndEvent in this version does not carry it)
        Locator mockLocator = Mockito.mock(Locator.class);
        String ns = "http://example.com/ns";
        String local = "testLocal";
        String qName = "ex:test";

        // EndEvent constructor in this code base takes only the three string arguments.
        EndEvent endEvent = new EndEvent(ns, local, qName);

        // Create the required collaborators for SaxEventInterpreter.
        Context dummyContext = null; // not used in this test
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> eventList = new ArrayList<>();

        // Use the RecordingInterpreter.
        RecordingInterpreter interpreter = new RecordingInterpreter(dummyContext,
                mockRuleStore, mockElementPath, eventList);

        // Act: invoke the method under test.
        interpreter.endElement(endEvent);

        // Assert: the three‑argument endElement method must have been called with the
        // exact values supplied in the EndEvent.
        assertThat("Namespace URI should be forwarded correctly",
                interpreter.ns, equalTo(ns));
        assertThat("Local name should be forwarded correctly",
                interpreter.local, equalTo(local));
        assertThat("Qualified name should be forwarded correctly",
                interpreter.qName, equalTo(qName));

        // The document locator is not set by EndEvent in this version, so it should remain null.
        assertThat("Document locator should be null when EndEvent does not carry one",
                interpreter.getDocumentLocator(), nullValue());
    }
}
