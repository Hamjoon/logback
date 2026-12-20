package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.JoranConfigurator;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.StringReader;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelFromSaxEventList_14_SBTest {

    @Test
    public void testBuildModelFromSaxEventList() throws Exception {
        // -----------------------------------------------------------------
        // 1. Record SAX events for a minimal Logback configuration XML.
        // -----------------------------------------------------------------
        String xml = "<configuration></configuration>";
        ContextBase context = new ContextBase();

        // SaxEventRecorder now requires a Context (and optionally an ElementPath)
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        XMLReader xmlReader = XMLReaderFactory.createXMLReader();
        xmlReader.setContentHandler(recorder);
        xmlReader.parse(new InputSource(new StringReader(xml)));

        List<SaxEvent> saxEvents = recorder.getSaxEventList();
        assertNotNull("SAX event list must not be null", saxEvents);
        assertFalse("SAX event list must contain events", saxEvents.isEmpty());

        // -----------------------------------------------------------------
        // 2. Prepare a concrete configurator (JoranConfigurator) with the
        //    minimal required infrastructure (Context, RuleStore).
        // -----------------------------------------------------------------
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context));
        // The component registry is optional for this simple test; the
        // configurator will create a default one if needed.

        // -----------------------------------------------------------------
        // 3. Build the model from the recorded SAX events.
        // -----------------------------------------------------------------
        Model model = configurator.buildModelFromSaxEventList(saxEvents);

        // -----------------------------------------------------------------
        // 4. Verify the resulting model.
        // -----------------------------------------------------------------
        assertNotNull("The returned model must not be null", model);

        // Use reflection to stay compatible with possible API changes.
        Method getElementName = model.getClass().getMethod("getElementName");
        String elementName = (String) getElementName.invoke(model);
        assertEquals("Top model element name must be 'configuration'",
                "configuration", elementName);

        Method getModelChildren = model.getClass().getMethod("getModelChildren");
        @SuppressWarnings("unchecked")
        List<?> children = (List<?>) getModelChildren.invoke(model);
        assertTrue("Model should have no children for an empty configuration",
                children.isEmpty());
    }
}
