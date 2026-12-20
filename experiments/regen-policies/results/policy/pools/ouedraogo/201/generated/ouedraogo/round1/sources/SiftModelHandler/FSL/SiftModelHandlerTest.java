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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  A very small {@link Context} implementation.  Only the methods that are
     *  required by the code under test are implemented; everything else throws
     *  {@link UnsupportedOperationException}.  The {@code getStatusManager()}
     *  method is never used because we override {@code addError(...)} in the
     *  test‑specific handler subclass.
     *  --------------------------------------------------------------------- */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { throw new UnsupportedOperationException(); }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** -----------------------------------------------------------------------
     *  A concrete subclass of {@link SiftModelHandler} that captures the
     *  messages passed to {@code addError(...)}.  This lets the tests verify
     *  that the handler reports the correct error conditions without having
     *  to deal with the real {@link StatusManager} implementation.
     *  --------------------------------------------------------------------- */
    private static class TestableSiftModelHandler extends SiftModelHandler {
        private final List<String> errorMessages = new ArrayList<>();

        public TestableSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        public List<String> getErrorMessages() {
            return Collections.unmodifiableList(errorMessages);
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper that uses reflection to invoke the private
     *  {@code computeAppenderModelCount(...)} method.
     *  --------------------------------------------------------------------- */
    private long invokeComputeAppenderModelCount(SiftModelHandler handler, SiftModel model) {
        try {
            Method m = SiftModelHandler.class.getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
            m.setAccessible(true);
            return (Long) m.invoke(handler, model);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /** -----------------------------------------------------------------------
     *  Verify that {@code computeAppenderModelCount} returns the correct
     *  number of {@link AppenderModel} instances that are direct children of
     *  the supplied {@link SiftModel}.
     *  --------------------------------------------------------------------- */
    @Test
    public void testComputeAppenderModelCount() {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());

        // case 0: no sub‑models at all
        SiftModel empty = new SiftModel();
        assertEquals(0L, invokeComputeAppenderModelCount(handler, empty));

        // case 1: one AppenderModel
        SiftModel one = new SiftModel();
        one.addSubModel(new AppenderModel());
        assertEquals(1L, invokeComputeAppenderModelCount(handler, one));

        // case 2: two AppenderModel instances
        SiftModel two = new SiftModel();
        two.addSubModel(new AppenderModel());
        two.addSubModel(new AppenderModel());
        assertEquals(2L, invokeComputeAppenderModelCount(handler, two));

        // case 3: mixed sub‑models (only AppenderModel should be counted)
        SiftModel mixed = new SiftModel();
        mixed.addSubModel(new AppenderModel());
        mixed.addSubModel(new Model() {}); // anonymous non‑appender model
        assertEquals(1L, invokeComputeAppenderModelCount(handler, mixed));
    }

    /** -----------------------------------------------------------------------
     *  When the <sift> element contains **no** nested {@link AppenderModel},
     *  the handler must record an error and must not attempt to inspect the
     *  object stack.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandle_NoAppenderModels_reportsError() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(new DummyContext());

        SiftModel sift = new SiftModel(); // no sub‑models

        handler.handle(mic, sift);

        // The model should be marked as skipped regardless of the error condition
        assertTrue("SiftModel should be marked as skipped", sift.isSkipped());

        // Verify the exact error message
        List<String> errors = handler.getErrorMessages();
        assertEquals(1, errors.size());
        assertEquals("No nested appenders found within the <sift> element in SiftingAppender.", errors.get(0));
    }

    /** -----------------------------------------------------------------------
     *  When more than one {@link AppenderModel} is present the handler must
     *  record a specific error that contains the URL constant.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandle_MultipleAppenderModels_reportsErrorWithUrl() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(new DummyContext());

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel()); // second appender → error condition

        handler.handle(mic, sift);

        assertTrue("SiftModel should be marked as skipped", sift.isSkipped());

        List<String> errors = handler.getErrorMessages();
        assertEquals(1, errors.size());
        String expectedStart = "Only and only one appender can be nested the <sift> element in SiftingAppender. See also ";
        assertTrue("Error message should start with expected prefix", errors.get(0).startsWith(expectedStart));
        assertTrue("Error message should contain the URL constant defined in the class",
                errors.get(0).contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
    }

    /** -----------------------------------------------------------------------
     *  With exactly one {@link AppenderModel} but an unexpected object on the
     *  MIC object stack, the handler must report an “Unexpected object”
     *  error.  The test pushes a plain {@link String} onto the stack to
     *  simulate this situation.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandle_OneAppenderUnexpectedObject_reportsError() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(new DummyContext());

        // push an unexpected object (String) onto the MIC stack
        mic.pushObject("I am not a SiftingAppenderBase");

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // exactly one appender → passes count checks

        handler.handle(mic, sift);

        assertTrue("SiftModel should be marked as skipped", sift.isSkipped());

        List<String> errors = handler.getErrorMessages();
        assertEquals(1, errors.size());
        assertTrue("Error should mention Unexpected object", errors.get(0).contains("Unexpected object"));
        assertTrue("Error should contain the string representation of the pushed object",
                errors.get(0).contains("I am not a SiftingAppenderBase"));
    }

    /** -----------------------------------------------------------------------
     *  Verify that the handler *does* mark the supplied {@link SiftModel}
     *  as skipped even when processing succeeds (i.e. when the object on the
     *  stack is a proper {@code SiftingAppenderBase}).  Because we cannot
     *  instantiate a real {@code SiftingAppenderBase} (it is abstract in the
     *  library), we use a {@code null} object to force the “unexpected object”
     *  path and still assert that {@code markAsSkipped()} was invoked.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandle_MarksModelAsSkippedRegardlessOfPath() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(new DummyContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(new DummyContext());

        // No object pushed → peekObject() returns null → triggers unexpected‑object error
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // one appender

        handler.handle(mic, sift);

        assertTrue("SiftModel must be marked as skipped in all cases", sift.isSkipped());
        assertEquals(1, handler.getErrorMessages().size()); // just to ensure the method executed
    }
}
