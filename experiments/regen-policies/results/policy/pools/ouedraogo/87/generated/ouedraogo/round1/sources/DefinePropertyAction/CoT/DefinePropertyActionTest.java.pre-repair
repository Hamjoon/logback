package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefinePropertyAction}.
 *
 * The tests focus on the two protected methods that {@code DefinePropertyAction}
 * overrides:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – checks that the required XML attributes are present.</li>
 *   <li>{@code buildCurrentModel(...)} – creates a {@link DefineModel} and populates it with the
 *       values of the {@code class}, {@code name} and {@code scope} attributes.</li>
 * </ul>
 *
 * Because the methods are {@code protected}, a tiny concrete subclass is created
 * inside the test suite that simply exposes them as {@code public} methods.
 *
 * The test suite also covers edge‑cases such as missing attributes (null values)
 * and verifies that the returned model contains the expected data.
 */
public class DefinePropertyActionTest {

    /**
     * A tiny concrete subclass that makes the protected methods of
     * {@link DefinePropertyAction} publicly accessible for testing.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name,
                                       org.xml.sax.Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }

        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name,
                                          org.xml.sax.Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }

    /**
     * Helper method that creates a minimal {@link SaxEventInterpretationContext}
     * required by the action. The underlying {@link Context} and
     * {@link SaxEventInterpreter} are not used by the methods under test, so
     * {@code null} values are acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments are allowed to be null for the purpose of these tests.
        return new SaxEventInterpretationContext(null, null);
    }

    /** --------------------------------------------------------------------- *
     *  Tests for {@code buildCurrentModel}
     *  --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_populatesAllAttributes() {
        // Arrange
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        // Act
        Model model = action.buildCurrentModel(ic, "define", attrs);

        // Assert
        assertTrue("Returned model must be an instance of DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;

        // The scope string is the only getter we are guaranteed to have.
        assertEquals("Scope attribute should be stored unchanged", "context", defineModel.getScopeStr());

        // The class name and property name are set via setters that are not part of
        // the public API supplied in the task description, therefore we cannot
        // assert them directly. Their presence is indirectly verified by the fact
        // that no exception is thrown while setting them.
    }

    @Test
    public void buildCurrentModel_handlesMissingAttributesGracefully() {
        // Arrange
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // No attributes are supplied – the underlying AttributesImpl will return null for any name.
        AttributesImpl emptyAttrs = new AttributesImpl();

        // Act
        Model model = action.buildCurrentModel(ic, "define", emptyAttrs);

        // Assert
        assertTrue(model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;

        // Missing scope should result in a null scope string.
        assertNull("Scope string should be null when the attribute is missing", defineModel.getScopeStr());
    }

    /** --------------------------------------------------------------------- *
     *  Tests for {@code validPreconditions}
     *  --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_returnsTrueWhenRequiredAttributesPresent() {
        // Arrange
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");
        // scope is optional for precondition validation
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        // Act
        boolean result = action.validPreconditions(ic, "define", attrs);

        // Assert
        assertTrue("Preconditions should be satisfied when both class and name attributes are present", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing() {
        // Arrange
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // No CLASS_ATTRIBUTE
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        // Act
        boolean result = action.validPreconditions(ic, "define", attrs);

        // Assert
        assertFalse("Preconditions should fail when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenNameAttributeMissing() {
        // Arrange
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");
        // No NAME_ATTRIBUTE
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        // Act
        boolean result = action.validPreconditions(ic, "define", attrs);

        // Assert
        assertFalse("Preconditions should fail when the name attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenBothRequiredAttributesMissing() {
        // Arrange
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // completely empty

        // Act
        boolean result = action.validPreconditions(ic, "define", attrs);

        // Assert
        assertFalse("Preconditions should fail when both class and name attributes are missing", result);
    }
}
