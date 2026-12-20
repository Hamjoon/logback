package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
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
class SerializeModelAction_buildCurrentModel_Test {

    private SerializeModelAction action;

    @Mock
    private SaxEventInterpretationContext interpretationContext;

    @Mock
    private Attributes attributes;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the action under test
        action = new SerializeModelAction();
        // Mockito @Mock fields are already initialised by the extension
    }

    /**
     * Supplies the arguments for {@link #buildCurrentModel_VariousFileAttributeValues}.
     * Each argument consists of the value to be returned by {@code attributes.getValue("file")}
     * and a short description used only for readability.
     */
    private static Stream<Arguments> provideAttributesScenarios() {
        return Stream.of(// non‑empty file attribute
        Arguments.of("/tmp/model.xml", "non‑empty"), // empty string file attribute
        Arguments.of("", "empty"), // null file attribute (attribute missing or value null)
        Arguments.of(null, "null"), // null file attribute but another attribute present – should be ignored
        Arguments.of(null, "other"));
    }

    @Test
    void buildCurrentModel_ShouldCreateSerializeModelModel_WithFileAttributeSet() {
        // given
        final String expectedFile = "target/config.xml";
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("file")).thenReturn(expectedFile);
        // when
        Model result = action.buildCurrentModel(interpretationContext, "anyName", attributes);
        // then
        assertNotNull(result, "Resulting model should not be null");
        assertTrue(result instanceof SerializeModelModel, "Result should be an instance of SerializeModelModel");
        SerializeModelModel serializeModelModel = (SerializeModelModel) result;
        assertEquals(expectedFile, serializeModelModel.getFile(), "The file attribute should be set on the SerializeModelModel");
    }

    /**
     * Parameterised test covering the four scenarios where {@code attributes}
     * is non‑null:
     * <ul>
     *   <li>non‑empty file value</li>
     *   <li>empty string file value</li>
     *   <li>null file value</li>
     *   <li>file value null while other attributes are present (should be ignored)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => fileValue={0}, expected={0}")
    @MethodSource("provideAttributesScenarios")
    void buildCurrentModel_VariousFileAttributeValues(String fileValue, String description) {
        // given
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("file")).thenReturn(fileValue);
        // No stubbing for other attributes – they are irrelevant for the method under test
        // when
        Model result = action.buildCurrentModel(null, "serialize", attributes);
        // then
        assertNotNull(result, "Result should never be null");
        assertTrue(result instanceof SerializeModelModel, "Result must be a SerializeModelModel instance");
        SerializeModelModel model = (SerializeModelModel) result;
        assertEquals(fileValue, model.getFile(), "The model's file property should match the attribute value (including null/empty)");
    }

    /**
     * Verifies that passing a {@code null} {@link Attributes} reference leads to a
     * {@link NullPointerException}. The method unconditionally calls
     * {@code attributes.getValue(...)} and therefore cannot handle a null reference.
     */
    @Test
    void buildCurrentModel_NullAttributes_ShouldThrowNPE() {
        // given
        Attributes nullAttributes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(null, "serialize", nullAttributes), "Calling buildCurrentModel with a null Attributes should throw NullPointerException");
    }
}
