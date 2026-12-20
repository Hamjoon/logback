package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StatusListenerActionTest {

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}
     * required for the protected calls.  Both {@link Context} and
     * {@link SaxEventInterpreter} are mocked because the action does not
     * interact with them directly.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Context is an interface in logback; we can mock it.
        ch.qos.logback.core.Context mockContext = Mockito.mock(ch.qos.logback.core.Context.class);
        // SaxEventInterpreter is also an interface/abstract class – mock it.
        ch.qos.logback.core.joran.spi.SaxEventInterpreter mockInterpreter =
                Mockito.mock(ch.qos.logback.core.joran.spi.SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Verifies that {@code validPreconditions} returns {@code false}
     * when the required {@code class} attribute is missing (null).
     */
    @Test
    public void testValidPreconditionsMissingClassName() {
        StatusListenerAction action = new StatusListenerAction();
        Attributes attrs = Mockito.mock(Attributes.class);
        // Return null for the class attribute
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        boolean result = action.validPreconditions(
                createInterpretationContext(),
                "statusListener",
                attrs);

        assertFalse("validPreconditions should be false when class attribute is null", result);
    }

    /**
     * Verifies that {@code validPreconditions} returns {@code false}
     * when the class attribute is an empty string.
     */
    @Test
    public void testValidPreconditionsEmptyClassName() {
        StatusListenerAction action = new StatusListenerAction();
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("");

        boolean result = action.validPreconditions(
                createInterpretationContext(),
                "statusListener",
                attrs);

        assertFalse("validPreconditions should be false when class attribute is empty", result);
    }

    /**
     * Verifies that {@code validPreconditions} returns {@code false}
     * when the class attribute contains only whitespace characters.
     */
    @Test
    public void testValidPreconditionsAllSpacesClassName() {
        StatusListenerAction action = new StatusListenerAction();
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("   \t");

        boolean result = action.validPreconditions(
                createInterpretationContext(),
                "statusListener",
                attrs);

        assertFalse("validPreconditions should be false when class attribute is all spaces", result);
    }

    /**
     * Verifies that {@code validPreconditions} returns {@code true}
     * when a non‑empty, non‑blank class name is supplied.
     */
    @Test
    public void testValidPreconditionsValidClassName() {
        StatusListenerAction action = new StatusListenerAction();
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean result = action.validPreconditions(
                createInterpretationContext(),
                "statusListener",
                attrs);

        assertTrue("validPreconditions should be true for a proper class name", result);
    }

    /**
     * Ensures that {@code buildCurrentModel} creates a {@link StatusListenerModel}
     * and stores the supplied class name inside the model.
     *
     * The {@code className} field lives in the superclass hierarchy
     * (ComponentModel → Model).  Reflection is used to read the private field
     * without relying on any additional public accessor.
     */
    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        StatusListenerAction action = new StatusListenerAction();
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(expectedClassName);

        StatusListenerModel model = (StatusListenerModel) action.buildCurrentModel(
                createInterpretationContext(),
                "statusListener",
                attrs);

        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Returned model must be an instance of StatusListenerModel", model instanceof StatusListenerModel);

        // Use reflection to obtain the private field that holds the class name.
        // The field is declared in ComponentModel (the direct superclass of StatusListenerModel).
        Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);

        assertEquals("The className stored in the model must match the attribute value",
                expectedClassName, actual);
    }

    /**
     * Additional sanity check: when {@code buildCurrentModel} receives a null
     * class attribute, the model still gets created (the field will be null).
     * This mirrors the behaviour of the production code – it does not guard
     * against a null class name at model‑construction time.
     */
    @Test
    public void testBuildCurrentModelWithNullClassName() throws Exception {
        StatusListenerAction action = new StatusListenerAction();
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        StatusListenerModel model = (StatusListenerModel) action.buildCurrentModel(
                createInterpretationContext(),
                "statusListener",
                attrs);

        assertNotNull("Model must still be created even if class attribute is null", model);

        Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);

        assertNull("className field should be null when attribute is null", actual);
    }
}
