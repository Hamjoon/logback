package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ContextPropertyAction}.
 *
 * The class under test only overrides {@code begin()} (which logs an error) and {@code end()}
 * (which is a no‑op). The tests verify that:
 *
 * <ul>
 *   <li>The expected error message is added when {@code begin} is invoked.</li>
 *   <li>No additional interactions (e.g., further status messages) occur during {@code begin}.</li>
 *   <li>The {@code end} method truly performs no action.</li>
 * </ul>
 *
 * Because the library does not expose a concrete {@code Context} implementation in the
 * supplied API, the {@code SaxEventInterpretationContext} instance is mocked.  The
 * {@code ContextPropertyAction} itself is spied so that we can verify calls to the
 * {@code addError(String)} method inherited from {@code ContextAwareBase}.
 *
 * No external resources are required; the tests run purely in memory.
 */
public class ContextPropertyActionTest {

    private static final String EXPECTED_ERROR_MESSAGE =
            "The [contextProperty] element has been removed. Please use [property] element instead";

    private ContextPropertyAction actionSpy;
    private SaxEventInterpretationContext mockEc;
    private Attributes mockAttributes;

    @Before
    public void setUp() {
        // Create a real instance and then spy on it so we can verify calls to addError().
        actionSpy = spy(new ContextPropertyAction());

        // Mock the SaxEventInterpretationContext – we only need a placeholder because
        // ContextPropertyAction does not interact with it other than accepting it as a parameter.
        mockEc = mock(SaxEventInterpretationContext.class);

        // Mock Attributes – the action does not read any attribute, but the method signature
        // requires a non‑null value.
        mockAttributes = mock(Attributes.class);
    }

    /**
     * Verify that {@code begin} adds the correct error message and does not
     * perform any other interaction with the action.
     */
    @Test
    public void testBeginAddsExpectedErrorMessage() throws ActionException {
        // Act
        actionSpy.begin(mockEc, "contextProperty", mockAttributes);

        // Assert: the specific error message must have been added exactly once.
        verify(actionSpy, times(1)).addError(EXPECTED_ERROR_MESSAGE);

        // No other status‑related methods should have been invoked.
        verify(actionSpy, never()).addInfo(anyString());
        verify(actionSpy, never()).addWarn(anyString());
        verify(actionSpy, never()).addError(anyString(), any(Throwable.class));
        verify(actionSpy, never()).addInfo(anyString(), any(Throwable.class));
        verify(actionSpy, never()).addWarn(anyString(), any(Throwable.class));
    }

    /**
     * Verify that {@code end} does nothing – i.e. it does not add any status messages.
     */
    @Test
    public void testEndIsNoOp() throws ActionException {
        // Act
        actionSpy.end(mockEc, "contextProperty");

        // Assert: no status‑related methods (info, warn, error) should have been called.
        verify(actionSpy, never()).addInfo(anyString());
        verify(actionSpy, never()).addWarn(anyString());
        verify(actionSpy, never()).addError(anyString());
        verify(actionSpy, never()).addInfo(anyString(), any(Throwable.class));
        verify(actionSpy, never()).addWarn(anyString(), any(Throwable.class));
        verify(actionSpy, never()).addError(anyString(), any(Throwable.class));
    }

    /**
     * Defensive test: passing {@code null} for the {@code Attributes} argument
     * must not cause a {@link NullPointerException}. The method should still
     * add the expected error message.
     */
    @Test
    public void testBeginHandlesNullAttributesGracefully() throws ActionException {
        // Act
        actionSpy.begin(mockEc, "contextProperty", null);

        // Assert: the same error message is added even when attributes are null.
        verify(actionSpy, times(1)).addError(EXPECTED_ERROR_MESSAGE);
    }

    /**
     * Defensive test: passing {@code null} for the {@code SaxEventInterpretationContext}
     * must not cause a {@link NullPointerException}. The method should still
     * add the expected error message.
     */
    @Test
    public void testBeginHandlesNullInterpretationContextGracefully() throws ActionException {
        // Act
        actionSpy.begin(null, "contextProperty", mockAttributes);

        // Assert: the same error message is added even when the context is null.
        verify(actionSpy, times(1)).addError(EXPECTED_ERROR_MESSAGE);
    }

    /**
     * Verify that the {@code toString()} implementation inherited from {@link Action}
     * does not throw and returns a non‑null string. This provides minimal coverage
     * for the concrete methods of the superclass.
     */
    @Test
    public void testToStringIsNonNull() {
        String representation = actionSpy.toString();
        assertNotNull("toString() should never return null", representation);
    }
}
