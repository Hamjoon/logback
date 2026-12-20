package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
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

    private static final String REF_VALUE = "myAppender";

    private AppenderRefAction action;

    private SaxEventInterpretationContext interpretationContext;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the action under test
        action = new AppenderRefAction();
        // Build a real SaxEventInterpretationContext using mocked collaborators
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // No stubbing of mockAttributes here – each test will stub it as needed.
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to help GC and avoid cross‑test contamination
        action = null;
        interpretationContext = null;
        // Mockito @Mock fields are automatically cleared by the extension
    }

    /**
     * Supplies the different attribute scenarios for the parameterized test above.
     *
     * @return a stream of arguments: description, attribute value returned by getValue,
     *         and the expected ref stored in the model.
     */
    private static Stream<Arguments> provideAttributeValues() {
        return Stream.of(// Standard case – non‑empty REF attribute
        Arguments.of("Standard case with non‑empty REF", "myAppender", "myAppender"), // Missing REF attribute – getValue returns null
        Arguments.of("Missing REF attribute (null)", null, null), // Empty string REF attribute – should be stored unchanged
        Arguments.of("Empty string REF attribute", "", ""), // REF attribute containing leading/trailing whitespace – should not be trimmed
        Arguments.of("Whitespace‑preserving REF attribute", "  spacedAppender  ", "  spacedAppender  "));
    }

    @Test
    void buildCurrentModel_setsRefFromAttributes() {
        // GIVEN – mockAttributes returns the standard REF value
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(REF_VALUE);
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "anyName", mockAttributes);
        // THEN
        assertTrue(model instanceof AppenderRefModel, "Returned model should be an AppenderRefModel");
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals(REF_VALUE, arm.getRef(), "AppenderRefModel.ref should match the attribute value");
    }

    @Test
    void buildCurrentModel_handlesMissingRefAttribute() {
        // GIVEN – attribute returns null for the ref attribute
        when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "anyName", mockAttributes);
        // THEN
        assertTrue(model instanceof AppenderRefModel, "Returned model should still be an AppenderRefModel");
        AppenderRefModel arm = (AppenderRefModel) model;
        assertNull(arm.getRef(), "AppenderRefModel.ref should be null when the attribute is missing");
    }

    /**
     * Parameterized test that verifies the REF attribute handling for a variety of
     * input values (including null, empty and whitespace‑containing strings).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideAttributeValues")
    void buildCurrentModel_variousAttributeValues(String description, String attributeValue, String expectedRef) {
        // GIVEN – a fresh mock Attributes that returns the supplied attributeValue
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(attributeValue);
        // WHEN
        Model model = action.buildCurrentModel(interpretationContext, "appender-ref", attrs);
        // THEN
        assertTrue(model instanceof AppenderRefModel, "Returned model should be an AppenderRefModel");
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals(expectedRef, arm.getRef(), "AppenderRefModel.ref should match the attribute value");
    }

    /**
     * Verifies that a {@link NullPointerException} is thrown when both {@code name}
     * and {@code attributes} arguments are {@code null}. The method accesses
     * {@code attributes.getValue(...)} without a null‑check, so the NPE is expected.
     */
    @Test
    void buildCurrentModel_nullNameAndAttributes_throwsNPE() {
        // GIVEN – both name and attributes are null
        String nullName = null;
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, nullName, nullAttributes), "Expected NullPointerException when both name and attributes are null");
    }
}
