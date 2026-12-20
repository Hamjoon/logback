package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusListenerAction_buildCurrentModel_Test {

    private StatusListenerAction action;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    private SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create the action under test.
        action = new StatusListenerAction();
        // Build a minimal interpretation context – the concrete implementation does not
        // affect the behaviour of buildCurrentModel, but the constructor requires non‑null
        // arguments.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Provides edge‑case values for the "class" attribute.
     *
     * <ul>
     *   <li>Empty string</li>
     *   <li>String with leading/trailing whitespace</li>
     *   <li>Very long string (1000 characters)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> edgeCaseProvider() {
        String empty = "";
        String whitespace = "  com.example.Listener  ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('A');
        }
        String longString = sb.toString();
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(empty, empty), org.junit.jupiter.params.provider.Arguments.of(whitespace, whitespace), org.junit.jupiter.params.provider.Arguments.of(longString, longString));
    }

    @Test
    void buildCurrentModel_setsClassNameFromAttributes() {
        // GIVEN
        final String expectedClassName = "com.example.MyStatusListener";
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // WHEN
        Model result = action.buildCurrentModel(interpretationContext, "statusListener", mockAttributes);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof StatusListenerModel, "The returned model should be an instance of StatusListenerModel");
        StatusListenerModel statusListenerModel = (StatusListenerModel) result;
        assertEquals(expectedClassName, statusListenerModel.getClassName(), "The class name stored in the model must match the attribute value");
        // Verify that the attribute lookup was performed exactly once with the correct key.
        verify(mockAttributes, times(1)).getValue("class");
        verifyNoMoreInteractions(mockAttributes);
    }

    @Test
    void buildCurrentModel_classAttributeMissing_returnsModelWithNullClassName() {
        // GIVEN – the "class" attribute returns null
        when(mockAttributes.getValue("class")).thenReturn(null);
        // WHEN
        Model result = action.buildCurrentModel(interpretationContext, "statusListener", mockAttributes);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof StatusListenerModel);
        StatusListenerModel model = (StatusListenerModel) result;
        assertNull(model.getClassName(), "When the attribute value is null the model's className should be null");
        verify(mockAttributes).getValue("class");
        verifyNoMoreInteractions(mockAttributes);
    }

    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        // GIVEN a null Attributes reference
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "statusListener", nullAttributes), "Passing a null Attributes object must result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] class attribute value = \"{0}\"")
    @MethodSource("edgeCaseProvider")
    void buildCurrentModel_edgeCases(String attributeValue, String expectedClassName) {
        // GIVEN
        when(mockAttributes.getValue("class")).thenReturn(attributeValue);
        // WHEN
        Model result = action.buildCurrentModel(interpretationContext, "statusListener", mockAttributes);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof StatusListenerModel);
        StatusListenerModel model = (StatusListenerModel) result;
        assertEquals(expectedClassName, model.getClassName(), "The model should store the exact attribute value without modification");
        verify(mockAttributes).getValue("class");
        verifyNoMoreInteractions(mockAttributes);
    }

    @Test
    void buildCurrentModel_ignoresUnrelatedAttributes() {
        // GIVEN – "class" returns null, but another attribute is present
        when(mockAttributes.getValue("class")).thenReturn(null);
        // The following stub is unnecessary for the method under test and caused an
        // UnnecessaryStubbingException. It has been removed because the method should
        // ignore unrelated attributes without querying them.
        // when(mockAttributes.getValue("level")).thenReturn("DEBUG");
        // WHEN
        Model result = action.buildCurrentModel(interpretationContext, "statusListener", mockAttributes);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof StatusListenerModel);
        StatusListenerModel model = (StatusListenerModel) result;
        assertNull(model.getClassName(), "Class name should stay null when the 'class' attribute is missing");
        // Verify that only the expected key is queried; the method does not ask for "level"
        verify(mockAttributes).getValue("class");
        verifyNoMoreInteractions(mockAttributes);
    }

    @Test
    void buildCurrentModel_attributesThrowsRuntimeException_propagatesIt() {
        // GIVEN – mock throws when getValue("class") is called
        when(mockAttributes.getValue("class")).thenThrow(new IllegalStateException("attributes broken"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> action.buildCurrentModel(interpretationContext, "statusListener", mockAttributes), "The method should not catch runtime exceptions from Attributes");
        assertEquals("attributes broken", ex.getMessage());
        verify(mockAttributes).getValue("class");
        verifyNoMoreInteractions(mockAttributes);
    }

    @Test
    void buildCurrentModel_nullNameArgument_stillCreatesModel() {
        // GIVEN
        final String expectedClassName = "com.example.Listener";
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // WHEN – name argument is null
        Model result = action.buildCurrentModel(interpretationContext, null, mockAttributes);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof StatusListenerModel);
        StatusListenerModel model = (StatusListenerModel) result;
        assertEquals(expectedClassName, model.getClassName(), "Even with a null name argument the class attribute must be copied");
        verify(mockAttributes).getValue("class");
        verifyNoMoreInteractions(mockAttributes);
    }
}
