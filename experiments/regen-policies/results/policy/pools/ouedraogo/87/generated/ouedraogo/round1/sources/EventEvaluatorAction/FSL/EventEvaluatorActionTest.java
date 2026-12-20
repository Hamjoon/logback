package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link EventEvaluatorAction}.
 *
 * The tests focus on the two protected methods that contain the
 * actual logic of the action:
 *
 * <ul>
 *   <li>{@code buildCurrentModel}</li>
 *   <li>{@code validPreconditions}</li>
 * </ul>
 *
 * Because the methods are {@code protected} we expose them through a
 * small concrete subclass that only adds public wrappers – no
 * overriding of behaviour is performed.
 *
 * The {@code Attributes} argument is supplied by a Mockito mock
 * (it is an interface from the SAX library, not part of the Logback
 * code base, therefore it is permitted to be mocked).
 *
 * No other parts of the Logback infrastructure are required for
 * these tests – the {@code SaxEventInterpretationContext} argument
 * is not used by the code under test, so {@code null} is passed.
 */
public class EventEvaluatorActionTest {

    /** Simple concrete subclass that exposes the protected methods. */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        public Model publicBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        public boolean publicValidPreconditions(SaxEventInterpretationContext ctx,
                                                  String name,
                                                  Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Verify that {@code buildCurrentModel} creates an {@link EventEvaluatorModel}
     * and correctly copies the {@code class} and {@code name} attributes.
     */
    @Test
    public void testBuildCurrentModelCopiesAttributes() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyEvaluator");
        when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myEvaluator");

        // Act
        Model model = action.publicBuildCurrentModel(null, "eventEvaluator", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        // The concrete getters are defined in the real Logback library (NamedComponentModel)
        // – they are safe to call in the test environment.
        assertEquals("Class name must be copied from attribute",
                "com.example.MyEvaluator", eem.getClassName());
        assertEquals("Name must be copied from attribute",
                "myEvaluator", eem.getName());
    }

    /**
     * When the XML does not specify the {@code class} or {@code name}
     * attributes, the model must contain {@code null} values for those
     * properties.
     */
    @Test
    public void testBuildCurrentModelHandlesMissingAttributes() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        Attributes attrs = mock(Attributes.class);
        // No stubbing – getValue will return {@code null}
        // for any attribute key.

        // Act
        Model model = action.publicBuildCurrentModel(null, "eventEvaluator", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        assertNull("Class name should be null when attribute is missing",
                eem.getClassName());
        assertNull("Name should be null when attribute is missing",
                eem.getName());
    }

    /**
     * The {@code validPreconditions} method delegates to {@code PreconditionValidator}.
     * The validator checks the presence of the required {@code name} attribute.
     *
     * <p>We verify both the positive (attribute present) and negative
     * (attribute missing) outcomes.</p>
     */
    @Test
    public void testValidPreconditionsWithNameAttributePresent() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myEvaluator");

        // The SaxEventInterpretationContext is not consulted by the validator
        // for this particular rule, therefore we can safely pass {@code null}.
        // If the real implementation ever dereferences it, the test will
        // surface the NPE, indicating a need for a more realistic context.
        SaxEventInterpretationContext ctx = null;

        // Act
        boolean result = action.publicValidPreconditions(ctx, "eventEvaluator", attrs);

        // Assert
        assertTrue("Preconditions should be valid when 'name' attribute is present", result);
    }

    /**
     * When the required {@code name} attribute is missing, the validator
     * marks the pre‑condition as invalid.
     */
    @Test
    public void testValidPreconditionsWithMissingNameAttribute() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        Attributes attrs = mock(Attributes.class);
        // No stubbing for NAME_ATTRIBUTE → returns {@code null}
        SaxEventInterpretationContext ctx = null;

        // Act
        boolean result = action.publicValidPreconditions(ctx, "eventEvaluator", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when 'name' attribute is missing", result);
    }
}
