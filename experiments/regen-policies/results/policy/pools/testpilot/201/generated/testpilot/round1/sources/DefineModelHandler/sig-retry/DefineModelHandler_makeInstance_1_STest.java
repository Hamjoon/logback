package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefineModelHandler_makeInstance_1_STest {

    /**
     * Dummy {@link PropertyDefiner} used to verify that the handler correctly
     * instantiates and wires a {@link PropertyDefiner} implementation.
     */
    public static class DummyDefiner extends ContextAwareBase implements PropertyDefiner {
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

        // Use a real ModelInterpretationContext (no need to mock the missing getModel() method)
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        DefineModel defineModel = new DefineModel();
        defineModel.setName("myProp");
        defineModel.setClassName(DummyDefiner.class.getName());
        // The scope is stored as a String in DefineModel
        defineModel.setScope(ActionUtil.Scope.LOCAL.name());

        // Attach the model to the interpretation context
        mic.setModel(defineModel);

        // ------------------------------------------------------------
        // Act – invoke the static factory method under test
        // ------------------------------------------------------------
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mic);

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

        // The ContextAwareBase stores the context; verify it was set.
        Field ctxField = ContextAwareBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Context actualCtx = (Context) ctxField.get(pd);
        assertSame("Context injected into PropertyDefiner must be the same as the one supplied",
                mockContext, actualCtx);
    }
}
