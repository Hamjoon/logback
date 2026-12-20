package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.xml.sax.Attributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Unit tests for {@link BaseModelAction}.
 */
public class BaseModelActionTest {

    /**
     * Minimal {@link Attributes} implementation – all methods return default values.
     */
    private static class SimpleAttributes implements Attributes {
        public int getLength() { return 0; }
        public String getURI(int index) { return ""; }
        public String getLocalName(int index) { return ""; }
        public String getQName(int index) { return ""; }
        public String getType(int index) { return ""; }
        public String getValue(int index) { return ""; }
        public int getIndex(String uri, String localName) { return -1; }
        public int getIndex(String qName) { return -1; }
        public String getType(String uri, String localName) { return ""; }
        public String getType(String qName) { return ""; }
        public String getValue(String uri, String localName) { return ""; }
        public String getValue(String qName) { return ""; }
    }

    /**
     * Concrete implementation of {@link BaseModelAction} used for most tests.
     */
    private static class TestAction extends BaseModelAction {
        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          Attributes attributes) {
            return new Model();
        }

        // expose protected fields for assertions
        Model getCurrentModel() { return currentModel; }
        Model getParentModel() { return parentModel; }
        boolean isInError() { return inError; }
    }

    /**
     * Variant that forces {@link #validPreconditions} to return {@code false}
     * to test the error‑handling path.
     */
    private static class InvalidPreconditionAction extends BaseModelAction {
        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              Attributes attributes) {
            return false;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          Attributes attributes) {
            // will never be called because pre‑conditions are false
            return new Model();
        }

        Model getCurrentModel() { return currentModel; }
        boolean isInError() { return inError; }
    }

    /**
     * Variant that records warning messages issued by {@link #addWarn(String)}.
     */
    private static class WarnCaptureAction extends TestAction {
        private final List<String> warnings = new ArrayList<>();

        @Override
        protected void addWarn(String msg) {
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    private SaxEventInterpretationContext ctx;

    @Before
    public void setUp() {
        // Both arguments are allowed to be {@code null} for the purpose of these unit tests.
        ctx = new SaxEventInterpretationContext(null, null);
    }

    @After
    public void tearDown() {
        ctx = null;
    }

    @Test
    public void testBeginCreatesAndPushesModelWhenStackIsEmpty() throws Exception {
        TestAction action = new TestAction();
        String tagName = "myTag";

        action.begin(ctx, tagName, new SimpleAttributes());

        // currentModel should be created and stored
        assertNotNull("currentModel must be set", action.getCurrentModel());

        // Tag must be set correctly
        assertEquals(tagName, action.getCurrentModel().getTag());

        // Line number must be the one reported by Action.getLineNumber(...)
        int expectedLine = Action.getLineNumber(ctx);
        assertEquals(expectedLine, action.getCurrentModel().getLineNumber());

        // Stack must contain exactly one element – the current model
        assertFalse("model stack must not be empty", ctx.isModelStackEmpty());
        assertSame("model on stack must be the current model",
                action.getCurrentModel(), ctx.peekModel());

        // No parent because stack was empty before begin
        assertNull("parentModel must be null when stack was empty", action.getParentModel());
    }

    @Test
    public void testBeginDetectsParentModelWhenStackIsNotEmpty() throws Exception {
        // Prepare a parent model already on the stack
        Model parent = new Model();
        ctx.pushModel(parent);

        TestAction action = new TestAction();
        String tagName = "childTag";

        action.begin(ctx, tagName, new SimpleAttributes());

        // parentModel must be the model that was already on the stack
        assertSame("parentModel should be the previously stacked model", parent, action.getParentModel());

        // currentModel must be on top of the stack now
        assertSame("currentModel must be on top of the stack after begin",
                action.getCurrentModel(), ctx.peekModel());

        // Stack size should be 2
        Stack<Model> copy = ctx.getCopyOfModelStack();
        assertEquals(2, copy.size());
    }

    @Test
    public void testBodyAddsTextToCurrentModel() throws Exception {
        TestAction action = new TestAction();
        action.begin(ctx, "elem", new SimpleAttributes());

        String body = "some body text";
        action.body(ctx, body);

        assertEquals("Body text must be stored in the model",
                body, action.getCurrentModel().getBodyText());
    }

    @Test(expected = ActionException.class)
    public void testBodyThrowsWhenCurrentModelIsNull() throws Exception {
        TestAction action = new TestAction(); // begin not called -> currentModel == null
        action.body(ctx, "irrelevant");
    }

    @Test
    public void testEndAddsSubModelToParentWhenParentExists() throws Exception {
        // Push a parent model first
        Model parent = new Model();
        ctx.pushModel(parent);

        TestAction action = new TestAction();
        action.begin(ctx, "child", new SimpleAttributes());

        // At this point stack = [parent, child]
        action.end(ctx, "child");

        // After end, child should be added to parent's sub‑models
        List<Model> subs = parent.getSubModels();
        assertThat("Parent should contain exactly one sub‑model", subs, hasSize(1));
        assertSame("The sub‑model must be the child created by the action",
                action.getCurrentModel(), subs.get(0));

        // Stack must be back to only the parent
        assertEquals("Stack should be restored to original size", 1, ctx.getCopyOfModelStack().size());
        assertSame("Top of stack must be the original parent", parent, ctx.peekModel());
    }

    @Test
    public void testEndDoesNothingWhenInErrorFlagIsSet() throws Exception {
        InvalidPreconditionAction action = new InvalidPreconditionAction();

        // begin will set inError = true and will NOT push a model
        action.begin(ctx, "any", new SimpleAttributes());
        assertTrue("inError must be true after failed pre‑conditions", action.isInError());

        // Capture stack size before calling end
        int sizeBefore = ctx.getCopyOfModelStack().size();

        // end should simply return without altering the stack
        action.end(ctx, "any");

        assertEquals("Stack size must be unchanged after end when inError is true",
                sizeBefore, ctx.getCopyOfModelStack().size());
    }

    @Test
    public void testEndLogsWarningWhenTopOfStackDiffersFromCurrentModel() throws Exception {
        // Prepare a parent model to make the action think it has a parent
        Model parent = new Model();
        ctx.pushModel(parent);

        WarnCaptureAction action = new WarnCaptureAction();
        action.begin(ctx, "child", new SimpleAttributes());

        // Push an extra, unrelated model so that the top of the stack is NOT the current model
        Model unrelated = new Model();
        ctx.pushModel(unrelated);

        // Now invoke end – it should detect the mismatch and call addWarn twice
        action.end(ctx, "child");

        List<String> warnings = action.getWarnings();
        assertThat("Two warnings must be recorded", warnings, hasSize(2));
        assertThat("First warning must contain the unexpected object description",
                warnings.get(0), containsString("The object " + unrelated + "]"));
        assertThat("Second warning must contain the phrase 'wholly unexpected'",
                warnings.get(1), containsString("wholly unexpected"));
    }
}
