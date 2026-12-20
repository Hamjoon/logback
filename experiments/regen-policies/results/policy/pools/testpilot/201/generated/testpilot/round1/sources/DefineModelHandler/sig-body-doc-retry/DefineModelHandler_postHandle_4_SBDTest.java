package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefineModelHandler_postHandle_4_SBDTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock a PropertyDefiner that also implements LifeCycle
        PropertyDefiner mockDefiner = mock(PropertyDefiner.class,
                withSettings().extraInterfaces(LifeCycle.class));
        when(mockDefiner.getPropertyValue()).thenReturn("myValue");
        // LifeCycle.start() should be called
        LifeCycle lifeCycle = (LifeCycle) mockDefiner;

        // mock ModelInterpretationContext
        ModelInterpretationContext mockContext = mock(ModelInterpretationContext.class);
        when(mockContext.peekObject()).thenReturn(mockDefiner);

        // mock Model (not used in the method body)
        Model mockModel = mock(Model.class);

        // mock Context required by DefineModelHandler constructor
        Context mockLogbackContext = mock(Context.class);

        // create the handler with the mocked Context
        DefineModelHandler handler = new DefineModelHandler(mockLogbackContext);

        // inError = false
        Field inErrorField = DefineModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // definer = mockDefiner
        Field definerField = DefineModelHandler.class.getDeclaredField("definer");
        definerField.setAccessible(true);
        definerField.set(handler, mockDefiner);

        // propertyName = "myProp"
        Field propNameField = DefineModelHandler.class.getDeclaredField("propertyName");
        propNameField.setAccessible(true);
        propNameField.set(handler, "myProp");

        // scope = ActionUtil.Scope.CONTEXT
        Field scopeField = DefineModelHandler.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        scopeField.set(handler, ActionUtil.Scope.CONTEXT);

        // ----- act -----------------------------------------------------------
        // mock static ActionUtil to verify setProperty call
        try (MockedStatic<ActionUtil> mockedActionUtil = Mockito.mockStatic(ActionUtil.class)) {
            handler.postHandle(mockContext, mockModel);

            // ----- assert ----------------------------------------------------
            // verify that the object was popped from the stack
            verify(mockContext).popObject();

            // verify that LifeCycle.start() was invoked
            verify(lifeCycle).start();

            // verify that ActionUtil.setProperty was called with the right arguments
            mockedActionUtil.verify(() ->
                    ActionUtil.setProperty(eq(mockContext), eq("myProp"), eq("myValue"),
                            eq(ActionUtil.Scope.CONTEXT)), times(1));
        }
    }
}
