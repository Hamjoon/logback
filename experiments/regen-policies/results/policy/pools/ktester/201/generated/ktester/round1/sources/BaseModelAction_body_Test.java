package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_body_Test {

    @Mock
    private SaxEventInterpretationContext mockEc;

    @Mock
    private Model mockModel;

    private TestAction action;

    /**
     * Concrete implementation of the abstract BaseModelAction for testing purposes.
     */
    private static class TestAction extends BaseModelAction {

        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
            // No‑op for this test
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
            // Not used in the body() tests
            return null;
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
            // No‑op for this test
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            // Not relevant for body() tests
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        action = new TestAction();
        // Reset mocks before each test (MockitoExtension does this automatically,
        // but we keep the explicit reference for readability)
        reset(mockEc, mockModel);
    }

    /**
     * Supplies the different {@code body} arguments required by the
     * {@link #bodyForVariousBodyValues(String)} test.
     *
     * <ul>
     *   <li>empty string</li>
     *   <li>{@code null}</li>
     *   <li>whitespace‑only string</li>
     *   <li>very long string (several hundred characters)</li>
     * </ul>
     */
    private static Stream<Arguments> provideVariousBodyValues() {
        return Stream.of(// empty body
        Arguments.of(""), // null body
        Arguments.of(null), // whitespace body
        Arguments.of("   \t\n  "), Arguments.of("A very long string ................................................................................................................."));
    }

    @Test
    void bodyAddsTextWhenCurrentModelIsNotNull() throws Exception {
        // given
        String body = "sample configuration text";
        // field is package‑private, accessible from same package
        action.currentModel = mockModel;
        // when
        action.body(mockEc, body);
        // then
        verify(mockModel, times(1)).addText(body);
    }

    @Test
    void bodyThrowsActionExceptionWhenCurrentModelIsNull() {
        // given
        // explicitly ensure the field is null
        action.currentModel = null;
        // when / then
        ActionException thrown = assertThrows(ActionException.class, () -> action.body(mockEc, "any text"));
        assertEquals("current model is null. Is <configuration> element missing?", thrown.getMessage());
    }

    /**
     * Verify that {@code body(...)} forwards every possible {@code body}
     * value to {@link Model#addText(String)} without throwing.
     *
     * The test is parameterised to avoid boilerplate for each case.
     */
    @ParameterizedTest(name = "[{index}] body=''{0}''")
    @MethodSource("provideVariousBodyValues")
    void bodyForVariousBodyValues(String body) throws Exception {
        // given
        action.currentModel = mockModel;
        // when
        // {@code ec} is irrelevant for the method logic
        action.body(null, body);
        // then
        verify(mockModel, times(1)).addText(body);
    }

    /**
     * Ensure that passing a {@code null} {@link SaxEventInterpretationContext}
     * does not affect the method – it should still delegate to {@code Model.addText}.
     */
    @Test
    void bodyIgnoresNullInterpretationContext() throws Exception {
        // given
        action.currentModel = mockModel;
        String body = "text when ec is null";
        // when
        action.body(null, body);
        // then
        verify(mockModel, times(1)).addText(body);
    }
}
