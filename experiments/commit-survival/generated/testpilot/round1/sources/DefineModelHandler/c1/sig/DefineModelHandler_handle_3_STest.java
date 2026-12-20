package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefineModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange: create a real Context and a ModelInterpretationContext that wraps it
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Build a DefineModel with name, value and a CONTEXT scope
        DefineModel defineModel = new DefineModel();
        defineModel.setName("myTestProperty");
        defineModel.setValue("myTestValue");
        // ActionUtil.Scope is an enum; we store its name as a string (the handler expects a string)
        defineModel.setScope(ActionUtil.Scope.CONTEXT.name());

        // Act: invoke the handler
        DefineModelHandler handler = new DefineModelHandler();
        handler.handle(mic, defineModel);

        // Assert: the property should be set in the Context (because we used CONTEXT scope)
        assertEquals("myTestValue", context.getProperty("myTestProperty"));
    }
}
