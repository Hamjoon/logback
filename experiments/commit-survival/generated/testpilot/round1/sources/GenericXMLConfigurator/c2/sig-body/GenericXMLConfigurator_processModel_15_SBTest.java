package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link GenericXMLConfigurator#processModel(Model)}.
 */
public class GenericXMLConfigurator_processModel_15_SBTest {

    @Test
    public void testProcessModel() {
        // Arrange: a real ContextBase (no need for a mock – it behaves like a normal context)
        ContextBase context = new ContextBase();

        // The configurator under test
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Build a minimal Model that mimics an empty <configuration/> element
        Model model = new Model();
        model.setName("configuration"); // the root element name expected by Logback

        // Act: invoke the method under test
        configurator.processModel(model);

        // Assert: no error status should have been recorded in the context
        int highestLevel = StatusUtil.getHighestLevel(context);
        // Logback uses INFO (1) as the baseline when nothing bad happened.
        // Ensure the highest level is not ERROR (3) and not WARN (2) either.
        assertThat(highestLevel, Matchers.equalTo(StatusUtil.INFO));
    }
}
