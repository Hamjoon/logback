package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.xml.sax.InputSource;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link GenericXMLConfigurator#doConfigure(InputSource)}.
 */
public class GenericXMLConfigurator_doConfigure_12_STest {

    @Test
    public void testDoConfigure() throws JoranException {
        // ----- Arrange -------------------------------------------------------
        // Create a simple Logback context
        ContextBase context = new ContextBase();

        // Initialise the configurator with the required collaborators
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        // SimpleRuleStore now requires a Context in its constructor
        configurator.setRuleStore(new SimpleRuleStore(context));
        // Component registry can be set if needed; the default constructor works
        configurator.setComponentRegistry(new DefaultNestedComponentRegistry());

        // Register the PropertyAction explicitly (optional – JoranConfigurator registers it by default)
        configurator.getRuleStore().addRule(
                new ElementPath("configuration/property"),
                new PropertyAction()
        );

        // Minimal well‑formed XML that sets a property in the context
        String xml = "<configuration>" +
                     "  <property name=\"testKey\" value=\"testValue\"/>" +
                     "</configuration>";
        InputSource inputSource = new InputSource(new java.io.StringReader(xml));

        // ----- Act -----------------------------------------------------------
        configurator.doConfigure(inputSource);

        // ----- Assert --------------------------------------------------------
        // The property defined in the XML must be present in the context
        assertEquals("testValue", context.getProperty("testKey"));
    }
}
