package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefineModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange – create a mock Context and a real ModelInterpretationContext
        Context mockContext = org.mockito.Mockito.mock(Context.class);

        // Create a DefineModel that the handler is supposed to process
        DefineModel defineModel = new DefineModel();
        defineModel.setName("myProp");

        // The current Logback version does not expose a public setValue(..) method.
        // Set the private 'value' field via reflection instead.
        Field valueFieldInModel = DefineModel.class.getDeclaredField("value");
        valueFieldInModel.setAccessible(true);
        valueFieldInModel.set(defineModel, "myValue");

        // Build a ModelInterpretationContext with the model and the desired scope
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                defineModel,
                ActionUtil.Scope.LOCAL
        );

        // Act – invoke the static factory method
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mic);

        // Assert – the handler is created and its internal state reflects the supplied model and scope
        assertNotNull("Handler should not be null", handler);

        // Use reflection to inspect private fields (context, name, value, scope)
        Field ctxField = DefineModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        assertSame("Context should be the one supplied", mockContext, ctxField.get(handler));

        Field nameField = DefineModelHandler.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertEquals("Property name should be set from DefineModel", "myProp", nameField.get(handler));

        Field valueField = DefineModelHandler.class.getDeclaredField("value");
        valueField.setAccessible(true);
        assertEquals("Property value should be set from DefineModel", "myValue", valueField.get(handler));

        Field scopeField = DefineModelHandler.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        assertEquals("Scope should be the one supplied by the interpretation context",
                ActionUtil.Scope.LOCAL, scopeField.get(handler));
    }
}
