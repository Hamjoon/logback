package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ImplicitModelHandler#doBasicProperty(ch.qos.logback.core.model.processor.ModelInterpretationContext, Model, ImcplicitActionDataForBasicProperty)}.
 */
public class ImplicitModelHandler_doBasicProperty_4_STest {

    /**
     * Verifies that a basic property is set on the object currently on the
     * {@link ModelInterpretationContext} stack.
     */
    @Test
    public void testDoBasicProperty() {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // a simple bean that will receive the property value
        class TestBean {
            private String foo;
            public void setFoo(String foo) { this.foo = foo; }
            public String getFoo() { return foo; }
        }
        TestBean bean = new TestBean();

        // mock the ModelInterpretationContext so that peekObject() returns our bean
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.peekObject()).thenReturn(bean);

        // mock the Model to return a concrete value for the property
        Model model = Mockito.mock(Model.class);
        Mockito.when(model.getValue()).thenReturn("bar");

        // mock the action data to indicate which property name we are dealing with
        ImcplicitActionDataForBasicProperty actionData = Mockito.mock(ImcplicitActionDataForBasicProperty.class);
        Mockito.when(actionData.getPropertyName()).thenReturn("foo");

        // the handler under test
        ImplicitModelHandler handler = new ImplicitModelHandler();

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.doBasicProperty(mic, model, actionData);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals("The bean's foo property should be set to the model's value",
                     "bar", bean.getFoo());
    }
}
