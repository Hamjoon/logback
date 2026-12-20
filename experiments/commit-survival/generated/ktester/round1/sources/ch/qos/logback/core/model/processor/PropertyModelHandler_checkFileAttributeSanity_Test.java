package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import ch.qos.logback.core.model.*;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_checkFileAttributeSanity_Test {

    /**
     * The handler under test.
     */
    private PropertyModelHandler handler;

    /**
     * Mocked Context – required for the handler's constructor.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked PropertyModel – each test will configure its behaviour.
     */
    @Mock
    private PropertyModel mockPropertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed because we use @Mock fields).
        MockitoAnnotations.openMocks(this);
        // Create a fresh handler for each test.
        handler = new PropertyModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockContext, mockPropertyModel);
    }

    /**
     * Helper that invokes the package‑private method under test.
     */
//     private boolean invokeCheckFileAttributeSanity() {
//         // The method is package‑private, so we can call it directly.
//         return handler.checkFileAttributeSanity(model);
//     }

    /**
     * Provides the two positive scenarios described in the JSON test suite.
     *
     * <p>
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>a human‑readable description (used as the test name),</li>
     *   <li>a mocked {@link PropertyModel} configured according to the case,</li>
     *   <li>the expected boolean result (always {@code true} for this group).</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> provideTrueCases() {
        // Case 1 – file set, others null
        PropertyModel model1 = mock(PropertyModel.class);
        when(model1.getFile()).thenReturn("config.properties");
        when(model1.getName()).thenReturn(null);
        when(model1.getValue()).thenReturn(null);
        when(model1.getResource()).thenReturn(null);
        // Case 2 – file set, others empty strings (treated as empty by OptionHelper)
        PropertyModel model2 = mock(PropertyModel.class);
        when(model2.getFile()).thenReturn("config.properties");
        when(model2.getName()).thenReturn("");
        when(model2.getValue()).thenReturn("");
        when(model2.getResource()).thenReturn("");
        return Stream.of(arguments("File set, others null – should be sane", model1, true), arguments("File set, others empty strings – should be sane", model2, true));
    }

//     @Test
//     void whenFileIsSetAndNameValueResourceAreEmpty_thenSanityIsTrue() {
//         when(mockPropertyModel.getFile()).thenReturn("someFile.properties");
//         when(mockPropertyModel.getName()).thenReturn(null);
//         when(mockPropertyModel.getValue()).thenReturn(null);
//         when(mockPropertyModel.getResource()).thenReturn(null);
//         assertTrue(invokeCheckFileAttributeSanity(mockPropertyModel), "Expected true when only 'file' attribute is non‑empty and the others are empty.");
//     }

//     @Test
//     void whenFileIsEmpty_thenSanityIsFalse() {
//         when(mockPropertyModel.getFile()).thenReturn("");
//         when(mockPropertyModel.getName()).thenReturn(null);
//         when(mockPropertyModel.getValue()).thenReturn(null);
//         when(mockPropertyModel.getResource()).thenReturn(null);
//         assertFalse(invokeCheckFileAttributeSanity(mockPropertyModel), "Expected false when 'file' attribute is empty.");
//     }

//     @Test
//     void whenFileIsSetAndNameIsSet_thenSanityIsFalse() {
//         when(mockPropertyModel.getFile()).thenReturn("someFile.properties");
//         when(mockPropertyModel.getName()).thenReturn("myProp");
//         when(mockPropertyModel.getValue()).thenReturn(null);
//         when(mockPropertyModel.getResource()).thenReturn(null);
//         assertFalse(invokeCheckFileAttributeSanity(mockPropertyModel), "Expected false when both 'file' and 'name' are provided.");
//     }

//     @Test
//     void whenFileIsSetAndValueIsSet_thenSanityIsFalse() {
//         when(mockPropertyModel.getFile()).thenReturn("someFile.properties");
//         when(mockPropertyModel.getName()).thenReturn(null);
//         when(mockPropertyModel.getValue()).thenReturn("someValue");
//         when(mockPropertyModel.getResource()).thenReturn(null);
//         assertFalse(invokeCheckFileAttributeSanity(mockPropertyModel), "Expected false when both 'file' and 'value' are provided.");
//     }

//     @Test
//     void whenFileIsSetAndResourceIsSet_thenSanityIsFalse() {
//         when(mockPropertyModel.getFile()).thenReturn("someFile.properties");
//         when(mockPropertyModel.getName()).thenReturn(null);
//         when(mockPropertyModel.getValue()).thenReturn(null);
//         when(mockPropertyModel.getResource()).thenReturn("classpath:my.properties");
//         assertFalse(invokeCheckFileAttributeSanity(mockPropertyModel), "Expected false when both 'file' and 'resource' are provided.");
//     }

//     @Test
//     void whenAllAttributesAreEmpty_thenSanityIsFalse() {
//         when(mockPropertyModel.getFile()).thenReturn(null);
//         when(mockPropertyModel.getName()).thenReturn(null);
//         when(mockPropertyModel.getValue()).thenReturn(null);
//         when(mockPropertyModel.getResource()).thenReturn(null);
//         assertFalse(invokeCheckFileAttributeSanity(mockPropertyModel), "Expected false when no attribute is supplied.");
//     }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTrueCases")
    void checkFileAttributeSanity_true(String description, PropertyModel model, boolean expected) {
        // Act
        boolean result = handler.checkFileAttributeSanity(model);
        // Assert
        assertEquals(expected, result, description);
    }

    /**
     * Verifies that a {@code null} {@link PropertyModel} leads to a {@link NullPointerException}.
     *
     * <p>
     * The method under test accesses the model's getters without a null‑check, so the
     * expected behaviour is an NPE.
     * </p>
     */
    @Test
    void checkFileAttributeSanity_nullModel() {
        assertThrows(NullPointerException.class, () -> handler.checkFileAttributeSanity(null), "Passing a null PropertyModel should throw NullPointerException.");
    }
}