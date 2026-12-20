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
 * Test for {@link GenericXMLConfigurator#getModelInterpretationContext()}.
 */
public class GenericXMLConfigurator_getModelInterpretationContext_1_SBTest {

    @Test
    public void testGetModelInterpretationContext() {
        // Arrange: create a Context and a RuleStore that will be supplied to the configurator.
        Context context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore(context);

        // Act: instantiate a concrete subclass of the abstract GenericXMLConfigurator
        // and retrieve the ModelInterpretationContext.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator(context, ruleStore) {
            @Override
            protected void addInstanceRules(RuleStore rs) {
                // No custom instance rules needed for this test.
            }

            @Override
            protected void addImplicitRules(RuleStore rs) {
                // No implicit rules needed for this test.
            }

            @Override
            protected void addModelHandlerRules(RuleStore rs) {
                // No model‑handler rules needed for this test.
            }
        };

        ModelInterpretationContext mic = configurator.getModelInterpretationContext();

        // Assert: the returned object must be non‑null and must be linked to the supplied context.
        assertNotNull("ModelInterpretationContext should not be null", mic);
        assertSame("The context inside ModelInterpretationContext must be the one supplied to the configurator",
                context, mic.getContext());

        // Additionally, verify that the returned instance is of the expected type.
        assertTrue("Returned object should be an instance of ModelInterpretationContext",
                mic instanceof ModelInterpretationContext);
    }
}
