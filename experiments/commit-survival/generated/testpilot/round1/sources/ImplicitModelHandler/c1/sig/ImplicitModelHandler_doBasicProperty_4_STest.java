package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Unit test for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImcplicitActionDataForBasicProperty)}.
 *
 * The test verifies that a simple Java‑bean property is correctly set on the object that is
 * currently on top of the {@link ModelInterpretationContext} stack.
 */
public class ImplicitModelHandler_doBasicProperty_4_STest {

    /**
     * Simple bean used to verify that the property setter really writes the expected value.
     */
    public static class TestBean {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    @Test
    public void testDoBasicProperty() {
        // -----------------------------------------------------------------
        // Arrange – create a bean, mock the interpretation context, model
        // and action data that the handler expects.
        // -----------------------------------------------------------------
        TestBean bean = new TestBean();

        // Mock the ModelInterpretationContext – it must return the bean when
        // peekObject() is called and a (dummy) Context for any internal logging.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.peekObject()).thenReturn(bean);
        Mockito.when(mic.getContext()).thenReturn(Mockito.mock(Context.class));

        // Mock the Model – the handler reads the textual value from the model.
        Model model = Mockito.mock(Model.class);
        Mockito.when(model.getValue()).thenReturn("bar");

        // Mock the action data – it supplies the name of the property to set.
        ImcplicitActionDataForBasicProperty actionData = Mockito.mock(ImcplicitActionDataForBasicProperty.class);
        Mockito.when(actionData.getPropertyName()).thenReturn("foo");

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler();
        handler.doBasicProperty(mic, model, actionData);

        // -----------------------------------------------------------------
        // Assert – the bean's property must have been set to the model's value.
        // -----------------------------------------------------------------
        assertEquals("The property 'foo' should have been set to the model's value",
                "bar", bean.getFoo());
    }
}
