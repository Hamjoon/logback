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

    private AppenderAction action;

    @Mock
    private SaxEventInterpretationContext // not used inside the method but required by signature
    interpretationContext;

    @Mock
    private Attributes attributes;

    @BeforeEach
    void setupBeforeEach() {
        // AppenderAction has a no‑arg constructor (inherited from BaseModelAction)
        action = new AppenderAction();
        // Stub attribute values – the constants are defined in BaseModelAction (via Action)
        when(attributes.getValue(BaseModelAction.CLASS_ATTRIBUTE)).thenReturn("com.example.MyAppender");
        when(attributes.getValue(BaseModelAction.NAME_ATTRIBUTE)).thenReturn("myAppender");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(attributes, interpretationContext);
    }

    @Test
    void buildCurrentModelCreatesAppenderModelWithCorrectValues() {
        // GIVEN – already prepared in @BeforeEach
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "someName", attributes);
        // THEN
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof AppenderModel, "The model should be an instance of AppenderModel");
        AppenderModel appenderModel = (AppenderModel) model;
        assertEquals("com.example.MyAppender", appenderModel.getClassName(), "AppenderModel should contain the class name from the attributes");
        assertEquals("myAppender", appenderModel.getName(), "AppenderModel should contain the name from the attributes");
    }

    /**
     * {@code buildCurrentModel} dereferences the {@link Attributes} argument
     * (calls {@code getValue(...)}) without a null‑check. Supplying {@code null}
     * must therefore result in a {@link NullPointerException}.
     *
     * This test directly passes {@code null} for the {@code attributes} parameter
     * and asserts that the expected exception is thrown.
     */
    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "anyName", nullAttributes), "Calling buildCurrentModel with a null Attributes object should throw NullPointerException");
    }
}
