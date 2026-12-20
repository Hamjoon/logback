package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit test for {@link DefineModelHandler#handle(ModelInterpretationContext, Model)}.
 *
 * The test verifies that a {@link DefineModel} with a name, value and scope
 * results in a call to {@link ModelInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class DefineModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the interpretation context that the handler will interact with.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Mock a DefineModel instance that mimics a <define> element.
        DefineModel define = Mockito.mock(DefineModel.class);
        Mockito.when(define.getName()).thenReturn("test.property");
        Mockito.when(define.getValue()).thenReturn("testValue");
        Mockito.when(define.getScope()).thenReturn(ActionUtil.Scope.LOCAL.toString());

        // Mock a Context required by the handler's constructor.
        Context context = Mockito.mock(Context.class);

        // The handler under test.
        DefineModelHandler handler = new DefineModelHandler(context);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, define);

        // ----- assert --------------------------------------------------------
        // Verify that the handler asked the interpretation context to register the
        // substitution property with the expected name and value.
        Mockito.verify(mic).addSubstitutionProperty("test.property", "testValue");
    }
}
