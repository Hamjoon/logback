package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorAction}.
 *
 * The tests cover the two protected hooks that {@code SequenceNumberGeneratorAction}
 * overrides from {@link BaseModelAction}:
 *
 * <ul>
 *   <li>{@code buildCurrentModel(...)} – verifies that a {@link SequenceNumberGeneratorModel}
 *       is created and that the {@code class} attribute is stored in the model.</li>
 *   <li>{@code validPreconditions(...)} – checks the validation logic for the
 *       mandatory {@code class} attribute (present, missing, empty).</li>
 * </ul>
 *
 * Because the methods under test are {@code protected}, a tiny concrete subclass
 * exposing them as {@code public} is used.  No mocking of library interfaces or
 * abstract classes is performed – only real objects (or simple stubs) are
 * instantiated, respecting the constraints of the exercise.
 */
public class SequenceNumberGeneratorActionTest {

    /**
     * Small concrete subclass that makes the protected methods of
     * {@link SequenceNumberGeneratorAction} accessible to the test code.
     */
    private static final class TestableAction extends SequenceNumberGeneratorAction {
        Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                          String name,
                                          AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /** Helper that creates a minimal {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Context is a concrete class; a simple mock instance is sufficient.
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        // The interpreter argument can be {@code null} – the constructor does not
        // dereference it for the operations we test.
        return new SaxEventInterpretationContext(mockContext, null);
    }

    /**
     * Verifies that {@code buildCurrentModel} creates a fresh
     * {@link SequenceNumberGeneratorModel} and stores the supplied class name.
     */
    @Test
    public void buildCurrentModel_createsModelWithClassName() {
        // Arrange
        TestableAction action = new TestableAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyGenerator");

        // Act
        Model model = action.exposeBuildCurrentModel(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertThat("Model must be a SequenceNumberGeneratorModel",
                model, instanceOf(SequenceNumberGeneratorModel.class));

        // The class name is stored inside the model via the base class
        // {@code ComponentModel}.  The accessor is not part of the public API
        // provided, therefore we inspect the underlying property using reflection.
        try {
            java.lang.reflect.Field classNameField = model.getClass()
                    .getSuperclass()                     // ComponentModel
                    .getDeclaredField("className");       // private String className;
            classNameField.setAccessible(true);
            Object value = classNameField.get(model);
            assertEquals("Class name should be stored in the model",
                    "com.example.MyGenerator", value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to reflect className field: " + e.getMessage());
        }
    }

    /**
     * Ensures that two successive calls to {@code buildCurrentModel} produce
     * distinct model instances (no accidental caching).
     */
    @Test
    public void buildCurrentModel_returnsDistinctInstances() {
        // Arrange
        TestableAction action = new TestableAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "A");

        // Act
        Model first = action.exposeBuildCurrentModel(ctx, "seq", attrs);
        Model second = action.exposeBuildCurrentModel(ctx, "seq", attrs);

        // Assert
        assertNotSame("Each call must return a new Model instance", first, second);
    }

    /**
     * When the mandatory {@code class} attribute is present, {@code validPreconditions}
     * must return {@code true}.
     */
    @Test
    public void validPreconditions_returnsTrueWhenClassAttributePresent() {
        // Arrange
        TestableAction action = new TestableAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.Class");

        // Act
        boolean result = action.exposeValidPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertTrue("Preconditions should be valid when class attribute is supplied", result);
    }

    /**
     * When the {@code class} attribute is missing, {@code validPreconditions}
     * must return {@code false}.
     */
    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing() {
        // Arrange
        TestableAction action = new TestableAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        // Act
        boolean result = action.exposeValidPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when class attribute is missing", result);
    }

    /**
     * An empty {@code class} attribute value is considered invalid.
     */
    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeEmpty() {
        // Arrange
        TestableAction action = new TestableAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "   "); // whitespace only

        // Act
        boolean result = action.exposeValidPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when class attribute is empty or blank", result);
    }
}
