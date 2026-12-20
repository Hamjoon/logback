package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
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
class IfAction_buildCurrentModel_Test {

    private IfAction ifAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        ifAction = new IfAction();
    }

    private static Stream<Arguments> nameIndependenceProvider() {
        return Stream.of(Arguments.of("if", "yes"), Arguments.of(null, "no"), Arguments.of("unexpected", "maybe"));
    }

    @Test
    void buildCurrentModel_shouldCreateIfModelWithCondition_whenConditionAttributeIsPresent() {
        // given
        String expectedCondition = "someCondition";
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(expectedCondition);
        // when
        Model result = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        // then
        assertNotNull(result, "Resulting model should not be null");
        assertTrue(result instanceof IfModel, "Resulting model should be an instance of IfModel");
        IfModel ifModel = (IfModel) result;
        assertEquals(expectedCondition, ifModel.getCondition(), "The condition set on the IfModel should match the attribute value");
        // verify that the attribute lookup was performed exactly once
        verify(mockAttributes, times(1)).getValue(IfAction.CONDITION_ATTRIBUTE);
    }

    @Test
    void buildCurrentModel_shouldCreateIfModelWithNullCondition_whenConditionAttributeIsMissing() {
        // given
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(null);
        // when
        Model result = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        // then
        assertNotNull(result, "Resulting model should not be null");
        assertTrue(result instanceof IfModel, "Resulting model should be an instance of IfModel");
        IfModel ifModel = (IfModel) result;
        assertNull(ifModel.getCondition(), "The condition on the IfModel should be null when the attribute is absent");
        verify(mockAttributes, times(1)).getValue(IfAction.CONDITION_ATTRIBUTE);
    }

    /**
     * 1. Condition attribute handling – empty string **
     */
    @Test
    void buildCurrentModel_shouldCreateIfModelWithEmptyCondition_whenConditionAttributeIsEmpty() {
        // given
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn("");
        // when
        Model result = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        // then
        assertNotNull(result);
        assertTrue(result instanceof IfModel);
        IfModel ifModel = (IfModel) result;
        assertEquals("", ifModel.getCondition(), "The condition should be the empty string when the attribute value is empty");
        verify(mockAttributes, times(1)).getValue(IfAction.CONDITION_ATTRIBUTE);
    }

    /**
     * 2. Condition attribute handling – null Attributes argument **
     */
    @Test
    void buildCurrentModel_shouldThrowNullPointerException_whenAttributesIsNull() {
        // given
        Attributes nullAttributes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ifAction.buildCurrentModel(mockInterpretationContext, "if", nullAttributes), "Calling buildCurrentModel with a null Attributes should throw NPE");
    }

    /**
     * 3. Name parameter independence – various name values **
     */
    @ParameterizedTest(name = "[{index}] name=''{0}'' → condition=''{1}''")
    @MethodSource("nameIndependenceProvider")
    void buildCurrentModel_ignoresNameParameter(String name, String conditionValue) {
        // given
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(conditionValue);
        // when
        Model result = ifAction.buildCurrentModel(mockInterpretationContext, name, mockAttributes);
        // then
        assertNotNull(result);
        assertTrue(result instanceof IfModel);
        IfModel ifModel = (IfModel) result;
        assertEquals(conditionValue, ifModel.getCondition(), "Condition must be taken from the attribute regardless of the 'name' argument");
        verify(mockAttributes, times(1)).getValue(IfAction.CONDITION_ATTRIBUTE);
    }

    /**
     * 4. InterpretationContext null handling – the method does not use it **
     */
    @Test
    void buildCurrentModel_worksWhenInterpretationContextIsNull() {
        // given
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn("true");
        // when
        Model result = ifAction.buildCurrentModel(null, "if", mockAttributes);
        // then
        assertNotNull(result);
        assertTrue(result instanceof IfModel);
        IfModel ifModel = (IfModel) result;
        assertEquals("true", ifModel.getCondition(), "Condition should be set correctly even when interpretationContext is null");
        verify(mockAttributes, times(1)).getValue(IfAction.CONDITION_ATTRIBUTE);
    }

    /**
     * 5. Extra unrelated attributes – they must be ignored **
     */
    @Test
    void buildCurrentModel_ignoresUnrelatedAttributes() {
        // given
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn("active");
        // any other attribute request returns a dummy value; this is just to prove it doesn't affect the outcome
        when(mockAttributes.getValue("someOther")).thenReturn("ignored");
        // when
        Model result = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        // then
        assertNotNull(result);
        assertTrue(result instanceof IfModel);
        IfModel ifModel = (IfModel) result;
        assertEquals("active", ifModel.getCondition(), "Only the 'condition' attribute should influence the model");
        // verify that we asked for the correct attribute exactly once
        verify(mockAttributes, times(1)).getValue(IfAction.CONDITION_ATTRIBUTE);
        // we do not care how many times other attributes were queried, but ensure they were not needed
        verify(mockAttributes, never()).getValue("someOther");
    }

    /**
     * 6. Whitespace handling – preserve leading/trailing spaces **
     */
    @Test
    void buildCurrentModel_preservesWhitespaceInCondition() {
        // given
        String spaced = "  foo  ";
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(spaced);
        // when
        Model result = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        // then
        assertNotNull(result);
        assertTrue(result instanceof IfModel);
        IfModel ifModel = (IfModel) result;
        assertEquals(spaced, ifModel.getCondition(), "Whitespace must be preserved exactly as provided");
        verify(mockAttributes, times(1)).getValue(IfAction.CONDITION_ATTRIBUTE);
    }

    /**
     * 7. Control characters handling – keep them unchanged **
     */
    @Test
    void buildCurrentModel_preservesControlCharactersInCondition() {
        // given
        String control = "\n\t";
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(control);
        // when
        Model result = ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes);
        // then
        assertNotNull(result);
        assertTrue(result instanceof IfModel);
        IfModel ifModel = (IfModel) result;
        assertEquals(control, ifModel.getCondition(), "Control characters should be kept as‑is");
        verify(mockAttributes, times(1)).getValue(IfAction.CONDITION_ATTRIBUTE);
    }

    /**
     * 8. Attributes.getValue throws an unchecked exception – it should propagate **
     */
    @Test
    void buildCurrentModel_propagatesRuntimeExceptionFromAttributes() {
        // given
        RuntimeException boom = new RuntimeException("boom");
        when(mockAttributes.getValue(IfAction.CONDITION_ATTRIBUTE)).thenThrow(boom);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ifAction.buildCurrentModel(mockInterpretationContext, "if", mockAttributes), "The RuntimeException from Attributes.getValue must be propagated");
        assertSame(boom, thrown, "The thrown exception should be the original one");
    }
}
