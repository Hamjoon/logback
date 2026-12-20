package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_STest {

    @Test
    public void testGetModelInterpretationContext() throws JoranException {
        // Arrange – create a configurator with a minimal, valid environment
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();

        // a real Context implementation
        configurator.setContext(new ContextBase());

        // rule store – the simplest implementation works for the test
        configurator.setRuleStore(new SimpleRuleStore());

        // element path – required for the interpreter, can be empty
        configurator.setElementPath(new ElementPath());

        // The configurator lazily creates its internal model and interpretation context.
        // First call – should create a new ModelInterpretationContext
        ModelInterpretationContext micFirst = configurator.getModelInterpretationContext();

        assertNotNull("ModelInterpretationContext must not be null", micFirst);

        // The underlying model must have been created
        Model model = micFirst.getModel();
        assertNotNull("Model inside ModelInterpretationContext must not be null", model);

        // The underlying SaxEventInterpretationContext must be present
        SaxEventInterpretationContext sic = micFirst.getInterpretationContext();
        assertNotNull("SaxEventInterpretationContext must not be null", sic);

        // The interpreter context must be linked to the same Context we supplied
        assertSame("InterpretationContext should use the configurator's Context",
                configurator.getContext(), sic.getContext());

        // Second call – should return the same cached instance
        ModelInterpretationContext micSecond = configurator.getModelInterpretationContext();
        assertSame("Subsequent calls must return the same ModelInterpretationContext instance",
                micFirst, micSecond);
    }
}
