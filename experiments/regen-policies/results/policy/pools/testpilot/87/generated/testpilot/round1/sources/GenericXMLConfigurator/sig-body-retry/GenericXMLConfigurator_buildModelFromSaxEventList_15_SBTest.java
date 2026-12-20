package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.io.StringReader;
import java.util.List;
import org.xml.sax.InputSource;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelFromSaxEventList_15_SBTest {

    @Test
    public void testBuildModelFromSaxEventList() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a minimal XML configuration that Logback understands.
        // -----------------------------------------------------------------
        String xml = "<configuration></configuration>";

        // -----------------------------------------------------------------
        // 2. Record the SAX events generated from the XML string.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(new InputSource(new StringReader(xml)));
        List<SaxEvent> saxEvents = recorder.getSaxEventList();

        // -----------------------------------------------------------------
        // 3. Initialise the configurator with the minimal required collaborators.
        // -----------------------------------------------------------------
        // GenericXMLConfigurator is abstract; use its concrete subclass.
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context));
        configurator.setComponentRegistry(new DefaultNestedComponentRegistry());

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        Model model = configurator.buildModelFromSaxEventList(saxEvents);

        // -----------------------------------------------------------------
        // 5. Verify the result – the model must represent the <configuration> element.
        // -----------------------------------------------------------------
        assertNotNull("The returned Model must not be null", model);
        // The Model class exposes the element name via getName().
        assertEquals("Root model name should match the XML element",
                     "configuration", model.getName());

        // Additionally, the model should have no children for this empty configuration.
        assertTrue("Root model should have no children for an empty configuration",
                   model.getModelChildren().isEmpty());
    }
}
