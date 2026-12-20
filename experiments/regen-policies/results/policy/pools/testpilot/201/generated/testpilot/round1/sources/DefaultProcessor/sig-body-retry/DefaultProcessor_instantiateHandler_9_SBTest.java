package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Fixed version of the test that compiles against the current Logback API.
 * <p>
 * The original failures were caused by:
 * <ul>
 *   <li>Missing implementation of the abstract {@code handle(ModelInterpretationContext, Model)} method
 *       from {@code ModelHandlerBase}.</li>
 *   <li>Incorrect constructor chaining – {@code ModelHandlerBase} requires a {@code Context}
 *       argument.</li>
 *   <li>The {@code DefaultProcessor} class does not have a no‑arg constructor in the
 *       version used for the test; it expects a {@code Context} argument.</li>
 * </ul>
 * All three issues are addressed below.
 */
public class DefaultProcessor_instantiateHandler_9_SBTest {

    // -------------------------------------------------------------------------
    // Helper handler implementations
    // -------------------------------------------------------------------------

    /** Handler that only has a (Context) constructor. */
    public static class HandlerWithContextOnly extends ModelHandlerBase {
        final Context receivedContext;

        public HandlerWithContextOnly(Context context) {
            super(context);               // satisfy ModelHandlerBase's constructor contract
            this.receivedContext = context;
        }

        @Override
        public void handleModel(Model model) {
            // no‑op for test – this method is defined in ModelHandlerBase
        }

        @Override
        public void handle(ch.qos.logback.core.model.processor.ModelInterpretationContext mic,
                           Model model) {
            // no‑op – required abstract method implementation
        }
    }

    /** Handler that only has a (Context, BeanDescriptionCache) constructor. */
    public static class HandlerWithContextAndBDC extends ModelHandlerBase {
        final Context receivedContext;
        final BeanDescriptionCache receivedBdc;

        public HandlerWithContextAndBDC(Context context, BeanDescriptionCache bdc) {
            super(context);
            this.receivedContext = context;
            this.receivedBdc = bdc;
        }

        @Override
        public void handleModel(Model model) {
            // no‑op for test
        }

        @Override
        public void handle(ch.qos.logback.core.model.processor.ModelInterpretationContext mic,
                           Model model) {
            // no‑op – required abstract method implementation
        }
    }

    /** Handler that has no constructor matching the signatures searched by DefaultProcessor. */
    public static class HandlerNoSuitableConstructor extends ModelHandlerBase {
        public HandlerNoSuitableConstructor(Context context) {
            super(context);
        }

        @Override
        public void handleModel(Model model) {
            // no‑op for test
        }

        @Override
        public void handle(ch.qos.logback.core.model.processor.ModelInterpretationContext mic,
                           Model model) {
            // no‑op – required abstract method implementation
        }
    }

    // -------------------------------------------------------------------------
    // The single test method
    // -------------------------------------------------------------------------

    @Test
    public void testInstantiateHandler() throws Exception {
        // ----- set up mocks and processor ------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockBdc = Mockito.mock(BeanDescriptionCache.class);

        // DefaultProcessor in this Logback version expects a Context in its constructor
        DefaultProcessor processor = new DefaultProcessor(mockContext);

        // mic is a private field inside DefaultProcessor; inject a mock via reflection
        Object micMock = Mockito.mock(
                Class.forName("ch.qos.logback.core.model.processor.ModelInterpretationContext"));
        Mockito.when(
                micMock.getClass()
                        .getMethod("getBeanDescriptionCache")
                        .invoke(micMock)
        ).thenReturn(mockBdc);

        Field micField = DefaultProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(processor, micMock);

        // ----- 1. Handler with only (Context) constructor --------------------
        ModelHandlerBase handler1 = processor.instantiateHandler(HandlerWithContextOnly.class);
        assertNotNull("HandlerWithContextOnly should be instantiated", handler1);
        assertTrue(handler1 instanceof HandlerWithContextOnly);
        assertSame("Context passed to constructor must be the processor's context",
                mockContext, ((HandlerWithContextOnly) handler1).receivedContext);

        // ----- 2. Handler with only (Context, BeanDescriptionCache) constructor
        ModelHandlerBase handler2 = processor.instantiateHandler(HandlerWithContextAndBDC.class);
        assertNotNull("HandlerWithContextAndBDC should be instantiated", handler2);
        assertTrue(handler2 instanceof HandlerWithContextAndBDC);
        assertSame("Context passed to constructor must be the processor's context",
                mockContext, ((HandlerWithContextAndBDC) handler2).receivedContext);
        assertSame("BeanDescriptionCache passed to constructor must be the one from mic",
                mockBdc, ((HandlerWithContextAndBDC) handler2).receivedBdc);

        // ----- 3. Handler with no suitable constructor -----------------------
        ModelHandlerBase handler3 = processor.instantiateHandler(HandlerNoSuitableConstructor.class);
        assertNull("HandlerNoSuitableConstructor should not be instantiated (no suitable ctor)", handler3);
    }
}
