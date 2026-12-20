package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Action_getColumnNumber_Test {

    private TestAction action;

    @Mock
    private Context // logback Context – not used directly
    mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Locator mockLocator;

    /**
     * Concrete subclass exposing the protected method for testing
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op
        }

        /**
         * Wrapper that allows the test to call the protected method
         */
        int callGetColumnNumber(SaxEventInterpretationContext ctx) {
            return getColumnNumber(ctx);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        action = new TestAction();
        // Mockito annotations are processed by the MockitoExtension
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockContext, mockInterpreter, mockLocator);
    }

    @Test
    @DisplayName("When SaxEventInterpreter is null, getColumnNumber returns -1")
    void returnsMinusOneWhenInterpreterIsNull() {
        // Arrange: create an interpretation context with a null interpreter
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, null);
        // Act
        int result = action.callGetColumnNumber(ctx);
        // Assert
        assertEquals(-1, result, "Expected -1 when interpreter is null");
    }

    @Test
    @DisplayName("When Locator is null, getColumnNumber returns -1")
    void returnsMinusOneWhenLocatorIsNull() {
        // Arrange: interpreter exists but returns null locator
        when(mockInterpreter.getLocator()).thenReturn(null);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Act
        int result = action.callGetColumnNumber(ctx);
        // Assert
        assertEquals(-1, result, "Expected -1 when locator is null");
    }

    @Test
    @DisplayName("When Locator provides a column number, getColumnNumber returns that number")
    void returnsColumnNumberFromLocator() {
        // Arrange: set up locator to return a specific column number
        final int expectedColumn = 42;
        when(mockLocator.getColumnNumber()).thenReturn(expectedColumn);
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Act
        int result = action.callGetColumnNumber(ctx);
        // Assert
        assertEquals(expectedColumn, result, "Expected column number returned by locator");
    }

    @Test
    @DisplayName("When the SaxEventInterpretationContext argument is null, a NullPointerException is thrown")
    void throwsNpeWhenContextIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.callGetColumnNumber(null), "Expected NullPointerException when intercon is null");
    }

    @Test
    @DisplayName("When getSaxEventInterpreter() throws, the exception propagates")
    void propagatesExceptionFromGetSaxEventInterpreter() {
        // Arrange: mock context that throws on getSaxEventInterpreter()
        SaxEventInterpretationContext mockCtx = mock(SaxEventInterpretationContext.class);
        when(mockCtx.getSaxEventInterpreter()).thenThrow(new RuntimeException("interpreter failure"));
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.callGetColumnNumber(mockCtx), "Expected RuntimeException to propagate");
        assertEquals("interpreter failure", ex.getMessage());
    }

    @Test
    @DisplayName("When Locator#getColumnNumber() throws, the exception propagates")
    void propagatesExceptionFromLocatorGetColumnNumber() {
        // Arrange: locator throws when getColumnNumber() is invoked
        when(mockLocator.getColumnNumber()).thenThrow(new RuntimeException("locator failure"));
        when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.callGetColumnNumber(ctx), "Expected RuntimeException to propagate from locator");
        assertEquals("locator failure", ex.getMessage());
    }
}
