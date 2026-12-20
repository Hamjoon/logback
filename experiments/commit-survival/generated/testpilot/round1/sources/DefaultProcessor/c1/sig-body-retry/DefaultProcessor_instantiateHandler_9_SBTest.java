package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultProcessor#instantiateHandler(Class)}.
 */
public class DefaultProcessor_instantiateHandler_9_SBTest {

    // -------------------------------------------------------------------------
    // Helper handler implementations
    // -------------------------------------------------------------------------

    /** Handler that only has a {@code (Context)} constructor. */
    public static class HandlerWithContext extends ModelHandlerBase {
        final Context receivedContext;

        public HandlerWithContext(Context ctx) {
            super(ctx);
            this.receivedContext = ctx;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /** Handler that has a {@code (Context, BeanDescriptionCache)} constructor. */
    public static class HandlerWithContextAndBDC extends ModelHandlerBase {
        final Context receivedContext;
        final BeanDescriptionCache receivedBdc;

        public HandlerWithContextAndBDC(Context ctx, BeanDescriptionCache bdc) {
            super(ctx);
            this.receivedContext = ctx;
            this.receivedBdc = bdc;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /** Handler that does NOT provide any of the expected constructors. */
    public static class HandlerNoSuitableConstructor extends ModelHandlerBase {
        public HandlerNoSuitableConstructor() {
            // pass null to satisfy the superclass constructor requirement
            super(null);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    // -------------------------------------------------------------------------
    // Test processor that captures error messages
    // -------------------------------------------------------------------------

    /** Subclass of {@link DefaultProcessor} that records the last error message. */
    public static class TestProcessor extends DefaultProcessor {
        String lastErrorMessage;

        /** Default constructor required by {@link DefaultProcessor}. */
        public TestProcessor() {
            // The real constructor expects a Context and a ModelInterpretationContext.
            // Passing nulls is safe because the test will set the proper Context and
            // inject a mocked ModelInterpretationContext via reflection.
            super(null, null);
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }
    }

    // -------------------------------------------------------------------------
    // The actual test
    // -------------------------------------------------------------------------

    @Test
    public void testInstantiateHandler() throws Exception {
        // -----------------------------------------------------------------
        // Arrange: mocks and test processor
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockBdc = Mockito.mock(BeanDescriptionCache.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockMic.getBeanDescriptionCache()).thenReturn(mockBdc);

        TestProcessor processor = new TestProcessor();
        processor.setContext(mockContext);

        // inject the mocked ModelInterpretationContext via reflection (field is protected)
        Field micField = DefaultProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(processor, mockMic);

        // -----------------------------------------------------------------
        // 1) Handler with (Context) constructor
        // -----------------------------------------------------------------
        ModelHandlerBase instance1 = processor.instantiateHandler(HandlerWithContext.class);
        assertNotNull("HandlerWithContext should be instantiated", instance1);
        assertTrue(instance1 instanceof HandlerWithContext);
        assertSame("Context passed to constructor must be the processor's context",
                mockContext, ((HandlerWithContext) instance1).receivedContext);

        // -----------------------------------------------------------------
        // 2) Handler with (Context, BeanDescriptionCache) constructor
        // -----------------------------------------------------------------
        ModelHandlerBase instance2 = processor.instantiateHandler(HandlerWithContextAndBDC.class);
        assertNotNull("HandlerWithContextAndBDC should be instantiated", instance2);
        assertTrue(instance2 instanceof HandlerWithContextAndBDC);
        HandlerWithContextAndBDC h2 = (HandlerWithContextAndBDC) instance2;
        assertSame("Context passed to constructor must be the processor's context",
                mockContext, h2.receivedContext);
        assertSame("BeanDescriptionCache passed to constructor must be the one from MIC",
                mockBdc, h2.receivedBdc);

        // -----------------------------------------------------------------
        // 3) Handler with no suitable constructor – should return null and log error
        // -----------------------------------------------------------------
        ModelHandlerBase instance3 = processor.instantiateHandler(HandlerNoSuitableConstructor.class);
        assertNull("HandlerNoSuitableConstructor should not be instantiated", instance3);
        assertNotNull("An error message must have been recorded", processor.lastErrorMessage);
        assertThat(processor.lastErrorMessage,
                Matchers.containsString("Failed to find suitable constructor"));
    }
}
