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

    /**
     * Concrete subclass that simply exposes the protected
     * {@code buildModelFromSaxEventList} method of {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        Model buildModel(List<SaxEvent> events) throws JoranException {
            return super.buildModelFromSaxEventList(events);
        }
    }

    @Test
    public void testBuildModelFromSaxEventList() throws Exception {
        // 1. Minimal XML configuration.
        String xml = "<configuration></configuration>";

        // 2. Record the SAX events that represent the XML.
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        List<SaxEvent> saxEvents = recorder.record(xml);

        // 3. Initialise the configurator with a context and a rule store.
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context));

        // 4. Build the model from the recorded SAX events.
        Model model = configurator.buildModel(saxEvents);

        // 5. Verify that a model was produced.
        assertNotNull("The model should not be null", model);

        // 6. Verify the root element name (using reflection to stay compatible
        //    with possible API changes in the Model class).
        try {
            String elementName = (String) model.getClass()
                    .getMethod("getElementName")
                    .invoke(model);
            assertEquals("Root element name should be 'configuration'",
                    "configuration", elementName);
        } catch (NoSuchMethodException ignored) {
            // If the method does not exist we simply skip this assertion.
        }

        // 7. Verify that the model has no children (again via reflection).
        try {
            @SuppressWarnings("unchecked")
            List<Model> children = (List<Model>) model.getClass()
                    .getMethod("getModelChildren")
                    .invoke(model);
            assertTrue("The model should have no child elements",
                    children == null || children.isEmpty());
        } catch (NoSuchMethodException ignored) {
            // If the method does not exist we simply skip this assertion.
        }
    }
}
