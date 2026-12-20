package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 tests for {@link BaseModelAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public methods: {@code begin}, {@code body}, {@code end}</li>
 *   <li>Protected helpers: {@code validPreconditions}</li>
 *   <li>Edge‑cases such as pre‑condition failure, missing current model, parent handling,
 *       and stack‑mismatch warnings.</li>
 * </ul>
 *
 * No external mocking of Logback’s own classes is performed – a tiny concrete
 * subclass of {@link BaseModelAction} is used to provide the abstract
 * {@code buildCurrentModel} implementation and to capture warning messages.
 */
public class BaseModelActionTest {

    /** a very small concrete implementation of the abstract class */
    private static class TestAction extends BaseModelAction {
        private final List<String> warnings = new ArrayList<>();
        private boolean forcePreconditionFailure = false;
        private boolean forceParentPresence = false;

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                          String name, Attributes attributes) {
            // Model has a public no‑arg constructor in the library
            return new Model();
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name, Attributes attributes) {
            return !forcePreconditionFailure;
        }

        /** expose captured warnings for assertions */
        List<String> getWarnings() {
            return warnings;
        }

        /** allow the test to simulate a pre‑condition failure */
        void setForcePreconditionFailure(boolean flag) {
            this.forcePreconditionFailure = flag;
        }

        /** allow the test to simulate a parent already on the stack */
        void setForceParentPresence(boolean flag) {
            this.forceParentPresence = flag;
        }

        @Override
        protected void addWarn(String msg) {
            warnings.add(msg);
        }
    }

    private TestAction action;
    private SaxEventInterpretationContext ctx;
    private Attributes attributes; // mock – simple stub is enough

    @Before
    public void setUp() {
        action = new TestAction();
        // The constructor of SaxEventInterpretationContext tolerates null arguments for the purpose of these tests
        ctx = new SaxEventInterpretationContext(null, null);
        attributes = Mockito.mock(Attributes.class);
    }

    /** --------------------------------------------------------------------
     *  1.  Basic successful execution of {@code begin}
     * --------------------------------------------------------------------*/
    @Test
    public void beginCreatesAndPushesCurrentModel() throws Exception {
        String tagName = "myTag";

        // pre‑condition is true by default
        action.begin(ctx, tagName, attributes);

        // after begin the model stack must contain exactly one model
        assertFalse(ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertThat(top.getTag(), is(tagName));

        // line number is taken from Action.getLineNumber – with a null context it is 0
        assertThat(top.getLineNumber(), is(0));

        // parentModel should be null because the stack was empty before begin
        assertNull(getField(action, "parentModel"));
        // currentModel should be the same instance that is on the stack
        assertSame(top, getField(action, "currentModel"));
    }

    /** --------------------------------------------------------------------
     *  2.  {@code begin} when pre‑conditions fail – should set error flag and do nothing
     * --------------------------------------------------------------------*/
    @Test
    public void beginWhenPreconditionsFailSetsInErrorAndLeavesStackUntouched() throws Exception {
        action.setForcePreconditionFailure(true);
        action.begin(ctx, "anyTag", attributes);

        // error flag must be true
        assertTrue((boolean) getField(action, "inError"));
        // stack must stay empty
        assertTrue(ctx.isModelStackEmpty());
        // currentModel should stay null
        assertNull(getField(action, "currentModel"));
    }

    /** --------------------------------------------------------------------
     *  3.  {@code body} appends text to the current model
     * --------------------------------------------------------------------*/
    @Test
    public void bodyAppendsTextToCurrentModel() throws Exception {
        action.begin(ctx, "test", attributes);
        String body = "some text";
        action.body(ctx, body);

        Model model = ctx.peekModel();
        assertThat(model.getBodyText(), containsString(body));
    }

    /** --------------------------------------------------------------------
     *  4.  {@code body} throws ActionException when no current model exists
     * --------------------------------------------------------------------*/
    @Test(expected = ActionException.class)
    public void bodyThrowsWhenCurrentModelIsNull() throws Exception {
        // directly invoke body without calling begin
        action.body(ctx, "any");
    }

    /** --------------------------------------------------------------------
     *  5.  {@code end} with no parent – model stays on the stack
     * --------------------------------------------------------------------*/
    @Test
    public void endWithoutParentLeavesModelOnStack() throws Exception {
        action.begin(ctx, "solo", attributes);
        action.end(ctx, "solo");

        // because parentModel == null, the model is NOT popped
        assertFalse(ctx.isModelStackEmpty());
        assertSame(action.currentModel, ctx.peekModel());
    }

    /** --------------------------------------------------------------------
     *  6.  {@code end} with a parent – parent receives sub‑model and current is popped
     * --------------------------------------------------------------------*/
    @Test
    public void endWithParentAddsSubModelAndPopsCurrent() throws Exception {
        // push a parent model manually
        Model parent = new Model();
        parent.setTag("parent");
        ctx.pushModel(parent);

        // now begin – this will see a non‑empty stack and set parentModel
        action.begin(ctx, "child", attributes);
        Model child = action.currentModel;
        assertNotNull(child);
        assertSame(parent, getField(action, "parentModel"));

        // end should add child to parent and pop child
        action.end(ctx, "child");

        // stack top must be the parent again
        assertSame(parent, ctx.peekModel());
        // parent must contain the child as a sub‑model
        assertThat(parent.getSubModels(), hasItem(child));
    }

    /** --------------------------------------------------------------------
     *  7.  {@code end} when inError flag is true – nothing should happen
     * --------------------------------------------------------------------*/
    @Test
    public void endWhenInErrorDoesNothing() throws Exception {
        action.setForcePreconditionFailure(true); // this will set inError = true
        action.begin(ctx, "ignored", attributes);
        // stack must stay empty
        assertTrue(ctx.isModelStackEmpty());

        // calling end must leave the stack untouched
        action.end(ctx, "ignored");
        assertTrue(ctx.isModelStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  8.  {@code end} with a mismatching top‑of‑stack model generates warnings
     * --------------------------------------------------------------------*/
    @Test
    public void endWithMismatchingModelGeneratesWarnings() throws Exception {
        // push a different model so that the top of the stack is NOT the currentModel
        Model other = new Model();
        other.setTag("other");
        ctx.pushModel(other);

        // now begin – this will push its own model on top of the stack
        action.begin(ctx, "expected", attributes);
        Model current = action.currentModel;

        // replace the top of the stack with a third model to force mismatch
        ctx.popModel(); // remove the model that begin just pushed
        Model mismatching = new Model();
        mismatching.setTag("mismatch");
        ctx.pushModel(mismatching);

        // invoke end – should detect mismatch and record warnings
        action.end(ctx, "expected");

        List<String> warnings = action.getWarnings();
        assertThat(warnings, hasSize(greaterThanOrEqualTo(1)));
        assertThat(warnings.get(0), containsString("The object " + mismatching));
        assertThat(warnings.get(0), containsString(current.idString()));
    }

    /** --------------------------------------------------------------------
     *  Helper to read private fields via reflection (used only inside the test)
     * --------------------------------------------------------------------*/
    private static Object getField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
