package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() {
        // Arrange ------------------------------------------------------------
        // a simple context that will store the property
        ContextBase context = new ContextBase();

        // the handler under test
        PropertyModelHandler handler = new PropertyModelHandler();
        handler.setContext(context);               // ContextAwareBase provides this setter

        // a mock ModelInterpretationContext – the helper does not use it for the
        // simple property‑setting logic we are interested in
        ModelInterpretationContext mic = org.mockito.Mockito.mock(ModelInterpretationContext.class);

        // a PropertyModel describing the property to be set
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setName("testKey");
        propertyModel.setValue("testValue");
        // use the default scope (LOCAL) – the helper will honour this
        propertyModel.setScope(ActionUtil.Scope.LOCAL);

        // Act -----------------------------------------------------------------
        handler.handle(mic, propertyModel);

        // Assert --------------------------------------------------------------
        // the property should now be present in the handler's context
        assertEquals("testValue", context.getProperty("testKey"));
    }
}
