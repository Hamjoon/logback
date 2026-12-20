package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyModel_getScopeStr_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh instance of PropertyModel for each test
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference
        propertyModel = null;
    }

    @Test
    void getScopeStr_returnsValueSetViaSetter() {
        // GIVEN
        String expectedScope = "context";
        propertyModel.setScopeStr(expectedScope);
        // WHEN
        String actualScope = propertyModel.getScopeStr();
        // THEN
        assertEquals(expectedScope, actualScope, "getScopeStr() should return the value previously set by setScopeStr()");
    }

    @Test
    void getScopeStr_returnsNullWhenNotSet() {
        // GIVEN – no call to setScopeStr()
        // WHEN
        String actualScope = propertyModel.getScopeStr();
        // THEN
        assertNull(actualScope, "getScopeStr() should return null when the scope string has not been set");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr({0}) → getScopeStr() = {1}")
    @CsvSource({ // input, expected (null expressed as <null> for CSV)
    // empty string
    "'', ''", // regular non‑empty string
    "'application', application", // whitespace only
    "'   ',    \"   \"" })
    void getScopeStr_variousInputs(String input, String expected) {
        // GIVEN
        propertyModel.setScopeStr(input);
        // WHEN
        String actual = propertyModel.getScopeStr();
        // THEN
        assertEquals(expected, actual, () -> "Expected getScopeStr() to return the exact value that was set");
    }

    @Test
    void getScopeStr_overwritesPreviousValue() {
        // GIVEN: set an initial value then a second one
        propertyModel.setScopeStr("first");
        propertyModel.setScopeStr("newScope");
        // WHEN
        String actual = propertyModel.getScopeStr();
        // THEN
        assertEquals("newScope", actual, "The second call to setScopeStr should overwrite the previous value");
    }

    @Test
    void getScopeStr_returnsNullAfterSettingNull() {
        // GIVEN
        propertyModel.setScopeStr("nonNull");
        propertyModel.setScopeStr(null);
        // WHEN
        String actual = propertyModel.getScopeStr();
        // THEN
        assertNull(actual, "Setting scopeStr to null should clear the previously stored value");
    }

    @Test
    void getScopeStr_handlesVeryLongString() {
        // GIVEN: a 256‑character long string consisting of 'a'
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 256; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        propertyModel.setScopeStr(longString);
        // WHEN
        String actual = propertyModel.getScopeStr();
        // THEN
        assertEquals(longString, actual, "The long scope string should be stored and returned unchanged");
    }

    @Test
    void getScopeStr_preservesSpecialCharacters() {
        // GIVEN
        // app + newline + tab + carriage return + snowman
        String special = "app\n\t\r\u2603";
        propertyModel.setScopeStr(special);
        // WHEN
        String actual = propertyModel.getScopeStr();
        // THEN
        assertEquals(special, actual, "Special characters must be preserved exactly in the stored scope string");
    }

    @Test
    void getScopeStr_independentOfOtherSetters() {
        // GIVEN: set scope and then other unrelated fields
        propertyModel.setScopeStr("independentScope");
        propertyModel.setFile("someFile.xml");
        propertyModel.setResource("someResource");
        propertyModel.setValue("someValue");
        // WHEN
        String actual = propertyModel.getScopeStr();
        // THEN
        assertEquals("independentScope", actual, "Changing other properties must not affect the stored scope string");
    }

    @Test
    void getScopeStr_afterMirrorCopiesScope() throws Exception {
        // GIVEN: source model with a specific scope and other fields
        PropertyModel source = new PropertyModel();
        source.setScopeStr("mirroredScope");
        source.setFile("srcFile");
        source.setResource("srcResource");
        source.setValue("srcValue");
        // Target model initially empty
        PropertyModel target = new PropertyModel();
        // Use reflection to invoke the protected mirror(Model) method
        Method mirrorMethod = PropertyModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        // source is a Model because PropertyModel implements/extends it
        mirrorMethod.invoke(target, source);
        // WHEN
        String actual = target.getScopeStr();
        // THEN
        assertEquals("mirroredScope", actual, "mirror() should copy the scopeStr from the source model to the target model");
    }

    @Test
    void getScopeStr_newInstanceIndependence() throws Exception {
        // GIVEN: an instance with a non‑null scope
        propertyModel.setScopeStr("originalScope");
        // Use reflection to call the protected makeNewInstance()
        Method newInstMethod = PropertyModel.class.getDeclaredMethod("makeNewInstance");
        newInstMethod.setAccessible(true);
        PropertyModel newInstance = (PropertyModel) newInstMethod.invoke(propertyModel);
        // WHEN
        String actual = newInstance.getScopeStr();
        // THEN
        assertNull(actual, "A newly created PropertyModel instance should start with a null scopeStr");
    }
}