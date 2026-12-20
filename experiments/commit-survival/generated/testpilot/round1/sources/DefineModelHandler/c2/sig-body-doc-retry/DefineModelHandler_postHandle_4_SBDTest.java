package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefineModelHandler_postHandle_4_SBDTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the interpretation context and model (model is not used in the method)
        ModelInterpretationContext interpretationContext = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);

        // Mock a Context required by DefineModelHandler's constructor
        Context context = mock(Context.class);

        // Create a mock PropertyDefiner that also implements LifeCycle
        PropertyDefiner definer = mock(PropertyDefiner.class,
                withSettings().extraInterfaces(LifeCycle.class));

        // Configure the definer to return a non‑null property value
        String propertyName = "myTestProperty";
        String propertyValue = "myTestValue";
        when(definer.getPropertyValue()).thenReturn(propertyValue);

        // The interpretation context should return the definer when peekObject is called
        when(interpretationContext.peekObject()).thenReturn(definer);
        // popObject does nothing (just verify it is called)
        doNothing().when(interpretationContext).popObject();

        // Create the handler under test (constructor now requires a Context)
        DefineModelHandler handler = new DefineModelHandler(context);

        // Use reflection to inject the private fields required for the logic
        Field definerField = DefineModelHandler.class.getDeclaredField("definer");
        definerField.setAccessible(true);
        definerField.set(handler, definer);

        Field propertyNameField = DefineModelHandler.class.getDeclaredField("propertyName");
        propertyNameField.setAccessible(true);
        propertyNameField.set(handler, propertyName);

        Field scopeField = DefineModelHandler.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        scopeField.set(handler, Scope.CONTEXT); // any valid scope

        Field inErrorField = DefineModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // Mock the static ActionUtil.setProperty method
        try (MockedStatic<ActionUtil> mockedActionUtil = Mockito.mockStatic(ActionUtil.class)) {
            // ----- Act ---------------------------------------------------------
            handler.postHandle(interpretationContext, model);

            // ----- Assert ------------------------------------------------------
            // Verify that the definer (which also implements LifeCycle) was started
            verify((LifeCycle) definer).start();

            // Verify that the property was set in the expected scope
            mockedActionUtil.verify(() ->
                    ActionUtil.setProperty(eq(interpretationContext),
                                            eq(propertyName),
                                            eq(propertyValue),
                                            eq(Scope.CONTEXT)),
                    times(1));

            // Verify that the object was popped from the stack
            verify(interpretationContext, times(1)).popObject();
        }
    }
}
