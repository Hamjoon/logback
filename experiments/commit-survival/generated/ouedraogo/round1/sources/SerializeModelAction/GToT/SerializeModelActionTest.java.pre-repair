package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelActionTest {

    /**
     * Helper subclass that makes the protected {@code buildCurrentModel}
     * method publicly accessible for unit testing.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                            String name,
                                            AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Verify that {@code buildCurrentModel} creates a {@link SerializeModelModel}
     * and correctly copies the value of the {@code FILE_ATTRIBUTE} attribute.
     */
    @Test
    public void testBuildCurrentModelWithFileAttribute() {
        // given
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "myFile.xml");

        // when
        Model model = action.invokeBuildCurrentModel(null, "serialize", attrs);

        // then
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of SerializeModelModel",
                model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertEquals("File attribute should be copied correctly",
                "myFile.xml", smm.getFile());
    }

    /**
     * When the {@code FILE_ATTRIBUTE} is missing the resulting model should
     * have a {@code null} file value (the default of {@link SerializeModelModel}).
     */
    @Test
    public void testBuildCurrentModelWithoutFileAttribute() {
        // given
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = new AttributesImpl(); // empty – no attributes

        // when
        Model model = action.invokeBuildCurrentModel(null, "serialize", attrs);

        // then
        assertNotNull(model);
        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertNull("File should be null when the attribute is absent", smm.getFile());
    }

    /**
     * An empty string as the file attribute is a valid value and should be
     * retained unchanged.
     */
    @Test
    public void testBuildCurrentModelWithEmptyFileAttribute() {
        // given
        TestableSerializeModelAction action = new TestableSerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "");

        // when
        Model model = action.invokeBuildCurrentModel(null, "serialize", attrs);

        // then
        assertNotNull(model);
        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertEquals("Empty file attribute should be stored as empty string",
                "", smm.getFile());
    }

    /**
     * Passing {@code null} for the {@link AttributesImpl} argument should cause a
     * {@link NullPointerException}. The method contract does not guard against a
     * null attribute set, therefore this behaviour is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelWithNullAttributes() {
        // given
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        // when
        action.invokeBuildCurrentModel(null, "serialize", null);

        // then – expect NPE
    }

    /**
     * The public API of {@link SerializeModelAction} inherits {@code begin},
     * {@code body} and {@code end} from {@link BaseModelAction}. While the
     * implementation of these methods belongs to the superclass, we can still
     * verify that invoking {@code begin} does not throw and that it pushes a
     * model onto the {@link SaxEventInterpretationContext} stack.
     *
     * This test uses a minimal {@link SaxEventInterpretationContext} constructed
     * with {@code null} for both the {@link Context} and the
     * {@link SaxEventInterpreter}. The concrete Logback implementation tolerates
     * these nulls for the purpose of this unit test because the {@code begin}
     * method only interacts with the model stack.
     */
    @Test
    public void testBeginPushesModelOntoContextStack() throws ActionException {
        // given
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "config.xml");

        // pre‑condition
        assertTrue("Model stack must be empty before begin()", ctx.isModelStackEmpty());

        // when
        action.begin(ctx, "serialize", attrs);

        // then
        assertFalse("Model stack should contain a model after begin()", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertNotNull("Top model must not be null", top);
        assertTrue("Top model should be a SerializeModelModel", top instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) top;
        assertEquals("File attribute should be set on the pushed model", "config.xml", smm.getFile());

        // clean‑up: pop the model to leave the context unchanged for other tests
        ctx.popModel();
        assertTrue("Model stack should be empty after pop", ctx.isModelStackEmpty());
    }

    /**
     * Verify that calling {@code body} on {@link SerializeModelAction} does not
     * change the model stack and does not throw. The default implementation in
     * {@link BaseModelAction} simply returns; we assert that behaviour.
     */
    @Test
    public void testBodyDoesNothing() throws ActionException {
        // given
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        // push a dummy model so that the context is not empty
        ctx.pushModel(new SerializeModelModel());

        // when
        action.body(ctx, "some body text");

        // then
        // the stack should still contain exactly one model
        assertFalse("Model stack must not be empty after body()", ctx.isModelStackEmpty());
        assertEquals("Stack size should remain 1 after body()", 1, ctx.getCopyOfModelStack().size());
    }

    /**
     * Verify that {@code end} correctly pops the model that was pushed by
     * {@code begin}. After {@code end} the stack must be empty again.
     */
    @Test
    public void testEndPopsModel() throws ActionException {
        // given
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "file.xml");

        // push a model via begin()
        action.begin(ctx, "serialize", attrs);
        assertFalse("Stack must contain a model before end()", ctx.isModelStackEmpty());

        // when
        action.end(ctx, "serialize");

        // then
        assertTrue("Stack must be empty after end()", ctx.isModelStackEmpty());
    }
}
