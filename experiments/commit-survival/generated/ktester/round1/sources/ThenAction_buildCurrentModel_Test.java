package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;

@ExtendWith(MockitoExtension.class)
class ThenAction_buildCurrentModel_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    // ----- Objects under test ------------------------------------------------
    SaxEventInterpretationContext interpretationContext;

    ThenAction thenAction;

    @BeforeEach
    void setupBeforeEach() {
        // Build a real SaxEventInterpretationContext using the mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // ThenAction has a no‑arg constructor (inherited from BaseModelAction).
        thenAction = new ThenAction();
    }

    /**
     * Provides a matrix of arguments covering the cases described in the JSON test data.
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@link SaxEventInterpretationContext} (may be {@code null})</li>
     *   <li>the element name (may be {@code null} or any string)</li>
     *   <li>the {@link Attributes} instance (may be {@code null})</li>
     *   <li>a short description used only for the test name</li>
     * </ul>
     */
//     static Stream<Arguments> buildCurrentModelProvider() {
//         // Helper mocks that deliberately throw if any method is invoked.
//         SaxEventInterpretationContext throwingContext = mock(SaxEventInterpretationContext.class, invocation -> {
//             throw new RuntimeException("Should not be called");
//         });
//         Attributes deepStubAttributes = mock(Attributes.class, RETURNS_DEEP_STUBS);
//         // 1000‑character string
//         String longString = "x".repeat(1000);
//         // Normal mocks used for the "standard non‑null" cases.
//         Context ctx = mock(Context.class);
//         SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
//         Attributes attrs = mock(Attributes.class);
//         return Stream.of(// Standard non‑null case
//         Arguments.of(new SaxEventInterpretationContext(ctx, interpreter), "then", attrs, "standard non‑null arguments"), // Null interpretationContext and attributes
//         Arguments.of(null, "then", null, "null interpretationContext & attributes"), // Null name argument
//         Arguments.of(new SaxEventInterpretationContext(ctx, interpreter), null, attrs, "null name argument"), // All arguments null
//         Arguments.of(null, null, null, "all arguments null"), // Empty string name
//         Arguments.of(new SaxEventInterpretationContext(ctx, interpreter), "", attrs, "empty name string"), // Whitespace‑only name
//         Arguments.of(new SaxEventInterpretationContext(ctx, interpreter), "   ", attrs, "whitespace‑only name"), // Very long name (1000 characters)
//         Arguments.of(new SaxEventInterpretationContext(ctx, interpreter), longString, attrs, "very long name (1000 chars)"), // Attributes mock with deep stubs (non‑default answers)
//         Arguments.of(new SaxEventInterpretationContext(ctx, interpreter), "then", deepStubAttributes, "deep‑stub Attributes"), // InterpretationContext mock that throws on any interaction
//         Arguments.of(throwingContext, "then", attrs, "throwing InterpretationContext"));
//     }

    @Test
    void buildCurrentModel_returnsThenModelInstance() {
        // GIVEN
        String elementName = "then";
        // WHEN
        Model result = thenAction.buildCurrentModel(interpretationContext, elementName, mockAttributes);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof ThenModel, "The returned model should be an instance of ThenModel");
    }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("buildCurrentModelProvider")
//     void buildCurrentModel_variousInputs_returnsThenModel(SaxEventInterpretationContext ctx, String name, Attributes attrs, String description) {
//         // WHEN
//         Model result = thenAction.buildCurrentModel(ctx, name, attrs);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertTrue(result instanceof ThenModel, "Result must be an instance of ThenModel");
//         // The method must not interact with any of the supplied mocks.
//         // Verify only when the mock is non‑null.
//         if (ctx != null) {
//             verifyNoInteractions(ctx);
//         }
//         if (attrs != null) {
//             verifyNoInteractions(attrs);
//         }
//         // The global context/interpreter mocks used only to build a real context
//         // must also stay untouched.
//         verifyNoInteractions(mockContext, mockInterpreter);
//     }

    @Test
    void buildCurrentModel_twoSuccessiveCalls_sameArguments_returnDistinctInstances() {
        // GIVEN
        String elementName = "then";
        // WHEN
        Model first = thenAction.buildCurrentModel(interpretationContext, elementName, mockAttributes);
        Model second = thenAction.buildCurrentModel(interpretationContext, elementName, mockAttributes);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each invocation should return a new ThenModel instance");
    }

    @Test
    void buildCurrentModel_twoSuccessiveCalls_differentNames_returnDistinctInstances() {
        // GIVEN
        String name1 = "then";
        String name2 = "thenA";
        // WHEN
        Model first = thenAction.buildCurrentModel(interpretationContext, name1, mockAttributes);
        Model second = thenAction.buildCurrentModel(interpretationContext, name2, mockAttributes);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Different name arguments must still yield distinct ThenModel instances");
    }
}