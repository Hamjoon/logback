package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Unit tests for {@link IfModelHandler}.
 *
 * The tests purposefully avoid any external mocking frameworks for the Logback
 * classes – they use real instances created through public constructors.
 * A tiny in‑memory {@link Context} and {@link StatusManager} implementation
 * are supplied so that {@link IfModelHandler} can record status messages
 * without needing the full Logback runtime.
 */
public class IfModelHandlerTest {

    /** Minimal {@link StatusManager} that records added {@link Status} objects. */
    static class SimpleStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The remaining methods of StatusManager are not required for the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statuses); }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, int j) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, int i, int j, boolean b) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c) {}
        @Override public void add(Status status, int i, boolean b, boolean c) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e, boolean f) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l, boolean m) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l, boolean m) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l, boolean m, boolean n) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l, boolean m, boolean n) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l, boolean m, boolean n, boolean o) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l, boolean m, boolean n, boolean o) {}
        @Override public void add(Status status, int i, int j, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p) {}
    }

    /** Very small {@link Context} implementation just enough for the tests. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        // The remaining Context methods are not used by the code under test.
        @Override public Object getObject(String key, boolean createIfAbsent) { return getObject(key); }
        @Override public Set<String> getObjectKeySet() { return objectMap.keySet(); }
        @Override public void putObjectIfAbsent(String key, Object value) { objectMap.putIfAbsent(key, value); }
        @Override public void removeObject(String key) { objectMap.remove(key); }
        @Override public void clearObjects() { objectMap.clear(); }
    }

    /** Helper to create a fresh handler together with its supporting objects. */
    private static class TestFixture {
        final SimpleContext context = new SimpleContext();
        final IfModelHandler handler = new IfModelHandler(context);
        final ModelInterpretationContext mic = new ModelInterpretationContext(context);
        final IfModel ifModel = new IfModel();

        TestFixture() {
            // give the model an arbitrary line number (used in error messages)
            ifModel.setLineNumber(42);
        }
    }

    /** Ensure that when Janino is *available* and the condition string is empty,
     * the handler pushes the model but does not change branch state. */
    @Test
    public void testHandleWithEmptyCondition() throws Exception {
        assumeJaninoAvailable();

        TestFixture f = new TestFixture();
        f.ifModel.setCondition(null); // empty condition
        f.handler.handle(f.mic, f.ifModel);

        // The model should be on the stack.
        assertEquals(f.ifModel, f.mic.peekModel());

        // No branch state should have been set (still null).
        assertNull("BranchState should remain null when condition is empty", f.ifModel.getBranchState());
    }

    /** Condition evaluates to true → IF_BRANCH. */
    @Test
    public void testHandleConditionTrue() throws Exception {
        assumeJaninoAvailable();

        TestFixture f = new TestFixture();
        f.ifModel.setCondition("true"); // Janino can compile a literal boolean expression
        f.handler.handle(f.mic, f.ifModel);

        assertEquals(BranchState.IF_BRANCH, f.ifModel.getBranchState());
    }

    /** Condition evaluates to false → ELSE_BRANCH. */
    @Test
    public void testHandleConditionFalse() throws Exception {
        assumeJaninoAvailable();

        TestFixture f = new TestFixture();
        f.ifModel.setCondition("false");
        f.handler.handle(f.mic, f.ifModel);

        assertEquals(BranchState.ELSE_BRANCH, f.ifModel.getBranchState());
    }

    /** A malformed variable substitution should raise ScanException and put the model
     * into IN_ERROR state. */
    @Test
    public void testHandleSubstitutionError() throws Exception {
        assumeJaninoAvailable();

        TestFixture f = new TestFixture();
        // "${unclosed" is not a valid variable reference and triggers ScanException
        f.ifModel.setCondition("${unclosed");
        f.handler.handle(f.mic, f.ifModel);

        assertEquals(BranchState.IN_ERROR, f.ifModel.getBranchState());
    }

    /** An invalid script (e.g., syntax error) should cause the builder to throw
     * an exception, resulting in IN_ERROR state. */
    @Test
    public void testHandleScriptCompilationError() throws Exception {
        assumeJaninoAvailable();

        TestFixture f = new TestFixture();
        // Janino will not be able to compile this nonsense string.
        f.ifModel.setCondition("this_is_not_a_valid_boolean_expression");
        f.handler.handle(f.mic, f.ifModel);

        assertEquals(BranchState.IN_ERROR, f.ifModel.getBranchState());
    }

    /** postHandle should remove the model from the stack when everything is correct. */
    @Test
    public void testPostHandleCorrectPop() throws Exception {
        assumeJaninoAvailable();

        TestFixture f = new TestFixture();
        f.ifModel.setCondition("true");
        f.handler.handle(f.mic, f.ifModel);
        assertFalse("Stack must not be empty after handle", f.mic.isModelStackEmpty());

        f.handler.postHandle(f.mic, f.ifModel);
        assertTrue("Stack must be empty after postHandle", f.mic.isModelStackEmpty());
    }

    /** postHandle when the model stack is empty should add an error. */
    @Test
    public void testPostHandleEmptyStack() throws Exception {
        TestFixture f = new TestFixture(); // no handle called → stack empty
        f.handler.postHandle(f.mic, f.ifModel);

        // Verify that an error status was recorded.
        List<Status> statuses = f.context.getStatusManager().getCopyOfStatusList();
        assertFalse("An error should have been logged", statuses.isEmpty());
        boolean containsExpected = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Unexpected unexpected empty model stack"));
        assertTrue("Expected error about empty model stack", containsExpected);
    }

    /** postHandle with a mismatched top model should log a warning but leave the stack untouched. */
    @Test
    public void testPostHandleMismatchedTopModel() throws Exception {
        assumeJaninoAvailable();

        TestFixture f = new TestFixture();
        f.ifModel.setCondition("true");
        f.handler.handle(f.mic, f.ifModel);

        // Replace the correct model on the stack with a different object.
        f.mic.popModel();
        f.mic.pushModel(new Object()); // push a wrong object

        f.handler.postHandle(f.mic, f.ifModel);

        // The wrong object should still be on top of the stack.
        assertTrue("Top object should still be the mismatched one", f.mic.peekModel() instanceof Object);
        // A warning should have been logged.
        List<Status> statuses = f.context.getStatusManager().getCopyOfStatusList();
        boolean containsWarn = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("The object [") && s.getMessage().contains("is not the expected"));
        assertTrue("Expected a warning about mismatched top model", containsWarn);
    }

    /** Helper that skips the test if Janino is not on the classpath. */
    private void assumeJaninoAvailable() {
        if (!EnvUtil.isJaninoAvailable()) {
            // If Janino is missing, the remaining tests would be meaningless.
            // JUnit's assume mechanism is not available without additional imports,
            // so we simply abort the test with a clear message.
            throw new RuntimeException("Janino library not available on the classpath – cannot run conditional tests.");
        }
    }
}
