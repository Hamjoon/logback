package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests {@link GenericXMLConfigurator#buildModelFromSaxEventList(java.util.List)}.
 */
public class GenericXMLConfigurator_buildModelFromSaxEventList_15_STest {

    @Test
    public void testBuildModelFromSaxEventList() throws JoranException {
        // ------------------------------------------------------------
        // 1. Set up the Logback context and rule store (default rules)
        // ------------------------------------------------------------
        Context context = new ContextBase();

        // SimpleRuleStore now requires a Context in its constructor
        RuleStore ruleStore = new SimpleRuleStore(context);

        // DefaultNestedComponentRegistry also needs the Context
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry(context);
        registry.registerDefaultRules(ruleStore);

        // ------------------------------------------------------------
        // 2. Create a concrete configurator (JoranConfigurator) under test
        // ------------------------------------------------------------
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(ruleStore);

        // ------------------------------------------------------------
        // 3. Record a tiny, well‑formed XML configuration as SAX events
        // ------------------------------------------------------------
        String xml = ""
                + "<configuration>\n"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">\n"
                + "    <encoder>\n"
                + "      <pattern>%msg%n</pattern>\n"
                + "    </encoder>\n"
                + "  </appender>\n"
                + "</configuration>";

        // SaxEventRecorder now requires a Context (and optionally an ElementPath)
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.record(xml);
        List<SaxEvent> saxEvents = recorder.getSaxEventList();

        // ------------------------------------------------------------
        // 4. Build the model from the recorded SAX events
        // ------------------------------------------------------------
        Model model = configurator.buildModelFromSaxEventList(saxEvents);

        // ------------------------------------------------------------
        // 5. Verify the result
        // ------------------------------------------------------------
        assertNotNull("The model should not be null", model);
        // The model's string representation contains the element names we supplied.
        assertThat("Model should contain the <appender> element", model.toString(),
                containsString("appender"));
        assertThat("Model should contain the <configuration> root element", model.toString(),
                containsString("configuration"));
    }
}
