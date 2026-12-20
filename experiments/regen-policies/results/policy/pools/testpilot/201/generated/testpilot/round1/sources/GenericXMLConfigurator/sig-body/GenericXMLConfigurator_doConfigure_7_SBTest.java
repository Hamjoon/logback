package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_7_SBTest {

    @Test
    public void testDoConfigure() throws JoranException {
        // ------------------------------------------------------------
        // 1. Set up a minimal Logback context and a rule store (no rules)
        // ------------------------------------------------------------
        Context context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore();

        // ------------------------------------------------------------
        // 2. Create the configurator and wire it with the context/rules
        // ------------------------------------------------------------
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(ruleStore);

        // ------------------------------------------------------------
        // 3. Prepare a tiny, well‑formed XML configuration
        // ------------------------------------------------------------
        String xml = "<configuration></configuration>";
        ByteArrayInputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // ------------------------------------------------------------
        // 4. Invoke the method under test
        // ------------------------------------------------------------
        configurator.doConfigure(is, "test.xml");

        // ------------------------------------------------------------
        // 5. Verify that no error status was recorded in the context
        // ------------------------------------------------------------
        int highestLevel = StatusUtil.getHighestLevel(context);
        assertNotEquals("An error status was recorded during configuration",
                ErrorCodes.ERROR, highestLevel);

        // ------------------------------------------------------------
        // 6. Verify that a model was produced (the configurator always
        //    builds a Model instance even when no rules are present)
        // ------------------------------------------------------------
        Model model = configurator.getModel();
        assertNotNull("The configurator should have produced a Model instance", model);
        // The root element of the model should be the <configuration> tag we supplied.
        // The Model API provides getElementName() for this purpose.
        assertEquals("Root element name does not match the supplied XML",
                "configuration", model.getElementName());
    }
}
