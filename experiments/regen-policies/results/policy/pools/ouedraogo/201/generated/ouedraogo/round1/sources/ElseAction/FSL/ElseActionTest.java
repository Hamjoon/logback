package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ElseAction}.
 *
 * <p>
 * The class under test has two protected methods:
 * <ul>
 *   <li>{@code validPreconditions}</li>
 *   <li>{@code buildCurrentModel}</li>
 * </ul>
 * To exercise them we create a small concrete subclass that exposes these
 * methods as {@code public}.  The tests verify that:
 * <ol>
 *   <li>pre‑condition validation succeeds when no attributes are supplied</li>
 *   <li>pre‑condition validation fails when any attribute is present</li>
 *   <li>the model built by {@code buildCurrentModel} is an {@link ElseModel}
 *       instance and is not {@code null}</li>
 *   <li>the method behaves correctly when the element name is {@code null}
 *       (the validator only checks attribute count, not the element name)</li>
 * </ol>
 * </p>
 *
 * <p>
 * No mocking frameworks are used; all objects are created via their public
 * constructors.  The {@link SaxEventInterpretationContext} constructor requires a
 * {@link ch.qos.logback.core.Context} and a {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.
 * For the purpose of these tests we can safely pass {@code null} for both
 * arguments because the {@code ElseAction} implementation does not dereference
 * them during the execution of the methods under test.
 * </p>
 */
public class ElseActionTest {

    /**
     * A thin concrete subclass that makes the protected methods of {@link ElseAction}
     * publicly accessible for testing.
     */
    private static final class TestableElseAction extends ElseAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * Passing {@code null} for both arguments is acceptable for the
     * {@code ElseAction} methods because they never touch the context.
     */
    private static SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_acceptsZeroAttributes() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Empty attribute set
        Attributes emptyAttrs = new AttributesImpl();

        boolean result = action.validPreconditions(ctx, "else", emptyAttrs);
        assertTrue("Preconditions should be valid when no attributes are supplied", result);
    }

    @Test
    public void validPreconditions_rejectsWhenAttributesPresent() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create an attribute list containing a single attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        boolean result = action.validPreconditions(ctx, "else", attrs);
        assertFalse("Preconditions should be invalid when any attribute is supplied", result);
    }

    @Test
    public void validPreconditions_isInsensitiveToElementName() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Empty attributes but a null element name – should still be valid
        Attributes emptyAttrs = new AttributesImpl();

        boolean result = action.validPreconditions(ctx, null, emptyAttrs);
        assertTrue("Preconditions should be valid with null element name when attributes are empty", result);
    }

    @Test
    public void buildCurrentModel_returnsElseModelInstance() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Attributes are irrelevant for the model creation; we can pass an empty set
        Attributes emptyAttrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ctx, "else", emptyAttrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model must be an instance of ElseModel", model instanceof ElseModel);
    }

    @Test
    public void buildCurrentModel_isIndependentOfInputParameters() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Provide a non‑empty attribute list and a non‑null name – they should be ignored
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        Model model = action.buildCurrentModel(ctx, "someName", attrs);
        assertNotNull("Model must not be null even when attributes are present", model);
        assertEquals("Returned model class should be ElseModel", ElseModel.class, model.getClass());
    }
}
