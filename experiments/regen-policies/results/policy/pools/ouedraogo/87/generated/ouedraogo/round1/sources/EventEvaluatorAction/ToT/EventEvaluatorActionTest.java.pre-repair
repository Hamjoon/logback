package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorActionTest {

    private EventEvaluatorAction action;
    private SaxEventInterpretationContext interpretationContext;
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        action = new EventEvaluatorAction();
        mockContext = Mockito.mock(Context.class);
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * The {@code validPreconditions} method should return {@code true}
     * when the required {@code name} attribute is present and non‑empty.
     */
    @Test
    public void testValidPreconditions_WithNameAttribute_ReturnsTrue() throws Exception {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myEvaluator");
        // other attributes are irrelevant for this test
        boolean result = action.validPreconditions(interpretationContext, "eventEvaluator", attrs);
        assertTrue("Preconditions should be valid when name attribute is supplied", result);
    }

    /**
     * The {@code validPreconditions} method should return {@code false}
     * when the {@code name} attribute is missing (null).
     */
    @Test
    public void testValidPreconditions_WithoutNameAttribute_ReturnsFalse() throws Exception {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);
        boolean result = action.validPreconditions(interpretationContext, "eventEvaluator", attrs);
        assertFalse("Preconditions should be invalid when name attribute is missing", result);
    }

    /**
     * The {@code validPreconditions} method should also treat an empty
     * name attribute as invalid.
     */
    @Test
    public void testValidPreconditions_EmptyNameAttribute_ReturnsFalse() throws Exception {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("");
        boolean result = action.validPreconditions(interpretationContext, "eventEvaluator", attrs);
        assertFalse("Preconditions should be invalid when name attribute is empty", result);
    }

    /**
     * {@code buildCurrentModel} must create an {@link EventEvaluatorModel},
     * copy the {@code class} and {@code name} attributes into the model
     * and return it.
     */
    @Test
    public void testBuildCurrentModel_PopulatesFields() throws Exception {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyEvaluator");
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myEvaluator");

        Model model = action.buildCurrentModel(interpretationContext, "eventEvaluator", attrs);
        assertThat("Returned model should be an instance of EventEvaluatorModel",
                model, instanceOf(EventEvaluatorModel.class));

        // Use reflection to verify that the fields were set correctly
        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;

        String className = (String) getPrivateField(evaluatorModel, "className");
        String name = (String) getPrivateField(evaluatorModel, "name");

        assertEquals("com.example.MyEvaluator", className);
        assertEquals("myEvaluator", name);
    }

    /**
     * When the XML does not provide {@code class} or {@code name} attributes,
     * the corresponding fields in the created model should be {@code null}.
     */
    @Test
    public void testBuildCurrentModel_MissingAttributes() throws Exception {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);

        Model model = action.buildCurrentModel(interpretationContext, "eventEvaluator", attrs);
        assertThat(model, instanceOf(EventEvaluatorModel.class));

        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;

        String className = (String) getPrivateField(evaluatorModel, "className");
        String name = (String) getPrivateField(evaluatorModel, "name");

        assertNull("className should be null when CLASS attribute is missing", className);
        assertNull("name should be null when NAME attribute is missing", name);
    }

    /**
     * Helper that extracts a private field value via reflection.
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
