package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInfoCache;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefaultProcessor_instantiateHandler_9_SBTest {

    // Handler with a constructor that takes only Context
    public static class HandlerWithContext extends ModelHandlerBase {
        public HandlerWithContext(Context ctx) {
            super(ctx);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    // Handler with a constructor that takes Context and BeanDescriptionCache
    public static class HandlerWithContextAndBDC extends ModelHandlerBase {
        public HandlerWithContextAndBDC(Context ctx, BeanDescriptionCache bdc) {
            super(ctx);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    // Handler with no suitable constructor
    public static class HandlerWithoutSuitableConstructor extends ModelHandlerBase {
        public HandlerWithoutSuitableConstructor() {
            super(null);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    @Test
    public void testInstantiateHandler() throws Exception {
        // ----- set up processor with mocked context and ModelInfoCache -----
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockBdc = Mockito.mock(BeanDescriptionCache.class);
        ModelInfoCache mockMic = Mockito.mock(ModelInfoCache.class);
        Mockito.when(mockMic.getBeanDescriptionCache()).thenReturn(mockBdc);

        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(mockContext);

        // inject the private 'mic' field via reflection
        Field micField = DefaultProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(processor, mockMic);

        // ----- case 1: constructor with only Context -----
        ModelHandlerBase handler1 = processor.instantiateHandler(HandlerWithContext.class);
        assertNotNull("Handler with Context constructor should be instantiated", handler1);
        assertTrue("Returned instance should be of type HandlerWithContext",
                handler1 instanceof HandlerWithContext);

        // ----- case 2: constructor with Context and BeanDescriptionCache -----
        ModelHandlerBase handler2 = processor.instantiateHandler(HandlerWithContextAndBDC.class);
        assertNotNull("Handler with Context+BeanDescriptionCache constructor should be instantiated", handler2);
        assertTrue("Returned instance should be of type HandlerWithContextAndBDC",
                handler2 instanceof HandlerWithContextAndBDC);

        // ----- case 3: no suitable constructor -----
        ModelHandlerBase handler3 = processor.instantiateHandler(HandlerWithoutSuitableConstructor.class);
        assertNull("Handler without suitable constructor should return null", handler3);
    }
}
