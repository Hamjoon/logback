package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ModelHandlerBaseTest {

    /** --------------------------------------------------------------------- **
     *  Minimal stub implementations required for the tests
     ** --------------------------------------------------------------------- **/

    /** Simple Status implementation that only stores a formatted message. */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override public String getMessage() { return message; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public int getLevel() { return 0; }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
        @Override public Throwable getThrowable() { return null; }
        @Override public String getCallerData() { return null; }
        @Override public void setLevel(int level) {}
        @Override public void setEffectiveLevel(int effectiveLevel) {}
        @Override public void setOrigin(Object origin) {}
        @Override public Object getOrigin() { return null; }
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addAll(List<Status> statusList) {}
        @Override public void setTimeStamp(long timeStamp) {}
    }

    /** Simple StatusManager that records added statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        @Override
        public void add(Status status, int i) { add(status); }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statuses);
        }

        @Override
        public void addInfo(String msg) { add(new SimpleStatus("[INFO] " + msg)); }

        @Override
        public void addInfo(String msg, Throwable ex) { add(new SimpleStatus("[INFO] " + msg + " " + ex)); }

        @Override
        public void addWarn(String msg) { add(new SimpleStatus("[WARN] " + msg)); }

        @Override
        public void addWarn(String msg, Throwable ex) { add(new SimpleStatus("[WARN] " + msg + " " + ex)); }

        @Override
        public void addError(String msg) { add(new SimpleStatus("[ERROR] " + msg)); }

        @Override
        public void addError(String msg, Throwable ex) { add(new SimpleStatus("[ERROR] " + msg + " " + ex)); }

        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status) { add(status); }
        @Override public void addInfo(String s, Object... objects) {}
        @Override public void addWarn(String s, Object... objects) {}
        @Override public void addError(String s, Object... objects) {}
    }

    /** Very small Context implementation that only returns our SimpleStatusManager. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        /* The remaining Context methods are not needed for the tests and therefore
         * return harmless defaults or throw UnsupportedOperationException where a
         * sensible default cannot be guessed. */
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------- **
     *  Concrete subclasses of ModelHandlerBase used in the tests
     ** --------------------------------------------------------------------- **/

    /** Minimal concrete implementation – does not change any behaviour. */
    private static class ConcreteHandler extends ModelHandlerBase {
        public ConcreteHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // No‑op for testing purposes
        }
    }

    /** Subclass that restricts the supported model type to a custom subclass. */
    private static class RestrictedHandler extends ModelHandlerBase {
        public RestrictedHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return MyModel.class;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // No‑op for testing purposes
        }
    }

    /** Simple custom Model subclass used to test the “unsupported” path. */
    private static class MyModel extends Model {
        // No additional behaviour required for the test
    }

    /** --------------------------------------------------------------------- **
     *  Test cases for each public method (including edge cases)
     ** --------------------------------------------------------------------- **/

    @Test
    public void testConstructorSetsContext() {
        SimpleContext ctx = new SimpleContext();
        ConcreteHandler handler = new ConcreteHandler(ctx);
        assertSame("Context passed to constructor must be stored", ctx, handler.getContext());
    }

    @Test
    public void testGetSupportedModelClass_DefaultImplementation() {
        SimpleContext ctx = new SimpleContext();
        ConcreteHandler handler = new ConcreteHandler(ctx);
        assertEquals("Default supported model class should be Model.class",
                Model.class, handler.getSupportedModelClass());
    }

    @Test
    public void testIsSupportedModelType_ReturnsTrueForModelInstance() {
        SimpleContext ctx = new SimpleContext();
        ConcreteHandler handler = new ConcreteHandler(ctx);
        Model model = new Model();
        assertTrue("isSupportedModelType should return true for a Model instance",
                handler.isSupportedModelType(model));
    }

    @Test
    public void testIsSupportedModelType_ReturnsFalseAndLogsErrorWhenUnsupported() {
        SimpleContext ctx = new SimpleContext();
        RestrictedHandler handler = new RestrictedHandler(ctx);
        Model genericModel = new Model(); // not an instance of MyModel

        boolean result = handler.isSupportedModelType(genericModel);
        assertFalse("Handler should reject a Model that is not of the supported subclass", result);

        // Verify that an error status was added to the context's StatusManager
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse("At least one status should have been recorded", statuses.isEmpty());

        boolean containsExpectedMessage = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("This handler can only handle models of type")
                        && s.getMessage().contains(MyModel.class.getName()));
        assertTrue("Error message should mention the required model class", containsExpectedMessage);
    }

    @Test
    public void testIsSupportedModelType_WithNullModel() {
        SimpleContext ctx = new SimpleContext();
        ConcreteHandler handler = new ConcreteHandler(ctx);

        boolean result = handler.isSupportedModelType(null);
        assertFalse("Passing null should be treated as unsupported", result);

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse("An error status must be recorded for null argument", statuses.isEmpty());

        boolean containsMessage = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("This handler can only handle models of type"));
        assertTrue("Error message should be produced for null model", containsMessage);
    }

    @Test
    public void testPostHandle_DefaultDoesNothing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ConcreteHandler handler = new ConcreteHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        // The default implementation is empty – the only verification is that no
        // exception is thrown.
        handler.postHandle(mic, model);
    }

    @Test
    public void testToString_ReturnsFullyQualifiedClassName() {
        SimpleContext ctx = new SimpleContext();
        ConcreteHandler handler = new ConcreteHandler(ctx);
        assertEquals("toString() must return the class' fully qualified name",
                ConcreteHandler.class.getName(),
                handler.toString());
    }

    /** --------------------------------------------------------------------- **
     *  Additional edge‑case tests for the abstract method contract
     ** --------------------------------------------------------------------- **/

    @Test(expected = ModelHandlerException.class)
    public void testHandle_ConcreteImplementationCanThrowException() throws Exception {
        // A concrete handler that deliberately throws the exception to verify that the
        // signature allows it and that callers can handle it.
        class ThrowingHandler extends ModelHandlerBase {
            ThrowingHandler(Context ctx) { super(ctx); }
            @Override public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
                throw new ModelHandlerException();
            }
        }

        SimpleContext ctx = new SimpleContext();
        ThrowingHandler handler = new ThrowingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        handler.handle(mic, new Model());
    }
}
