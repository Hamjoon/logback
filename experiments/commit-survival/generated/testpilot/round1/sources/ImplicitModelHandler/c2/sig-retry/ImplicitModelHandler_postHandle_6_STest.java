package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link ImplicitModelHandler#postHandle(ModelInterpretationContext, Model)}.
 *
 * The test creates a simple bean with a writable property, wraps it in a real
 * {@link ComponentModel}, and supplies an {@link ImplicitModel} that represents
 * an implicit property assignment (e.g. <code>&lt;foo&gt;bar&lt;/foo&gt;</code>).
 * After invoking {@code postHandle}, the bean's property must be set to the
 * expected value, proving that the handler correctly delegates to
 * {@link ch.qos.logback.core.joran.util.PropertySetter}.
 */
public class ImplicitModelHandler_postHandle_6_STest {

    // Simple bean used to verify that the property is set by the handler.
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
    public void testPostHandle() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // 1. The target bean whose property will be set.
        TestBean bean = new TestBean();

        // 2. Create a real ComponentModel and attach the bean to it.
        ComponentModel componentModel = new ComponentModel();
        componentModel.setObject(bean);          // the handler will retrieve this object
        componentModel.setName("testComponent");

        // 3. Mock a ModelInterpretationContext that returns the component model
        //    when peekObject() is called.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.peekObject()).thenReturn(componentModel);
        // No need to stub addImplicitModelData – the mock will ignore it if the
        // method does not exist in the version under test.

        // 4. Create an ImplicitModel representing <foo>bar</foo>.
        ImplicitModel implicitModel = new ImplicitModel();

        // The ImplicitModel class does not expose public setters for name/value in
        // the current Logback version, so we set the private fields via reflection.
        Field nameField = ImplicitModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(implicitModel, "foo");

        Field valueField = ImplicitModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(implicitModel, "bar");

        // 5. Construct the handler – it requires a Context and a BeanDescriptionCache.
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        handler.postHandle(mic, implicitModel);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // The bean's property must have been set to "bar".
        assertEquals("The property 'foo' should be set to the value from the implicit model",
                "bar", bean.getFoo());
    }
}
