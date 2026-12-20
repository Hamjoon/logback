package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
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
        defineModel.setValue("myValue");

        // Act: invoke the handler
        DefineModelHandler handler = new DefineModelHandler();
        handler.postHandle(mic, defineModel);

        // Assert: the property should be stored in the context
        assertEquals("myValue", context.getProperty("myProp"));
    }
}
