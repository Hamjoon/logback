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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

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

    private static Stream<Arguments> provideTypicalRefValues() {
        return Stream.of(// standard non‑empty value
        Arguments.of("FILE"), // edge case: empty string
        Arguments.of(""));
    }

    @Test
    void buildCurrentModel_shouldCreateAppenderRefModelWithCorrectRef() {
        // GIVEN
        final String expectedRef = "myAppender";
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(expectedRef);
        // WHEN
        Model result = action.buildCurrentModel(mockInterpretationContext, "someElement", mockAttributes);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof AppenderRefModel, "The returned model should be an instance of AppenderRefModel");
        AppenderRefModel appenderRefModel = (AppenderRefModel) result;
        assertEquals(expectedRef, appenderRefModel.getRef(), "The ref property of the AppenderRefModel should match the attribute value");
        // Verify that the attribute lookup was performed exactly once
        verify(mockAttributes, times(1)).getValue(JoranConstants.REF_ATTRIBUTE);
    }

    @Test
    void buildCurrentModel_shouldHandleMissingRefAttributeGracefully() {
        // GIVEN
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);
        // WHEN
        Model result = action.buildCurrentModel(mockInterpretationContext, "someElement", mockAttributes);
        // THEN
        assertNotNull(result, "The returned model should not be null even when ref attribute is missing");
        assertTrue(result instanceof AppenderRefModel, "The returned model should still be an AppenderRefModel");
        AppenderRefModel appenderRefModel = (AppenderRefModel) result;
        assertNull(appenderRefModel.getRef(), "The ref property should be null when the attribute is absent");
        verify(mockAttributes, times(1)).getValue(JoranConstants.REF_ATTRIBUTE);
    }

    /**
     * Parameterized test for the "typical usage" group.
     * Covers both a normal REF value and an empty string REF.
     */
    @ParameterizedTest(name = "[{index}] ref=\"{0}\" → expected model.ref=\"{0}\"")
    @MethodSource("provideTypicalRefValues")
    void buildCurrentModel_typicalUsage(String refValue) {
        // GIVEN
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(refValue);
        // WHEN
        Model result = action.buildCurrentModel(mockInterpretationContext, "appender-ref", mockAttributes);
        // THEN
        assertNotNull(result, "Resulting model must not be null");
        assertTrue(result instanceof AppenderRefModel, "Result should be an instance of AppenderRefModel");
        AppenderRefModel model = (AppenderRefModel) result;
        assertEquals(refValue, model.getRef(), "AppenderRefModel.ref should match the attribute value");
        verify(mockAttributes, times(1)).getValue(JoranConstants.REF_ATTRIBUTE);
    }

    /**
     * Test that a {@link NullPointerException} is thrown when {@code Attributes} is {@code null}.
     */
    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(mockInterpretationContext, "appender-ref", nullAttributes), "Calling buildCurrentModel with null Attributes should throw NPE");
    }

    /**
     * Verify that passing a {@code null} interpretation context does not affect model creation.
     */
    @Test
    void buildCurrentModel_nullInterpretationContext_ignoresArgument() {
        // GIVEN
        final String expectedRef = "CONSOLE";
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(expectedRef);
        // WHEN
        Model result = action.buildCurrentModel(null, "appender-ref", mockAttributes);
        // THEN
        assertNotNull(result, "Model should still be created when interpretationContext is null");
        assertTrue(result instanceof AppenderRefModel, "Result should be an AppenderRefModel");
        AppenderRefModel model = (AppenderRefModel) result;
        assertEquals(expectedRef, model.getRef(), "Ref should be set correctly even when interpretationContext is null");
        verify(mockAttributes, times(1)).getValue(JoranConstants.REF_ATTRIBUTE);
    }
}
