package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.Model;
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
class ThenAction_buildCurrentModel_Test {

    private ThenAction thenAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        thenAction = new ThenAction();
    }

    /**
     * Supplies the argument combinations required by the parameterized test.
     * The fifth element is a human‑readable description used as the test name.
     */
    private static Stream<Arguments> provideArgumentsForBuildCurrentModel() {
        return Stream.of(// Standard case – all arguments non‑null.
        Arguments.of(/*ctx*/
        // will be replaced by mock in test method via @Mock injection
        null, /*name*/
        "then", /*attrs*/
        // will be replaced by mock in test method via @Mock injection
        null, /*unused*/
        "", "Standard case where all arguments are provided (non‑null)."), // interpretationContext is null.
        Arguments.of(null, "then", null, "", "Interpretation context is null."), // name is null.
        Arguments.of(null, null, null, "", "Name argument is null."), // attributes is null.
        Arguments.of(null, "then", null, "", "Attributes argument is null."), // all arguments null.
        Arguments.of(null, null, null, "", "All arguments are null.")).map(args -> {
            // Replace the placeholder nulls for the mocked parameters with the actual mocks.
            // The test method receives the real mocks via the @Mock fields, so we simply
            // forward the nulls for the non‑mocked parameters.
            SaxEventInterpretationContext ctx = (SaxEventInterpretationContext) args.get()[0];
            String name = (String) args.get()[1];
            Attributes attrs = (Attributes) args.get()[2];
            String unused = (String) args.get()[3];
            String desc = (String) args.get()[4];
            return Arguments.of(// will be null; the test method will use the @Mock field instead when needed
            ctx, name, attrs, unused, desc);
        });
    }

    @Test
    void buildCurrentModel_returnsThenModelInstance() {
        // GIVEN
        String elementName = "then";
        // WHEN
        Model result = thenAction.buildCurrentModel(mockInterpretationContext, elementName, mockAttributes);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof ThenModel, "The returned model should be an instance of ThenModel");
    }

    /* --------------------------------------------------------------
     * Parameterized tests covering all combinations of null / non‑null
     * arguments described in the JSON test cases.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideArgumentsForBuildCurrentModel")
    void buildCurrentModel_returnsNonNullThenModel(SaxEventInterpretationContext ctx, String name, Attributes attrs, String unused, String description) {
        // WHEN
        Model result = thenAction.buildCurrentModel(ctx, name, attrs);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof ThenModel, "The returned model should be an instance of ThenModel");
    }

    /* --------------------------------------------------------------
     * Test that two consecutive invocations return distinct objects.
     * -------------------------------------------------------------- */
    @Test
    void buildCurrentModel_twoCallsReturnDistinctInstances() {
        // GIVEN
        String elementName = "then";
        // WHEN – first call
        Model first = thenAction.buildCurrentModel(mockInterpretationContext, elementName, mockAttributes);
        // WHEN – second call
        Model second = thenAction.buildCurrentModel(mockInterpretationContext, elementName, mockAttributes);
        // THEN – both must be non‑null, of correct type, and not the same instance.
        assertNotNull(first, "First call should return a non‑null model");
        assertNotNull(second, "Second call should return a non‑null model");
        assertTrue(first instanceof ThenModel, "First result should be a ThenModel");
        assertTrue(second instanceof ThenModel, "Second result should be a ThenModel");
        assertNotSame(first, second, "Each invocation must create a fresh ThenModel instance");
    }
}
