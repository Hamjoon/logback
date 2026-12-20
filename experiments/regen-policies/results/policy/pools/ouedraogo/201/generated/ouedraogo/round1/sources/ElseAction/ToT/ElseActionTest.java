package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElseAction}.
 *
 * <p>The tests cover the two concrete protected methods that ElseAction
 * overrides from {@link ch.qos.logback.core.joran.action.BaseModelAction}:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – verifies that the pre‑condition
 *       validator accepts zero attributes and rejects any attribute.</li>
 *   <li>{@code buildCurrentModel(...)} – checks that an {@link ElseModel}
 *       instance is created, that it is a fresh (non‑skipped) model and that
 *       its runtime type is exactly {@code ElseModel}.</li>
 * </ul>
 *
 * <p>The test deliberately avoids any use of library‑internal concrete
 * implementations for {@code Context} or {@code SaxEventInterpreter} – both are
 * passed as {@code null} because the code under test does not dereference them.
 *
 * <p>Mockito is used **only** for the {@code Attributes} interface, which is not
 * part of the Logback library, hence it complies with the “no mocking of
 * library abstractions” rule.
 */
public class ElseActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * suitable for the tests.  Both {@code Context} and {@code SaxEventInterpreter}
     * are optional for the code paths exercised here, therefore {@code null}
     * values are acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Ensures that {@code validPreconditions} returns {@code true}
     * when the element carries **no** attributes.
     */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        // Arrange
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        // Attributes.getLength() == 0 → “zero attributes”
        Mockito.when(attrs.getLength()).thenReturn(0);

        // Act
        boolean result = action.validPreconditions(ic, "else", attrs);

        // Assert
        assertTrue("validPreconditions should succeed when there are no attributes", result);
    }

    /**
     * Ensures that {@code validPreconditions} returns {@code false}
     * when the element has at least one attribute (the validator
     * for {@code ElseAction} only allows zero attributes).
     */
    @Test
    public void testValidPreconditionsWithUnexpectedAttributes() {
        // Arrange
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        // Simulate a single attribute present.
        Mockito.when(attrs.getLength()).thenReturn(1);
        // The validator may query the attribute name/value; provide dummy data.
        Mockito.when(attrs.getLocalName(0)).thenReturn("dummy");
        Mockito.when(attrs.getValue(0)).thenReturn("value");

        // Act
        boolean result = action.validPreconditions(ic, "else", attrs);

        // Assert
        assertFalse("validPreconditions should fail when any attribute is present", result);
    }

    /**
     * Verifies that {@code buildCurrentModel} creates a fresh {@link ElseModel}
     * instance, that the returned object is not {@code null}, and that the model
     * is initially not marked as skipped.
     */
    @Test
    public void testBuildCurrentModelCreatesElseModel() {
        // Arrange
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Attributes are irrelevant for this method; we can pass a mock or null.
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(0);

        // Act
        Model model = action.buildCurrentModel(ic, "else", attrs);

        // Assert
        assertNotNull("buildCurrentModel must not return null", model);
        assertThat("Returned model should be an instance of ElseModel",
                model, instanceOf(ElseModel.class));
        // The newly created model must not be marked as skipped.
        assertFalse("New ElseModel should not be marked as skipped",
                model.isSkipped());
    }
}
