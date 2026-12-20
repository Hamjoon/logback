package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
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

        // Initialise a rule store – the constructor now requires a Context.
        RuleStore ruleStore = new SimpleRuleStore(context);

        // Use the concrete JoranConfigurator (a subclass of GenericXMLConfigurator).
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        // The rule store can be injected via reflection because the setter is protected.
        // This mirrors the behaviour of the real configurator which would set it internally.
        try {
            java.lang.reflect.Field rsField = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
            rsField.setAccessible(true);
            rsField.set(configurator, ruleStore);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject RuleStore into configurator", e);
        }

        // The method under test – it should complete without throwing an exception.
        configurator.doConfigure(is);

        // Verify that the configuration did not generate any error‑level statuses.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() >= Status.ERROR);
        assertFalse("Configuration should not produce error statuses", hasError);
    }
}
