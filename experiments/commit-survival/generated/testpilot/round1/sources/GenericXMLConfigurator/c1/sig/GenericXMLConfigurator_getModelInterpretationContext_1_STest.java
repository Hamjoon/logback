package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_STest {

    @Test
    public void testGetModelInterpretationContext() {
        // Arrange: create a configurator with a real context and a simple rule store
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(new ContextBase());
        configurator.setRuleStore(new SimpleRuleStore());

        // Act: obtain the ModelInterpretationContext
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();

        // Assert: the returned object is not null
        assertNotNull("ModelInterpretationContext should not be null", mic);

        // The ModelInterpretationContext must contain a ModelProcessor of the expected type
        assertNotNull("ModelProcessor should be set", mic.getModelProcessor());
        assertTrue("ModelProcessor should be an instance of DefaultProcessor",
                mic.getModelProcessor() instanceof DefaultProcessor);

        // The interpretation context used by the ModelInterpretationContext must be present
        assertNotNull("InterpretationContext should be set", mic.getInterpretationContext());

        // The interpretation context should have the same rule store that we supplied
        // (the rule store is stored under the key RuleStore.class in the object map)
        Object storedRuleStore = mic.getInterpretationContext().getObject(RuleStore.class);
        assertSame("RuleStore stored in interpretation context must be the one we set",
                configurator.getRuleStore(), storedRuleStore);
    }
}
