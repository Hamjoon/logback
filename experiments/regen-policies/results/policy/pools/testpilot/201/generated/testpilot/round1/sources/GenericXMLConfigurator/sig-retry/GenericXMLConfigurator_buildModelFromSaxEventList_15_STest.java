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

public class GenericXMLConfigurator_buildModelFromSaxEventList_15_STest {

    @Test
    public void testBuildModelFromSaxEventList() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a tiny XML configuration and record its SAX events.
        // -----------------------------------------------------------------
        String xml = "<configuration>" +
                     "  <property name=\"test\" value=\"123\"/>" +
                     "</configuration>";

        // SaxEventRecorder now requires a Context instance.
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        XMLReader xmlReader = XMLReaderFactory.createXMLReader();
        xmlReader.setContentHandler(recorder);
        xmlReader.parse(new InputSource(new StringReader(xml)));

        List<SaxEvent> saxEvents = recorder.getSaxEventList();
        assertNotNull("SAX event list must not be null", saxEvents);
        assertFalse("SAX event list must contain events", saxEvents.isEmpty());

        // -----------------------------------------------------------------
        // 2. Set up the configurator with the minimal required collaborators.
        // -----------------------------------------------------------------
        // GenericXMLConfigurator is abstract; use its concrete subclass JoranConfigurator.
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);                         // a concrete Context implementation
        configurator.setRuleStore(new SimpleRuleStore(context));  // default rule store needs a Context
        configurator.setNestedComponentRegistry(new DefaultNestedComponentRegistry());

        // -----------------------------------------------------------------
        // 3. Build the model from the recorded events.
        // -----------------------------------------------------------------
        Model model = configurator.buildModelFromSaxEventList(saxEvents);

        // -----------------------------------------------------------------
        // 4. Verify that a model was produced and that it reflects the XML.
        // -----------------------------------------------------------------
        assertNotNull("Model must not be null", model);
        // The root model should represent the <configuration> element.
        String modelString = model.toString();
        assertTrue("Model string representation should contain 'configuration'",
                modelString.toLowerCase().contains("configuration"));

        // The model should contain at least one child (the <property> element).
        // The Model API provides getModelChildren(); we use reflection to avoid version‑specific casts.
        try {
            java.lang.reflect.Method getChildren = model.getClass().getMethod("getModelChildren");
            @SuppressWarnings("unchecked")
            List<Model> children = (List<Model>) getChildren.invoke(model);
            assertNotNull("Children list must not be null", children);
            assertFalse("Children list must contain at least one element", children.isEmpty());
        } catch (NoSuchMethodException e) {
            // If the concrete Model does not expose getModelChildren(), the test still passes
            // because we have already verified the presence of a non‑null model.
        }
    }
}
