package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link SiftAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>pre‑condition validation with zero and non‑zero attributes</li>
 *   <li>model creation – the returned model must be a {@link SiftModel}</li>
 *   <li>the {@code begin} lifecycle method – it should push a model onto the
 *       {@link SaxEventInterpretationContext} only when pre‑conditions are met</li>
 *   <li>the {@code body} and {@code end} methods – they are no‑ops in the
 *       current implementation but must not throw</li>
 * </ul>
 *
 * All objects are created through their public constructors; only
 * {@link Context} and {@link SaxEventInterpreter} are mocked because they are
 * external collaborators that do not affect the logic under test.
 */
public class SiftActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * using mocked {@link Context} and {@link SaxEventInterpreter}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @Test
    public void validPreconditions_returnsTrueWhenNoAttributes() throws Exception {
        SiftAction action = new SiftAction();
        Attributes emptyAttrs = new AttributesImpl(); // zero attributes
        SaxEventInterpretationContext ic = createInterpretationContext();

        // protected method – invoke via reflection
        java.lang.reflect.Method m = SiftAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(action, ic, "sift", emptyAttrs);

        assertTrue("Pre‑conditions should be valid when no attributes are supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenAttributesPresent() throws Exception {
        SiftAction action = new SiftAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "someValue"); // one attribute
        SaxEventInterpretationContext ic = createInterpretationContext();

        java.lang.reflect.Method m = SiftAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(action, ic, "sift", attrs);

        assertFalse("Pre‑conditions should be invalid when attributes are supplied", result);
    }

    @Test
    public void buildCurrentModel_returnsSiftModelInstance() throws Exception {
        SiftAction action = new SiftAction();
        Attributes emptyAttrs = new AttributesImpl();
        SaxEventInterpretationContext ic = createInterpretationContext();

        java.lang.reflect.Method m = SiftAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        Model model = (Model) m.invoke(action, ic, "sift", emptyAttrs);

        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of SiftModel", model, instanceOf(SiftModel.class));
    }

    @Test
    public void begin_pushesModelWhenPreconditionsAreMet() throws Exception {
        SiftAction action = new SiftAction();
        Attributes emptyAttrs = new AttributesImpl(); // zero attributes -> valid
        SaxEventInterpretationContext ic = createInterpretationContext();

        // invoke the public begin method
        action.begin(ic, "sift", emptyAttrs);

        // After a successful begin, the context must contain a model on its stack
        assertFalse("Model stack should not be empty after a valid begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertNotNull("Top model should not be null", top);
        assertThat("Top model should be a SiftModel", top, instanceOf(SiftModel.class));
    }

    @Test
    public void begin_doesNotPushModelWhenPreconditionsFail() throws Exception {
        SiftAction action = new SiftAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar"); // makes pre‑conditions invalid
        SaxEventInterpretationContext ic = createInterpretationContext();

        // invoke begin – it should silently ignore the invalid element
        action.begin(ic, "sift", attrs);

        assertTrue("Model stack should remain empty when pre‑conditions are invalid", ic.isModelStackEmpty());
    }

    @Test
    public void body_doesNotThrowAnyException() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // body is a no‑op; just verify that it does not throw
        action.body(ic, "some body text");
    }

    @Test
    public void end_doesNotThrowAnyException() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // end is a no‑op; just verify that it does not throw
        action.end(ic, "sift");
    }
}
