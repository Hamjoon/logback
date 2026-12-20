package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefinePropertyActionTest {

    private DefinePropertyAction action;
    private SaxEventInterpretationContext ic;
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;
    private Attributes mockAttributes;

    @Before
    public void setUp() {
        // Create mocks for Context, SaxEventInterpreter and Attributes
        mockContext = Mockito.mock(Context.class);
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        mockAttributes = Mockito.mock(Attributes.class);

        // Build a real SaxEventInterpretationContext (the constructor requires a Context and an interpreter)
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Initialise the action and give it the same context (this mimics the behaviour of the Joran configurator)
        action = new DefinePropertyAction();
        action.setContext(mockContext);
    }

    /**
     * Helper to invoke protected methods via reflection.
     */
    private Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void validPreconditions_returnsTrueWhenClassAndNamePresent() throws Exception {
        // Arrange – both required attributes are present
        Mockito.when(mockAttributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyClass");
        Mockito.when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myProperty");
        // Scope is optional – we provide it to make the test more realistic
        Mockito.when(mockAttributes.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn("context");

        // Act
        boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic,
                "define",
                mockAttributes
        );

        // Assert
        assertTrue("validPreconditions should return true when both class and name are supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassMissing() throws Exception {
        // Arrange – name is present but class attribute is missing (null)
        Mockito.when(mockAttributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        Mockito.when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myProperty");

        // Act
        boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic,
                "define",
                mockAttributes
        );

        // Assert
        assertFalse("validPreconditions should return false when class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenNameMissing() throws Exception {
        // Arrange – class is present but name attribute is missing (null)
        Mockito.when(mockAttributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyClass");
        Mockito.when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);

        // Act
        boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic,
                "define",
                mockAttributes
        );

        // Assert
        assertFalse("validPreconditions should return false when name attribute is missing", result);
    }

    @Test
    public void buildCurrentModel_populatesDefineModelCorrectly() throws Exception {
        // Arrange – all three attributes supplied
        Mockito.when(mockAttributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyClass");
        Mockito.when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myProperty");
        Mockito.when(mockAttributes.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn("context");

        // Act – invoke the protected buildCurrentModel method
        Model result = (Model) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic,
                "define",
                mockAttributes
        );

        // Assert
        assertNotNull("buildCurrentModel should never return null", result);
        assertTrue("Result should be an instance of DefineModel", result instanceof DefineModel);
        DefineModel defineModel = (DefineModel) result;
        assertThat(defineModel.getClassName(), is("com.example.MyClass"));
        assertThat(defineModel.getName(), is("myProperty"));
        assertThat(defineModel.getScopeStr(), is("context"));
    }

    @Test
    public void buildCurrentModel_handlesMissingScopeGracefully() throws Exception {
        // Arrange – class and name present, scope missing
        Mockito.when(mockAttributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyClass");
        Mockito.when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myProperty");
        Mockito.when(mockAttributes.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn(null);

        // Act
        Model result = (Model) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ic,
                "define",
                mockAttributes
        );

        // Assert
        assertTrue(result instanceof DefineModel);
        DefineModel defineModel = (DefineModel) result;
        assertThat(defineModel.getScopeStr(), nullValue());
    }

    @Test
    public void begin_pushesDefineModelWhenPreconditionsAreMet() throws Exception {
        // Arrange – valid attributes
        Mockito.when(mockAttributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyClass");
        Mockito.when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myProperty");
        Mockito.when(mockAttributes.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn("context");

        // Act
        action.begin(ic, "define", mockAttributes);

        // Assert – the top of the model stack should be a DefineModel with the expected values
        Model top = ic.peekModel();
        assertNotNull("Model stack should contain a model after a successful begin()", top);
        assertTrue("The model on the stack must be a DefineModel", top instanceof DefineModel);
        DefineModel defineModel = (DefineModel) top;
        assertThat(defineModel.getClassName(), is("com.example.MyClass"));
        assertThat(defineModel.getName(), is("myProperty"));
        assertThat(defineModel.getScopeStr(), is("context"));
    }

    @Test
    public void begin_doesNotPushModelWhenPreconditionsFail() throws Exception {
        // Arrange – missing required 'name' attribute, causing precondition failure
        Mockito.when(mockAttributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyClass");
        Mockito.when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null); // missing

        // Act – invoke begin; according to BaseModelAction contract it should *not* push a model.
        // Some implementations may throw ActionException; we handle both possibilities.
        try {
            action.begin(ic, "define", mockAttributes);
        } catch (ActionException e) {
            // Expected in some implementations – swallow for assertion below
        }

        // Assert – the model stack must still be empty
        assertTrue("Model stack should remain empty when preconditions are not met", ic.isModelStackEmpty());
    }

    @Test
    public void end_cleansUpModelStack() throws Exception {
        // Arrange – push a model manually so that end() has something to pop
        DefineModel dummy = new DefineModel();
        dummy.setClassName("dummy");
        dummy.setName("dummy");
        ic.pushModel(dummy);
        assertFalse("Pre‑condition: stack must contain the dummy model", ic.isModelStackEmpty());

        // Act – call end()
        action.end(ic, "define");

        // Assert – the stack should be empty after end()
        assertTrue("After end() the model stack should be empty", ic.isModelStackEmpty());
    }
}
