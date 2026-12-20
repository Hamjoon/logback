package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.Model;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.JoranConfigurator;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelFromSaxEventList_14_STest {

    @Test
    public void testBuildModelFromSaxEventList() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a minimal XML configuration and record its SAX events.
        // -----------------------------------------------------------------
        String xml = "<configuration></configuration>";
        Context context = new ContextBase();

        SaxEventRecorder recorder = new SaxEventRecorder(context);
        XMLReader xmlReader = XMLReaderFactory.createXMLReader();
        xmlReader.setContentHandler(recorder);
        xmlReader.parse(new InputSource(new StringReader(xml)));

        List<SaxEvent> saxEvents = recorder.getSaxEventList();
        assertNotNull("SAX event list must not be null", saxEvents);
        assertFalse("SAX event list must contain events", saxEvents.isEmpty());

        // -----------------------------------------------------------------
        // 2. Initialise the configurator with a context and a rule store.
        // -----------------------------------------------------------------
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context));

        // -----------------------------------------------------------------
        // 3. Build the model from the recorded events.
        // -----------------------------------------------------------------
        Model model = configurator.buildModelFromSaxEventList(saxEvents);

        // -----------------------------------------------------------------
        // 4. Verify the resulting model.
        // -----------------------------------------------------------------
        assertNotNull("Model must not be null", model);
        // The root element of a Logback configuration model is named "configuration".
        assertEquals("Root model name should be 'configuration'",
                "configuration", model.getModelName());

        // The model should have no children for the empty configuration.
        assertTrue("Model should have no child elements", model.getChildren().isEmpty());
    }
}
