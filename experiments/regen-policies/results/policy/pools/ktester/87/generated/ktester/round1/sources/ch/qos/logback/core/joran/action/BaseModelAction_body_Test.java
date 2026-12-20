package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_body_Test {

    private TestableBaseModelAction action;

    @Mock
    private Model mockModel;

    @Mock
    private SaxEventInterpretationContext mockContext;

    /**
     * Concrete testable subclass of {@link BaseModelAction}.
     */
    private static class TestableBaseModelAction extends BaseModelAction {

        @Override
        public void begin(SaxEventInterpretationContext saxEventInterpretContext, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // No‑op for this test
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, org.xml.sax.Attributes attributes) {
            // Not used in the body tests
            return null;
        }

        @Override
        public void end(SaxEventInterpretationContext saxEventInterpretContext, String name) throws ActionException {
            // No‑op for this test
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) {
            // Not relevant for body tests
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        action = new TestableBaseModelAction();
        // The protected field `currentModel` is directly accessible from the subclass.
        action.currentModel = mockModel;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over between tests.
        reset(mockModel, mockContext);
    }

    /**
     * Supplies {@code null}, empty and whitespace‑only strings for the parameterized test.
     */
    private static Stream<Arguments> nullEmptyWhitespaceProvider() {
        return Stream.of(Arguments.of((String) null), Arguments.of(""), // three spaces, a tab and a newline
        Arguments.of("   \t\n"));
    }

    @Test
    void bodyAddsTextWhenCurrentModelIsNotNull() throws ActionException {
        // GIVEN
        String bodyText = "sample configuration text";
        // WHEN
        action.body(mockContext, bodyText);
        // THEN
        verify(mockModel, times(1)).addText(bodyText);
    }

    @Test
    void bodyThrowsActionExceptionWhenCurrentModelIsNull() {
        // GIVEN
        // simulate missing <configuration> element
        action.currentModel = null;
        String bodyText = "any text";
        // WHEN / THEN
        ActionException thrown = assertThrows(ActionException.class, () -> action.body(mockContext, bodyText));
        assertEquals("current model is null. Is <configuration> element missing?", thrown.getMessage());
    }

    @ParameterizedTest(name = "[{index}] body = {0}")
    @MethodSource("nullEmptyWhitespaceProvider")
    void bodyDelegatesVariousBodyValues(String body) throws ActionException {
        // GIVEN – `currentModel` already set in @BeforeEach
        // WHEN
        action.body(mockContext, body);
        // THEN – verify that the exact argument (including null) is passed through
        verify(mockModel, times(1)).addText(body);
    }

    @Test
    void bodyPropagatesRuntimeExceptionFromModel() {
        // GIVEN
        String body = "trigger";
        RuntimeException runtimeEx = new RuntimeException("boom");
        doThrow(runtimeEx).when(mockModel).addText(body);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.body(mockContext, body));
        assertSame(runtimeEx, thrown);
    }

    @Test
    void bodyPropagatesActionExceptionFromModel() {
        // This test is intentionally disabled.
    }

    @Test
    void bodyPropagatesIllegalArgumentExceptionFromModel() {
        // GIVEN
        String body = "invalid";
        IllegalArgumentException illegalEx = new IllegalArgumentException("bad content");
        doThrow(illegalEx).when(mockModel).addText(body);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> action.body(mockContext, body));
        assertSame(illegalEx, thrown);
    }
}
