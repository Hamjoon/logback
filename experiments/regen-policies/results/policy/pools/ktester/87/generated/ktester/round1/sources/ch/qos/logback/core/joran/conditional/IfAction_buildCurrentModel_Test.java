package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IfAction_buildCurrentModel_Test {

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    private AutoCloseable mocks;

    private IfAction ifAction;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed for the @Mock fields)
        mocks = MockitoAnnotations.openMocks(this);
        // Create a fresh instance of the class under test before each test
        ifAction = new IfAction();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito open mocks to avoid memory leaks
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Supplies the data for {@link #buildCurrentModel_VariousConditions_CopiesValue}.
     *
     * Each argument tuple contains:
     *   1. The value returned by {@code Attributes.getValue("condition")}.
     *   2. The expected value stored in {@link IfModel#getCondition()}.
     *   3. The element name passed to the method (the method ignores it).
     *   4. A short description used in assertion messages.
     */
    private static Stream<Arguments> provideNormalCases() {
        // stress‑test string
        String longString = "a".repeat(10_000);
        return Stream.of(// Standard non‑empty value
        Arguments.of("true", "true", "if", "Standard case: condition attribute present with typical value"), // Null condition (attribute missing)
        Arguments.of(null, null, "if", "Missing condition attribute should result in null condition"), // Empty string
        Arguments.of("", "", "if", "Empty string should be stored unchanged"), // Whitespace‑only string
        Arguments.of("  ", "  ", "if", "Whitespace‑only condition should be stored exactly"), // Special characters
        Arguments.of("!@#$$%", "!@#$$%", "if", "Special characters must be passed through unchanged"), // Very long string (10,000 'a')
        Arguments.of(longString, longString, "if", "Extremely long condition string must be stored without truncation"), // Unicode Chinese characters
        Arguments.of("条件", "条件", "if", "Unicode characters must be preserved"), // Newline characters inside the string
        Arguments.of("line1\nline2", "line1\nline2", "if", "Newline characters must be retained"), // Unexpected element name – should have no impact
        Arguments.of("someCondition", "someCondition", "unexpected", "Element name is irrelevant; condition should still be set"), // Other attribute present but condition missing
        Arguments.of(null, null, "if", "Only the 'condition' attribute is considered; others are ignored"));
    }

    @Test
    void buildCurrentModel_ShouldCreateIfModelWithCondition() {
        // GIVEN
        String expectedCondition = "someCondition";
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(expectedCondition);
        // WHEN
        Model model = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof IfModel, "The model should be an instance of IfModel");
        IfModel ifModel = (IfModel) model;
        assertEquals(expectedCondition, ifModel.getCondition(), "The condition set on the IfModel must match the attribute value");
    }

    @Test
    void buildCurrentModel_ShouldCreateIfModelWithNullConditionWhenAttributeMissing() {
        // GIVEN
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(null);
        // WHEN
        Model model = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof IfModel, "The model should be an instance of IfModel");
        IfModel ifModel = (IfModel) model;
        assertNull(ifModel.getCondition(), "The condition should be null when the attribute is not present");
    }

    /* --------------------------------------------------------------
     *  Parameterized test – normal/edge cases where the method should
     *  simply copy the attribute value (including null) into the model.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] condition=''{0}'' → expected=''{1}'' (name={2})")
    @MethodSource("provideNormalCases")
    void buildCurrentModel_VariousConditions_CopiesValue(String conditionValue, String expectedCondition, String elementName, String description) {
        // GIVEN
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(conditionValue);
        // WHEN
        Model model = ifAction.buildCurrentModel(mockInterpretationContext, elementName, mockAttributes);
        // THEN
        assertNotNull(model, description + " – model should not be null");
        assertTrue(model instanceof IfModel, description + " – model type");
        IfModel ifModel = (IfModel) model;
        assertEquals(expectedCondition, ifModel.getCondition(), description + " – condition must match the attribute value");
    }

    @Test
    void buildCurrentModel_NullAttributes_ThrowsNullPointerException() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ifAction.buildCurrentModel(mockInterpretationContext, "if", nullAttributes), "Passing a null Attributes reference must result in NPE");
    }

    @Test
    void buildCurrentModel_AttributesGetValueThrows_PropagatesException() {
        // GIVEN
        RuntimeException boom = new RuntimeException("boom");
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes), "Exception from Attributes.getValue should propagate");
        assertSame(boom, thrown, "The same RuntimeException instance should be propagated");
    }

    @Test
    void buildCurrentModel_TwoSuccessiveCalls_ReturnDistinctIfModelInstances() {
        // GIVEN
        String condition = "first";
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(condition);
        // WHEN
        Model first = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        Model second = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        // THEN
        assertAll(() -> assertNotNull(first, "First call should return a non‑null model"), () -> assertNotNull(second, "Second call should return a non‑null model"), () -> assertTrue(first instanceof IfModel && second instanceof IfModel, "Both results must be instances of IfModel"), () -> assertNotSame(first, second, "Two successive calls must produce distinct IfModel objects"), () -> assertEquals(condition, ((IfModel) first).getCondition(), "First model must contain the expected condition"), () -> assertEquals(condition, ((IfModel) second).getCondition(), "Second model must contain the expected condition"));
    }
}
