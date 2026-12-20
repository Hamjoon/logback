package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyModel_setFile_Test {

    @Test
    @DisplayName("setFile should store the provided file path")
    void testSetFileStoresValue() {
        // given
        PropertyModel propertyModel = new PropertyModel();
        String expectedFile = "config/logback.xml";
        // when
        propertyModel.setFile(expectedFile);
        // then
        assertEquals(expectedFile, propertyModel.getFile(), "The file field should contain the value passed to setFile");
    }

    @Test
    @DisplayName("setFile should overwrite an existing file value")
    void testSetFileOverridesPreviousValue() {
        // given
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setFile("first.xml");
        String newFile = "second.xml";
        // when
        propertyModel.setFile(newFile);
        // then
        assertEquals(newFile, propertyModel.getFile(), "The file field should be updated to the most recent value");
    }

    @Test
    @DisplayName("setFile should accept null values")
    void testSetFileWithNull() {
        // given
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setFile("not-null.xml");
        // when
        propertyModel.setFile(null);
        // then
        assertNull(propertyModel.getFile(), "The file field should be null after setting a null value");
    }

    @Test
    @DisplayName("setFile should not affect other properties")
    void testSetFileDoesNotImpactOtherFields() {
        // given
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setName("myProp");
        propertyModel.setValue("myValue");
        propertyModel.setScopeStr("context");
        propertyModel.setResource("someResource");
        propertyModel.setFile("initial.xml");
        // when
        propertyModel.setFile("updated.xml");
        // then
        assertEquals("myProp", propertyModel.getName(), "Name should remain unchanged");
        assertEquals("myValue", propertyModel.getValue(), "Value should remain unchanged");
        assertEquals("context", propertyModel.getScopeStr(), "ScopeStr should remain unchanged");
        assertEquals("someResource", propertyModel.getResource(), "Resource should remain unchanged");
        assertEquals("updated.xml", propertyModel.getFile(), "File should be updated");
    }

    /**
     * Parameterized test covering edge‑case inputs: {@code null}, empty string,
     * and strings consisting only of whitespace.
     *
     * The expected behaviour is that the internal {@code file} field reflects
     * exactly the value supplied (including empty or whitespace‑only strings).
     */
    @ParameterizedTest(name = "setFile should store \"{0}\" correctly")
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "\t\n" })
    @DisplayName("setFile should store null, empty and whitespace strings as‑is")
    void testSetFileEdgeCases(String input) {
        // given
        PropertyModel propertyModel = new PropertyModel();
        // when
        propertyModel.setFile(input);
        // then
        assertEquals(input, propertyModel.getFile(), "The file field should contain the exact value passed to setFile");
    }
}