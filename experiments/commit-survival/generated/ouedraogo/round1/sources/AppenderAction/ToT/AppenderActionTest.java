package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderAction}.
 *
 * <p>
 * The test class follows the “three‑expert” narrative: each test method
 * corresponds to a logical test case that an expert could propose.
 * All tests are written against the public and protected API that is
 * available in the supplied source snippets – no external or newer
 * Logback APIs are used.  Objects are instantiated via real constructors;
 * only the SAX {@link Attributes} interface (which is external to Logback)
 * is mocked with Mockito.
 * </p>
 */
public class AppenderActionTest {

    /** Simple concrete subclass that makes the protected methods public for testing. */
    private static class TestableAppenderAction extends AppenderAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    private TestableAppenderAction action;
    private SaxEventInterpretationContext ic;
    private Attributes attributes;
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        action = new TestableAppenderAction();

        // Mock external collaborators
        mockContext = Mockito.mock(Context.class);
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        attributes = Mockito.mock(Attributes.class);
    }

    @After
    public void tearDown() {
        // Clear the model stack to avoid cross‑test interference
        while (!ic.isModelStackEmpty()) {
            ic.popModel();
        }
    }

    /** --------------------------------------------------------------
     *  Expert 1 – Typical (happy‑path) case:
     *  Both required attributes are present → preconditions are valid.
     *  -------------------------------------------------------------- */
    @Test
    public void expert1_validPreconditions_AllAttributesPresent_ReturnsTrue() {
        // Arrange – set up attribute values
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("ch.qos.logback.core.ConsoleAppender");
        Mockito.when(attributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("STDOUT");

        // Act
        boolean result = action.validPreconditions(ic, "appender", attributes);

        // Assert
        assertTrue("Preconditions should be valid when both class and name attributes are supplied", result);
    }

    /** --------------------------------------------------------------
     *  Expert 2 – Edge case: missing CLASS attribute.
     *  The validator should flag the precondition as invalid.
     *  -------------------------------------------------------------- */
    @Test
    public void expert2_validPreconditions_MissingClassAttribute_ReturnsFalse() {
        // Arrange – only name attribute supplied
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("STDOUT");

        // Act
        boolean result = action.validPreconditions(ic, "appender", attributes);

        // Assert
        assertFalse("Preconditions must be false when the class attribute is missing", result);
    }

    /** --------------------------------------------------------------
     *  Expert 3 – Edge case: missing NAME attribute.
     *  The validator should flag the precondition as invalid.
     *  -------------------------------------------------------------- */
    @Test
    public void expert3_validPreconditions_MissingNameAttribute_ReturnsFalse() {
        // Arrange – only class attribute supplied
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("ch.qos.logback.core.ConsoleAppender");
        Mockito.when(attributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);

        // Act
        boolean result = action.validPreconditions(ic, "appender", attributes);

        // Assert
        assertFalse("Preconditions must be false when the name attribute is missing", result);
    }

    /** --------------------------------------------------------------
     *  Expert 1 – Typical case for model creation:
     *  buildCurrentModel must return an AppenderModel populated with
     *  the supplied class and name attributes.
     *  -------------------------------------------------------------- */
    @Test
    public void expert1_buildCurrentModel_PopulatesAppenderModelCorrectly() throws Exception {
        // Arrange – provide both attributes
        String expectedClass = "ch.qos.logback.core.FileAppender";
        String expectedName  = "FILE";

        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(expectedClass);
        Mockito.when(attributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn(expectedName);

        // Act
        Model model = action.buildCurrentModel(ic, "appender", attributes);

        // Assert – type check
        assertThat("Returned model must be an instance of AppenderModel", model, instanceOf(AppenderModel.class));

        // Use reflection to verify the internal state (getters are not part of the supplied API)
        Field classField = model.getClass().getDeclaredField("className");
        classField.setAccessible(true);
        String actualClass = (String) classField.get(model);

        Field nameField = model.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(model);

        assertEquals("AppenderModel should store the class attribute", expectedClass, actualClass);
        assertEquals("AppenderModel should store the name attribute", expectedName, actualName);
    }

    /** --------------------------------------------------------------
     *  Expert 2 – Edge case for model creation:
     *  When attributes are missing, the model should still be created
     *  (the validator is responsible for rejecting the element), but
     *  the fields must be null.
     *  -------------------------------------------------------------- */
    @Test
    public void expert2_buildCurrentModel_NullAttributes_FieldsAreNull() throws Exception {
        // Arrange – both attributes missing
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);

        // Act
        Model model = action.buildCurrentModel(ic, "appender", attributes);

        // Assert – type check
        assertThat(model, instanceOf(AppenderModel.class));

        // Reflection checks
        Field classField = model.getClass().getDeclaredField("className");
        classField.setAccessible(true);
        assertNull("className should be null when CLASS attribute is missing", classField.get(model));

        Field nameField = model.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        assertNull("name should be null when NAME attribute is missing", nameField.get(model));
    }

    /** --------------------------------------------------------------
     *  Expert 3 – Integration test of the public begin() method:
     *  When preconditions are satisfied, the created model must be
     *  pushed onto the interpretation context’s model stack.
     *  -------------------------------------------------------------- */
    @Test
    public void expert3_begin_ValidPreconditions_PushesModelOntoStack() throws ActionException {
        // Arrange – valid attributes
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("ch.qos.logback.core.ConsoleAppender");
        Mockito.when(attributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("STDOUT");

        // Act
        action.begin(ic, "appender", attributes);

        // Assert – the stack must contain exactly one model, which is an AppenderModel
        assertFalse("Model stack should not be empty after begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertThat("Top of stack must be an AppenderModel", top, instanceOf(AppenderModel.class));
        assertTrue("Stack size must be exactly one", ic.getCopyOfModelStack().size() == 1);
    }

    /** --------------------------------------------------------------
     *  Expert 1 – Integration test of the begin() method when preconditions fail:
     *  No model should be pushed onto the stack.
     *  -------------------------------------------------------------- */
    @Test
    public void expert1_begin_InvalidPreconditions_DoesNotPushModel() throws ActionException {
        // Arrange – missing class attribute, causing invalid preconditions
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("STDOUT");

        // Act
        action.begin(ic, "appender", attributes);

        // Assert
        assertTrue("Model stack must remain empty when preconditions are invalid", ic.isModelStackEmpty());
    }
}
