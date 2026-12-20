package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ParamModelHandler_handle_3_STest {

    /**
     * Simple bean used to verify that {@link ParamModelHandler#handle(ModelInterpretationContext, Model)}
     * correctly sets a property on the object that is on top of the interpretation context's object stack.
     */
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
    public void testHandle() throws ModelHandlerException {
        // Arrange ------------------------------------------------------------
        // 1. Create a bean and push it onto the interpretation context stack.
        SimpleBean bean = new SimpleBean();

        Context ctx = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(bean); // the object that the <param> should affect

        // 2. Build a ParamModel that represents <param name="foo" value="bar"/>
        ParamModel paramModel = new ParamModel();
        paramModel.setName("foo");
        paramModel.setValue("bar");

        // 3. The handler under test – it needs a Context and a BeanDescriptionCache.
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act ----------------------------------------------------------------
        handler.handle(mic, paramModel);

        // Assert -------------------------------------------------------------
        // The bean's property should have been set to the value from the model.
        assertEquals("Property 'foo' should be set to 'bar' by the handler", "bar", bean.getFoo());

        // The object stack must still contain the same bean (no push/pop side‑effects).
        assertEquals("Object stack size must remain 1", 1, mic.getObjectStack().size());
        assertSame("The object on the stack must be the original bean", bean, mic.peekObject());
    }
}
