package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Stack;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_addSubstitutionProperty_Test {

    @Mock
    Context mockContext;

    @Mock
    VariableSubstitutionsHelper mockVariableSubstitutionsHelper;

    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create the object under test with a mocked Context.
        mic = new ModelInterpretationContext(mockContext);
        // Replace the real VariableSubstitutionsHelper with our mock.
        injectVariableSubstitutionsHelper(mic, mockVariableSubstitutionsHelper);
    }

    @AfterEach
    void teardownAfterEach() {
        mic = null;
        // Mockito will clean up its mocks automatically.
    }

    /**
     * Helper that injects the {@link VariableSubstitutionsHelper} mock into the
     * {@link ModelInterpretationContext} instance via reflection.
     */
    private void injectVariableSubstitutionsHelper(ModelInterpretationContext target, VariableSubstitutionsHelper helper) throws Exception {
        Field field = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        field.setAccessible(true);
        field.set(target, helper);
    }

    @Test
    void addSubstitutionProperty_delegatesToVariableSubstitutionsHelper() {
        // Given
        String key = "someKey";
        String value = "someValue";
        // When
        mic.addSubstitutionProperty(key, value);
        // Then – the helper must be invoked exactly once with the same arguments.
        verify(mockVariableSubstitutionsHelper, times(1)).addSubstitutionProperty(eq(key), eq(value));
    }

    @Test
    void addSubstitutionProperty_handlesNullArguments() {
        // Given
        String key = null;
        String value = null;
        // When
        mic.addSubstitutionProperty(key, value);
        // Then – the helper receives the nulls (no exception is thrown by the
        //         context itself; any validation is delegated to the helper).
        verify(mockVariableSubstitutionsHelper, times(1)).addSubstitutionProperty(isNull(), isNull());
    }

    @Test
    void testAddSubstitutionProperty_NullHelperThrowsNPE() throws Exception {
        // Arrange – replace the helper with a literal null via reflection.
        Field field = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        field.setAccessible(true);
        field.set(mic, null);
        // Act & Assert – a NullPointerException must be thrown when the method
        //                 tries to delegate to a null helper.
        assertThrows(NullPointerException.class, () -> mic.addSubstitutionProperty("anyKey", "anyValue"));
    }

    @Test
    void testAddSubstitutionProperty_NullKeyThrowsIllegalArgumentException() {
        // Arrange – configure the mock to throw IllegalArgumentException for a null key.
        doThrow(new IllegalArgumentException("key cannot be null")).when(mockVariableSubstitutionsHelper).addSubstitutionProperty(isNull(), anyString());
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mic.addSubstitutionProperty(null, "validValue"));
        assertEquals("key cannot be null", ex.getMessage());
    }

    @Test
    void testAddSubstitutionProperty_EmptyKeyThrowsIllegalArgumentException() {
        // Arrange – configure the mock to throw IllegalArgumentException for an empty key.
        doThrow(new IllegalArgumentException("key cannot be empty")).when(mockVariableSubstitutionsHelper).addSubstitutionProperty(eq(""), anyString());
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mic.addSubstitutionProperty("", "validValue"));
        assertEquals("key cannot be empty", ex.getMessage());
    }

    @Test
    void testAddSubstitutionProperty_NullValueThrowsIllegalArgumentException() {
        // Arrange – configure the mock to throw IllegalArgumentException for a null value.
        doThrow(new IllegalArgumentException("value cannot be null")).when(mockVariableSubstitutionsHelper).addSubstitutionProperty(anyString(), isNull());
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mic.addSubstitutionProperty("validKey", null));
        assertEquals("value cannot be null", ex.getMessage());
    }
}
