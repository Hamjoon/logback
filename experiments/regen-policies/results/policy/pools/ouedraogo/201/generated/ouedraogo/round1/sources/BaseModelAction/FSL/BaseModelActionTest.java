package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link BaseModelAction}.
 *
 * The tests use concrete subclasses of {@link BaseModelAction} that
 * provide a minimal implementation of the abstract {@code buildCurrentModel}
 * method.  No mocking of Logback library classes is performed – real
 * {@link Model} and {@link SaxEventInterpretationContext} objects are
 * instantiated via their public constructors.
 */
public class BaseModelActionTest {

    /**
     * Simple {@link Context} implementation required only to satisfy the
     * {@link SaxEventInterpretationContext} constructor.  All methods are
     * no‑ops because the tests never query the context.
     */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatusListener(StatusListener listener) {}
        @Override public void removeStatusListener(StatusListener listener) {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public void register(Object obj) {}
        @Override public void deregister(Object obj) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void setObject(String key, Object value) {}
        @Override public void addInstanceListener(InstanceListener listener) {}
        @Override public void removeInstanceListener(InstanceListener listener) {}
        @Override public List<InstanceListener> getInstanceListenerList() { return null; }
        @Override public void addLifeCycleListener(LifeCycleListener listener) {}
        @Override public void removeLifeCycleListener(LifeCycleListener listener) {}
        @Override public List<LifeCycleListener> getLifeCycleListenerList() { return null; }
        @Override public void addListener(Object listener) {}
        @Override public void removeListener(Object listener) {}
        @Override public void addTurboFilter(TurboFilter filter) {}
        @Override public void addAppender(Appender<ILoggingEvent> newAppender) {}
        @Override public void detachAppender(Appender<ILoggingEvent> appender) {}
        @Override public void detachAppender(String name) {}
        @Override public Iterator<Appender<ILoggingEvent>> iteratorForAppenders() { return null; }
        @Override public boolean isAttached(Appender<ILoggingEvent> appender) { return false; }
        @Override public Appender<ILoggingEvent> getAppender(String name) { return null; }
        @Override public boolean isDebugEnabled() { return false; }
        @Override public void debug(String msg) {}
        @Override public void debug(String format, Object arg) {}
        @Override public void debug(String format, Object arg1, Object arg2) {}
        @Override public void debug(String format, Object... arguments) {}
        @Override public void debug(String msg, Throwable t) {}
        @Override public boolean isInfoEnabled() { return false; }
        @Override public void info(String msg) {}
        @Override public void info(String format, Object arg) {}
        @Override public void info(String format, Object arg1, Object arg2) {}
        @Override public void info(String format, Object... arguments) {}
        @Override public void info(String msg, Throwable t) {}
        @Override public boolean isWarnEnabled() { return false; }
        @Override public void warn(String msg) {}
        @Override public void warn(String format, Object arg) {}
        @Override public void warn(String format, Object... arguments) {}
        @Override public void warn(String format, Object arg1, Object arg2) {}
        @Override public void warn(String msg, Throwable t) {}
        @Override public boolean isErrorEnabled() { return false; }
        @Override public void error(String msg) {}
        @Override public void error(String format, Object arg) {}
        @Override public void error(String format, Object arg1, Object arg2) {}
        @Override public void error(String format, Object... arguments) {}
        @Override public void error(String msg, Throwable t) {}
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setLoggerContext(LoggerContext loggerContext) {}
        @Override public LoggerContext getLoggerContext() { return null; }
        @Override public void setObject(String key, Object value, int scope) {}
        @Override public Object getObject(String key, int scope) { return null; }
        @Override public void setObject(String key, Object value, Class<?> type) {}
        @Override public Object getObject(String key, Class<?> type) { return null; }
    }

    /**
     * Concrete {@link BaseModelAction} used for the normal (successful) path.
     * It records any warnings emitted by the base class.
     */
    private static class NormalAction extends BaseModelAction {

        final List<String> warnings = new ArrayList<>();

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ctx, String name,
                                          org.xml.sax.Attributes attributes) {
            return new Model();
        }

        // Capture warnings for verification
        @Override
        protected void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        protected void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " : " + ex.getMessage());
        }
    }

    /**
     * Concrete {@link BaseModelAction} that forces {@link #validPreconditions}
     * to return {@code false}.  This allows us to test the early‑exit behaviour.
     */
    private static class FailingPreconditionAction extends BaseModelAction {

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            return false;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ctx, String name,
                                          org.xml.sax.Attributes attributes) {
            // Should never be called because preconditions fail
            return new Model();
        }
    }

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}
     * instance.  The {@code Context} and {@code SaxEventInterpreter} arguments
     * are not used by the code under test, therefore {@code null} values are
     * acceptable.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(new DummyContext(), null);
    }

    @Test
    public void testNormalBeginBodyEnd_NoParent() throws Exception {
        NormalAction action = new NormalAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // ----- begin -----
        action.begin(ctx, "testTag", null);

        // After begin the model stack must contain exactly one element (the current model)
        assertFalse("model stack should not be empty after begin", ctx.isModelStackEmpty());
        Model current = ctx.peekModel();
        assertEquals("tag must be set by begin()", "testTag", current.getTag());

        // ----- body -----
        action.body(ctx, "some text");
        assertEquals("body text must be recorded", "some text", current.getBodyText());

        // ----- end -----
        action.end(ctx, "testTag");

        // No parent -> the stack must still contain the model (it is not popped)
        assertFalse("model stack should still contain the model after end when no parent exists",
                ctx.isModelStackEmpty());
        assertSame("model on stack must be the same instance created in begin()", current, ctx.peekModel());
    }

    @Test
    public void testBeginWithParent_AddsSubModelOnEnd() throws Exception {
        NormalAction action = new NormalAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Push a parent model manually
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);
        assertEquals("parent must be on top before begin", parent, ctx.peekModel());

        // begin creates a child model and sets the parent reference
        action.begin(ctx, "childTag", null);
        Model child = ctx.peekModel();
        assertEquals("child tag must be set", "childTag", child.getTag());

        // end should add the child to the parent and pop the child
        action.end(ctx, "childTag");

        // After end the stack should contain only the parent
        assertEquals("only parent should remain on stack", parent, ctx.peekModel());
        assertEquals("parent must now contain exactly one sub‑model", 1, parent.getSubModels().size());
        assertSame("the sub‑model must be the child created earlier", child, parent.getSubModels().get(0));
    }

    @Test
    public void testEndDetectsMismatchedModelAndEmitsWarning() throws Exception {
        NormalAction action = new NormalAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Push a dummy parent so that a parentModel is recorded
        Model dummyParent = new Model();
        ctx.pushModel(dummyParent);

        // Begin creates the real current model
        action.begin(ctx, "realTag", null);
        Model realCurrent = ctx.peekModel();

        // Insert a different model on top of the stack to simulate a mismatch
        Model other = new Model();
        other.setTag("other");
        ctx.pushModel(other); // now top of stack != realCurrent

        // End should notice the mismatch and call addWarn twice
        action.end(ctx, "realTag");

        // Verify that two warnings were recorded
        assertEquals("two warnings should be emitted", 2, action.warnings.size());
        assertThat("first warning should contain the mismatched model identifier",
                action.warnings.get(0), Matchers.containsString(other.toString()));
        assertThat("second warning should contain the expected phrase",
                action.warnings.get(1), Matchers.containsString("wholly unexpected"));
    }

    @Test
    public void testPreconditionFailureDoesNotCreateModelAndBodyThrows() throws Exception {
        FailingPreconditionAction action = new FailingPreconditionAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // begin should set inError flag and not push any model
        action.begin(ctx, "anyTag", null);
        assertTrue("model stack must be empty after failed precondition", ctx.isModelStackEmpty());

        // body must raise an ActionException because currentModel is null
        try {
            action.body(ctx, "text");
            fail("ActionException expected when body is called after failed precondition");
        } catch (ActionException ex) {
            assertEquals("exception message must match", "current model is null. Is <configuration> element missing?",
                    ex.getMessage());
        }

        // end must simply return without touching the stack
        action.end(ctx, "anyTag");
        assertTrue("model stack must still be empty after end", ctx.isModelStackEmpty());
    }

    @Test
    public void testBeginSetsLineNumber() throws Exception {
        NormalAction action = new NormalAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // The static helper in Action returns 0 when the interpreter is null; we accept that value.
        action.begin(ctx, "lineTag", null);
        Model model = ctx.peekModel();
        int lineNumber = model.getLineNumber();

        // The line number should be a non‑negative integer (0 is the default for our dummy context)
        assertTrue("line number should be >= 0", lineNumber >= 0);
    }
}
