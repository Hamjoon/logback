package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModelHandler_makeInstance_1_STest {

    /**
     * Helper that walks the class hierarchy looking for a declared field with the given name.
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange – a real Context and a mocked ModelInterpretationContext that returns an IfModel
        Context context = new ContextBase();

        // Build an IfModel with a simple condition that always evaluates to true
        IfModel ifModel = new IfModel();
        // The attribute name used by IfModelHandler is "condition"
        ifModel.setCondition("true");

        // Mock the interpretation context to return our IfModel when peekModel() is called
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(ic.peekModel()).thenReturn(ifModel);

        // Act – invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(context, ic);

        // Assert – a non‑null handler of the expected type is returned
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of IfModelHandler",
                handler instanceof IfModelHandler);

        // Use reflection to obtain the private Condition field that the handler created.
        // The field may be declared in IfModelHandler or one of its super‑classes.
        Field conditionField = findField(IfModelHandler.class, "condition");
        Object conditionObj = conditionField.get(handler);

        assertNotNull("Condition field should have been initialised", conditionObj);
        assertTrue("Condition field should be of type Condition",
                conditionObj instanceof Condition);

        // Verify that the condition evaluates to true (as we supplied the literal "true")
        Condition condition = (Condition) conditionObj;
        assertTrue("Condition should evaluate to true", condition.evaluate());
    }
}
