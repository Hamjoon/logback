package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getModelInterpretationContext_1_STest {

    /**
     * Helper that invokes a no‑arg method via reflection and returns the result.
     */
    private static Object invoke(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (NoSuchMethodException e) {
            fail("Method '" + methodName + "' not found on class " + target.getClass().getName());
            return null; // unreachable
        } catch (IllegalAccessException | InvocationTargetException e) {
            fail("Failed to invoke method '" + methodName + "': " + e);
            return null; // unreachable
        }
    }

    @Test
    public void testGetModelInterpretationContext() {
        // -----------------------------------------------------------------
        // Arrange: use a concrete implementation of GenericXMLConfigurator
        // -----------------------------------------------------------------
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // -----------------------------------------------------------------
        // Act: obtain the ModelInterpretationContext (type is not compiled‑time known)
        // -----------------------------------------------------------------
        Object mic = configurator.getModelInterpretationContext();

        // -----------------------------------------------------------------
        // Assert: basic non‑null contract
        // -----------------------------------------------------------------
        assertNotNull("ModelInterpretationContext must not be null", mic);

        // -----------------------------------------------------------------
        // The ModelInterpretationContext is expected to expose:
        //   - getModel()
        //   - getInterpretationContext()
        //   - getProcessor()
        // We use reflection so the test compiles even if the concrete class
        // name changes in future Logback versions.
        // -----------------------------------------------------------------
        Object model = invoke(mic, "getModel");
        assertNotNull("Model must be created", model);

        Object interpretationContext = invoke(mic, "getInterpretationContext");
        assertNotNull("SaxEventInterpretationContext must be created", interpretationContext);
        assertTrue("InterpretationContext should be a SaxEventInterpretationContext",
                interpretationContext instanceof SaxEventInterpretationContext);

        // -----------------------------------------------------------------
        // Verify the SaxEventInterpreter inside the interpretation context
        // -----------------------------------------------------------------
        Object interpreterObj = invoke(interpretationContext, "getInterpreter");
        assertNotNull("SaxEventInterpreter must be present", interpreterObj);
        assertTrue("Interpreter should be a SaxEventInterpreter",
                interpreterObj instanceof SaxEventInterpreter);

        SaxEventInterpreter interpreter = (SaxEventInterpreter) interpreterObj;

        // RuleStore must be a SimpleRuleStore
        assertTrue("RuleStore should be a SimpleRuleStore",
                interpreter.getRuleStore() instanceof SimpleRuleStore);

        // NestedComponentRegistry must be a DefaultNestedComponentRegistry
        assertTrue("NestedComponentRegistry should be a DefaultNestedComponentRegistry",
                interpreter.getNestedComponentRegistry() instanceof DefaultNestedComponentRegistry);

        // -----------------------------------------------------------------
        // Verify the processor
        // -----------------------------------------------------------------
        Object processor = invoke(mic, "getProcessor");
        assertNotNull("Processor must be created", processor);
        assertTrue("Processor should be a DefaultProcessor",
                processor instanceof DefaultProcessor);
    }
}
