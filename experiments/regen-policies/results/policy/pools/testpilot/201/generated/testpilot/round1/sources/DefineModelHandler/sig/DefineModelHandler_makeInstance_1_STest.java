package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefineModelHandler_makeInstance_1_STest {

    /**
     * Dummy {@link PropertyDefiner} used to verify that the handler correctly
     * instantiates and wires a {@link PropertyDefiner} implementation.
     */
    public static class DummyDefiner extends PropertyDefinerBase {
        @Override
        public String getPropertyValue() {
            return "dummy";
        }
    }

    @Test
    public void testMakeInstance() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create the objects that the handler will consume
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        DefineModel defineModel = new DefineModel();
        defineModel.setName("myProp");
        defineModel.setClassName(DummyDefiner.class.getName());
        defineModel.setScope(ActionUtil.Scope.LOCAL);

        // The handler obtains the model from the ModelInterpretationContext.
        Mockito.when(mockMic.getModel()).thenReturn(defineModel);

        // ------------------------------------------------------------
        // Act – invoke the static factory method under test
        // ------------------------------------------------------------
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockMic);

        // ------------------------------------------------------------
        // Assert – basic sanity checks
        // ------------------------------------------------------------
        assertNotNull("Handler must not be null", handler);

        // ------------------------------------------------------------
        // Assert – verify that the handler's internal state reflects the model
        // ------------------------------------------------------------
        // name
        Field nameField = DefineModelHandler.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(handler);
        assertEquals("Handler name should match model name", "myProp", actualName);

        // scope
        Field scopeField = DefineModelHandler.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        ActionUtil.Scope actualScope = (ActionUtil.Scope) scopeField.get(handler);
        assertEquals("Handler scope should match model scope", ActionUtil.Scope.LOCAL, actualScope);

        // propertyDefiner
        Field pdField = DefineModelHandler.class.getDeclaredField("propertyDefiner");
        pdField.setAccessible(true);
        PropertyDefiner pd = (PropertyDefiner) pdField.get(handler);
        assertNotNull("PropertyDefiner must have been instantiated", pd);
        assertTrue("PropertyDefiner must be an instance of DummyDefiner", pd instanceof DummyDefiner);

        // ------------------------------------------------------------
        // Assert – the PropertyDefiner should have been started and wired with the context
        // ------------------------------------------------------------
        assertTrue("PropertyDefiner should be started (LifeCycle)", ((LifeCycle) pd).isStarted());

        // The PropertyDefinerBase stores the context; verify it was set.
        Field ctxField = PropertyDefinerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Context actualCtx = (Context) ctxField.get(pd);
        assertSame("Context injected into PropertyDefiner must be the same as the one supplied", mockContext, actualCtx);
    }
}
