package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.action.ActionUtil;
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

        // Build a DefineModel instance that mimics a <define> element.
        DefineModel define = new DefineModel();
        define.setName("test.property");
        define.setValue("testValue");
        // Use the string representation of the enum constant for the scope.
        define.setScope(ActionUtil.Scope.LOCAL.toString());

        // The handler under test.
        DefineModelHandler handler = new DefineModelHandler();

        // ----- act -----------------------------------------------------------
        handler.handle(mic, define);

        // ----- assert --------------------------------------------------------
        // Verify that the handler asked the interpretation context to register the
        // substitution property with the expected name and value.
        Mockito.verify(mic).addSubstitutionProperty("test.property", "testValue");
    }
}
