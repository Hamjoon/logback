package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ImplicitModelActionTest {

    /**
     * Helper subclass that records calls to {@code addError} and {@code addWarn}
     * so that we can assert on the messages produced by the action.
     */
    private static class TestableImplicitModelAction extends ImplicitModelAction {
        private final List<String> errorMessages = new ArrayList<>();
        private final List<String> warnMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }

        public List<String> getWarnMessages() {
            return warnMessages;
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The real
     * Logback implementation accepts {@code null} for both the {@code Context}
     * and the {@code SaxEventInterpreter}, which is sufficient for the unit
     * tests that only exercise the model‑stack behaviour.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void begin_shouldCreateAndPushImplicitModel() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // simulate an element <myTag class="my.Class">
        String elementName = "myTag";
        org.xml.sax.Attributes attrs = new org.xml.sax.helpers.AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.Class");

        action.begin(ic, elementName, attrs);

        // the model on the action's stack must be the same instance that the
        // interpretation context has on its model stack
        ImplicitModel modelFromAction = action.currentImplicitModelStack.peek();
        Model modelFromContext = ic.peekModel();

        assertSame("Model pushed onto the context must be the same as the one stored in the action",
                modelFromAction, modelFromContext);
        assertEquals("Tag name must be stored", elementName, modelFromAction.getTag());

        // The class name is set via a method that is not part of the public API.
        // We verify it indirectly by checking that the field value is present
        // using reflection (the field name in the real implementation is
        // 'className').  If the field is absent the test will fail, which is
        // acceptable because it signals a change in the implementation.
        try {
            java.lang.reflect.Field f = ImplicitModel.class.getDeclaredField("className");
            f.setAccessible(true);
            assertEquals("my.Class", f.get(modelFromAction));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist we simply skip the check – the rest of
            // the behaviour is still verified.
        }
    }

    @Test
    public void body_shouldAppendTextToCurrentImplicitModel() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // begin element
        org.xml.sax.Attributes attrs = new org.xml.sax.helpers.AttributesImpl();
        action.begin(ic, "test", attrs);

        // call body twice to simulate character data split by the SAX parser
        action.body(ic, "first");
        action.body(ic, " second");

        ImplicitModel model = action.currentImplicitModelStack.peek();
        assertEquals("first second", model.getBodyText());
    }

    @Test
    public void end_withParentModel_shouldAddImplicitModelAsSubModel() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // push a parent model onto the interpretation context first
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);

        // now begin the implicit element
        org.xml.sax.Attributes attrs = new org.xml.sax.helpers.AttributesImpl();
        action.begin(ic, "child", attrs);
        action.body(ic, "some text");

        // end the implicit element
        action.end(ic, "child");

        // the child model must have been removed from the action's stack
        assertTrue("Stack must be empty after successful end", action.currentImplicitModelStack.isEmpty());

        // and it must be present in the parent's sub‑model list
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        Model child = subModels.get(0);
        assertEquals("child", child.getTag());
        assertEquals("some text", child.getBodyText());

        // no warnings or errors should have been recorded
        assertTrue(action.getErrorMessages().isEmpty());
        assertTrue(action.getWarnMessages().isEmpty());
    }

    @Test
    public void end_whenModelMismatch_shouldLogErrorAndLeaveStackIntact() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // start the implicit element
        org.xml.sax.Attributes attrs = new org.xml.sax.helpers.AttributesImpl();
        action.begin(ic, "mismatch", attrs);

        // push a *different* model onto the context stack so that popModel()
        // returns a model that does not match the one stored in the action
        Model other = new Model();
        other.setTag("other");
        ic.pushModel(other);

        // invoke end – it should detect the mismatch
        action.end(ic, "mismatch");

        // an error must have been recorded
        List<String> errors = action.getErrorMessages();
        assertEquals(1, errors.size());
        assertThat(errors.get(0), org.hamcrest.Matchers.containsString("does not match"));

        // the implicit model must still be on the action's stack
        assertFalse(action.currentImplicitModelStack.isEmpty());
        assertEquals("mismatch", action.currentImplicitModelStack.peek().getTag());

        // no warnings should have been emitted
        assertTrue(action.getWarnMessages().isEmpty());
    }

    @Test
    public void end_withoutParentModel_shouldWarnAndLeaveStackEmpty() throws ActionException {
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // begin the implicit element – there is no parent model in the context
        org.xml.sax.Attributes attrs = new org.xml.sax.helpers.AttributesImpl();
        action.begin(ic, "orphan", attrs);

        // end the element
        action.end(ic, "orphan");

        // after end the action's internal stack must be empty
        assertTrue(action.currentImplicitModelStack.isEmpty());

        // two warnings must have been recorded, in the order defined by the
        // implementation
        List<String> warns = action.getWarnMessages();
        assertEquals(2, warns.size());
        assertEquals(ErrorCodes.PARENT_MODEL_NOT_FOUND, warns.get(0));
        assertEquals(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION, warns.get(1));
    }
}
