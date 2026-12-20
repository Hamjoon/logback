package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SiftAction_buildCurrentModel_Test {

    private SiftAction siftAction;

    private SaxEventInterpretationContext interpretationContext;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockSaxEventInterpreter;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test.
        siftAction = new SiftAction();
        // Build a realistic interpretation context using mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockSaxEventInterpreter);
    }

    /**
     * Provides argument combinations for the "buildCurrentModel" group.
     * Each row corresponds to a test case described in the JSON input.
     */
    private static Stream<Arguments> buildCurrentModelProvider() {
        return Stream.of(// Case 1: all arguments null
        Arguments.of(null, null, null, "all arguments null"), // Case 2: all arguments non‑null (valid context, name "sift", mocked attributes)
        Arguments.of(new SaxEventInterpretationContext(null, null), "sift", null, "valid context, name 'sift', attributes null"), // Case 3: valid context, arbitrary name, mocked attributes
        Arguments.of(new SaxEventInterpretationContext(null, null), "anyName", null, "valid context, arbitrary name, attributes null"));
    }

    /**
     * Provides argument combinations for the "buildCurrentModel_nullInterpretationContext" group.
     */
    private static Stream<Arguments> nullInterpretationContextProvider() {
        return Stream.of(// interpretationContext null, localName "sift", attributes null
        Arguments.of(null, "sift", null, "null context, name 'sift', attributes null"), // interpretationContext null, localName "anyName", mocked attributes
        Arguments.of(null, "anyName", null, "null context, arbitrary name, attributes null"));
    }

    @Test
    @DisplayName("buildCurrentModel should create a non‑null SiftModel instance")
    void shouldReturnSiftModel() {
        // given
        String localName = "sift";
        // when
        Model model = siftAction.buildCurrentModel(interpretationContext, localName, mockAttributes);
        // then
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof SiftModel, "The returned model should be an instance of SiftModel");
    }

    @ParameterizedTest(name = "[{index}] buildCurrentModel – {3}")
    @MethodSource("buildCurrentModelProvider")
    @DisplayName("buildCurrentModel returns a fresh SiftModel for various argument combinations")
    void buildCurrentModel_variousArguments(SaxEventInterpretationContext ctx, String localName, Attributes attrs, String description) {
        // The method under test does not use any of the parameters, so we simply
        // invoke it and verify the contract.
        Model model = siftAction.buildCurrentModel(ctx, localName, attrs);
        assertNotNull(model, "Returned model must never be null (" + description + ")");
        assertTrue(model instanceof SiftModel, "Returned model must be an instance of SiftModel (" + description + ")");
    }

    @ParameterizedTest(name = "[{index}] buildCurrentModel – {3}")
    @MethodSource("nullInterpretationContextProvider")
    @DisplayName("buildCurrentModel handles null interpretationContext gracefully")
    void buildCurrentModel_nullInterpretationContext(SaxEventInterpretationContext ctx, String localName, Attributes attrs, String description) {
        Model model = siftAction.buildCurrentModel(ctx, localName, attrs);
        assertNotNull(model, "Returned model must not be null even when interpretationContext is null (" + description + ")");
        assertTrue(model instanceof SiftModel, "Returned model must be a SiftModel even when interpretationContext is null (" + description + ")");
    }

    /**
     * Verifies that two successive calls produce distinct objects.
     */
    @Test
    @DisplayName("Each call to buildCurrentModel returns a new SiftModel instance")
    void buildCurrentModel_returnsNewInstanceEachCall() {
        // First invocation
        Model first = siftAction.buildCurrentModel(interpretationContext, "sift", mockAttributes);
        // Second invocation with the same arguments
        Model second = siftAction.buildCurrentModel(interpretationContext, "sift", mockAttributes);
        assertNotNull(first, "First returned model should not be null");
        assertNotNull(second, "Second returned model should not be null");
        assertTrue(first instanceof SiftModel && second instanceof SiftModel, "Both returned objects must be instances of SiftModel");
        assertNotSame(first, second, "Two calls must produce different SiftModel instances");
    }
}
