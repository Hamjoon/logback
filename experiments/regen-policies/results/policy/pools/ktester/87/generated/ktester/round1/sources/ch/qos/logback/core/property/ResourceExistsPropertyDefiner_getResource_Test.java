package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ResourceExistsPropertyDefiner_getResource_Test {

    private ResourceExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        definer = new ResourceExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference – not strictly required but keeps the pattern clear.
        definer = null;
    }

    private static Stream<Arguments> provideGetResourceSimpleCases() {
        return Stream.of(Arguments.of(null, null, "When a new ResourceExistsPropertyDefiner is instantiated and no resource is set, getResource() should return null."), Arguments.of("my/resource.txt", "my/resource.txt", "After calling setResource(\"my/resource.txt\"), getResource() must return the exact string that was set."), Arguments.of("", "", "When the resource is set to an empty string via setResource(\"\"), getResource() should return an empty string."), Arguments.of(null, null, "If setResource(null) is invoked, the internal field becomes null and getResource() should return null."), Arguments.of("another/resource.jar", "another/resource.jar", "Calling setResource multiple times should update the stored value; after a second call with \"another/resource.jar\", getResource() must reflect the latest value."));
    }

    @Test
    void getResource_returnsNullWhenNotSet() {
        // GIVEN – a newly created ResourceExistsPropertyDefiner (setUp already performed)
        // WHEN
        String result = definer.getResource();
        // THEN
        assertNull(result, "getResource() should return null when no resource has been set");
    }

    @Test
    void getResource_returnsValueProvidedBySetResource() {
        // GIVEN
        String expectedResource = "classpath:my/custom/resource.txt";
        definer.setResource(expectedResource);
        // WHEN
        String actualResource = definer.getResource();
        // THEN
        assertEquals(expectedResource, actualResource, "getResource() should return the same value that was supplied via setResource()");
    }

    // ---- Group: getResource (multiple simple cases) --------------------
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideGetResourceSimpleCases")
    void getResource_simpleCases(String input, String expected, String description) {
        // GIVEN
        if (input != null) {
            definer.setResource(input);
        } else {
            definer.setResource(null);
        }
        // WHEN
        String actual = definer.getResource();
        // THEN
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }

    // ---- Group: getResourceAfterReset ----------------------------------
    @Test
    void getResourceAfterReset_returnsNull() {
        // GIVEN – set a non‑null resource first
        definer.setResource("some/resource.txt");
        // Reset it
        definer.setResource(null);
        // WHEN
        String result = definer.getResource();
        // THEN
        assertNull(result, "After resetting the resource with setResource(null), getResource() should return null.");
    }

    // ---- Group: getResourceWhitespace ----------------------------------
    @Test
    void getResource_whitespaceStringReturnedExactly() {
        // GIVEN
        String whitespace = "   ";
        definer.setResource(whitespace);
        // WHEN
        String actual = definer.getResource();
        // THEN
        assertEquals(whitespace, actual, "When the resource string consists only of spaces (setResource(\"   \")), getResource() must return the exact whitespace string.");
    }

    // ---- Group: getResourceUnicode -------------------------------------
    @Test
    void getResource_unicodeCharactersPreserved() {
        // GIVEN
        String unicode = "资源/文件.txt";
        definer.setResource(unicode);
        // WHEN
        String actual = definer.getResource();
        // THEN
        assertEquals(unicode, actual, "Unicode characters in the resource path should be preserved and returned unchanged by getResource().");
    }

    // ---- Group: getResourceLongString ----------------------------------
    @Test
    void getResource_longStringReturnedUnchanged() {
        // GIVEN – a 256‑character long string (all 'a')
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 256; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        definer.setResource(longString);
        // WHEN
        String actual = definer.getResource();
        // THEN
        assertEquals(longString, actual, "A very long resource string (256 characters) set via setResource should be returned unchanged by getResource.");
    }

    // ---- Group: getResourceSpecialChars --------------------------------
    @Test
    void getResource_specialCharactersReturnedExactly() {
        // GIVEN
        String special = "path/with space and !@#$%^&*()";
        definer.setResource(special);
        // WHEN
        String actual = definer.getResource();
        // THEN
        assertEquals(special, actual, "Resource strings containing spaces and special characters must be returned exactly as set.");
    }

    // ---- Group: getResourceRepeatedSameValue -------------------------
    @Test
    void getResource_repeatedSameValueUnchanged() {
        // GIVEN – set the same value twice
        String value = "repeat.txt";
        definer.setResource(value);
        // second call with the same value
        definer.setResource(value);
        // WHEN
        String actual = definer.getResource();
        // THEN
        assertEquals(value, actual, "Calling setResource(\"repeat.txt\") twice should leave the stored value unchanged; getResource() returns \"repeat.txt\".");
    }

    // ---- Group: getResourceResetAfterNonNull -------------------------
    @Test
    void getResource_resetAfterNonNull_returnsNull() {
        // GIVEN – set a non‑null resource then reset
        definer.setResource("temp.txt");
        definer.setResource(null);
        // WHEN
        String result = definer.getResource();
        // THEN
        assertNull(result, "Set a non‑null resource first, then reset it with setResource(null); getResource() should return null after the reset.");
    }

    // ---- Group: getResourceWithNewline --------------------------------
    @Test
    void getResource_stringWithNewlinePreserved() {
        // GIVEN
        String withNewline = "line1\nline2";
        definer.setResource(withNewline);
        // WHEN
        String actual = definer.getResource();
        // THEN
        assertEquals(withNewline, actual, "A resource string containing a newline character should be preserved and returned exactly.");
    }
}