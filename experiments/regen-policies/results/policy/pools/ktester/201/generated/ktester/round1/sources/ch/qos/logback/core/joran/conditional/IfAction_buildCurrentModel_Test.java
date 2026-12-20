package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
// <-- corrected import
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class IfAction_buildCurrentModel_Test {

    // Class under test
    private IfAction ifAction;

    // Mocks for collaborators
    @Mock
    private Attributes attributes;

    @Mock
//     private LoggerContext // implements Context used by SaxEventInterpretationContext
    loggerContext;

    @Mock
    private SaxEventInterpreter saxEventInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    // for explicit closing of MockitoAnnotations if needed
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (necessary when not using field injection only)
        mocks = MockitoAnnotations.openMocks(this);
        // Instantiate the class under test
        ifAction = new IfAction();
        // Build a real SaxEventInterpretationContext using mocked dependencies.
        // The context is not used by the method under test, but we keep it realistic.
        interpretationContext = new SaxEventInterpretationContext(loggerContext, saxEventInterpreter);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources
        if (mocks != null) {
            mocks.close();
        }
        // Nullify fields to help GC and avoid accidental reuse
        ifAction = null;
        interpretationContext = null;
    }

    /**
     * Supplies the arguments for {@link #buildCurrentModel_variousScenarios}.
     */
    private static Stream<Arguments> provideBuildCurrentModelCases() {
        // Helper to create a mock Attributes that returns the supplied value for the "condition" attribute.
        java.util.function.Function<String, Attributes> attrMock = value -> {
            Attributes mockAttrs = mock(Attributes.class);
            when(mockAttrs.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(value);
            return mockAttrs;
        };
        // Very long string (5 000 characters of 'a')
        String longString = "a".repeat(5_000);
        // Unicode string with an emoji
        String unicodeString = "àéîöú😀";
        // Control‑character string (newline + tab)
        String controlString = "line1\nline2\tend";
        return Stream.of(// 1. Standard non‑empty condition
        Arguments.of("Standard case – non‑empty condition", "if", attrMock.apply("true"), "true", null), // 2. Missing condition attribute (Attributes.getValue returns null)
        Arguments.of("Missing condition attribute – getValue returns null", "if", attrMock.apply(null), null, null), // 3. Empty string condition
        Arguments.of("Empty condition attribute – empty string", "if", attrMock.apply(""), "", null), // 4. Whitespace‑only condition
        Arguments.of("Whitespace‑only condition – two spaces", "if", attrMock.apply("  "), "  ", null), // 5. Special XML‑significant characters
        Arguments.of("Special characters in condition – <>&", "if", attrMock.apply("<>&"), "<>&", null), // 6. Attributes argument is null – expect NPE
        Arguments.of("Attributes argument is null – should throw NPE", "if", null, null, NullPointerException.class), // 7. Null name (interpretationContext non‑null)
        Arguments.of("Null name – condition should still be set", null, attrMock.apply("testValue"), "testValue", null), // 8. Name not equal to "if" – name is irrelevant
        Arguments.of("Irrelevant name parameter – condition must still be set", "condition", attrMock.apply("xyz"), "xyz", null), // 9. Very long condition string (5 000 characters)
        Arguments.of("Very long condition – 5 000 'a' characters", "if", attrMock.apply(longString), longString, null), // 10. Unicode characters including emoji
        Arguments.of("Unicode condition – accented letters and emoji", "if", attrMock.apply(unicodeString), unicodeString, null), // 11. Control characters (newline and tab)
        Arguments.of("Condition with newline and tab characters", "if", attrMock.apply(controlString), controlString, null));
    }

    @Test
    void buildCurrentModel_shouldCreateIfModelWithCondition() {
        // GIVEN
        final String expectedCondition = "someCondition";
        when(attributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(expectedCondition);
        // WHEN
        Model model = ifAction.buildCurrentModel(interpretationContext, "if", attributes);
        // THEN
        assertNotNull(model, "The returned model must not be null");
        assertTrue(model instanceof IfModel, "The returned model should be an instance of IfModel");
        IfModel ifModel = (IfModel) model;
        assertEquals(expectedCondition, ifModel.getCondition(), "The condition set on the IfModel must match the attribute value");
    }

    /**
     * Parameterised test that exercises all scenarios described in the JSON test matrix.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideBuildCurrentModelCases")
    void buildCurrentModel_variousScenarios(String description, String name, Attributes attrs, String expectedCondition, Class<? extends Throwable> expectedException) {
        // The interpretationContext is not used by the implementation; we pass {@code null}
        // for the cases where the JSON explicitly sets it to null, otherwise we use the real one.
        SaxEventInterpretationContext ctx = (description.contains("interpretationContext is null")) ? null : interpretationContext;
        if (expectedException != null) {
            // Expect an exception (e.g., NullPointerException when attrs is null)
            Throwable thrown = assertThrows(expectedException, () -> ifAction.buildCurrentModel(ctx, name, attrs), description);
            // No further assertions needed for exception cases
        } else {
            // Normal execution – we should obtain an IfModel with the expected condition
            Model model = ifAction.buildCurrentModel(ctx, name, attrs);
            assertNotNull(model, description + " – model must not be null");
            assertTrue(model instanceof IfModel, description + " – model should be IfModel");
            IfModel ifModel = (IfModel) model;
            assertEquals(expectedCondition, ifModel.getCondition(), description + " – condition value mismatch");
        }
    }
}