package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerAction_buildCurrentModel_Test {

    private StatusListenerAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test method
        action = new StatusListenerAction();
    }

    @Test
    void buildCurrentModel_setsClassNameWhenAttributePresent() {
        // given
        final String expectedClassName = "com.example.MyStatusListener";
        // The constant name used by BaseModelAction for the class attribute is "class".
        // We stub the Attributes mock to return the expected value for that key.
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // when
        Model model = action.buildCurrentModel(mockInterpretationContext, "statusListener", mockAttributes);
        // then
        assertNotNull(model, "Model should not be null");
        assertTrue(model instanceof StatusListenerModel, "Returned model should be an instance of StatusListenerModel");
        StatusListenerModel statusListenerModel = (StatusListenerModel) model;
        assertEquals(expectedClassName, statusListenerModel.getClassName(), "Class name should be set from the attribute value");
    }

    @Test
    void buildCurrentModel_returnsModelWithNullClassNameWhenAttributeMissing() {
        // given
        // Simulate missing "class" attribute by returning null
        when(mockAttributes.getValue("class")).thenReturn(null);
        // when
        Model model = action.buildCurrentModel(mockInterpretationContext, "statusListener", mockAttributes);
        // then
        assertNotNull(model, "Model should not be null even when attribute is missing");
        assertTrue(model instanceof StatusListenerModel, "Returned model should still be an instance of StatusListenerModel");
        StatusListenerModel statusListenerModel = (StatusListenerModel) model;
        assertNull(statusListenerModel.getClassName(), "Class name should be null when the attribute is not provided");
    }

    @Test
    void buildCurrentModel_storesEmptyStringWhenAttributeIsEmpty() {
        // given
        when(mockAttributes.getValue("class")).thenReturn("");
        // when
        Model model = action.buildCurrentModel(mockInterpretationContext, "statusListener", mockAttributes);
        // then
        assertNotNull(model, "Model should not be null");
        assertTrue(model instanceof StatusListenerModel, "Returned model should be an instance of StatusListenerModel");
        StatusListenerModel statusListenerModel = (StatusListenerModel) model;
        assertEquals("", statusListenerModel.getClassName(), "Class name should be the empty string when attribute value is empty");
    }

    @Test
    void buildCurrentModel_worksWhenInterpretationContextIsNull() {
        // given
        final String expectedClassName = "any.Class";
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // when
        Model model = action.buildCurrentModel(null, "statusListener", mockAttributes);
        // then
        assertNotNull(model, "Model should not be null even if interpretationContext is null");
        assertTrue(model instanceof StatusListenerModel, "Returned model should be an instance of StatusListenerModel");
        StatusListenerModel statusListenerModel = (StatusListenerModel) model;
        assertEquals(expectedClassName, statusListenerModel.getClassName(), "Class name should be set correctly despite null interpretationContext");
    }

    @Test
    void buildCurrentModel_worksWhenElementNameIsNull() {
        // given
        final String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // when
        Model model = action.buildCurrentModel(mockInterpretationContext, null, mockAttributes);
        // then
        assertNotNull(model, "Model should not be null even if element name is null");
        assertTrue(model instanceof StatusListenerModel, "Returned model should be an instance of StatusListenerModel");
        StatusListenerModel statusListenerModel = (StatusListenerModel) model;
        assertEquals(expectedClassName, statusListenerModel.getClassName(), "Class name should be set correctly despite null element name");
    }
}
