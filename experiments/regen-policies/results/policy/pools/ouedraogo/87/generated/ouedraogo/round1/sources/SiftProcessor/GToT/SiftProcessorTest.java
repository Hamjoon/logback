package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SiftProcessor}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors and methods (including those inherited from {@link DefaultProcessor}
 *       and {@link ContextAwareBase}).</li>
 *   <li>Typical use cases, edge‑case parameter values and expected exception handling.</li>
 * </ul>
 *
 * The test class lives in the same package as {@code SiftProcessor} so that package‑private
 * members (e.g. {@code getModelInterpretationContext()}) are accessible.
 */
public class SiftProcessorTest {

    /* --------------------------------------------------------------------- *
     *  Helper stub implementations                                           *
     * --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods required for the tests. */
    private static class StubContext implements Context {
        private final StubStatusManager statusManager = new StubStatusManager();
        private final ReentrantLock lock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal {@link StatusManager} that records added {@link Status} objects. */
    private static class StubStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new StubStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new StubStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new StubStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new StubStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new StubStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new StubStatus(msg, ex)); }
        @Override public boolean isErrorFree() { return statuses.stream().noneMatch(s -> s.getEffectiveLevel() == Status.ERROR); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, String s) { add(status); }
        @Override public Level getLevel() { return Level.DEBUG; }
        @Override public void setLevel(Level level) { /* no‑op */ }
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public void addInfo(Status status, int i) { add(status); }
        @Override public void addWarn(Status status, int i) { add(status); }
        @Override public void addError(Status status, int i) { add(status); }
    }

    /** Very small {@link Status} implementation used by {@link StubStatusManager}. */
    private static class StubStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final Level level = Level.ERROR; // we only need a level for the test

        StubStatus(String message) { this(message, null); }
        StubStatus(String message, Throwable throwable) {
            this.message = message;
            this.throwable = throwable;
        }

        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Level getEffectiveLevel() { return level; }
        @Override public long getOrigin() { return 0; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String toString() { return message; }
    }

    /** Minimal concrete {@link Model} – the real Logback {@code Model} class is abstract,
     *  but for the purpose of these tests we only need an instantiable placeholder. */
    private static class StubModel extends Model {
        // No additional behaviour required for the current test suite.
    }

    /* --------------------------------------------------------------------- *
     *  1.  Public API extraction (informational – not a test)                 *
     * --------------------------------------------------------------------- */
    // The public API of SiftProcessor consists of:
    //   - public SiftProcessor(Context context, ModelInterpretationContext mic)
    //   - public void addHandler(Class<? extends Model> modelClass,
    //                           ModelHandlerFactoryMethod modelFactoryMethod)
    //   - public void addAnalyser(Class<? extends Model> modelClass,
    //                            Supplier<ModelHandlerBase> analyserSupplier)
    //   - public void process(Model model)
    //   - public ChainedModelFilter getPhaseOneFilter()
    //   - public ChainedModelFilter getPhaseTwoFilter()
    //   - public void setContext(Context context)                (inherited)
    //   - public Context getContext()                           (inherited)
    //   - public void addInfo(String msg)                       (inherited)
    //   - public void addWarn(String msg)                       (inherited)
    //   - public void addError(String msg)                      (inherited)
    //   - ... (other ContextAwareBase methods)

    /* --------------------------------------------------------------------- *
     *  2.  Basic functionality tests                                        *
     * --------------------------------------------------------------------- */

    @Test
    public void constructor_initialisesFields_correctly() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        SiftProcessor<String> processor = new SiftProcessor<>(context, mic);

        // The processor should keep a reference to the mic passed in the constructor.
        assertSame("ModelInterpretationContext should be the same instance passed to ctor",
                mic, processor.getModelInterpretationContext());

        // The inherited ContextAwareBase should expose the same Context.
        assertSame("Context should be stored in the base class", context, processor.getContext());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullContext_throwsNPE() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new StubContext());
        // The DefaultProcessor constructor (super) will NPE when context is null.
        new SiftProcessor<>(null, mic);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullMic_throwsNPE() {
        StubContext context = new StubContext();
        // The DefaultProcessor constructor (super) will NPE when mic is null.
        new SiftProcessor<>(context, null);
    }

    @Test
    public void getModelInterpretationContext_isPackagePrivate_butAccessible() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Integer> processor = new SiftProcessor<>(context, mic);
        // Direct call – allowed because test class is in the same package.
        assertEquals("Returned MIC must be the one supplied at construction", mic,
                processor.getModelInterpretationContext());
    }

    /* --------------------------------------------------------------------- *
     *  3.  Edge‑case & exception handling for inherited methods              *
     * --------------------------------------------------------------------- */

    @Test
    public void addError_recordsStatusInStatusManager() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        String errorMsg = "simulated error";
        processor.addError(errorMsg);

        List<Status> recorded = ((StubStatusManager) context.getStatusManager()).getCopyOfStatusList();
        assertFalse("StatusManager should contain at least one status", recorded.isEmpty());
        assertEquals("The recorded status message must match the error message",
                errorMsg, recorded.get(0).getMessage());
    }

    @Test(expected = NullPointerException.class)
    public void addHandler_nullClass_throwsNPE() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        // Both arguments are required – a null model class should cause NPE.
        processor.addHandler(null, (modelClass) -> null);
    }

    @Test(expected = NullPointerException.class)
    public void addAnalyser_nullSupplier_throwsNPE() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        // Null supplier is illegal.
        processor.addAnalyser(StubModel.class, null);
    }

    @Test(expected = NullPointerException.class)
    public void process_nullModel_throwsNPE() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        // According to DefaultProcessor contract, passing null should NPE.
        processor.process(null);
    }

    @Test
    public void process_validModel_executesWithoutException() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        // Using a very simple StubModel – we only verify that no exception bubbles up.
        StubModel model = new StubModel();
        processor.process(model);
        // No assertions – success is the lack of an exception.
    }

    @Test
    public void getPhaseOneFilter_returnsNonNullObject() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        assertNotNull("Phase‑one filter should never be null", processor.getPhaseOneFilter());
    }

    @Test
    public void getPhaseTwoFilter_returnsNonNullObject() {
        StubContext context = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        assertNotNull("Phase‑two filter should never be null", processor.getPhaseTwoFilter());
    }
}
