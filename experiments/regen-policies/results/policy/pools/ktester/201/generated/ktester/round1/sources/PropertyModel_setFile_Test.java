package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyModel_setFile_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference
        propertyModel = null;
    }

    /**
     * Provides test data for the basic behaviour of {@code setFile}.
     * <p>
     * The last boolean indicates whether we need to verify that
     * other fields stay unchanged (the special case from the JSON spec).
     * </p>
     */
    private static Stream<Arguments> provideSetFileBasicBehavior() {
        return Stream.of(// normal non‑null file name
        Arguments.of("Set a normal non‑null file name", "config.properties", "config.properties", false), // empty string
        Arguments.of("Set empty string as file name", "", "", false), // null value
        Arguments.of("Set null as file name", null, null, false), // very long path
        Arguments.of("Set a long file path", "a/very/long/path/that/contains/many/segments/and/characters/filename.ext", "a/very/long/path/that/contains/many/segments/and/characters/filename.ext", false), // ensure only file field changes
        Arguments.of("Only file field should be modified", "config.properties", "unchanged", true));
    }

    @Test
    void setFile_assignsGivenValue() {
        // given
        String expectedFile = "config/logback.xml";
        // when
        propertyModel.setFile(expectedFile);
        // then
        assertEquals(expectedFile, propertyModel.getFile(), "The file property should be set to the provided value");
    }

    @Test
    void setFile_allowsNullValue() {
        // given
        String expectedFile = null;
        // when
        propertyModel.setFile(expectedFile);
        // then
        assertNull(propertyModel.getFile(), "The file property should be null when set with a null value");
    }

    @Test
    void setFile_doesNotAffectOtherProperties() {
        // given
        propertyModel.setName("myProp");
        propertyModel.setValue("myValue");
        propertyModel.setScopeStr("context");
        propertyModel.setResource("someResource");
        String newFile = "newFile.txt";
        // when
        propertyModel.setFile(newFile);
        // then
        assertEquals("myProp", propertyModel.getName());
        assertEquals("myValue", propertyModel.getValue());
        assertEquals("context", propertyModel.getScopeStr());
        assertEquals("someResource", propertyModel.getResource());
        assertEquals(newFile, propertyModel.getFile());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSetFileBasicBehavior")
    void setFile_basicBehavior(String description, String inputFile, Object expected, boolean checkOtherFields) {
        if (checkOtherFields) {
            // Arrange: set other properties to known values
            propertyModel.setResource("initialResource");
            propertyModel.setScopeStr("initialScope");
            propertyModel.setValue("initialValue");
            // Act
            propertyModel.setFile(inputFile);
            // Assert: file is updated, others stay the same
            assertEquals(inputFile, propertyModel.getFile(), "File should be set to the provided value");
            assertEquals("initialResource", propertyModel.getResource(), "Resource must remain unchanged");
            assertEquals("initialScope", propertyModel.getScopeStr(), "ScopeStr must remain unchanged");
            assertEquals("initialValue", propertyModel.getValue(), "Value must remain unchanged");
        } else {
            // Simple case: just verify the getter returns what we set
            propertyModel.setFile(inputFile);
            assertEquals(expected, propertyModel.getFile(), "Getter should return the value supplied to setFile");
        }
    }

    @Test
    void setFile_onNullInstance_throwsNullPointerException() {
        // given
        PropertyModel nullModel = null;
        String file = "config.properties";
        // when / then
        assertThrows(NullPointerException.class, () -> nullModel.setFile(file), "Calling setFile on a null reference should throw NullPointerException");
    }
}
