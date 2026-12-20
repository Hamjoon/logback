package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() {
        // Arrange ------------------------------------------------------------
        // a simple context that will store the property
        ContextBase context = new ContextBase();

        // the handler under test – it requires a Context in its constructor
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // a PropertyModel describing the property to be set
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setName("testKey");
        propertyModel.setValue("testValue");
        // use the default scope (LOCAL) – PropertyModel expects a String
        propertyModel.setScope(ActionUtil.Scope.LOCAL.name());

        // Act -----------------------------------------------------------------
        // The handler's handle method does not need a real ModelInterpretationContext
        // for the simple property‑setting logic we are testing, so we pass null.
        handler.handle(null, propertyModel);

        // Assert --------------------------------------------------------------
        // the property should now be present in the handler's context
        assertEquals("testValue", context.getProperty("testKey"));
    }
}
