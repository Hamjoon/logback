package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ThenModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API discovery</li>
 *   <li>Normal handling paths</li>
 *   <li>Edge cases such as an empty model stack, unexpected parent type, and wrong branch state.</li>
 *   <li>Factory method behaviour.</li>
 * </ul>
 */
public class ThenModelHandlerTest {

    /** -----------------------------------------------------------------
     *  Helper stub implementations required for the tests.
     *  -----------------------------------------------------------------
     */

    /** Minimal {@link Context} implementation – all methods are no‑ops
     *  except {@link #getStatusManager()} which returns a simple in‑memory
     *  {@link StatusManager} so we can inspect error messages if needed. */
    private static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** Very small {@link StatusManager} that records added {@link Status}
     *  objects in a list so tests can assert on error messages. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(Status.INFO, msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(Status.WARN, msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(Status.ERROR, msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, ex)); }

        // The remaining StatusManager methods are not needed for the current tests.
        @Override public boolean isErrorFree() { return statusList.stream().noneMatch(s -> s.getLevel() == Status.ERROR); }
        @Override public int getCount() { return statusList.size(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void clear() { statusList.clear(); }
        @Override public void add(Status status, int i) { add(status); }

        // Simple concrete Status implementation used only for the tests.
        private static class SimpleStatus implements Status {
            private final int level;
            private final String message;
            private final Throwable throwable;

            SimpleStatus(int level, String message) { this(level, message, null); }
            SimpleStatus(int level, String message, Throwable throwable) {
                this.level = level;
                this.message = message;
                this.throwable = throwable;
            }
            @Override public int getLevel() { return level; }
            @Override public String getMessage() { return message; }
            @Override public Throwable getThrowable() { return throwable; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public String getOrigin() { return null; }
        }
    }

    /** -----------------------------------------------------------------
     *  1. List of public methods (extracted from the source)
     *  -----------------------------------------------------------------
     *
     *  - public ThenModelHandler(Context context)
     *  - public static ModelHandlerBase makeInstance(Context context,
     *                                                ModelInterpretationContext ic)
     *  - public void handle(ModelInterpretationContext mic,
     *                       Model model) throws ModelHandlerException
     *
     *  The protected method {@code getSupportedModelClass()} is not part
     *  of the public API and therefore is not exercised directly.
     */

    /** -----------------------------------------------------------------
     *  2. Basic test cases for each public method
     *  -----------------------------------------------------------------
     */

    @Test
    public void testFactoryMethodReturnsHandlerInstance() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = ThenModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory should not return null", handler);
        assertTrue("Factory should return an instance of ThenModelHandler",
                handler instanceof ThenModelHandler);
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // mic's model stack is empty at this point
        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(ctx);
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when stack is empty",
                thenModel.isSkipped());
        // No exception should be thrown; the method simply returns.
    }

    @Test
    public void testHandleWithUnexpectedParentModel() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Push a generic Model (not an IfModel) as the parent.
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(ctx);
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when parent is not IfModel",
                thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelIsElseBranch() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(ctx);
        handler.handle(mic, thenModel);

        // deepMarkAsSkipped also results in isSkipped() == true
        assertTrue("ThenModel should be deep‑skipped when IfModel is in ELSE_BRANCH",
                thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelIsIfBranch() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(ctx);
        handler.handle(mic, thenModel);

        assertFalse("ThenModel should NOT be skipped when IfModel is in IF_BRANCH",
                thenModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  3. Edge‑case / exception oriented tests
     *  -----------------------------------------------------------------
     *
     *  The current implementation of {@code ThenModelHandler.handle}
     *  does not throw a {@link ModelHandlerException} under normal
     *  circumstances.  The only “exceptional” paths are logical errors
     *  that are reported via {@code addError}.  The tests above already
     *  verify those paths.  For completeness we also verify that passing
     *  a null model results in a {@link NullPointerException}.
     */

    @Test(expected = NullPointerException.class)
    public void testHandleWithNullModelThrowsNPE() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Provide a non‑empty stack so the method reaches the cast.
        mic.pushModel(new IfModel());

        ThenModelHandler handler = new ThenModelHandler(ctx);
        handler.handle(mic, null); // should throw NPE when casting to ThenModel
    }

    /** -----------------------------------------------------------------
     *  4. Helper method to retrieve the last error message (optional)
     *  -----------------------------------------------------------------
     *
     *  Some tests may wish to assert on the exact error text that was
     *  added to the {@link StatusManager}.  The helper below extracts
     *  the most recent error message from a {@link SimpleStatusManager}.
     */
    private String getLastErrorMessage(SimpleContext ctx) {
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();
        for (int i = statuses.size() - 1; i >= 0; i--) {
            if (statuses.get(i).getLevel() == Status.ERROR) {
                return statuses.get(i).getMessage();
            }
        }
        return null;
    }
}
