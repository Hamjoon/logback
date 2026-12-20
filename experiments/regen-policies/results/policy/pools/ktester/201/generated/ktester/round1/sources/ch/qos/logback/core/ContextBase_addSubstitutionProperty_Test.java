package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextBase_addSubstitutionProperty_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises internal structures.
        context = new ContextBase();
    }

    @Test
    void addsPropertyWithTrimmedValue() {
        // given
        String key = "myKey";
        String rawValue = "   someValue   ";
        // when
        context.addSubstitutionProperty(key, rawValue);
        // then
        assertEquals("someValue", context.getProperty(key), "The value should be trimmed before being stored");
    }

    @Test
    void doesNotAddWhenKeyIsNull() {
        // given
        String value = "value";
        // when
        context.addSubstitutionProperty(null, value);
        // then
        assertTrue(context.getCopyOfPropertyMap().isEmpty(), "Property map should remain empty when key is null");
    }

    @Test
    void doesNotAddWhenValueIsNull() {
        // given
        String key = "key";
        // when
        context.addSubstitutionProperty(key, null);
        // then
        assertTrue(context.getCopyOfPropertyMap().isEmpty(), "Property map should remain empty when value is null");
    }

    @Test
    void overridesExistingKeyWithNewTrimmedValue() {
        // given
        String key = "dupKey";
        context.addSubstitutionProperty(key, "  first  ");
        // when
        context.addSubstitutionProperty(key, "  second  ");
        // then
        assertEquals("second", context.getProperty(key), "Subsequent call should replace the previous value with the new trimmed value");
    }

    @Test
    void bothParametersNullDoesNotModifyMap() {
        context.addSubstitutionProperty(null, null);
        assertTrue(context.getCopyOfPropertyMap().isEmpty(), "Map must stay empty when both parameters are null");
    }

    @Test
    void valueWithoutSpacesIsStoredUnchanged() {
        String key = "anotherKey";
        String value = "noSpaces";
        context.addSubstitutionProperty(key, value);
        assertEquals("noSpaces", context.getProperty(key), "Value without surrounding spaces should be stored unchanged");
    }

    @Test
    void firstInsertionOfDuplicateKeyIsTrimmedAndStored() {
        String key = "duplicateKey";
        context.addSubstitutionProperty(key, "  firstValue");
        assertEquals("firstValue", context.getProperty(key), "First insertion should store the trimmed value");
    }

    @Test
    void secondInsertionOfDuplicateKeyOverwritesWithTrimmedValue() {
        String key = "duplicateKey";
        context.addSubstitutionProperty(key, "  firstValue");
        context.addSubstitutionProperty(key, "secondValue   ");
        assertEquals("secondValue", context.getProperty(key), "Second insertion should overwrite with the new trimmed value");
    }

    @Test
    void whitespaceOnlyValueIsTrimmedToEmptyString() {
        String key = "emptyValueKey";
        context.addSubstitutionProperty(key, "   ");
        assertEquals("", context.getProperty(key), "A value consisting only of whitespace should become an empty string");
    }

    @Test
    void emptyStringKeyIsAccepted() {
        String key = "";
        String value = "someValue";
        context.addSubstitutionProperty(key, value);
        assertEquals("someValue", context.getProperty(key), "Empty string key should be stored as‑is");
    }

    @Test
    void keyWithLeadingAndTrailingSpacesIsNotTrimmed() {
        String key = "   spacedKey   ";
        String value = "trimmed";
        context.addSubstitutionProperty(key, value);
        assertEquals("trimmed", context.getProperty(key), "Key should be stored exactly as supplied (no trimming)");
        // also ensure the map contains the exact key string
        Map<String, String> map = context.getCopyOfPropertyMap();
        assertTrue(map.containsKey("   spacedKey   "), "Map must contain the key with its original spaces");
    }

    @Test
    void unicodeCharactersArePreserved() {
        // snowman
        String key = "unicodeKey\u2603";
        // copyright
        String value = "unicodeValue\u00A9";
        context.addSubstitutionProperty(key, value);
        assertEquals("unicodeValue\u00A9", context.getProperty(key), "Unicode characters must be preserved exactly");
    }

    @Test
    void controlCharactersInKeyAndValueAreStoredAsIs() {
        String key = "keyWithNewline\n";
        String value = "valueWithTab\t";
        context.addSubstitutionProperty(key, value);
        assertEquals("valueWithTab\t", context.getProperty(key), "Control characters should be stored unchanged (value is trimmed but there is no surrounding whitespace)");
        // Verify the key itself is present with the newline character
        assertTrue(context.getCopyOfPropertyMap().containsKey("keyWithNewline\n"));
    }

    @Test
    void overwritesPreExistingKey() {
        // pre‑populate the map
        context.addSubstitutionProperty("preExistingKey", "oldValue");
        // now overwrite
        context.addSubstitutionProperty("preExistingKey", "newValue");
        assertEquals("newValue", context.getProperty("preExistingKey"), "Existing entry must be overwritten with the new trimmed value");
    }

    @Test
    void sameKeySameValueResultsInNoObservableChange() {
        String key = "sameKey";
        String value = "sameValue";
        context.addSubstitutionProperty(key, value);
        int sizeAfterFirst = context.getCopyOfPropertyMap().size();
        context.addSubstitutionProperty(key, value);
        int sizeAfterSecond = context.getCopyOfPropertyMap().size();
        assertEquals("sameValue", context.getProperty(key), "Value must remain unchanged after second identical insertion");
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Map size should not change when the same key/value pair is added again");
    }

    @Test
    void internalSpacesInValueArePreservedAfterTrimming() {
        String key = "internalSpacesKey";
        String value = "a b c";
        context.addSubstitutionProperty(key, value);
        assertEquals("a b c", context.getProperty(key), "Internal spaces must be preserved; only leading/trailing spaces are removed");
    }

    @Test
    void explicitEmptyStringValueIsStoredUnchanged() {
        String key = "emptyStringValueKey";
        String value = "";
        context.addSubstitutionProperty(key, value);
        assertEquals("", context.getProperty(key), "Explicit empty string value should be stored as empty string");
    }

    @Test
    void baselineInsertionK() {
        context.addSubstitutionProperty("k", "v");
        assertEquals("v", context.getProperty("k"));
    }

    @Test
    void baselineInsertionL() {
        context.addSubstitutionProperty("L", "V");
        assertEquals("V", context.getProperty("L"));
    }

    @Test
    void baselineInsertionLongKey() {
        context.addSubstitutionProperty("longKey", "longValue");
        assertEquals("longValue", context.getProperty("longKey"));
    }
}