package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.of;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class PropertyModel_setFile_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no state leaks between tests.
        propertyModel = null;
    }

    /**
     * Provides a variety of file strings, covering normal, empty,
     * whitespace‑only, relative paths, special characters and Unicode.
     */
    static Stream<Arguments> fileValuesProvider() {
        return Stream.of(of("config.xml"), // empty string
        of(""), // whitespace only
        of("   "), // relative path with separators
        of("dir/subdir/file.cfg"), // special characters
        of("!@#$%^&*()_+"), // non‑ASCII Unicode characters
        of("文件配置.xml"));
    }

    @Test
    void setFile_assignsGivenValue() {
        // given
        String expectedFile = "config.xml";
        // when
        propertyModel.setFile(expectedFile);
        // then
        assertEquals(expectedFile, propertyModel.getFile(), "The file property should be set to the value passed to setFile()");
    }

    @Test
    void setFile_allowsNullValue() {
        // given
        String expectedFile = null;
        // when
        propertyModel.setFile(expectedFile);
        // then
        assertNull(propertyModel.getFile(), "The file property should be null when setFile(null) is invoked");
    }

    @Test
    void setFile_doesNotAffectOtherProperties() {
        // given
        String fileValue = "app.properties";
        String value = "someValue";
        String scope = "context";
        String resource = "classpath:default.xml";
        propertyModel.setValue(value);
        propertyModel.setScopeStr(scope);
        propertyModel.setResource(resource);
        // when
        propertyModel.setFile(fileValue);
        // then
        assertEquals(fileValue, propertyModel.getFile(), "File should be set correctly");
        assertEquals(value, propertyModel.getValue(), "Value should remain unchanged");
        assertEquals(scope, propertyModel.getScopeStr(), "ScopeStr should remain unchanged");
        assertEquals(resource, propertyModel.getResource(), "Resource should remain unchanged");
    }

    @ParameterizedTest(name = "[{index}] setFile(''{0}'' )")
    @MethodSource("fileValuesProvider")
    void setFile_assignsVariousValues(String file) {
        // when
        propertyModel.setFile(file);
        // then
        assertEquals(file, propertyModel.getFile(), "The file property should be stored exactly as supplied");
    }

    @Test
    void setFile_overwritesPreviousValue() {
        // first assignment
        propertyModel.setFile("initial.properties");
        assertEquals("initial.properties", propertyModel.getFile(), "Initial value should be stored");
        // second assignment – should replace the first one
        propertyModel.setFile("updated.properties");
        assertEquals("updated.properties", propertyModel.getFile(), "The second call must overwrite the previous file value");
    }

    @Test
    void setFile_sameValueDoesNotChangeOtherProperties() {
        // initialise other fields
        propertyModel.setValue("val");
        propertyModel.setScopeStr("scope");
        propertyModel.setResource("res");
        propertyModel.setFile("same.txt");
        // capture the current state of the other properties
        String currentValue = propertyModel.getValue();
        String currentScope = propertyModel.getScopeStr();
        String currentResource = propertyModel.getResource();
        // re‑assign the same file value
        propertyModel.setFile("same.txt");
        // verify that nothing else changed
        assertEquals("same.txt", propertyModel.getFile(), "File should remain the same after re‑assigning the identical value");
        assertEquals(currentValue, propertyModel.getValue(), "Value should stay unchanged when the same file is set again");
        assertEquals(currentScope, propertyModel.getScopeStr(), "ScopeStr should stay unchanged when the same file is set again");
        assertEquals(currentResource, propertyModel.getResource(), "Resource should stay unchanged when the same file is set again");
    }
}
