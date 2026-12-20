package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelFromSaxEventList_14_SBTest {

    @Test
    public void testBuildModelFromSaxEventList() throws Exception {
        // -----------------------------------------------------------------
        // 1. Record SAX events for a minimal Logback configuration XML.
        // -----------------------------------------------------------------
        String xml = "<configuration></configuration>";
        SaxEventRecorder recorder = new SaxEventRecorder();

        XMLReader xmlReader = XMLReaderFactory.createXMLReader();
        xmlReader.setContentHandler(recorder);
        xmlReader.parse(new InputSource(new StringReader(xml)));

        List<SaxEvent> saxEvents = recorder.getSaxEventList();
        assertNotNull("SAX event list must not be null", saxEvents);
        assertFalse("SAX event list must contain events", saxEvents.isEmpty());

        // -----------------------------------------------------------------
        // 2. Prepare a GenericXMLConfigurator with the minimal required
        //    infrastructure (Context, RuleStore, ComponentRegistry).
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(new ContextBase());
        configurator.setRuleStore(new SimpleRuleStore());
        configurator.setComponentRegistry(new DefaultNestedComponentRegistry());

        // -----------------------------------------------------------------
        // 3. Build the model from the recorded SAX events.
        // -----------------------------------------------------------------
        Model model = configurator.buildModelFromSaxEventList(saxEvents);

        // -----------------------------------------------------------------
        // 4. Verify the resulting model.
        // -----------------------------------------------------------------
        assertNotNull("The returned model must not be null", model);
        // The top‑level element for a Logback configuration is "configuration".
        assertEquals("Top model element name must be 'configuration'",
                "configuration", model.getElementName());

        // The model should have no children for this empty configuration.
        assertTrue("Model should have no children for an empty configuration",
                model.getModelChildren().isEmpty());
    }
}
