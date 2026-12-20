package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link ParamModelHandler#handle(ModelInterpretationContext, Model)}.
 * <p>
 * The test verifies that a {@code <param name="foo" value="bar"/>} element correctly
 * sets the corresponding property on the object that is currently on the
 * {@link ModelInterpretationContext} stack.
 */
public class ParamModelHandler_handle_3_STest {

    /** Simple bean used as the target of property injection. */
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
    public void testHandle() throws ModelHandlerException {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock a Logback Context – the handler only needs it for error reporting.
        Context mockContext = Mockito.mock(Context.class);

        // Create the interpretation context that holds the object stack.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // The object that should receive the property value.
        TestBean bean = new TestBean();
        mic.pushObject(bean); // push onto the stack as the current object

        // Build a ParamModel that represents <param name="foo" value="bar"/>
        ParamModel param = new ParamModel();
        param.setName("foo");
        param.setValue("bar");

        // Initialise the handler with the required constructor arguments.
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext);
        ParamModelHandler handler = new ParamModelHandler(mockContext, cache);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        handler.handle(mic, param);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        assertEquals("The bean's property should have been set by the handler",
                "bar", bean.getFoo());
    }
}
