package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefAction_buildCurrentModel_Test {

    private AppenderRefAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        action = new AppenderRefAction();
    }

    @Test
    void buildCurrentModel_ShouldReturnAppenderRefModel_WithCorrectRef() {
        // given
        String expectedRef = "myAppender";
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(expectedRef);
        // when
        Model result = action.buildCurrentModel(mockInterpretationContext, "anyName", mockAttributes);
        // then
        assertNotNull(result, "Resulting model should not be null");
        assertTrue(result instanceof AppenderRefModel, "Resulting model should be an instance of AppenderRefModel");
        AppenderRefModel arm = (AppenderRefModel) result;
        assertEquals(expectedRef, arm.getRef(), "AppenderRefModel.ref should be set to the value from the Attributes");
    }

    @Test
    void buildCurrentModel_ShouldHandleMissingRefAttribute_ReturnsModelWithNullRef() {
        // given
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);
        // when
        Model result = action.buildCurrentModel(mockInterpretationContext, "anyName", mockAttributes);
        // then
        assertNotNull(result, "Resulting model should not be null even when REF attribute is missing");
        assertTrue(result instanceof AppenderRefModel, "Resulting model should still be an AppenderRefModel");
        AppenderRefModel arm = (AppenderRefModel) result;
        assertNull(arm.getRef(), "AppenderRefModel.ref should be null when the REF attribute is not present");
    }

    /**
     * Empty REF value – the attribute exists but its value is an empty string.
     * The method should propagate the empty string to the model.
     */
    @Test
    void buildCurrentModel_ShouldPropagateEmptyRefValue() {
        // given
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("");
        // when
        Model result = action.buildCurrentModel(mockInterpretationContext, "anyName", mockAttributes);
        // then
        assertNotNull(result, "Resulting model should not be null");
        assertTrue(result instanceof AppenderRefModel, "Resulting model should be an instance of AppenderRefModel");
        AppenderRefModel arm = (AppenderRefModel) result;
        assertEquals("", arm.getRef(), "AppenderRefModel.ref should be an empty string when the REF attribute value is empty");
    }

    /**
     * Null Attributes argument – the method dereferences attributes without a null‑check,
     * so a NullPointerException is expected.
     */
    @Test
    void buildCurrentModel_ShouldThrowNullPointerException_WhenAttributesIsNull() {
        // given
        Attributes nullAttributes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(mockInterpretationContext, "anyName", nullAttributes), "Calling buildCurrentModel with a null Attributes should throw NullPointerException");
    }

    /**
     * Attributes.getValue throws a RuntimeException (IllegalStateException).
     * The method does not catch it, so the exception should propagate unchanged.
     */
    @Test
    void buildCurrentModel_ShouldPropagateRuntimeException_FromAttributes() {
        // given
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenThrow(new IllegalStateException("boom"));
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> action.buildCurrentModel(mockInterpretationContext, "anyName", mockAttributes), "Exception from Attributes.getValue should propagate");
        assertEquals("boom", thrown.getMessage(), "Propagated exception should retain the original message");
    }
}
