package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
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
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BaseModelAction_validPreconditions_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    SaxEventInterpretationContext interpretationContext;

    TestModelAction actionUnderTest;

    /**
     * Simple concrete implementation of the abstract {@link BaseModelAction} for testing purposes.
     */
    private static class TestModelAction extends BaseModelAction {

        @Override
        public void begin(SaxEventInterpretationContext saxEventInterpretationContext, String name, Attributes attributes) throws ActionException {
            // No‑op for test
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            // No‑op for test
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
            // Not needed for this test
            return null;
        }

        @Override
        public void end(SaxEventInterpretationContext saxEventInterpretationContext, String name) throws ActionException {
            // No‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real SaxEventInterpretationContext using the mocked dependencies
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        actionUnderTest = new TestModelAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination
        reset(mockContext, mockInterpreter, mockAttributes);
    }

    /**
     * Supplies the arguments for {@link #validPreconditionsBasicBehavior(...)}.
     *
     * <p>Each {@link Arguments} entry corresponds to a test case from the supplied JSON:</p>
     * <ul>
     *   <li>Standard non‑null arguments.</li>
     *   <li>Null {@code SaxEventInterpretationContext}.</li>
     *   <li>Null {@code name}.</li>
     *   <li>Null {@code Attributes}.</li>
     *   <li>All arguments null.</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterised test
     */
    Stream<Arguments> provideValidPreconditionsBasicCases() {
        // Non‑null interpretation context built from the mocked dependencies
        SaxEventInterpretationContext nonNullContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        return Stream.of(// Standard non‑null arguments – the method should simply return true.
        Arguments.of(nonNullContext, "logger", mockAttributes, true, "Standard non‑null arguments – the method should simply return true."), // Null `SaxEventInterpretationContext` – the method does not dereference the argument,
        // so it must still return true.
        Arguments.of(null, "appender", mockAttributes, true, "Null `SaxEventInterpretationContext` – the method does not dereference the argument, so it must still return true."), // Null `name` – the method ignores the value and returns true.
        Arguments.of(nonNullContext, null, mockAttributes, true, "Null `name` – the method ignores the value and returns true."), // Null `Attributes` – the method should still return true.
        Arguments.of(nonNullContext, "root", null, true, "Null `Attributes` – the method should still return true."), // All arguments are null – verification that the method is defensive and always returns true.
        Arguments.of(null, null, null, true, "All arguments are null – verification that the method is defensive and always returns true."));
    }

    @Test
    void validPreconditionsShouldAlwaysReturnTrue() {
        // given
        String elementName = "sampleElement";
        // when
        boolean result = actionUnderTest.validPreconditions(interpretationContext, elementName, mockAttributes);
        // then
        assertTrue(result, "BaseModelAction.validPreconditions is expected to return true");
    }

    /**
     * Parameterised test covering the basic behaviour group defined in the JSON test case
     * description. All combinations (null / non‑null) must still yield {@code true}.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideValidPreconditionsBasicCases")
    void validPreconditionsBasicBehavior(SaxEventInterpretationContext intercon, String name, Attributes attrs, boolean expected, String description) {
        // when
        boolean result = actionUnderTest.validPreconditions(intercon, name, attrs);
        // then
        assertEquals(expected, result, description);
    }
}
