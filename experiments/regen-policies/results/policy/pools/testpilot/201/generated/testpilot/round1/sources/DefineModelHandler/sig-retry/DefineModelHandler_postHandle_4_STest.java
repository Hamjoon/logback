package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefineModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange: create a real Context and a ModelInterpretationContext that wraps it
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Create a DefineModel with a simple name/value pair
        DefineModel defineModel = new DefineModel();
        defineModel.setName("myProp");

        // Set the value – use the setter if it exists, otherwise fall back to reflection
        try {
            Method setValue = DefineModel.class.getMethod("setValue", String.class);
            setValue.invoke(defineModel, "myValue");
        } catch (NoSuchMethodException e) {
            Field valueField = DefineModel.class.getDeclaredField("value");
            valueField.setAccessible(true);
            valueField.set(defineModel, "myValue");
        }

        // Act: invoke the handler (it requires a Context in its constructor)
        DefineModelHandler handler = new DefineModelHandler(context);
        handler.postHandle(mic, defineModel);

        // Assert: the property should be stored in the context
        assertEquals("myValue", context.getProperty("myProp"));
    }
}
