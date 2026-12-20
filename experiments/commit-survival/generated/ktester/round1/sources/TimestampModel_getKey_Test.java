package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TimestampModel_getKey_Test {

    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        timestampModel = null;
    }

    private static Stream<Arguments> keyValuesProvider() {
        return Stream.of(// empty string
        arguments("", ""), // regular non‑empty key
        arguments("simpleKey", "simpleKey"), // leading/trailing whitespace
        arguments("   leading and trailing   ", "   leading and trailing   "), // special characters
        arguments("key-with-special_!@#", "key-with-special_!@#"), // very long key (1000 'a')
        arguments("a".repeat(1000), "a".repeat(1000)), // explicit null (setKey(null) should result in null)
        arguments(null, null), // Unicode characters including emoji
        arguments("キー🔑", "キー🔑"), // multiline string
        arguments("line1\nline2\r\nline3", "line1\nline2\r\nline3"));
    }

    @Test
    @DisplayName("getKey should return the name that was set via setKey")
    void getKeyReturnsSetName() {
        // given
        String expectedKey = "myTimestampKey";
        timestampModel.setKey(expectedKey);
        // when
        String actualKey = timestampModel.getKey();
        // then
        assertEquals(expectedKey, actualKey, "getKey() should return the same value that was set with setKey()");
    }

    @Test
    @DisplayName("getKey should return null when no name has been set")
    void getKeyReturnsNullWhenNameNotSet() {
        // given – no key is set on the model
        // when
        String actualKey = timestampModel.getKey();
        // then
        assertNull(actualKey, "If no name/key has been set, getKey() is expected to return null");
    }

    @ParameterizedTest(name = "[{index}] setKey(\"{0}\") → getKey() = \"{1}\"")
    @MethodSource("keyValuesProvider")
    @DisplayName("getKey should return exactly the value supplied to setKey")
    void getKeyReturnsExactValue(String inputKey, String expectedKey) {
        // given
        timestampModel.setKey(inputKey);
        // when
        String actualKey = timestampModel.getKey();
        // then
        assertEquals(expectedKey, actualKey, () -> "Expected getKey() to return the same value that was set via setKey()");
    }

    @Test
    @DisplayName("Calling setKey twice should keep the last value")
    void getKeyReturnsLastSetValueWhenOverwritten() {
        // given
        timestampModel.setKey("firstKey");
        timestampModel.setKey("finalKey");
        // when
        String actualKey = timestampModel.getKey();
        // then
        assertEquals("finalKey", actualKey, "After overwriting the key, getKey() must return the most recent value");
    }

    @Test
    @DisplayName("Modifying other fields does not change the stored key")
    void keyUnaffectedByOtherFieldChanges() {
        // given
        timestampModel.setKey("unchanged");
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setTimeReference("someReference");
        timestampModel.setScopeStr("someScope");
        // when
        String actualKey = timestampModel.getKey();
        // then
        assertEquals("unchanged", actualKey, "Changing unrelated fields should not alter the key value");
    }

    @Test
    @DisplayName("Mirroring a model copies its key")
    void getKeyAfterMirrorCopiesSourceKey() throws Exception {
        // given – source model with a specific key
        TimestampModel source = new TimestampModel();
        source.setKey("mirroredKey");
        // target model (the one under test) is a fresh instance
        TimestampModel target = new TimestampModel();
        // use reflection to invoke the protected mirror method
        Method mirrorMethod = TimestampModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);
        // when
        String actualKey = target.getKey();
        // then
        assertEquals("mirroredKey", actualKey, "After mirroring, the target's key should match the source's key");
    }

    @Test
    @DisplayName("A new instance created via makeNewInstance has no key set")
    void getKeyFromMakeNewInstanceIsNull() throws Exception {
        // use reflection to invoke the protected makeNewInstance method
        Method makeNewInstanceMethod = TimestampModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        TimestampModel newInstance = (TimestampModel) makeNewInstanceMethod.invoke(timestampModel);
        // when
        String actualKey = newInstance.getKey();
        // then
        assertNull(actualKey, "A freshly created instance via makeNewInstance() should have a null key");
    }
}
