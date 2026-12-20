package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyModel_setResource_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help garbage collection and make sure the reference is cleared
        propertyModel = null;
    }

    @Test
    @DisplayName("setResource should store the provided string and be retrievable via getResource")
    void setResource_storesValue() {
        // given
        String expectedResource = "classpath:my-config.xml";
        // when
        propertyModel.setResource(expectedResource);
        // then
        assertEquals(expectedResource, propertyModel.getResource(), "The resource set should be returned by getResource()");
    }

    @Test
    @DisplayName("setResource should accept null values")
    void setResource_allowsNull() {
        // given
        String expectedResource = null;
        // when
        propertyModel.setResource(expectedResource);
        // then
        assertNull(propertyModel.getResource(), "getResource() should return null after setting a null resource");
    }

    @Test
    @DisplayName("setResource overwrites a previously set value")
    void setResource_overwritesPreviousValue() {
        // first call – set an initial value
        propertyModel.setResource("old.txt");
        assertEquals("old.txt", propertyModel.getResource(), "Initial value should be stored correctly");
        // second call – overwrite with a new value
        propertyModel.setResource("newResource.yml");
        // verify that the getter reflects the latest value
        assertEquals("newResource.yml", propertyModel.getResource(), "The most recent value should overwrite the previous one");
    }

    @ParameterizedTest(name = "[{index}] setResource with ''{0}''")
    @ValueSource(strings = { "" })
    @DisplayName("setResource should store empty strings exactly as‑is")
    void setResource_acceptsEmptyString(String input) {
        // when
        propertyModel.setResource(input);
        // then
        assertEquals(input, propertyModel.getResource(), "Empty string should be stored and returned unchanged");
    }

    @ParameterizedTest(name = "[{index}] setResource with whitespace ''{0}''")
    @ValueSource(strings = { "   ", "\t", "\n" })
    @DisplayName("setResource should preserve whitespace‑only strings")
    void setResource_preservesWhitespace(String input) {
        // when
        propertyModel.setResource(input);
        // then
        assertEquals(input, propertyModel.getResource(), "Whitespace‑only strings must be preserved without trimming");
    }

    @ParameterizedTest(name = "[{index}] setResource with special characters ''{0}''")
    @ValueSource(strings = { "!@#$%^&*()_+-=[]{}|;':,.<>?" })
    @DisplayName("setResource should store special‑character strings unchanged")
    void setResource_storesSpecialCharacters(String input) {
        // when
        propertyModel.setResource(input);
        // then
        assertEquals(input, propertyModel.getResource(), "Special characters should be stored exactly as provided");
    }

    @ParameterizedTest(name = "[{index}] setResource with null")
    @NullSource
    @DisplayName("setResource should handle null via parameterized test")
    void setResource_parameterizedNull(String input) {
        // when
        propertyModel.setResource(input);
        // then
        assertNull(propertyModel.getResource(), "Getter must return null when null is set");
    }

    @ParameterizedTest(name = "[{index}] setResource with normal values")
    @CsvSource({ "config.xml, config.xml", "classpath:my-config.xml, classpath:my-config.xml", "file:/tmp/test.properties, file:/tmp/test.properties" })
    @DisplayName("setResource should correctly store typical non‑null strings")
    void setResource_normalValues(String input, String expected) {
        // when
        propertyModel.setResource(input);
        // then
        assertEquals(expected, propertyModel.getResource(), "Getter should return the exact string that was set");
    }
}