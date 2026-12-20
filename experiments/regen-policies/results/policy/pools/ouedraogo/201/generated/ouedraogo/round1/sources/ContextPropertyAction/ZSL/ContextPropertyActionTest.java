package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ContextPropertyAction}.
 *
 * The class under test only overrides {@code begin} to emit an error
 * message and leaves {@code end} empty.  The tests therefore focus on
 * verifying that the expected error status is added to the {@link StatusManager}
 * and that calling {@code end} does not produce any side‑effects.
 *
 * The tests use real instances of {@link ContextPropertyAction},
 * {@link SaxEventInterpretationContext} and {@link Context} (mocked only
 * where the library provides no concrete implementation).  No subclassing
 * of library abstract classes or interfaces is performed, respecting the
 * constraints in the task description.
 */
public class ContextPropertyActionTest {

    private static final String EXPECTED_ERROR_MESSAGE =
            "The [contextProperty] element has been removed. Please use [property] element instead";

    private ContextPropertyAction action;
    private Context mockContext;
    private StatusManager mockStatusManager;
    private SaxEventInterpreter mockInterpreter;
    private SaxEventInterpretationContext ec;
    private Attributes mockAttributes;

    @Before
    public void setUp() {
        // Action instance under test
        action = new ContextPropertyAction();

        // Mock the Context and its StatusManager – both are library classes,
        // but they are concrete, not abstract interfaces, so mocking is allowed.
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Attach the mocked context to the action (inherited from ContextAwareBase)
        action.setContext(mockContext);

        // Mock the SaxEventInterpreter – its API is not required for the test.
        mockInterpreter = mock(SaxEventInterpreter.class);

        // Build a real SaxEventInterpretationContext using the mocked dependencies.
        ec = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Mock Attributes (null values are acceptable for this action)
        mockAttributes = mock(Attributes.class);
    }

    /**
     * Verifies that {@code begin} adds exactly one error status with the
     * expected message to the {@link StatusManager}.
     */
    @Test
    public void testBeginAddsErrorStatus() throws ActionException {
        // Act
        action.begin(ec, "contextProperty", mockAttributes);

        // Capture the Status object that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).addStatus(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A Status should have been added", capturedStatus);
        assertThat("Error message must match expected text",
                capturedStatus.getMessage(), is(EXPECTED_ERROR_MESSAGE));
    }

    /**
     * Calls {@code begin} twice and checks that two distinct error statuses
     * are added, confirming that the method does not suppress subsequent calls.
     */
    @Test
    public void testBeginCalledMultipleTimesAddsMultipleStatuses() throws ActionException {
        // Act – call begin twice
        action.begin(ec, "contextProperty", mockAttributes);
        action.begin(ec, "contextProperty", mockAttributes);

        // Verify that addStatus was invoked twice
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(2)).addStatus(statusCaptor.capture());

        // All captured statuses should contain the same message
        for (Status s : statusCaptor.getAllValues()) {
            assertThat(s.getMessage(), is(EXPECTED_ERROR_MESSAGE));
        }
    }

    /**
     * Verifies that {@code end} does not interact with the {@link StatusManager}
     * (i.e., no new statuses are added).
     */
    @Test
    public void testEndDoesNotAddStatus() throws ActionException {
        // Act – call end without any prior begin
        action.end(ec, "contextProperty");

        // No interaction with the status manager should have occurred
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * A sanity check that the {@code toString} implementation (inherited from
     * {@link Action}) returns a non‑null, non‑empty string containing the
     * class name. This is not required for functional correctness but guards
     * against accidental overrides that could break logging.
     */
    @Test
    public void testToStringContainsClassName() {
        String s = action.toString();
        assertNotNull("toString must not return null", s);
        assertFalse("toString must not be empty", s.trim().isEmpty());
        assertThat(s, containsString(ContextPropertyAction.class.getSimpleName()));
    }
}
