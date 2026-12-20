package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ParamModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ParamModelHandler_handle_3_STest {

    /** Simple bean used to verify that a property is set via {@link PropertySetter}. */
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
        // Arrange ------------------------------------------------------------
        // Mock the Logback Context – it is not used by the handler itself.
        Context mockContext = Mockito.mock(Context.class);
        // Mock the BeanDescriptionCache required by the handler's constructor.
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);

        // Create the interpretation context and push a bean onto its object stack.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        // Build a ParamModel that represents <param name="foo" value="bar"/>
        ParamModel param = new ParamModel();
        param.setName("foo");
        param.setValue("bar");

        // The handler under test – constructed with the mocked dependencies.
        ParamModelHandler handler = new ParamModelHandler(mockContext, mockCache);

        // Act ----------------------------------------------------------------
        handler.handle(mic, param);

        // Assert -------------------------------------------------------------
        // The bean's property should have been set to the value supplied in the model.
        assertEquals("Property 'foo' should be set to 'bar' by the handler", "bar", bean.getFoo());
    }
}
