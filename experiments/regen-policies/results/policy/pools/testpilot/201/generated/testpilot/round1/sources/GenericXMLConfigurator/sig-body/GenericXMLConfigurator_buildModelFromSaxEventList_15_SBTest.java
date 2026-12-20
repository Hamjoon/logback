package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelFromSaxEventList_15_SBTest {

    @Test
    public void testBuildModelFromSaxEventList() throws Exception {
        // 1. Prepare a minimal XML configuration.
        String xml = "<configuration></configuration>";

        // 2. Record the SAX events that represent the XML.
        SaxEventRecorder recorder = new SaxEventRecorder();
        List<SaxEvent> saxEvents = recorder.record(xml);

        // 3. Initialise the configurator with a context and a rule store.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(new ContextBase());               // ContextAwareBase provides this setter
        configurator.setRuleStore(new SimpleRuleStore());        // SimpleRuleStore contains the default rules

        // 4. Build the model from the recorded SAX events.
        Model model = configurator.buildModelFromSaxEventList(saxEvents);

        // 5. Verify that a model was produced and that it represents the root element.
        assertNotNull("The model should not be null", model);
        assertEquals("Root element name should be 'configuration'",
                "configuration", model.getElementName());

        // 6. The model should have no children for this empty configuration.
        assertTrue("The model should have no child elements", model.getModelChildren().isEmpty());
    }
}
