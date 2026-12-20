package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link ImplicitModelHandler#doBasicProperty(InterpretationContext, Model, ImplicitActionDataForBasicProperty)}.
 *
 * The test verifies that a simple Java‑bean property is correctly set on the object that is
 * currently on top of the {@link InterpretationContext} stack.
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

    /**
     * Minimal {@link Model} implementation that only supplies a textual value.
     */
    private static class SimpleModel implements Model {
        private final String value;

        SimpleModel(String value) {
            this.value = value;
        }

        @Override
        public String getValue() {
            return value;
        }

        // -----------------------------------------------------------------
        // The remaining Model methods are not used by the handler under test.
        // They are implemented with harmless defaults.
        // -----------------------------------------------------------------
        @Override public String getName() { return null; }
        @Override public List<Model> getChildren() { return Collections.emptyList(); }
        @Override public Model getParent() { return null; }
        @Override public int getLineNumber() { return 0; }
        @Override public void setParent(Model parent) {}
        @Override public void addChild(Model child) {}
        @Override public void setName(String name) {}
        @Override public void setValue(String value) {}
    }

    @Test
    public void testDoBasicProperty() {
        // -----------------------------------------------------------------
        // Arrange – create a bean, mock the interpretation context, model
        // and action data that the handler expects.
        // -----------------------------------------------------------------
        TestBean bean = new TestBean();

        // Mock the InterpretationContext – it must return the bean when
        // peekObject() is called and a (dummy) Context for any internal logging.
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Mockito.when(ic.peekObject()).thenReturn(bean);
        Mockito.when(ic.getContext()).thenReturn(Mockito.mock(Context.class));

        // Simple model that returns the textual value "bar".
        Model model = new SimpleModel("bar");

        // Mock the action data – it supplies the name of the property to set.
        ImplicitActionDataForBasicProperty actionData = Mockito.mock(ImplicitActionDataForBasicProperty.class);
        Mockito.when(actionData.getPropertyName()).thenReturn("foo");

        // Mock the dependencies required by the handler's constructor.
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);
        handler.doBasicProperty(ic, model, actionData);

        // -----------------------------------------------------------------
        // Assert – the bean's property must have been set to the model's value.
        // -----------------------------------------------------------------
        assertEquals("The property 'foo' should have been set to the model's value",
                "bar", bean.getFoo());
    }
}
