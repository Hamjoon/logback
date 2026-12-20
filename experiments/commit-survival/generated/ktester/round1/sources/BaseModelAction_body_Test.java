package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_body_Test {

    private TestBaseModelAction action;

    @Mock
    private SaxEventInterpretationContext mockEc;

    @Mock
    private Model mockModel;

    /**
     * Concrete subclass so that we can instantiate the abstract BaseModelAction.
     */
    private static class TestBaseModelAction extends BaseModelAction {

        @Override
        public void begin(SaxEventInterpretationContext saxEventInterpretationContext, String name, Attributes attributes) throws ActionException {
            // no‑op for this test
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
            // not used in body() tests
            return null;
        }

        @Override
        public void end(SaxEventInterpretationContext saxEventInterpretationContext, String name) throws ActionException {
            // no‑op for this test
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            // always true for the purpose of these tests
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks and the concrete action instance.
        MockitoAnnotations.openMocks(this);
        action = new TestBaseModelAction();
    }

    private static Stream<Arguments> normalBodyProvider() {
        // 10,000 'a' characters
        String largeString = "a".repeat(10_000);
        return Stream.of(Arguments.of("sample configuration text"), // empty string
        Arguments.of(""), // null body
        Arguments.of(null), // very large string
        Arguments.of(largeString));
    }

    private static Stream<Arguments> exceptionPropagationProvider() {
        return Stream.of(Arguments.of(RuntimeException.class, new RuntimeException("runtime")), Arguments.of(IllegalArgumentException.class, new IllegalArgumentException("illegal arg")), Arguments.of(NullPointerException.class, new NullPointerException("null ptr")), Arguments.of(AssertionError.class, new AssertionError("assertion failed")));
    }

    @Test
    void bodyThrowsWhenCurrentModelIsNull() {
        // GIVEN: currentModel is deliberately left null.
        action.currentModel = null;
        // WHEN / THEN: ActionException is thrown with the expected message.
        ActionException ex = assertThrows(ActionException.class, () -> action.body(mockEc, "any body text"));
        assertEquals("current model is null. Is <configuration> element missing?", ex.getMessage());
    }

    @Test
    void bodyAddsTextToCurrentModel() throws ActionException {
        // GIVEN: a non‑null currentModel mock.
        action.currentModel = mockModel;
        String body = "sample configuration text";
        // WHEN: body() is invoked.
        action.body(mockEc, body);
        // THEN: the model receives the exact text via addText().
        verify(mockModel, times(1)).addText(body);
    }

    @ParameterizedTest(name = "body forwards ''{0}'' to Model.addText")
    @MethodSource("normalBodyProvider")
    void bodyForwardsBodyToModelAddText(String body) throws ActionException {
        // GIVEN: a non‑null currentModel mock.
        action.currentModel = mockModel;
        // WHEN: body() is invoked with the supplied body.
        action.body(mockEc, body);
        // THEN: Model.addText receives exactly the same argument.
        verify(mockModel, times(1)).addText(body);
        // Reset mock for the next iteration (JUnit creates a fresh test instance per case,
        // but resetting is defensive if the test method is reused).
        reset(mockModel);
    }

    @ParameterizedTest(name = "body propagates {0}")
    @MethodSource("exceptionPropagationProvider")
    void bodyPropagatesExceptionsFromModelAddText(Class<? extends Throwable> exceptionClass, Throwable exceptionInstance) {
        // GIVEN: currentModel mock that throws the supplied exception when addText is called.
        action.currentModel = mockModel;
        doThrow(exceptionInstance).when(mockModel).addText(any());
        // WHEN / THEN: the same exception type propagates out of body().
        Throwable thrown = assertThrows(exceptionClass, () -> action.body(mockEc, "any text"));
        assertSame(exceptionInstance, thrown);
    }
}
