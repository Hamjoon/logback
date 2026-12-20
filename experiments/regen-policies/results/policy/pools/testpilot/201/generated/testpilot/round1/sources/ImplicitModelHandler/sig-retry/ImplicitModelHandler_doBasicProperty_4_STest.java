package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImplicitActionDataForBasicProperty)}.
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
        ComponentModel model = new ComponentModel();
        model.setObject(bean);               // ComponentModel stores the actual object

        // 3. Mocked interpretation context – not used directly by the method
        //    under test but required by the signature.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // 4. Mocked action data that supplies the property name and value.
        ImplicitActionDataForBasicProperty actionData = Mockito.mock(ImplicitActionDataForBasicProperty.class);
        Mockito.when(actionData.getPropertyName()).thenReturn("foo");
        Mockito.when(actionData.getValue()).thenReturn("bar");

        // 5. Mocked dependencies required by ImplicitModelHandler's constructor.
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache beanDescriptionCache = Mockito.mock(BeanDescriptionCache.class);

        // 6. The handler under test.
        ImplicitModelHandler handler = new ImplicitModelHandler(context, beanDescriptionCache);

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
