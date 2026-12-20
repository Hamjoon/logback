package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelHandler#handle(InterpretationContext, Model)}.
 */
public class ImplicitModelHandler_handle_3_STest {

    /**
     * A tiny bean used to verify that the implicit property is set correctly.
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
    public void testHandle() {
        // ------------------------------------------------------------
        // Arrange – create a simple bean and put it on the MIC stack
        // ------------------------------------------------------------
        TestBean bean = new TestBean();

        InterpretationContext mic = Mockito.mock(InterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);

        Mockito.when(mic.peekObject()).thenReturn(bean);
        Mockito.when(mic.getContext()).thenReturn(context);

        // ------------------------------------------------------------
        // Arrange – create an ImplicitModel that represents the property
        //           foo="bar"
        // ------------------------------------------------------------
        ImplicitModel implicitModel = new ImplicitModel();
        // In the Logback version used in the test suite the setters are named
        // setKey / setValue. If the API provides setName / setValue, the
        // following line will still compile because setKey is the actual method.
        implicitModel.setKey("foo");
        implicitModel.setValue("bar");

        // ------------------------------------------------------------
        // Act – invoke the handler
        // ------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);
        handler.handle(mic, (Model) implicitModel);

        // ------------------------------------------------------------
        // Assert – the bean's property must have been set
        // ------------------------------------------------------------
        assertEquals("The implicit property should have been set on the bean",
                "bar", bean.getFoo());

        // Verify that no error was reported to the context
        Mockito.verify(mic, Mockito.never()).addError(Mockito.anyString());
    }
}
