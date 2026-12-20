package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_6_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a minimal Logback XML configuration that defines a
        //    property.  The property will be used later to verify that the
        //    XML was actually parsed and applied.
        // -----------------------------------------------------------------
        String xml = ""
                + "<configuration>\n"
                + "  <property name=\"testProp\" value=\"123\"/>\n"
                + "</configuration>";
        ByteArrayInputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // -----------------------------------------------------------------
        // 2. Build the Logback context and the configurator.  GenericXMLConfigurator
        //    does not initialise its rule store or interpretation context
        //    automatically, so we provide the minimal required objects.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // a simple rule store – the default rules are sufficient for the
        // <property> element used in the test XML.
        RuleStore ruleStore = new SimpleRuleStore();
        configurator.setRuleStore(ruleStore);

        // interpretation context that ties the rule store to the context
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, ruleStore);
        configurator.setInterpretationContext(ic);

        // the default model processor is able to turn the recorded SAX events
        // into a Model and then apply it to the context.
        configurator.setModelProcessor(new DefaultProcessor());

        // -----------------------------------------------------------------
        // 3. Execute the configuration.
        // -----------------------------------------------------------------
        configurator.doConfigure(is);

        // -----------------------------------------------------------------
        // 4. Verify that the property defined in the XML is now present in the
        //    context.  This proves that the XML was read, interpreted and
        //    applied.
        // -----------------------------------------------------------------
        assertEquals("123", context.getProperty("testProp"));

        // -----------------------------------------------------------------
        // 5. Ensure that no error status was recorded during configuration.
        // -----------------------------------------------------------------
        int highestLevel = StatusUtil.getHighestLevel(context.getStatusManager());
        assertTrue("Configuration should not produce errors", highestLevel < ErrorCodes.ERROR);
    }
}
