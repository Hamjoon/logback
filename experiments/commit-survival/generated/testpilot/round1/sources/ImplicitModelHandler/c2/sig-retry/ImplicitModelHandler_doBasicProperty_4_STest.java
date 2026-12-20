package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ImplicitModelHandler#doBasicProperty(ch.qos.logback.core.model.processor.ModelInterpretationContext, Model, ImplicitActionDataForBasicProperty)}.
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

        // use a real Model instance and set the value that should be applied
        Model model = new Model();
        model.setValue("bar");

        // mock the action data to indicate which property name we are dealing with
        ImplicitActionDataForBasicProperty actionData = Mockito.mock(ImplicitActionDataForBasicProperty.class);
        Mockito.when(actionData.getPropertyName()).thenReturn("foo");

        // mock the dependencies required by ImplicitModelHandler's constructor
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);
        // The handler will ask the cache for a BeanDescription; we can let the cache
        // return null because the handler falls back to JavaBeans introspection which
        // works for our simple TestBean.
        Mockito.when(cache.getBeanDescription(TestBean.class)).thenReturn(null);

        // the handler under test
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);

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
