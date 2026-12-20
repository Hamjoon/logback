package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderAction_buildCurrentModel_Test {

    private AppenderAction appenderAction;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test method
        appenderAction = new AppenderAction();
    }

    @Test
    void buildCurrentModel_populatesAppenderModelFields(@Mock SaxEventInterpretationContext mockContext, @Mock Attributes mockAttributes) {
        // ----- GIVEN -----------------------------------------------------------
        // Mock the attribute values that the method expects
        when(mockAttributes.getValue("class")).thenReturn("ch.qos.logback.core.ConsoleAppender");
        when(mockAttributes.getValue("name")).thenReturn("consoleAppender");
        // ----- WHEN ------------------------------------------------------------
        Model result = appenderAction.buildCurrentModel(mockContext, "ignoredElementName", mockAttributes);
        // ----- THEN ------------------------------------------------------------
        assertNotNull(result, "The method should never return null");
        assertTrue(result instanceof AppenderModel, "Result should be an instance of AppenderModel");
        AppenderModel appenderModel = (AppenderModel) result;
        assertEquals("ch.qos.logback.core.ConsoleAppender", appenderModel.getClassName(), "AppenderModel.className must match the 'class' attribute value");
        assertEquals("consoleAppender", appenderModel.getName(), "AppenderModel.name must match the 'name' attribute value");
    }

    @Test
    void buildCurrentModel_handlesMissingAttributesGracefully(@Mock SaxEventInterpretationContext mockContext, @Mock Attributes mockAttributes) {
        // ----- GIVEN -----------------------------------------------------------
        // Return null for both attributes to simulate missing values
        when(mockAttributes.getValue("class")).thenReturn(null);
        when(mockAttributes.getValue("name")).thenReturn(null);
        // ----- WHEN ------------------------------------------------------------
        Model result = appenderAction.buildCurrentModel(mockContext, "ignored", mockAttributes);
        // ----- THEN ------------------------------------------------------------
        assertNotNull(result, "Even with missing attributes the method should return a model");
        assertTrue(result instanceof AppenderModel, "Result should still be an AppenderModel");
        AppenderModel appenderModel = (AppenderModel) result;
        assertNull(appenderModel.getClassName(), "Class name should be null when attribute is missing");
        assertNull(appenderModel.getName(), "Name should be null when attribute is missing");
    }

    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException(@Mock SaxEventInterpretationContext mockContext) {
        // ----- GIVEN -----------------------------------------------------------
        // Attributes argument is deliberately set to null to trigger NPE
        Attributes nullAttributes = null;
        // ----- WHEN & THEN ----------------------------------------------------
        // The method should attempt to call getValue on the null reference,
        // resulting in a NullPointerException.
        assertThrows(NullPointerException.class, () -> appenderAction.buildCurrentModel(mockContext, "sampleAppender", nullAttributes), "Expected NullPointerException when Attributes argument is null");
    }
}
