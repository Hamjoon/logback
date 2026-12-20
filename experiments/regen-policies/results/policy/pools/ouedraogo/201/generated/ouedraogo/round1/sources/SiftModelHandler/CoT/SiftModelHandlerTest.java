package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link SiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API extraction</li>
 *   <li>basic functional behaviour of {@code handle}</li>
 *   <li>edge‑cases such as zero or multiple nested {@link AppenderModel}s</li>
 *   <li>error handling when the object on the MIC stack is not a {@code SiftingAppenderBase}</li>
 *   <li>the static factory method {@code makeInstance}</li>
 *   <li>the protected {@code getSupportedModelClass} method</li>
 * </ul>
 *
 * A very small in‑memory {@link Context} implementation is provided so that the
 * {@link ContextAwareBase#addError(String)} calls can be inspected via a custom
 * {@link StatusManager}.
 */
public class SiftModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal {@link StatusManager} implementation that records all added
     *  {@link Status} objects in a list for later inspection.
     *  --------------------------------------------------------------------
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        /** Returns a copy of the internally recorded statuses. */
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        // -----------------------------------------------------------------
        // The remaining methods of the interface are not needed for the
        // current tests and are therefore implemented as no‑ops.
        // -----------------------------------------------------------------
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList(int i) { return null; }
        @Override public void remove(Status status) {}
        @Override public void clear() {}
    }

    /** --------------------------------------------------------------------
     *  Minimal {@link Context} implementation required by the handler.
     *  --------------------------------------------------------------------
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "simpleContext";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // -----------------------------------------------------------------
        // The PropertyContainer methods are already satisfied by the default
        // implementations in the interface, so we do not need to add anything
        // else here.
        // -----------------------------------------------------------------
    }

    /** --------------------------------------------------------------------
     *  Helper that creates a {@link SiftModel} populated with the supplied
     *  number of {@link AppenderModel} children.
     *  --------------------------------------------------------------------
     */
    private SiftModel makeSiftModelWithAppenders(int count) {
        SiftModel sift = new SiftModel();
        for (int i = 0; i < count; i++) {
            sift.addSubModel(new AppenderModel());
        }
        return sift;
    }

    /** --------------------------------------------------------------------
     *  Test that the static factory method creates a non‑null instance.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testMakeInstance_returnsNonNull() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftModelHandler handler = SiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method should not return null", handler);
    }

    /** --------------------------------------------------------------------
     *  Verify that {@code getSupportedModelClass} returns {@link SiftModel}.class.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testGetSupportedModelClass_returnsSiftModelClass() {
        Context ctx = new SimpleContext();
        SiftModelHandler handler = new SiftModelHandler(ctx);
        assertEquals("Supported model class must be SiftModel",
                SiftModel.class, handler.getSupportedModelClass());
    }

    /** --------------------------------------------------------------------
     *  Scenario: the <sift> element contains **no** nested {@link AppenderModel}s.
     *  Expected outcome: an error is recorded stating that no nested appenders
     *  were found.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandle_noAppenderModels_addsError() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a dummy object so that peekObject() is not null (not needed for this case)
        mic.pushObject(new Object());

        SiftModelHandler handler = new SiftModelHandler(ctx);
        SiftModel sift = makeSiftModelWithAppenders(0); // zero appenders

        handler.handle(mic, sift);

        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertFalse("At least one status should have been recorded", statuses.isEmpty());

        boolean containsExpectedMessage = statuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("No nested appenders"));
        assertTrue("Error status should contain 'No nested appenders' message", containsExpectedMessage);
    }

    /** --------------------------------------------------------------------
     *  Scenario: the <sift> element contains **more than one** {@link AppenderModel}.
     *  Expected outcome: an error is recorded that mentions the “only one appender”
     *  rule and includes the URL constant.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandle_multipleAppenderModels_addsError() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object());

        SiftModelHandler handler = new SiftModelHandler(ctx);
        SiftModel sift = makeSiftModelWithAppenders(2); // two appenders

        handler.handle(mic, sift);

        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertFalse("At least one status should have been recorded", statuses.isEmpty());

        boolean containsExpectedMessage = statuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("Only and only one appender")
                        && s.getMessage().contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
        assertTrue("Error status should contain the 'only one appender' message with URL", containsExpectedMessage);
    }

    /** --------------------------------------------------------------------
     *  Scenario: exactly one {@link AppenderModel} is present but the object on
     *  the MIC stack is **not** a {@code SiftingAppenderBase}.
     *  Expected outcome: an error is recorded indicating an unexpected object.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandle_unexpectedObject_addsError() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a plain Object (not a SiftingAppenderBase)
        mic.pushObject(new Object());

        SiftModelHandler handler = new SiftModelHandler(ctx);
        SiftModel sift = makeSiftModelWithAppenders(1); // exactly one appender

        handler.handle(mic, sift);

        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertFalse("At least one status should have been recorded", statuses.isEmpty());

        boolean containsUnexpected = statuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("Unexpected object"));
        assertTrue("Error status should contain 'Unexpected object' message", containsUnexpected);
    }

    /** --------------------------------------------------------------------
     *  Edge case: passing a {@code null} model should result in a
     *  {@link NullPointerException}. The method signature does not declare
     *  this, but the implementation will throw it when it attempts to call
     *  {@code markAsSkipped()} on a null reference.
     *  --------------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testHandle_nullModel_throwsNPE() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object());

        SiftModelHandler handler = new SiftModelHandler(ctx);
        handler.handle(mic, null); // deliberately passing null
    }

    /** --------------------------------------------------------------------
     *  Edge case: passing a model that is **not** a {@link SiftModel}
     *  should produce a {@link ClassCastException} because the handler casts
     *  the argument without checking its type.
     *  --------------------------------------------------------------------
     */
    @Test(expected = ClassCastException.class)
    public void testHandle_wrongModelType_throwsClassCastException() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object());

        SiftModelHandler handler = new SiftModelHandler(ctx);
        Model notSift = new Model(); // plain Model, not a SiftModel
        handler.handle(mic, notSift);
    }
}
