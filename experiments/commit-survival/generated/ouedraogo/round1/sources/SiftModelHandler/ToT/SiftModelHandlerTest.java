package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftModelHandler}.
 *
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Factory method {@code makeInstance}</li>
 *   <li>Supported model class determination</li>
 *   <li>All logical branches of {@code handle}</li>
 *   <li>Private {@code computeAppenderModelCount} via reflection</li>
 *   <li>Side‑effects such as the model being marked as skipped and error
 *       messages being recorded.</li>
 * </ul>
 * </p>
 *
 * <p>
 * A small concrete subclass {@code TestableSiftModelHandler} is used to
 * capture error messages without needing a full Logback {@link Context}
 * implementation.
 * </p>
 */
public class SiftModelHandlerTest {

    /** Simple Context implementation – all methods are no‑ops because the
     *  handler never uses the context in the code paths exercised by the tests. */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Subclass that records every call to {@code addError(String)}.
     * This allows the tests to assert on the exact error messages produced
     * by {@link SiftModelHandler#handle}.
     */
    private static class TestableSiftModelHandler extends SiftModelHandler {
        final List<String> errorMessages = new ArrayList<>();

        TestableSiftModelHandler(Context ctx) {
            super(ctx);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            // keep the original behaviour (which would add a Status to the
            // context's StatusManager – not needed for the tests)
            super.addError(msg);
        }
    }

    /** Helper to invoke the private {@code computeAppenderModelCount}. */
    private long invokeComputeAppenderModelCount(SiftModelHandler handler, SiftModel model) throws Exception {
        Method m = SiftModelHandler.class.getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
        m.setAccessible(true);
        return (Long) m.invoke(handler, model);
    }

    @Test
    public void testMakeInstanceReturnsNewHandler() {
        Context ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftModelHandler handler = SiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must not return null", handler);
        assertTrue("Returned instance must be of type SiftModelHandler", handler instanceof SiftModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new DummyContext();
        SiftModelHandler handler = new SiftModelHandler(ctx);
        assertEquals("Supported model class must be SiftModel.class",
                     SiftModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testComputeAppenderModelCountZero() throws Exception {
        Context ctx = new DummyContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        SiftModel sift = new SiftModel(); // no sub‑models
        long count = invokeComputeAppenderModelCount(handler, sift);
        assertEquals("Count must be 0 when no sub‑models are present", 0L, count);
    }

    @Test
    public void testComputeAppenderModelCountMultiple() throws Exception {
        Context ctx = new DummyContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());
        long count = invokeComputeAppenderModelCount(handler, sift);
        assertEquals("Count must reflect the number of AppenderModel children", 2L, count);
    }

    @Test
    public void testHandle_NoAppenderModelsAddsError() throws ModelHandlerException {
        Context ctx = new DummyContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a dummy object (not a SiftingAppenderBase) – the code will never
        // reach that branch because it fails earlier (no appender models)
        mic.pushObject(new Object());

        SiftModel sift = new SiftModel(); // no sub‑models

        handler.handle(mic, sift);

        // The model must be marked as skipped
        assertTrue("SiftModel should be marked as skipped when handling fails", sift.isSkipped());

        // Exactly one error message should have been recorded
        assertEquals("One error must be recorded", 1, handler.errorMessages.size());
        assertThat(handler.errorMessages.get(0),
                org.hamcrest.Matchers.containsString("No nested appenders found"));
    }

    @Test
    public void testHandle_MultipleAppenderModelsAddsError() throws ModelHandlerException {
        Context ctx = new DummyContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object()); // dummy – not a SiftingAppenderBase

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel()); // two appenders → error

        handler.handle(mic, sift);

        assertTrue("Model must be marked as skipped", sift.isSkipped());
        assertEquals("Exactly one error should be recorded", 1, handler.errorMessages.size());
        String msg = handler.errorMessages.get(0);
        assertThat(msg, org.hamcrest.Matchers.containsString("Only and only one appender"));
        assertThat(msg, org.hamcrest.Matchers.containsString(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
    }

    @Test
    public void testHandle_SingleAppenderButUnexpectedObjectAddsError() throws ModelHandlerException {
        Context ctx = new DummyContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Object unexpected = new Object();
        mic.pushObject(unexpected); // not a SiftingAppenderBase

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // exactly one appender → passes count checks

        handler.handle(mic, sift);

        assertTrue("Model must be marked as skipped", sift.isSkipped());
        assertEquals("One error should be recorded for unexpected object", 1, handler.errorMessages.size());
        String msg = handler.errorMessages.get(0);
        assertThat(msg, org.hamcrest.Matchers.startsWith("Unexpected object"));
        assertTrue("Error message must contain the string representation of the unexpected object",
                msg.contains(unexpected.toString()));
    }

    @Test
    public void testHandle_ObjectStackEmptyAddsUnexpectedError() throws ModelHandlerException {
        Context ctx = new DummyContext();
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Do NOT push any object – peekObject() will return null

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // one appender

        handler.handle(mic, sift);

        assertTrue("Model must be marked as skipped", sift.isSkipped());
        assertEquals("One error should be recorded for null object", 1, handler.errorMessages.size());
        String msg = handler.errorMessages.get(0);
        assertThat(msg, org.hamcrest.Matchers.startsWith("Unexpected object"));
        assertTrue("Message must contain the literal 'null'", msg.contains("null"));
    }
}
