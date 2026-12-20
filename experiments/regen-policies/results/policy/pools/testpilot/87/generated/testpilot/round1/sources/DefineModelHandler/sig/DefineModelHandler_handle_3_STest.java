package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link DefineModelHandler#handle(ch.qos.logback.core.model.processor.ModelInterpretationContext, Model)}.
 */
public class DefineModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange: a real ContextBase to observe side‑effects
        ContextBase context = new ContextBase();

        // Mock the ModelInterpretationContext to return our ContextBase
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getInterpretationContext()).thenReturn(context);

        // Build a DefineModel with name, value and LOCAL scope
        DefineModel define = new DefineModel();
        define.setName("myVar");
        define.setValue("myValue");
        // ActionUtil.Scope enum names are upper‑case; use the enum to avoid typo
        define.setScope(ActionUtil.Scope.LOCAL.name());

        // Act: invoke the handler
        DefineModelHandler handler = new DefineModelHandler();
        handler.handle(mic, define);

        // Assert: the variable should be stored in the context under the given name
        Object stored = context.getObject("myVar");
        assertNotNull("Variable should have been stored in the context", stored);
        assertEquals("myValue", stored);
    }
}
