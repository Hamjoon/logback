package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitActionDataForBasicProperty;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImplicitActionDataForBasicProperty)}.
 *
 * The test verifies that a simple bean property is correctly set when the
 * {@code doBasicProperty} method is invoked.
 */
public class ImplicitModelHandler_doBasicProperty_4_STest {

    /**
     * Simple bean used as the target of the implicit property setting.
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
        // Arrange
        // -----------------------------------------------------------------
        // Mock the Logback Context – the handler only stores it, it does not
        // interact with it during the basic‑property processing.
        Context mockContext = Mockito.mock(Context.class);

        // The handler also requires a BeanDescriptionCache; we provide a mock.
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        ImplicitModelHandler handler = new ImplicitModelHandler(mockContext, mockCache);

        // The bean that will receive the property value.
        TestBean bean = new TestBean();

        // Mock the action data that carries the parent object and the property name.
        ImplicitActionDataForBasicProperty actionData = Mockito.mock(ImplicitActionDataForBasicProperty.class);
        Mockito.when(actionData.getParentObject()).thenReturn(bean);
        Mockito.when(actionData.getPropertyName()).thenReturn("foo");

        // Mock the model that supplies the value to be set.
        Model model = Mockito.mock(Model.class);
        // In the current Logback model API the value is obtained via getObject().
        Mockito.when(model.getObject()).thenReturn("bar");

        // The interpretation context is not used by the current implementation,
        // but we provide a mock to satisfy the method signature.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.doBasicProperty(mic, model, actionData);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The bean's property must have been set to the model's value.
        assertEquals("bar", bean.getFoo());

        // The handler should not have marked the action as erroneous.
        Mockito.verify(actionData, Mockito.never())
               .setInError(Mockito.eq(true));
    }
}
