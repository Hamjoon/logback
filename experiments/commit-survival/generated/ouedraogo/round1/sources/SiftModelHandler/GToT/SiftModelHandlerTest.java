package ch.qos.logback.core.sift;
import ch.qos.logback.core.model.processor.ModelHandlerBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Helper classes
     * ----------------------------------------------------------------------- */

    /** Minimal Context implementation – all methods are no‑ops because the test
     *  suite never uses the Context functionality directly. */
    private static class DummyContext implements Context {
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Subclass of SiftModelHandler that records every call to addError().
     *  This allows the test suite to verify that the handler reported the
     *  expected error messages without depending on the internal StatusManager
     *  implementation. */
    private static class TestableSiftModelHandler extends SiftModelHandler {
        private final List<String> errorMessages = new ArrayList<>();

        public TestableSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            // deliberately NOT delegating to super.addError(msg) to avoid NPEs
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods (including signatures)
     * ----------------------------------------------------------------------- *
     *
     *  - public SiftModelHandler(Context context)
     *  - public static SiftModelHandler makeInstance(Context context,
     *                                                ModelInterpretationContext ic)
     *  - public void handle(ModelInterpretationContext mic,
     *                       Model model) throws ModelHandlerException
     *
     *  (The method getSupportedModelClass() is protected; it is exercised
     *   indirectly via the public API.)
     */

    /** -----------------------------------------------------------------------
     *  2. Basic test for the constructor and the static factory method
     * ----------------------------------------------------------------------- */
    @Test
    public void testConstructorAndFactory() {
        Context ctx = new DummyContext();
        SiftModelHandler handler = new SiftModelHandler(ctx);
        assertNotNull("Constructor should create an instance", handler);

        SiftModelHandler factoryHandler = SiftModelHandler.makeInstance(ctx, null);
        assertNotNull("Factory method should create an instance", factoryHandler);
        assertEquals("Factory should return the same concrete type",
                SiftModelHandler.class, factoryHandler.getClass());
    }

    /** -----------------------------------------------------------------------
     *  3. Tests for the private computeAppenderModelCount() method
     * ----------------------------------------------------------------------- */
    private long invokeComputeAppenderModelCount(TestableSiftModelHandler handler,
                                                 SiftModel siftModel) throws Exception {
        Method m = SiftModelHandler.class.getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
        m.setAccessible(true);
        return (Long) m.invoke(handler, siftModel);
    }

    @Test
    public void testComputeAppenderModelCount_Zero() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        SiftModel sift = new SiftModel(); // no sub‑models
        long count = invokeComputeAppenderModelCount(handler, sift);
        assertEquals("Count should be zero when no sub‑models are present", 0L, count);
    }

    @Test
    public void testComputeAppenderModelCount_One() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());   // one appender
        long count = invokeComputeAppenderModelCount(handler, sift);
        assertEquals("Count should be one when a single AppenderModel is present", 1L, count);
    }

    @Test
    public void testComputeAppenderModelCount_Multiple() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());
        long count = invokeComputeAppenderModelCount(handler, sift);
        assertEquals("Count should reflect the number of AppenderModel instances", 2L, count);
    }

    /** -----------------------------------------------------------------------
     *  4. Edge‑case tests for the public handle() method
     * ----------------------------------------------------------------------- */

    /** 4.1. No nested appender → an error about “No nested appenders” must be recorded */
    @Test
    public void testHandle_NoAppenderModels_RecordsError() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // push any object – the method will return before peeking it
        mic.pushObject("irrelevant");

        SiftModel sift = new SiftModel(); // empty sub‑model list

        handler.handle(mic, sift);
        List<String> errors = handler.getErrorMessages();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertTrue("Error message should mention 'No nested appenders'",
                errors.get(0).contains("No nested appenders"));
    }

    /** 4.2. More than one nested appender → an error about “Only and only one appender” */
    @Test
    public void testHandle_MultipleAppenderModels_RecordsError() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        mic.pushObject("irrelevant");

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel()); // two appenders

        handler.handle(mic, sift);
        List<String> errors = handler.getErrorMessages();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertTrue("Error message should contain the URL constant",
                errors.get(0).contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
    }

    /** 4.3. Exactly one appender but the object on the stack is NOT a SiftingAppenderBase
     *       → an error about “Unexpected object” must be recorded. */
    @Test
    public void testHandle_OneAppender_UnexpectedObject_RecordsError() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // push a plain String – not a SiftingAppenderBase
        mic.pushObject("I am not a SiftingAppenderBase");

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // exactly one appender

        handler.handle(mic, sift);
        List<String> errors = handler.getErrorMessages();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertTrue("Error message should mention 'Unexpected object'",
                errors.get(0).contains("Unexpected object"));
    }

    /** -----------------------------------------------------------------------
     *  5. Verify that getSupportedModelClass() returns the correct class.
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        // The method is protected; use reflection to invoke it.
        Method m = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<SiftModel> clazz = (Class<SiftModel>) m.invoke(handler);
        assertEquals("Supported model class must be SiftModel", SiftModel.class, clazz);
    }
}
