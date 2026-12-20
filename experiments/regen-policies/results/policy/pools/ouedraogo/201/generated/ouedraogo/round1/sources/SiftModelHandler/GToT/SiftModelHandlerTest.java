package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /** -----------------------------------------------------------------
     *  Helper classes
     *  -----------------------------------------------------------------
     */

    /** Minimal {@link Context} implementation – all methods are no‑ops
     *  because the tests never rely on the real context behaviour. */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Subclass of {@link SiftModelHandler} that captures error messages
     *  instead of delegating to the real {@link ContextAwareBase} implementation. */
    private static class TestableSiftModelHandler extends SiftModelHandler {
        private final List<String> errorMessages = new ArrayList<>();

        public TestableSiftModelHandler() {
            super(null);   // we do not need a real Context for the tests
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** -----------------------------------------------------------------
     *  1.  Public API extraction (verified by compilation)
     *  -----------------------------------------------------------------
     *  The following public methods are present in {@link SiftModelHandler}:
     *
     *  - {@code public SiftModelHandler(Context context)}
     *  - {@code static public SiftModelHandler makeInstance(Context context, ModelInterpretationContext ic)}
     *  - {@code protected Class<SiftModel> getSupportedModelClass()}
     *  - {@code public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException}
     *
     *  The tests below exercise each of these methods.
     *  -----------------------------------------------------------------
     */

    @Test
    public void testMakeInstanceCreatesNonNullHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftModelHandler handler = SiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("makeInstance should never return null", handler);
    }

    @Test
    public void testGetSupportedModelClassReturnsSiftModel() {
        TestableSiftModelHandler handler = new TestableSiftModelHandler();
        Class<SiftModel> clazz = handler.getSupportedModelClass();
        assertEquals("Supported model class must be SiftModel", SiftModel.class, clazz);
    }

    /** -----------------------------------------------------------------
     *  2.  Basic functionality tests for {@code handle}
     *  -----------------------------------------------------------------
     */

    @Test
    public void testHandleWithNoAppenderAddsError() throws ModelHandlerException {
        // Arrange
        TestableSiftModelHandler handler = new TestableSiftModelHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // push an object that is NOT a SiftingAppenderBase – we want the early‑error path
        mic.pushObject(new Object());

        SiftModel sift = new SiftModel();   // no sub‑models -> 0 appenders

        // Act
        handler.handle(mic, sift);

        // Assert
        List<String> errors = handler.getErrorMessages();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertTrue("Error message should mention missing nested appenders",
                errors.get(0).contains("No nested appenders"));
    }

    @Test
    public void testHandleWithMultipleAppendersAddsError() throws ModelHandlerException {
        // Arrange
        TestableSiftModelHandler handler = new TestableSiftModelHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // push an unrelated object to avoid the SiftingAppenderBase branch
        mic.pushObject(new Object());

        SiftModel sift = new SiftModel();
        // add two AppenderModel instances → count = 2
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());

        // Act
        handler.handle(mic, sift);

        // Assert
        List<String> errors = handler.getErrorMessages();
        assertEquals("Exactly one error should be recorded", 1, errors.size());
        assertTrue("Error message should contain the ONE_AND_ONLY_ONE_URL hint",
                errors.get(0).contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
    }

    @Test
    public void testHandleWithUnexpectedObjectAddsError() throws ModelHandlerException {
        // Arrange
        TestableSiftModelHandler handler = new TestableSiftModelHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // Push an object that is not a SiftingAppenderBase (and we have 1 valid appender)
        mic.pushObject(new Object());

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // exactly one appender → passes count checks

        // Act
        handler.handle(mic, sift);

        // Assert
        List<String> errors = handler.getErrorMessages();
        assertEquals("Exactly one error should be recorded for unexpected object", 1, errors.size());
        assertTrue("Error message should mention 'Unexpected object'",
                errors.get(0).contains("Unexpected object"));
    }

    /** -----------------------------------------------------------------
     *  3.  Edge‑case testing of the private helper {@code computeAppenderModelCount}
     *  -----------------------------------------------------------------
     *  We use reflection to invoke the private method and verify its behaviour
     *  for various sub‑model configurations.
     *  -----------------------------------------------------------------
     */

    @Test
    public void testComputeAppenderModelCountViaReflection() throws Exception {
        // Arrange
        TestableSiftModelHandler handler = new TestableSiftModelHandler();

        // Helper to invoke the private method
        java.lang.reflect.Method m = SiftModelHandler.class
                .getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
        m.setAccessible(true);

        // 0 appenders
        SiftModel sift0 = new SiftModel();
        long count0 = (Long) m.invoke(handler, sift0);
        assertEquals(0L, count0);

        // 1 appender
        SiftModel sift1 = new SiftModel();
        sift1.addSubModel(new AppenderModel());
        long count1 = (Long) m.invoke(handler, sift1);
        assertEquals(1L, count1);

        // 2 appenders + 1 non‑appender model
        SiftModel sift2 = new SiftModel();
        sift2.addSubModel(new AppenderModel());
        sift2.addSubModel(new AppenderModel());
        sift2.addSubModel(new Model() {});   // anonymous non‑appender
        long count2 = (Long) m.invoke(handler, sift2);
        assertEquals(2L, count2);
    }

    /** -----------------------------------------------------------------
     *  4.  Verify that {@code makeInstance} forwards the Context correctly
     *  -----------------------------------------------------------------
     */

    @Test
    public void testMakeInstanceUsesProvidedContext() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftModelHandler handler = SiftModelHandler.makeInstance(ctx, mic);
        // The handler stores the context via the super‑constructor; we can retrieve it via the protected getter
        assertEquals("Handler should retain the supplied Context", ctx, handler.getContext());
    }
}
