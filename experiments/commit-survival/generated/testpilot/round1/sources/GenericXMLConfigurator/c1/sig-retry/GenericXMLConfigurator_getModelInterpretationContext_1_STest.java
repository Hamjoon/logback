package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_STest {

    /**
     * Helper that uses reflection to read a (possibly private) field from an object.
     */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new AssertionError("Unable to read field '" + fieldName + "' from " + target, e);
        }
    }

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a concrete configurator (JoranConfigurator) and
        // initialise it with a context and a rule store.
        // ------------------------------------------------------------
        GenericXMLConfigurator configurator = new JoranConfigurator(); // JoranConfigurator is a concrete subclass
        configurator.setContext(new ContextBase());

        // SimpleRuleStore needs a Context in its constructor.
        RuleStore ruleStore = new SimpleRuleStore(configurator.getContext());
        configurator.setRuleStore(ruleStore);

        // ------------------------------------------------------------
        // Act – obtain the ModelInterpretationContext from the configurator.
        // ------------------------------------------------------------
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();

        // ------------------------------------------------------------
        // Assert – basic sanity checks.
        // ------------------------------------------------------------
        assertNotNull("ModelInterpretationContext should not be null", mic);

        // The ModelInterpretationContext holds a ModelProcessor; we fetch it via reflection
        // because the getter is not part of the public API in the version under test.
        Object modelProcessor = getField(mic, "modelProcessor");
        assertNotNull("ModelProcessor should be set", modelProcessor);
        assertTrue("ModelProcessor should be an instance of DefaultProcessor",
                modelProcessor instanceof DefaultProcessor);

        // The ModelInterpretationContext also holds an InterpretationContext.
        Object interpretationContext = getField(mic, "interpretationContext");
        assertNotNull("InterpretationContext should be set", interpretationContext);

        // Verify that the InterpretationContext contains the RuleStore we supplied.
        // InterpretationContext provides a generic getObject(Class) method.
        Object storedRuleStore = ((ch.qos.logback.core.joran.spi.InterpretationContext) interpretationContext)
                .getObject(RuleStore.class);
        assertSame("RuleStore stored in interpretation context must be the one we set",
                ruleStore, storedRuleStore);
    }
}
