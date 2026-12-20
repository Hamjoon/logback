package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.Stack;

import static org.junit.Assert.*;

public class BaseModelActionTest {

    /*** -----------------------------------------------------------------
     *  Helper concrete class – the only abstract member of BaseModelAction
     *  is buildCurrentModel().  We also expose the protected fields so the
     *  tests can assert on them.
     *  ----------------------------------------------------------------- */
    private static class TestAction extends BaseModelAction {
        private final boolean preconditionResult;

        TestAction() {
            this(true);
        }

        TestAction(boolean preconditionResult) {
            this.preconditionResult = preconditionResult;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ic, String name,
                                          org.xml.sax.Attributes attributes) {
            // a plain Model instance is sufficient for the tests
            return new Model();
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              org.xml.sax.Attributes attributes) {
            return preconditionResult;
        }

        // expose protected fields for assertions
        Model getParentModel() {
            return this.parentModel;
        }

        Model getCurrentModel() {
            return this.currentModel;
        }

        boolean isInError() {
            return this.inError;
        }
    }

    /*** -----------------------------------------------------------------
     *  Common objects used by many tests
     *  ----------------------------------------------------------------- */
    private Context context;
    private SaxEventInterpreter dummyInterpreter;
    private SaxEventInterpretationContext ic;

    @Before
    public void setUp() {
        // The real Context implementation is not needed for the logic we test.
        this.context = new ContextBase();
        // SaxEventInterpreter is an abstract class in the real library; a
        // minimal concrete subclass suffices.
        this.dummyInterpreter = new SaxEventInterpreter() {
            // No behaviour required for the tests
        };
        this.ic = new SaxEventInterpretationContext(context, dummyInterpreter);
    }

    /*** -----------------------------------------------------------------
     *  1.  Public methods extracted from BaseModelAction
     *
     *  public void begin(SaxEventInterpretationContext, String, Attributes)
     *          throws ActionException
     *
     *  public void body(SaxEventInterpretationContext, String) throws ActionException
     *
     *  public void end(SaxEventInterpretationContext, String) throws ActionException
     *
     *  protected boolean validPreconditions(SaxEventInterpretationContext,
     *                                        String,
     *                                        Attributes)
     *
     *  abstract protected Model buildCurrentModel(SaxEventInterpretationContext,
     *                                             String,
     *                                             Attributes)
     *  ----------------------------------------------------------------- */

    /*** -----------------------------------------------------------------
     *  2.  Basic happy‑path test for begin()
     *  ----------------------------------------------------------------- */
    @Test
    public void beginSetsCurrentModelAndPushesItOnStack() throws Exception {
        TestAction action = new TestAction(); // preconditions true
        AttributesImpl attrs = new AttributesImpl();

        // Ensure the model stack is empty before we start
        assertTrue(ic.isModelStackEmpty());

        action.begin(ic, "testTag", attrs);

        // after begin, inError must be false
        assertFalse(action.isInError());

        // currentModel must have been created and stored
        Model current = action.getCurrentModel();
        assertNotNull(current);
        assertEquals("testTag", current.getTag());

        // line number is taken from Action.getLineNumber – default is 0
        assertEquals(Action.getLineNumber(ic), current.getLineNumber());

        // The model must be on top of the stack
        assertFalse(ic.isModelStackEmpty());
        assertSame(current, ic.peekModel());

        // No parent model because stack was empty before begin
        assertNull(action.getParentModel());
    }

    /*** -----------------------------------------------------------------
     *  3.  Edge case – preconditions return false
     *  ----------------------------------------------------------------- */
    @Test
    public void beginWhenPreconditionsFailSetsInErrorAndDoesNothingElse() throws Exception {
        TestAction action = new TestAction(false); // forces validPreconditions = false
        AttributesImpl attrs = new AttributesImpl();

        // push a dummy model onto the stack to prove that begin does NOT push another one
        Model dummy = new Model();
        ic.pushModel(dummy);
        int stackSizeBefore = ic.getCopyOfModelStack().size();

        action.begin(ic, "anyTag", attrs);

        // inError flag must be true and currentModel must stay null
        assertTrue(action.isInError());
        assertNull(action.getCurrentModel());

        // stack must be unchanged
        assertEquals(stackSizeBefore, ic.getCopyOfModelStack().size());
        assertSame(dummy, ic.peekModel());
    }

    /*** -----------------------------------------------------------------
     *  4.  body() adds text when currentModel is present
     *  ----------------------------------------------------------------- */
    @Test
    public void bodyAddsTextToCurrentModel() throws Exception {
        TestAction action = new TestAction();
        AttributesImpl attrs = new AttributesImpl();

        action.begin(ic, "tag", attrs);
        Model current = action.getCurrentModel();
        assertNotNull(current);

        String body = "some textual content";
        action.body(ic, body);

        assertEquals(body, current.getBodyText());
    }

    /*** -----------------------------------------------------------------
     *  5.  body() throws ActionException when currentModel is null
     *  ----------------------------------------------------------------- */
    @Test(expected = ActionException.class)
    public void bodyThrowsWhenCurrentModelIsNull() throws Exception {
        TestAction action = new TestAction();
        // deliberately *not* calling begin() – currentModel stays null
        action.body(ic, "any text");
    }

    /*** -----------------------------------------------------------------
     *  6.  end() with no parent – the model stays on the stack
     *  ----------------------------------------------------------------- */
    @Test
    public void endWithoutParentLeavesModelOnStack() throws Exception {
        TestAction action = new TestAction();
        AttributesImpl attrs = new AttributesImpl();

        action.begin(ic, "solo", attrs);
        Model current = action.getCurrentModel();

        // there is no parent model because the stack was empty before begin()
        assertNull(action.getParentModel());

        action.end(ic, "solo");

        // stack still contains the current model (no pop)
        assertFalse(ic.isModelStackEmpty());
        assertSame(current, ic.peekModel());
    }

    /*** -----------------------------------------------------------------
     *  7.  end() with a parent – child is attached and stack is popped
     *  ----------------------------------------------------------------- */
    @Test
    public void endWithParentAddsSubModelAndPopsCurrent() throws Exception {
        // Prepare a parent model already on the stack
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);
        int stackSizeBeforeBegin = ic.getCopyOfModelStack().size();

        TestAction action = new TestAction();
        AttributesImpl attrs = new AttributesImpl();

        action.begin(ic, "child", attrs);
        Model child = action.getCurrentModel();

        // parentModel should be detected
        assertSame(parent, action.getParentModel());

        // invoke end()
        action.end(ic, "child");

        // after end, the child must have been added to the parent
        assertTrue(parent.getSubModels().contains(child));

        // the stack must have been popped – size back to original
        assertEquals(stackSizeBeforeBegin, ic.getCopyOfModelStack().size());
        assertSame(parent, ic.peekModel());
    }

    /*** -----------------------------------------------------------------
     *  8.  end() when inError flag is true – method returns early
     *  ----------------------------------------------------------------- */
    @Test
    public void endDoesNothingWhenInErrorIsTrue() throws Exception {
        TestAction action = new TestAction(false); // preconditions false → inError true
        AttributesImpl attrs = new AttributesImpl();

        // begin will set inError = true and will NOT push a model
        action.begin(ic, "tag", attrs);
        assertTrue(action.isInError());

        // capture stack size before calling end()
        int sizeBefore = ic.getCopyOfModelStack().size();

        // calling end should not modify the stack or parent relationships
        action.end(ic, "tag");
        assertEquals(sizeBefore, ic.getCopyOfModelStack().size());
    }

    /*** -----------------------------------------------------------------
     *  9.  Edge case – mismatch between peeked model and currentModel
     *      (the code logs a warning but continues).  We verify that the
     *      method still attaches the child to the parent when a parent
     *      exists.
     *  ----------------------------------------------------------------- */
    @Test
    public void endLogsWarningWhenPeekedModelDiffersButStillProcessesParent() throws Exception {
        // parent on stack
        Model parent = new Model();
        ic.pushModel(parent);

        TestAction action = new TestAction();
        AttributesImpl attrs = new AttributesImpl();

        action.begin(ic, "child", attrs);
        Model child = action.getCurrentModel();

        // manually replace the top of the stack with a different model to force mismatch
        Model fakeTop = new Model();
        ic.popModel();          // remove child
        ic.pushModel(fakeTop);  // push a different model

        // now end() will see a different model at the top
        action.end(ic, "child");

        // despite the mismatch, the parent should still contain the child
        assertTrue(parent.getSubModels().contains(child));

        // the stack should now have the fakeTop (because child was never on top)
        assertSame(fakeTop, ic.peekModel());
    }

    /*** -----------------------------------------------------------------
     *  Helper class – a minimal Context implementation required by the
     *  constructors used in the tests.
     *  ----------------------------------------------------------------- */
    private static class ContextBase extends Context {
        // All abstract methods have default no‑op implementations in the real
        // Context class; for the purpose of these unit tests the empty subclass
        // is sufficient.
    }
}
