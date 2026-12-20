package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Helper classes
     *  ----------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that satisfies the compiler. */
    static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** Minimal {@link StatusManager} implementation – it only records the messages. */
    static class TestStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public List<Status> getCopyOfStatusList(int filter) { return getCopyOfStatusList(); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(ch.qos.logback.core.spi.Status.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(ch.qos.logback.core.spi.Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(ch.qos.logback.core.spi.Status.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(ch.qos.logback.core.spi.Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(ch.qos.logback.core.spi.Status.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(ch.qos.logback.core.spi.Status.ERROR, msg, ex)); }
        @Override public int getCount() { return statusList.size(); }
        @Override public void reset() { statusList.clear(); }
        @Override public void add(Status status, int i) { add(status); }

        /** Very small {@link Status} implementation used only for the test. */
        static class SimpleStatus implements Status {
            private final int level;
            private final String message;
            private final Throwable throwable;

            SimpleStatus(int level, String message, Throwable throwable) {
                this.level = level;
                this.message = message;
                this.throwable = throwable;
            }
            @Override public int getLevel() { return level; }
            @Override public String getMessage() { return message; }
            @Override public Throwable getThrowable() { return throwable; }
            @Override public long getDate() { return System.currentTimeMillis(); }
            @Override public String toString() { return message; }
        }
    }

    /** Subclass of {@link SiftModelHandler} that captures error messages instead of
     *  delegating to a {@link StatusManager}. */
    static class TestableSiftModelHandler extends SiftModelHandler {
        final List<String> errorMessages = new ArrayList<>();

        TestableSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex);
        }
    }

    /** --------------------------------------------------------------------
     *  Test cases
     *  ----------------------------------------------------------------- */

    @Test
    public void testMakeInstanceCreatesHandler() {
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftModelHandler handler = SiftModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof SiftModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new TestContext();
        SiftModelHandler handler = new SiftModelHandler(ctx);
        assertEquals(SiftModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void handle_NoAppenderAddsError() throws ModelHandlerException {
        // Arrange
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftModel sift = new SiftModel();               // no sub‑models
        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);

        // Act
        handler.handle(mic, sift);

        // Assert
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0)
                .contains("No nested appenders found within the <sift> element"));
    }

    @Test
    public void handle_MultipleAppendersAddsError() throws ModelHandlerException {
        // Arrange
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftModel sift = new SiftModel();
        // add two distinct AppenderModel instances
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());

        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);

        // Act
        handler.handle(mic, sift);

        // Assert
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0)
                .contains("Only and only one appender can be nested the <sift> element"));
        assertTrue(handler.errorMessages.get(0).contains(CoreConstants.CODES_URL + "#1andOnly1"));
    }

    @Test
    public void handle_UnexpectedObjectAddsError() throws ModelHandlerException {
        // Arrange
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push an object that is NOT a SiftingAppenderBase
        mic.pushObject("I am not a SiftingAppenderBase");

        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // exactly one appender – passes count check

        TestableSiftModelHandler handler = new TestableSiftModelHandler(ctx);

        // Act
        handler.handle(mic, sift);

        // Assert
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains("Unexpected object"));
        assertTrue(handler.errorMessages.get(0).contains("java.lang.String"));
    }
}
