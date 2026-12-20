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
import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /**
     * Minimal {@link Context} implementation that does nothing but satisfies the
     * constructor requirements of {@link ModelInterpretationContext}.
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * A {@link SiftModelHandler} that captures calls to {@code addError}
     * so that assertions can be made on the produced error messages.
     */
    private static class CapturingSiftModelHandler extends SiftModelHandler {
        private final List<String> capturedErrors = new ArrayList<>();

        public CapturingSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            capturedErrors.add(msg);
        }

        public List<String> getCapturedErrors() {
            return capturedErrors;
        }
    }

    /**
     * A very small concrete implementation of {@link SiftingAppenderBase}
     * that allows us to verify that {@code setAppenderFactory} is invoked.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<Object> {
        private String discriminatorKey = "dummyKey";
        private Object appenderFactory; // we don't care about the concrete type

        @Override
        public String getDiscriminatorKey() {
            return discriminatorKey;
        }

        @Override
        public void setAppenderFactory(Object factory) {
            this.appenderFactory = factory;
        }

        public Object getAppenderFactory() {
            return appenderFactory;
        }
    }

    /** Helper to create a {@link SiftModel} with the requested number of {@link AppenderModel}s. */
    private SiftModel createSiftModelWithAppenders(int count) {
        SiftModel siftModel = new SiftModel();
        for (int i = 0; i < count; i++) {
            siftModel.addSubModel(new AppenderModel());
        }
        return siftModel;
    }

    @Test
    public void handle_NoAppenderModel_ShouldAddErrorNoAppender() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        CapturingSiftModelHandler handler = new CapturingSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object()); // not a SiftingAppenderBase
        SiftModel siftModel = createSiftModelWithAppenders(0); // zero nested appenders

        // Act
        handler.handle(mic, siftModel);

        // Assert
        List<String> errors = handler.getCapturedErrors();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("No nested appenders found"));
    }

    @Test
    public void handle_MultipleAppenderModels_ShouldAddErrorMultipleAppender() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        CapturingSiftModelHandler handler = new CapturingSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object()); // not a SiftingAppenderBase
        SiftModel siftModel = createSiftModelWithAppenders(2); // two nested appenders

        // Act
        handler.handle(mic, siftModel);

        // Assert
        List<String> errors = handler.getCapturedErrors();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Only and only one appender"));
        assertTrue(errors.get(0).contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
    }

    @Test
    public void handle_UnexpectedObject_ShouldAddErrorUnexpectedObject() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        CapturingSiftModelHandler handler = new CapturingSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object()); // object that is NOT a SiftingAppenderBase
        SiftModel siftModel = createSiftModelWithAppenders(1); // exactly one appender – passes count checks

        // Act
        handler.handle(mic, siftModel);

        // Assert
        List<String> errors = handler.getCapturedErrors();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).startsWith("Unexpected object"));
    }

    @Test
    public void handle_ValidSiftingAppender_ShouldSetAppenderFactory() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        CapturingSiftModelHandler handler = new CapturingSiftModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DummySiftingAppender dummyAppender = new DummySiftingAppender();
        mic.pushObject(dummyAppender); // correct type on the object stack
        SiftModel siftModel = createSiftModelWithAppenders(1); // exactly one appender

        // Act
        handler.handle(mic, siftModel);

        // Assert
        // No errors should have been recorded
        assertTrue(handler.getCapturedErrors().isEmpty());

        // The dummy appender must have received a non‑null factory instance
        assertNotNull("AppenderFactory should have been set on the SiftingAppenderBase",
                dummyAppender.getAppenderFactory());

        // Verify that the factory is of the expected type
        assertTrue(dummyAppender.getAppenderFactory() instanceof AppenderFactoryUsingSiftModel);
    }
}
