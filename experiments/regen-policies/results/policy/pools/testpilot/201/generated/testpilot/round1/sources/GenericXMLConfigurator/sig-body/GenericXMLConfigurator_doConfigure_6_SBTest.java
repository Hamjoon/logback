package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_6_SBTest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Minimal, well‑formed Logback configuration XML.
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());

        // Set up a real context so we can inspect the status manager after configuration.
        ContextBase context = new ContextBase();

        // Use a simple rule store – GenericXMLConfigurator does not require any
        // specific rules for an empty <configuration/> element.
        RuleStore ruleStore = new SimpleRuleStore();

        // Create and initialise the configurator.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(ruleStore);

        // The method under test – it should complete without throwing an exception.
        configurator.doConfigure(is);

        // Verify that the configuration did not generate any error‑level statuses.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() >= ErrorCodes.ERROR);
        assertFalse("Configuration should not produce error statuses", hasError);
    }
}
