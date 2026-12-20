package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Stack;

import static org.junit.Assert.*;

public class ParamModelHandler_handle_3_STest {

    // Simple bean used to verify that the property is set correctly.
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
        // 1. Create a bean that will receive the property.
        TestBean bean = new TestBean();

        // 2. Prepare a stack that mimics the object stack inside the
        //    ModelInterpretationContext. The bean must be on the top of the stack.
        Stack<Object> objectStack = new Stack<>();
        objectStack.push(bean);

        // 3. Mock the ModelInterpretationContext to return the prepared stack
        //    and to return the bean when peekObject() is called.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getObjectStack()).thenReturn(objectStack);
        // peekObject() is defined in the superclass (InterpretationContext);
        // we stub it as well to be safe.
        Mockito.when(mic.peekObject()).thenReturn(bean);

        // 4. Mock a ParamModel that supplies a name/value pair.
        ParamModel paramModel = Mockito.mock(ParamModel.class);
        Mockito.when(paramModel.getName()).thenReturn("foo");
        Mockito.when(paramModel.getValue()).thenReturn("bar");

        // 5. Create the handler under test. It requires a Context and a
        //    BeanDescriptionCache.
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache cache = new BeanDescriptionCache();
        ParamModelHandler handler = new ParamModelHandler(context, cache);

        // Act ----------------------------------------------------------------
        handler.handle(mic, paramModel);

        // Assert -------------------------------------------------------------
        // The bean's property should have been set to the value supplied by the ParamModel.
        assertEquals("bar", bean.getFoo());
    }
}
