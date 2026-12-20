package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefineModelHandler_postHandle_4_SBDTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a real Context so that ActionUtil can store the property
        ContextBase context = new ContextBase();

        // mock ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);
        // popObject does nothing
        Mockito.doNothing().when(mic).popObject();

        // mock a PropertyDefiner that also implements LifeCycle
        PropertyDefiner definer = Mockito.mock(PropertyDefiner.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));
        Mockito.when(definer.getPropertyValue()).thenReturn("theValue");
        // start() should be called
        LifeCycle lc = (LifeCycle) definer;
        Mockito.doNothing().when(lc).start();

        // make peekObject return the definer (the correct object on the stack)
        Mockito.when(mic.peekObject()).thenReturn(definer);

        // DefineModel with a name and a scope (the handler reads these via reflection)
        DefineModel defineModel = new DefineModel();
        // use reflection because DefineModel does not expose setters in this test environment
        Field nameField = DefineModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(defineModel, "myProp");
        Field scopeField = DefineModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        scopeField.set(defineModel, ActionUtil.Scope.LOCAL);

        // instantiate the handler – the constructor expects a Context, not a DefineModel
        DefineModelHandler handler = new DefineModelHandler(context);

        // inject the DefineModel instance into the handler (private field "model")
        Field modelField = DefineModelHandler.class.getDeclaredField("model");
        modelField.setAccessible(true);
        modelField.set(handler, defineModel);

        // inject private fields that the handler uses
        // definer
        Field definerField = DefineModelHandler.class.getDeclaredField("definer");
        definerField.setAccessible(true);
        definerField.set(handler, definer);
        // propertyName (copied from DefineModel.name)
        Field propNameField = DefineModelHandler.class.getDeclaredField("propertyName");
        propNameField.setAccessible(true);
        propNameField.set(handler, "myProp");
        // scope (copied from DefineModel.scope)
        Field scopeHandlerField = DefineModelHandler.class.getDeclaredField("scope");
        scopeHandlerField.setAccessible(true);
        scopeHandlerField.set(handler, ActionUtil.Scope.LOCAL);
        // inError flag – ensure it is false
        Field inErrorField = DefineModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, Mockito.mock(Model.class));

        // ----- assert ---------------------------------------------------------
        // the property should have been set in the context
        assertEquals("theValue", context.getProperty("myProp"));
        // the LifeCycle.start() method should have been invoked
        Mockito.verify(lc).start();
    }
}
