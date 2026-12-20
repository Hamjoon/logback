package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DefineModelHandler#handle(ch.qos.logback.core.model.processor.ModelInterpretationContext, Model)}.
 */
public class DefineModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange: a real ContextBase to observe side‑effects
        ContextBase context = new ContextBase();

        // Use a real ModelInterpretationContext – it only needs a Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Mock the DefineModel – we only need the getters that the handler uses
        DefineModel define = Mockito.mock(DefineModel.class);
        Mockito.when(define.getName()).thenReturn("myVar");
        Mockito.when(define.getValue()).thenReturn("myValue");
        Mockito.when(define.getScope()).thenReturn(ActionUtil.Scope.LOCAL.name());

        // Act: invoke the handler (its constructor requires a Context)
        DefineModelHandler handler = new DefineModelHandler(context);
        handler.handle(mic, define);

        // Assert: the variable should be stored in the context under the given name
        Object stored = context.getObject("myVar");
        assertNotNull("Variable should have been stored in the context", stored);
        assertEquals("myValue", stored);
    }
}
