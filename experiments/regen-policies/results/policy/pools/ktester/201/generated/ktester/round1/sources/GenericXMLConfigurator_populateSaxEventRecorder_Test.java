package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import java.io.StringReader;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_populateSaxEventRecorder_Test {

    /**
     * ---------- Helper: concrete configurator ---------- **
     */
    private GenericXMLConfigurator createConfigurator() {
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {

            @Override
            protected void addElementSelectorAndActionAssociations(RuleStore rs) {
                // No custom rules needed for these tests.
            }

            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
                // No implicit rule supplier needed for these tests.
            }
        };
        configurator.setContext(new ContextBase());
        return configurator;
    }

    @Test
    void populateSaxEventRecorder_recordsEventsFromInputSource() throws Exception {
        // ----- given ---------------------------------------------------------
        // a minimal, well‑formed XML configuration
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));
        // a concrete instance of the abstract GenericXMLConfigurator
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {

            @Override
            protected void addElementSelectorAndActionAssociations(RuleStore rs) {
                // No custom rules needed for this test
            }

            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
                // No implicit rule supplier needed for this test
            }
        };
        // provide a simple Context implementation
        configurator.setContext(new ContextBase());
        // ----- when ----------------------------------------------------------
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
        // ----- then ----------------------------------------------------------
        assertNotNull(recorder, "populateSaxEventRecorder should never return null");
        // SaxEventRecorder does not expose a public accessor for the recorded events
        // in the version used for this test. Retrieve the private field via reflection.
        Field eventsField = SaxEventRecorder.class.getDeclaredField("saxEvents");
        eventsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> events = (List<SaxEvent>) eventsField.get(recorder);
        assertNotNull(events, "Recorded events list must not be null");
        assertFalse(events.isEmpty(), "The recorder should have captured at least one SAX event from the input source");
    }

    @Test
    void populateSaxEventRecorder_nullInputSource_throwsJoranException() {
        // ----- given ---------------------------------------------------------
        GenericXMLConfigurator configurator = createConfigurator();
        // ----- when & then ---------------------------------------------------
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(null), "A null InputSource should cause a JoranException (or be wrapped into one)");
        // Optional: verify that the cause is a NullPointerException
        assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException when InputSource is null");
    }

    @Test
    void populateSaxEventRecorder_malformedXml_throwsJoranException() {
        // ----- given ---------------------------------------------------------
        // missing closing '>'
        String malformed = "<config";
        InputSource inputSource = new InputSource(new ByteArrayInputStream(malformed.getBytes()));
        GenericXMLConfigurator configurator = createConfigurator();
        // ----- when & then ---------------------------------------------------
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(inputSource), "Malformed XML must result in a JoranException bubbling up from the SAX parser");
        // The underlying cause should be a SAXParseException (or similar)
        assertNotNull(thrown.getCause(), "JoranException should have a cause indicating the parsing problem");
    }

    @Test
    void populateSaxEventRecorder_inputSourceWithInvalidSystemId_throwsJoranException() {
        // ----- given ---------------------------------------------------------
        // An InputSource that points to a non‑existent file via systemId
        InputSource inputSource = new InputSource("file:///nonexistent/path.xml");
        GenericXMLConfigurator configurator = createConfigurator();
        // ----- when & then ---------------------------------------------------
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(inputSource), "IO problems (e.g., file not found) must be propagated as JoranException");
        // The cause should be an IOException or similar
        assertNotNull(thrown.getCause(), "JoranException should contain the underlying IO exception as its cause");
    }

    @Test
    void populateSaxEventRecorder_contextIsPassedToRecorder() throws Exception {
        // ----- given ---------------------------------------------------------
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));
        GenericXMLConfigurator configurator = createConfigurator();
        // ----- when ----------------------------------------------------------
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
        // ----- then ----------------------------------------------------------
        // SaxEventRecorder does not expose a public getContext() in older versions,
        // therefore we obtain the private 'context' field via reflection.
        Field ctxField = SaxEventRecorder.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object recorderContext = ctxField.get(recorder);
        assertSame(configurator.getContext(), recorderContext, "The recorder must be constructed with the same Context as the configurator");
    }
}