package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImcplicitActionDataForBasicProperty)}.
 */
public class ImplicitModelHandler_doBasicProperty_4_STest {

    /** Simple bean used to verify that a property is set correctly. */
    public static class SimpleBean {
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
        // Arrange
        // -----------------------------------------------------------------
        // 1. The target bean whose property will be set.
        SimpleBean bean = new SimpleBean();

        // 2. A ComponentModel wrapping the bean – this is the Model instance
        //    that the handler will receive.
        ComponentModel model = new ComponentModel(bean);

        // 3. Mocked interpretation context – not used directly by the method
        //    under test but required by the signature.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // 4. Mocked action data that supplies the property name and value.
        ImcplicitActionDataForBasicProperty actionData = Mockito.mock(ImcplicitActionDataForBasicProperty.class);
        Mockito.when(actionData.getPropertyName()).thenReturn("foo");
        Mockito.when(actionData.getValue()).thenReturn("bar");

        // 5. The handler under test.
        ImplicitModelHandler handler = new ImplicitModelHandler();

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.doBasicProperty(mic, model, actionData);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals("The property 'foo' should have been set to 'bar' on the bean",
                "bar", bean.getFoo());
    }
}
