package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Objects;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_setName_Test {

    // Instance of the class under test
    private NamedComponentModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        model = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps GC in large test suites
        model = null;
    }

    static Stream<Arguments> basicNameProvider() {
        return Stream.of(arguments("ComponentA", "ComponentA"), // empty string
        arguments("", ""), // null value
        arguments(null, null));
    }

    static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(arguments("!@#$%^&*()", "Punctuation characters should be stored unchanged"), arguments("☃", "Unicode character (snowman) should be stored unchanged"), arguments("\n\r\t", "Control characters (newline, carriage return, tab) should be stored unchanged"));
    }

    @Test
    @DisplayName("setName should store the provided non‑null name")
    void setNameStoresNonNullName() {
        // given
        String expectedName = "myComponent";
        // when
        model.setName(expectedName);
        // then
        assertEquals(expectedName, model.getName(), "The name stored by setName should be retrievable via getName");
    }

    @Test
    @DisplayName("setName should allow null values")
    void setNameAcceptsNull() {
        // given
        String expectedName = null;
        // when
        model.setName(expectedName);
        // then
        assertNull(model.getName(), "When setName is called with null, getName should return null");
    }

    /* --------------------------------------------------------------
     * Basic functionality – single‑value tests
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "setName(''{0}'') stores the value correctly")
    @MethodSource("basicNameProvider")
    @DisplayName("setName stores various simple values")
    void setNameStoresBasicValues(String input, String expected) {
        // when
        model.setName(input);
        // then
        assertEquals(expected, model.getName(), "The name retrieved via getName() should match the value set");
    }

    @Test
    @DisplayName("setName called twice with the same value overwrites without side effects")
    void setNameRepeatedSameValue() {
        // given
        String name = "ComponentA";
        // when
        model.setName(name);
        // second call with same value
        model.setName(name);
        // then
        assertEquals(name, model.getName(), "Repeated calls with the same value should leave the stored name unchanged");
    }

    @Test
    @DisplayName("setName called twice with different values stores the last one")
    void setNameRepeatedDifferentValue() {
        // given
        model.setName("FirstName");
        // when
        model.setName("SecondName");
        // then
        assertEquals("SecondName", model.getName(), "The second call should replace the previous name");
    }

    /* --------------------------------------------------------------
     * Boundary and special‑character tests
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("setName stores a very long string (10,000 characters) without truncation")
    void setNameStoresVeryLongString() {
        // given
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        // when
        model.setName(longString);
        // then
        assertEquals(10_000, model.getName().length(), "Length of stored string should be 10,000");
        assertEquals(longString, model.getName(), "Stored long string should be exactly the same as the input");
    }

    @Test
    @DisplayName("Whitespace (leading/trailing) is preserved exactly")
    void setNamePreservesWhitespace() {
        String spaced = "  leading trailing  ";
        model.setName(spaced);
        assertEquals(spaced, model.getName(), "Whitespace should be preserved verbatim");
    }

    @ParameterizedTest(name = "setName stores special characters ''{0}''")
    @MethodSource("specialCharactersProvider")
    @DisplayName("setName accepts typical punctuation, Unicode and control characters")
    void setNameStoresSpecialCharacters(String input, String description) {
        // when
        model.setName(input);
        // then
        assertEquals(input, model.getName(), description);
    }

    /* --------------------------------------------------------------
     * equals() interaction tests
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Two instances with identical non‑null names are equal")
    void equalsSameNonNullName() {
        NamedComponentModel other = new NamedComponentModel();
        model.setName("Alpha");
        other.setName("Alpha");
        assertTrue(model.equals(other), "Instances with the same non‑null name must be equal");
        assertTrue(other.equals(model), "Equality should be symmetric");
    }

    @Test
    @DisplayName("Instances with different non‑null names are not equal")
    void equalsDifferentNonNullNames() {
        NamedComponentModel other = new NamedComponentModel();
        model.setName("Alpha");
        other.setName("Beta");
        assertFalse(model.equals(other), "Different names must result in inequality");
    }

    @Test
    @DisplayName("Two instances whose name fields are both null are equal")
    void equalsBothNullNames() {
        NamedComponentModel other = new NamedComponentModel();
        model.setName(null);
        other.setName(null);
        assertTrue(model.equals(other), "Both names null should be considered equal");
    }

    @Test
    @DisplayName("Instance with null name must not be equal to one with a non‑null name")
    void equalsNullVsNonNull() {
        NamedComponentModel other = new NamedComponentModel();
        model.setName(null);
        other.setName("Gamma");
        assertFalse(model.equals(other), "Null vs non‑null name must not be equal");
    }

    /* --------------------------------------------------------------
     * hashCode() consistency tests
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("hashCode derived from non‑null name matches Objects.hash")
    void hashCodeMatchesObjectsHashNonNull() {
        model.setName("Beta");
        int expected = Objects.hash("Beta");
        assertEquals(expected, model.hashCode(), "hashCode should be derived from the stored name");
    }

    @Test
    @DisplayName("hashCode for null name equals Objects.hash((Object) null) which is 0")
    void hashCodeMatchesObjectsHashNull() {
        model.setName(null);
        // defined as 0
        int expected = Objects.hash((Object) null);
        assertEquals(expected, model.hashCode(), "hashCode for null name should be 0");
    }

    /* --------------------------------------------------------------
     * toString() representation tests
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("toString contains the current non‑null name")
    void toStringContainsNonNullName() {
        model.setName("Alpha");
        String str = model.toString();
        assertTrue(str.contains("Alpha"), "String representation should contain the stored name");
    }

    @Test
    @DisplayName("toString contains literal \"null\" when name is null")
    void toStringContainsNullLiteral() {
        model.setName(null);
        String str = model.toString();
        assertTrue(str.contains("null"), "String representation should contain the literal \"null\" when name is null");
    }
}