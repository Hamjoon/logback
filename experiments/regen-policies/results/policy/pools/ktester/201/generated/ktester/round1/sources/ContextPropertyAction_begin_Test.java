package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextPropertyAction_begin_Test {

    @Mock
    SaxEventInterpretationContext // not used by the method but required by signature
    mockEc;

    @Mock
    Attributes // not used by the method but required by signature
    mockAttributes;

    private TestableContextPropertyAction action;

    private static final String EXPECTED_MESSAGE = "The [contextProperty] element has been removed. Please use [property] element instead";

    /**
     * Test‑specific subclass that captures the message passed to {@code addError}
     * or deliberately throws an exception to test propagation.
     */
    private static class TestableContextPropertyAction extends ContextPropertyAction {

        String capturedErrorMessage;

        // if non‑null, addError will throw this (unchecked)
        RuntimeException toThrow;

        // if non‑null, addError will throw this (checked, via sneaky throw)
        ActionException actionExceptionToThrow;

        @Override
        public void addError(String msg) {
            // Simulate the behaviour required by the tests.
            if (actionExceptionToThrow != null) {
                sneakyThrow(actionExceptionToThrow);
            }
            if (toThrow != null) {
                throw toThrow;
            }
            this.capturedErrorMessage = msg;
        }

        /**
         * Throws the supplied {@link Throwable} without requiring a {@code throws}
         * clause. This trick allows us to re‑throw a checked {@link ActionException}
         * from a method that does not declare it.
         */
        @SuppressWarnings("unchecked")
        private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
            // rely on type erasure to bypass compile‑time checking
            throw (T) t;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        action = new TestableContextPropertyAction();
    }

    /**
     * Arguments for the parameterized test above.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideBeginArguments() {
        return Stream.of(// all nulls – should not throw NPE
        org.junit.jupiter.params.provider.Arguments.of(null, null, null), // different element name, empty attributes
        org.junit.jupiter.params.provider.Arguments.of(org.mockito.Mockito.mock(SaxEventInterpretationContext.class), "anyOtherName", org.mockito.Mockito.mock(Attributes.class)), // same name but with a mock that pretends to have attributes
        org.junit.jupiter.params.provider.Arguments.of(org.mockito.Mockito.mock(SaxEventInterpretationContext.class), "contextProperty", org.mockito.Mockito.mock(Attributes.class)));
    }

    @Test
    void beginAddsExpectedErrorMessage() throws Exception {
        // GIVEN – the mocks are prepared by the @Mock annotations and a fresh action instance
        // WHEN – invoke the method under test
        action.begin(mockEc, "contextProperty", mockAttributes);
        // THEN – verify that the correct error message was recorded
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals(expectedMessage, action.capturedErrorMessage, "ContextPropertyAction.begin should add the expected error message");
    }

    /**
     * Parameterized test covering null arguments and variations of name/attributes.
     */
    @ParameterizedTest(name = "{index}: name={1}, attributes={2}")
    @MethodSource("provideBeginArguments")
    void beginHandlesVariousInputs(SaxEventInterpretationContext ec, String name, Attributes attrs) throws Exception {
        // WHEN
        action.begin(ec, name, attrs);
        // THEN
        assertEquals(EXPECTED_MESSAGE, action.capturedErrorMessage, "begin() must always record the same error message irrespective of inputs");
    }

    /**
     * Verify that a checked {@link ActionException} thrown from {@code addError} propagates.
     */
    @Test
    void begin_propagatesActionExceptionFromAddError() {
        // GIVEN – configure the action to throw ActionException when addError is called
        ActionException toThrow = new ActionException("simulated failure");
        action.actionExceptionToThrow = toThrow;
        // WHEN / THEN – the same exception should be thrown by begin()
        ActionException ex = assertThrows(ActionException.class, () -> action.begin(mockEc, "anyName", mockAttributes), "begin() should propagate ActionException from addError");
        assertSame(toThrow, ex, "The propagated exception must be the original ActionException instance");
    }

    /**
     * Verify that an unchecked exception thrown from {@code addError} propagates unchanged.
     */
    @Test
    void begin_propagatesRuntimeExceptionFromAddError() {
        // GIVEN – configure the action to throw an IllegalStateException
        IllegalStateException toThrow = new IllegalStateException("simulated illegal state");
        action.toThrow = toThrow;
        // WHEN / THEN – the same runtime exception should escape begin()
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> action.begin(mockEc, "contextProperty", mockAttributes), "begin() should not catch unchecked exceptions from addError");
        assertSame(toThrow, ex, "The propagated exception must be the original IllegalStateException instance");
    }
}
