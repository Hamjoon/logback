package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link StatusListenerAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public (inherited) methods – we invoke the protected methods via a test‑specific subclass.</li>
 *   <li>Normal behaviour of {@code validPreconditions} and {@code buildCurrentModel}.</li>
 *   <li>Edge cases such as missing, empty or whitespace‑only class attribute values.</li>
 *   <li>Verification that an error status is recorded when pre‑conditions fail.</li>
 * </ul>
 */
public class StatusListenerActionTest {

    /** A thin wrapper that exposes the protected methods of {@link StatusListenerAction}. */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                            String name,
                                            Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    private TestableStatusListenerAction action;
    private SaxEventInterpretationContext interpretationContext;
    private Context mockContext;
    private StatusManager mockStatusManager;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        // Mock the Logback Context and its StatusManager so we can verify error logging.
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Mock the SaxEventInterpreter – it is not used by the methods under test.
        mockInterpreter = mock(SaxEventInterpreter.class);

        // Build a real SaxEventInterpretationContext that uses the mocked Context.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Instantiate the action under test.
        action = new TestableStatusListenerAction();
        // Ensure the action uses the same mocked Context (ContextAwareBase stores it via setContext()).
        action.setContext(mockContext);
    }

    /** Helper to create a mock {@link Attributes} that returns the supplied value for CLASS_ATTRIBUTE. */
    private Attributes attributesWithClass(String classValue) {
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(classValue);
        return attrs;
    }

    // -------------------------------------------------------------------------
    // Tests for validPreconditions(...)
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_ShouldReturnFalseAndLogError_WhenClassAttributeIsMissing() {
        // CLASS_ATTRIBUTE returns null → missing attribute
        Attributes attrs = attributesWithClass(null);

        boolean result = action.callValidPreconditions(interpretationContext, "statusListener", attrs);

        assertFalse("Preconditions must fail when class attribute is missing", result);

        // Verify that an error status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured.getMessage(), containsString("Missing class name for statusListener"));
    }

    @Test
    public void validPreconditions_ShouldReturnFalseAndLogError_WhenClassAttributeIsEmptyString() {
        Attributes attrs = attributesWithClass("");

        boolean result = action.callValidPreconditions(interpretationContext, "statusListener", attrs);

        assertFalse("Preconditions must fail when class attribute is empty", result);

        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured.getMessage(), containsString("Missing class name for statusListener"));
    }

    @Test
    public void validPreconditions_ShouldReturnFalseAndLogError_WhenClassAttributeIsAllSpaces() {
        Attributes attrs = attributesWithClass("   \t\n");

        boolean result = action.callValidPreconditions(interpretationContext, "statusListener", attrs);

        assertFalse("Preconditions must fail when class attribute is only whitespace", result);

        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured.getMessage(), containsString("Missing class name for statusListener"));
    }

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenClassAttributeIsPresent() {
        Attributes attrs = attributesWithClass("ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean result = action.callValidPreconditions(interpretationContext, "statusListener", attrs);

        assertTrue("Preconditions must succeed when a non‑empty class name is supplied", result);
        // No error should have been logged.
        verify(mockStatusManager, never()).add(any(Status.class));
    }

    // -------------------------------------------------------------------------
    // Tests for buildCurrentModel(...)
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_ShouldCreateStatusListenerModel_WithCorrectClassName() {
        String expectedClassName = "com.example.MyStatusListener";
        Attributes attrs = attributesWithClass(expectedClassName);

        Model model = action.callBuildCurrentModel(interpretationContext, "statusListener", attrs);

        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of StatusListenerModel", model instanceof StatusListenerModel);

        // The class name is stored in the ComponentModel superclass; we access it via reflection.
        try {
            java.lang.reflect.Method getClassNameMethod = model.getClass().getMethod("getClassName");
            Object className = getClassNameMethod.invoke(model);
            assertEquals("Class name set on the model must match the attribute value", expectedClassName, className);
        } catch (NoSuchMethodException e) {
            // If the method does not exist we fall back to field inspection.
            try {
                java.lang.reflect.Field field = model.getClass().getDeclaredField("className");
                field.setAccessible(true);
                Object className = field.get(model);
                assertEquals("Class name set on the model must match the attribute value (field access)", expectedClassName, className);
            } catch (Exception ex) {
                fail("Unable to verify class name on the created StatusListenerModel: " + ex);
            }
        } catch (Exception e) {
            fail("Reflection error while checking class name: " + e);
        }
    }

    @Test
    public void buildCurrentModel_ShouldAllowNullClassName_WhenCalledDirectly() {
        // This situation would normally be filtered out by validPreconditions,
        // but the method itself should still create a model with a null class name.
        Attributes attrs = attributesWithClass(null);

        Model model = action.callBuildCurrentModel(interpretationContext, "statusListener", attrs);

        assertNotNull("Model must not be null even when class name is null", model);
        assertTrue("Model should be an instance of StatusListenerModel", model instanceof StatusListenerModel);

        try {
            java.lang.reflect.Method getClassNameMethod = model.getClass().getMethod("getClassName");
            Object className = getClassNameMethod.invoke(model);
            assertNull("Class name should be null when attribute is null", className);
        } catch (NoSuchMethodException e) {
            // Try field access as a fallback.
            try {
                java.lang.reflect.Field field = model.getClass().getDeclaredField("className");
                field.setAccessible(true);
                Object className = field.get(model);
                assertNull("Class name field should be null when attribute is null", className);
            } catch (Exception ex) {
                fail("Unable to verify null class name on the created StatusListenerModel: " + ex);
            }
        } catch (Exception e) {
            fail("Reflection error while checking null class name: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for inherited public methods (begin / end) – they
    // delegate to the base class and are not expected to throw.
    // -------------------------------------------------------------------------

    @Test
    public void begin_ShouldNotThrow_WhenPreconditionsPass() throws ActionException {
        Attributes attrs = attributesWithClass("ch.qos.logback.core.status.OnConsoleStatusListener");
        // The BaseModelAction.begin implementation first calls validPreconditions.
        // Since we already verified that it returns true for a valid class name,
        // the call should complete without throwing.
        action.begin(interpretationContext, "statusListener", attrs);
        // No exception → test passes.
    }

    @Test(expected = ActionException.class)
    public void begin_ShouldThrowActionException_WhenPreconditionsFail() throws ActionException {
        Attributes attrs = attributesWithClass(null);
        // The BaseModelAction.begin implementation throws ActionException when
        // validPreconditions returns false. We assert that behaviour.
        action.begin(interpretationContext, "statusListener", attrs);
    }

    @Test
    public void end_ShouldNotThrow() throws ActionException {
        // The default implementation in BaseModelAction simply pops the model.
        // We push a dummy model first so that the stack is not empty.
        Model dummy = new Model();
        interpretationContext.pushModel(dummy);
        action.end(interpretationContext, "statusListener");
        // No exception → test passes.
    }
}
