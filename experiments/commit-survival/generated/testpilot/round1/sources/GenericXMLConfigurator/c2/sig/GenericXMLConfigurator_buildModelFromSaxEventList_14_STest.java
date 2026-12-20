package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Test for {@link GenericXMLConfigurator#buildModelFromSaxEventList(java.util.List)}.
 */
public class GenericXMLConfigurator_buildModelFromSaxEventList_14_STest {

    @Test
    public void testBuildModelFromSaxEventList() throws JoranException {
        // Arrange – create a minimal Logback context and rule store
        Context context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore();

        // The configurator under test
        GenericXMLConfigurator configurator = new GenericXMLConfigurator(context, ruleStore);

        // Record a very small XML fragment (just the root <configuration/> element)
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.record("<configuration></configuration>");
        List<SaxEvent> saxEvents = recorder.getSaxEventList();

        // Act – build the model from the recorded SAX events
        Model model = configurator.buildModelFromSaxEventList(saxEvents);

        // Assert – a non‑null model is produced and its string representation contains the root element name
        assertNotNull("The model returned by buildModelFromSaxEventList must not be null", model);
        String modelString = model.toString();
        assertThat("Model string representation should contain the root element name",
                modelString, Matchers.containsString("configuration"));
    }
}
