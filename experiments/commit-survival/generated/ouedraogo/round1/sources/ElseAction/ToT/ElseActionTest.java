package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElseAction}.
 *
 * <p>Only the public API that is visible in the supplied source files is used.
 * No mocking frameworks or custom subclassing of library abstract classes are
 * employed – the tests instantiate real objects provided by the library.</p>
 */
public class ElseActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ElseAction}
     * visible for direct testing.
     */
    private static class TestableElseAction extends ElseAction {
        /** expose {@code validPreconditions} */
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name,
                                          org.xml.sax.Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        /** expose {@code buildCurrentModel} */
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name,
                                       org.xml.sax.Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * only requires a {@link ch.qos.logback.core.Context} and a
     * {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.  Both are
     * optional for the functionality exercised in this test suite, therefore
     * {@code null} is supplied.
     *
     * @return an empty interpretation context
     */
    private SaxEventInterpretationContext createEmptyContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code true} when the
     * element has **no** attributes (the only allowed case for {@code else}).
     */
    @Test
    public void testValidPreconditions_WithNoAttributes_ShouldBeTrue() throws Exception {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ic = createEmptyContext();

        // an Attributes instance with zero length
        AttributesImpl attrs = new AttributesImpl();

        boolean result = action.validPreconditions(ic, "else", attrs);
        assertTrue("validPreconditions should be true for zero attributes", result);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code false} when any
     * attribute is present.  The {@link PreconditionValidator} is configured to
     * accept zero attributes only; any extra attribute makes the validation
     * fail.
     */
    @Test
    public void testValidPreconditions_WithExtraAttributes_ShouldBeFalse() throws Exception {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ic = createEmptyContext();

        // create an Attributes instance containing a single dummy attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ic, "else", attrs);
        assertFalse("validPreconditions should be false when attributes are present", result);
    }

    /**
     * Ensure that {@code buildCurrentModel} creates a fresh {@link ElseModel}
     * instance.  The method must never return {@code null} and the concrete
     * type must be {@code ElseModel}.
     */
    @Test
    public void testBuildCurrentModel_ReturnsElseModelInstance() throws Exception {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ic = createEmptyContext();

        // attributes are irrelevant for the model creation – we pass an empty set
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ic, "else", attrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of ElseModel",
                model instanceof ElseModel);
    }

    /**
     * Integration style test that exercises the public {@code begin} method.
     * When pre‑conditions are satisfied the method should push an {@link ElseModel}
     * onto the interpretation context's model stack.
     *
     * <p>This test does **not** rely on any internal knowledge of {@code begin};
     * it simply checks the observable side‑effect on the context.</p>
     */
    @Test
    public void testBegin_PushesElseModelWhenPreconditionsValid() throws Exception {
        ElseAction action = new ElseAction();               // use the real class
        SaxEventInterpretationContext ic = createEmptyContext();

        // empty attribute list -> preconditions are valid
        AttributesImpl attrs = new AttributesImpl();

        // invoke the public API
        action.begin(ic, "else", attrs);

        // after a successful begin, the top of the model stack must be an ElseModel
        Model top = ic.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("The model on the stack must be an ElseModel", top instanceof ElseModel);
    }

    /**
     * Integration style test that verifies that {@code begin} does **not**
     * push a model when pre‑conditions are violated (i.e. when attributes are
     * present).  The method is expected to abort early and leave the model
     * stack untouched.
     */
    @Test
    public void testBegin_DoesNotPushWhenPreconditionsInvalid() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ic = createEmptyContext();

        // attribute list with one entry -> preconditions are invalid
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        // invoke begin – according to the implementation it will simply return
        // without throwing; the model stack must stay empty.
        action.begin(ic, "else", attrs);

        assertTrue("Model stack must remain empty when preconditions are invalid",
                ic.isModelStackEmpty());
    }
}
