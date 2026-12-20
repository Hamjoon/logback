package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampModel_getKey_Test {

    /**
     * Instance under test.
     */
    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the GC and makes the test intent explicit.
        timestampModel = null;
    }

    static Stream<Arguments> standardBehaviorProvider() {
        return Stream.of(arguments("myTimestamp"), // empty string
        arguments(""), // null (no key set)
        arguments((String) null));
    }

    static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(arguments("key with spaces"), arguments("!@#$%^&*()_+"));
    }

    @Test
    @DisplayName("getKey() should return the name set via setKey()")
    void getKeyReturnsNameSetBySetKey() {
        // GIVEN
        String expectedKey = "myTimestampKey";
        // set the internal name
        timestampModel.setKey(expectedKey);
        // WHEN
        String actualKey = timestampModel.getKey();
        // THEN
        assertEquals(expectedKey, actualKey, "getKey() must return the name that was set on the model");
    }

    @Test
    @DisplayName("getKey() should return null when name has not been set")
    void getKeyReturnsNullWhenNameNotSet() {
        // GIVEN
        // No name is set; the default state of NamedModel is assumed to be null.
        // WHEN
        String actualKey = timestampModel.getKey();
        // THEN
        assertNull(actualKey, "getKey() should return null if the name was never set");
    }

    // ---------- Standard behavior ----------
    @ParameterizedTest(name = "{index} => key=''{0}''")
    @MethodSource("standardBehaviorProvider")
    @DisplayName("Standard behavior – getKey() returns the value set via setKey()")
    void standardBehavior(String key) {
        timestampModel.setKey(key);
        assertEquals(key, timestampModel.getKey(), "getKey() must return the exact string that was set");
    }

    // ---------- State mutation ----------
    @Test
    @DisplayName("State mutation – key can be changed after being set")
    void stateMutation() {
        timestampModel.setKey("firstKey");
        assertEquals("firstKey", timestampModel.getKey(), "Initial key should be 'firstKey'");
        timestampModel.setKey("secondKey");
        assertEquals("secondKey", timestampModel.getKey(), "Key should reflect the most recent value set");
    }

    // ---------- Special characters ----------
    @ParameterizedTest(name = "{index} => key=''{0}''")
    @MethodSource("specialCharactersProvider")
    @DisplayName("Special characters – getKey() preserves spaces and symbols")
    void specialCharacters(String key) {
        timestampModel.setKey(key);
        assertEquals(key, timestampModel.getKey(), "Key with special characters must be returned unchanged");
    }

    // ---------- Unicode handling ----------
    @Test
    @DisplayName("Unicode handling – Cyrillic characters are preserved")
    void unicodeHandling() {
        String cyrillic = "ключ";
        timestampModel.setKey(cyrillic);
        assertEquals(cyrillic, timestampModel.getKey(), "Unicode (Cyrillic) key must be returned unchanged");
    }

    // ---------- Long key ----------
    @Test
    @DisplayName("Long key – a very long string is handled correctly")
    void longKey() {
        // Build a 2000‑character string (all 'a')
        StringBuilder sb = new StringBuilder(2000);
        for (int i = 0; i < 2000; i++) {
            sb.append('a');
        }
        String longKey = sb.toString();
        timestampModel.setKey(longKey);
        assertEquals(longKey, timestampModel.getKey(), "Long key should be returned exactly as set");
    }

    // ---------- Null handling via setter ----------
    @Test
    @DisplayName("Null handling via setter – explicit null results in null key")
    void nullHandlingViaSetter() {
        timestampModel.setKey(null);
        assertNull(timestampModel.getKey(), "Explicitly setting null must make getKey() return null");
    }

    // ---------- Key immutability after other field changes ----------
    @Test
    @DisplayName("Key immutability – changing other fields does not affect the key")
    void keyImmutabilityAfterOtherFieldChanges() {
        timestampModel.setKey("persistentKey");
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setTimeReference("epoch");
        timestampModel.setScopeStr("global");
        assertEquals("persistentKey", timestampModel.getKey(), "Key must remain unchanged after mutating other properties");
    }

    // ---------- Key after mirroring another instance ----------
    @Test
    @DisplayName("Mirroring – target adopts source's key after mirror()")
    void keyAfterMirroring() throws Exception {
        // source model with the desired key
        TimestampModel source = new TimestampModel();
        source.setKey("mirroredKey");
        // target model initially with a different key
        TimestampModel target = new TimestampModel();
        target.setKey("originalKey");
        // invoke protected mirror method via reflection
        Method mirrorMethod = TimestampModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);
        assertEquals("mirroredKey", target.getKey(), "After mirroring, the target's key must match the source's key");
    }

    // ---------- Key after makeNewInstance ----------
    @Test
    @DisplayName("makeNewInstance – creates a fresh instance with null key")
    void keyAfterMakeNewInstance() throws Exception {
        timestampModel.setKey("originalKey");
        // invoke protected makeNewInstance via reflection
        Method makeNewInstanceMethod = TimestampModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        TimestampModel freshInstance = (TimestampModel) makeNewInstanceMethod.invoke(timestampModel);
        assertNotNull(freshInstance, "makeNewInstance should return a non‑null instance");
        assertNull(freshInstance.getKey(), "A newly created instance must have a null key (default state)");
    }
}