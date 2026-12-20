package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelActionTest {

    /* --------------------------------------------------------------------- *
     *  Helper / stub classes
     * --------------------------------------------------------------------- */

    /**
     * Very small stub implementation of {@link Attributes}.  Only the
     * {@link #getValue(String)} method is needed for the tests.
     */
    private static class SimpleAttributes implements Attributes {

        private final Map<String, String> map = new HashMap<>();

        void set(String name, String value) {
            map.put(name, value);
        }

        @Override public int getLength() { return map.size(); }
        @Override public String getURI(int index) { return null; }
        @Override public String getLocalName(int index) { return null; }
        @Override public String getQName(int index) { return null; }
        @Override public String getType(int index) { return null; }
        @Override public String getValue(int index) { return null; }
        @Override public int getIndex(String uri, String localName) { return -1; }
        @Override public int getIndex(String qName) { return -1; }
        @Override public String getType(String uri, String localName) { return null; }
        @Override public String getType(String qName) { return null; }
        @Override public String getValue(String uri, String localName) { return null; }
        @Override public String getValue(String qName) { return map.get(qName); }
    }

    /**
     * Minimal stub for {@link Context}.  The only purpose is to satisfy the
     * constructor of {@link SaxEventInterpretationContext}.  All methods are
     * no‑ops because the tests do not rely on any Context behaviour.
     */
    private static class StubContext implements Context {
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatusListener(StatusListener sl) {}
        @Override public void removeStatusListener(StatusListener sl) {}
        @Override public List<Status> getStatusManagerList() { return Collections.emptyList(); }
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public Map<String, Object> getObjectMap() { return Collections.emptyMap(); }
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaximumCallerDataDepth(int depth) {}
        @Override public int getMaximumCallerDataDepth() { return 0; }
        @Override public void setContextListener(ContextListener listener) {}
        @Override public ContextListener getContextListener() { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
    }

    /**
     * A concrete subclass of {@link ImplicitModelAction} that records calls to
     * {@code addWarn} and {@code addError}.  This allows us to verify that the
     * action logs the expected warnings / errors without needing a real
     * {@link Context} implementation.
     */
    private static class TestableImplicitModelAction extends ImplicitModelAction {
        private final List<String> warnings = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }

        List<String> getErrors() {
            return errors;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Public methods of ImplicitModelAction (extracted)
     * --------------------------------------------------------------------- *
     *
     *  1. public void begin(SaxEventInterpretationContext interpretationContext,
     *                     String name,
     *                     Attributes attributes) throws ActionException
     *
     *  2. public void body(SaxEventInterpretationContext ec,
     *                     String body)
     *
     *  3. public void end(SaxEventInterpretationContext interpretationContext,
     *                   String name) throws ActionException
     *
     * --------------------------------------------------------------------- */

    /** BASIC TEST – begin() creates and pushes an ImplicitModel with correct tag */
    @Test
    public void testBeginCreatesAndPushesModel() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new StubContext(), null);

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.Foo");

        action.begin(ctx, "myTag", attrs);

        Model top = ctx.peekModel();
        assertTrue(top instanceof ImplicitModel);
        assertEquals("myTag", top.getTag());

        // className is stored inside ImplicitModel but not exposed via Model API;
        // we can only verify that the model exists on the stack.
        assertFalse(action.getWarnings().contains(ErrorCodes.PARENT_MODEL_NOT_FOUND));
    }

    /** BASIC TEST – body() adds text to the current ImplicitModel */
    @Test
    public void testBodyAddsText() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new StubContext(), null);
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.Bar");

        action.begin(ctx, "testTag", attrs);
        action.body(ctx, "Hello World");

        ImplicitModel model = (ImplicitModel) ctx.peekModel();
        assertEquals("Hello World", model.getBodyText());
    }

    /** BASIC TEST – end() with a parent model attaches the implicit model as a sub‑model */
    @Test
    public void testEndWithParentAddsSubModel() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new StubContext(), null);

        // push a parent model first
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);

        // now begin the implicit model
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.Baz");
        action.begin(ctx, "childTag", attrs);
        action.body(ctx, "child body");

        // end the element
        action.end(ctx, "childTag");

        // parent should now contain the child as a sub‑model
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        Model child = subs.get(0);
        assertEquals("childTag", child.getTag());
        assertEquals("child body", child.getBodyText());

        // no warnings or errors expected
        assertTrue(action.getWarnings().isEmpty());
        assertTrue(action.getErrors().isEmpty());
    }

    /** EDGE CASE – end() without a parent should log two specific warnings */
    @Test
    public void testEndWithoutParentLogsWarnings() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new StubContext(), null);

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.Qux");
        action.begin(ctx, "orphanTag", attrs);
        action.body(ctx, "orphan body");

        // No parent model on the stack
        action.end(ctx, "orphanTag");

        List<String> warnings = action.getWarnings();
        assertThat(warnings, hasItem(ErrorCodes.PARENT_MODEL_NOT_FOUND));
        assertThat(warnings, hasItem(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION));
        assertTrue(action.getErrors().isEmpty());
    }

    /** EDGE CASE – mismatched model on stack triggers an error and leaves the implicit model on the internal stack */
    @Test
    public void testEndMismatchedModelLogsErrorAndKeepsStack() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new StubContext(), null);

        // begin implicit model (pushes it onto both the action's internal stack and the context stack)
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.Mismatch");
        action.begin(ctx, "mismatchTag", attrs);

        // push a *different* model onto the context stack to cause a mismatch
        Model other = new Model();
        other.setTag("different");
        ctx.pushModel(other);

        // invoke end – should detect the mismatch
        action.end(ctx, "mismatchTag");

        // verify that an error containing the word "does not match" was recorded
        List<String> errors = action.getErrors();
        assertThat(errors, hasItem(containsString("does not match")));

        // the internal stack should still contain the original implicit model
        // (peek would succeed without throwing)
        // we verify by calling body again – it must not throw
        action.body(ctx, "additional text");
        ImplicitModel model = (ImplicitModel) ctx.peekModel();
        assertEquals("additional text", model.getBodyText());

        // No warning about missing parent should have been emitted
        assertTrue(action.getWarnings().isEmpty());
    }

    /** EDGE CASE – calling body() before begin() should raise EmptyStackException */
    @Test(expected = EmptyStackException.class)
    public void testBodyBeforeBeginThrows() {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new StubContext(), null);
        // No begin() call – stack is empty
        action.body(ctx, "should fail");
    }

    /** EDGE CASE – calling end() before begin() should raise EmptyStackException */
    @Test(expected = EmptyStackException.class)
    public void testEndBeforeBeginThrows() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new StubContext(), null);
        // No begin() call – internal stack empty
        action.end(ctx, "noBegin");
    }
}
