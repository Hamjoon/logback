package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API (constructor, {@code makeInstance}, {@code handle})</li>
 *   <li>normal processing (exactly one nested {@link AppenderModel})</li>
 *   <li>error conditions:
 *       <ul>
 *         <li>no nested appenders</li>
 *         <li>more than one nested appender</li>
 *         <li>unexpected object on the MIC object stack</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * A tiny concrete subclass of {@link SiftingAppenderBase} is provided so that the
 * successful branch can be exercised without needing the full library implementation.
 */
public class SiftModelHandlerTest {

    /**
     * Minimal concrete {@link SiftingAppenderBase} used only for the happy‑path test.
     */
    @SuppressWarnings("rawtypes")
    private static class DummySiftingAppender extends SiftingAppenderBase {
        private String discriminatorKey = "dummyKey";
        private AppenderFactoryUsingSiftModel factory;

        @Override
        public String getDiscriminatorKey() {
            return discriminatorKey;
        }

        @Override
        public void setAppenderFactory(AppenderFactoryUsingSiftModel factory) {
            this.factory = factory;
        }

        public AppenderFactoryUsingSiftModel getAppenderFactory() {
            return factory;
        }
    }

    /**
     * Helper to create a fresh {@link ModelInterpretationContext} with a real
     * {@link Context} implementation.
     */
    private ModelInterpretationContext createMic() {
        Context context = new ContextBase(); // concrete Context implementation from Logback
        return new ModelInterpretationContext(context);
    }

    /**
     * Verify that the public constructor creates a non‑null handler and that the
     * protected {@code getSupportedModelClass()} returns {@link SiftModel}.class.
     */
    @Test
    public void testConstructorAndSupportedModelClass() {
        Context context = new ContextBase();
        SiftModelHandler handler = new SiftModelHandler(context);
        assertNotNull("Handler instance must not be null", handler);
        // The protected method is visible inside the same package (test lives in same package)
        assertEquals("Supported model class must be SiftModel",
                SiftModel.class, handler.getSupportedModelClass());
    }

    /**
     * {@code makeInstance} should return a new {@link SiftModelHandler} built from
     * the supplied {@link Context} (the {@link ModelInterpretationContext} argument is ignored).
     */
    @Test
    public void testMakeInstance() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = createMic();
        SiftModelHandler handler = SiftModelHandler.makeInstance(context, mic);
        assertNotNull("makeInstance must not return null", handler);
        assertEquals("Supported model class must still be SiftModel",
                SiftModel.class, handler.getSupportedModelClass());
    }

    /**
     * When the <sift> element contains **no** {@link AppenderModel} children,
     * {@code handle} must mark the model as skipped and record an error.
     */
    @Test
    public void testHandle_NoAppenderModels() throws Exception {
        ModelInterpretationContext mic = createMic();
        // push a dummy object – it is *not* a SiftingAppenderBase, so the method will
        // fall through to the “unexpected object” error after the no‑appender check.
        mic.pushObject(new Object());

        SiftModel siftModel = new SiftModel(); // empty – no sub‑models
        SiftModelHandler handler = new SiftModelHandler(new ContextBase());

        handler.handle(mic, siftModel);

        // The model must be marked as skipped regardless of the error condition.
        assertTrue("SiftModel should be marked as skipped", siftModel.isSkipped());
        // The object we pushed must still be on the stack (no modification by the handler).
        assertEquals("Object stack top must remain unchanged", Object.class,
                mic.peekObject().getClass());
    }

    /**
     * When the <sift> element contains **more than one** {@link AppenderModel},
     * {@code handle} must record an error and leave the model marked as skipped.
     */
    @Test
    public void testHandle_MultipleAppenderModels() throws Exception {
        ModelInterpretationContext mic = createMic();
        mic.pushObject(new Object()); // not a SiftingAppenderBase

        SiftModel siftModel = new SiftModel();
        siftModel.addSubModel(new AppenderModel());
        siftModel.addSubModel(new AppenderModel()); // two appenders

        SiftModelHandler handler = new SiftModelHandler(new ContextBase());

        handler.handle(mic, siftModel);

        assertTrue("SiftModel should be marked as skipped", siftModel.isSkipped());
        // still the same object on the stack
        assertEquals("Object stack top must remain unchanged", Object.class,
                mic.peekObject().getClass());
    }

    /**
     * When the top object on the MIC stack is **not** a {@link SiftingAppenderBase},
     * an error is recorded after the appender count validation succeeds.
     */
    @Test
    public void testHandle_UnexpectedObjectOnStack() throws Exception {
        ModelInterpretationContext mic = createMic();
        mic.pushObject(new Object()); // unexpected type

        SiftModel siftModel = new SiftModel();
        siftModel.addSubModel(new AppenderModel()); // exactly one appender – passes count check

        SiftModelHandler handler = new SiftModelHandler(new ContextBase());

        handler.handle(mic, siftModel);

        assertTrue("SiftModel should be marked as skipped", siftModel.isSkipped());
        // The unexpected object must still be on the stack.
        assertEquals("Object stack top must remain unchanged", Object.class,
                mic.peekObject().getClass());
    }

    /**
     * Happy‑path: exactly one {@link AppenderModel} and a proper
     * {@link SiftingAppenderBase} on the object stack. After handling, the
     * sifting appender must have its {@code AppenderFactoryUsingSiftModel}
     * set.
     */
    @Test
    public void testHandle_SuccessfulPath() throws Exception {
        ModelInterpretationContext mic = createMic();

        DummySiftingAppender dummyAppender = new DummySiftingAppender();
        mic.pushObject(dummyAppender); // proper type for the handler

        SiftModel siftModel = new SiftModel();
        siftModel.addSubModel(new AppenderModel()); // exactly one appender

        SiftModelHandler handler = new SiftModelHandler(new ContextBase());

        handler.handle(mic, siftModel);

        assertTrue("SiftModel should be marked as skipped", siftModel.isSkipped());
        // Verify that the dummy appender received a non‑null factory instance.
        assertNotNull("AppenderFactoryUsingSiftModel must be set on the SiftingAppenderBase",
                dummyAppender.getAppenderFactory());
    }

    /**
     * Directly test the private {@code computeAppenderModelCount} method via reflection.
     * This confirms that the counting logic correctly distinguishes {@link AppenderModel}
     * instances from other {@link Model} types.
     */
    @Test
    public void testComputeAppenderModelCount_Reflection() throws Exception {
        SiftModelHandler handler = new SiftModelHandler(new ContextBase());

        // Build a SiftModel with a mixture of model types.
        SiftModel siftModel = new SiftModel();
        siftModel.addSubModel(new AppenderModel()); // 1
        siftModel.addSubModel(new AppenderModel()); // 2
        siftModel.addSubModel(new Model() {});      // not an AppenderModel

        // Use reflection to invoke the private method.
        java.lang.reflect.Method method = SiftModelHandler.class
                .getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
        method.setAccessible(true);
        long count = (Long) method.invoke(handler, siftModel);

        assertEquals("AppenderModel count should be 2", 2L, count);
    }
}
