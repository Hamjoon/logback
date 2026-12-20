package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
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

        // Build a DefineModel with name, value and a CONTEXT scope.
        // The current DefineModel implementation does not expose public setters for
        // value and scope, so we create an anonymous subclass that returns the desired
        // values via the getter methods that the handler uses.
        DefineModel defineModel = new DefineModel() {
            @Override
            public String getName() {
                return "myTestProperty";
            }

            @Override
            public String getValue() {
                return "myTestValue";
            }

            @Override
            public String getScope() {
                // ActionUtil.Scope is an enum; the handler expects the enum name as a string.
                return ActionUtil.Scope.CONTEXT.name();
            }
        };

        // Act: invoke the handler (its constructor requires the Context)
        DefineModelHandler handler = new DefineModelHandler(context);
        handler.handle(mic, defineModel);

        // Assert: the property should be set in the Context because we used CONTEXT scope
        assertEquals("myTestValue", context.getProperty("myTestProperty"));
    }
}
