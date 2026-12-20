package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class HostClassAndPropertyDouble_getPropertyName_Test {

    private HostClassAndPropertyDouble hostClassAndPropertyDouble;

    private static Class<?> testHostClass;

    private static final String TEST_PROPERTY_NAME = "myProperty";

    @BeforeAll
    static void setupBeforeAll() {
        // Choose a concrete class to act as the host class for all tests.
        testHostClass = String.class;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        hostClassAndPropertyDouble = new HostClassAndPropertyDouble(testHostClass, TEST_PROPERTY_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        hostClassAndPropertyDouble = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear static references.
        testHostClass = null;
    }

    // ---------- Normal Cases ----------
    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// non‑null property name
        Arguments.of(String.class, "myProperty", "myProperty"), // empty string property name
        Arguments.of(java.util.List.class, "", ""));
    }

    // ---------- Different Host Classes ----------
    private static Stream<Arguments> provideDifferentHostClasses() {
        return Stream.of(// non‑null host class different from the default
        Arguments.of(Integer.class, "prop", "prop"), // null host class (allowed) with a regular property name
        Arguments.of(null, "onlyProp", "onlyProp"));
    }

    // ---------- Special Characters ----------
    private static Stream<Arguments> provideSpecialCharacters() {
        return Stream.of(Arguments.of(java.util.Map.class, "!@#$%^&*()_+-=[]{}|;':,.<>/?`~", "!@#$%^&*()_+-=[]{}|;':,.<>/?`~"));
    }

    // ---------- Unicode Characters ----------
    private static Stream<Arguments> provideUnicodeCharacters() {
        return Stream.of(Arguments.of(String.class, "属性名", "属性名"));
    }

    // ---------- Long Property Name ----------
    private static Stream<Arguments> provideLongPropertyName() {
        // generate a very long string (e.g., 3000 'a's)
        StringBuilder sb = new StringBuilder(3000);
        for (int i = 0; i < 3000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        return Stream.of(Arguments.of(java.util.ArrayList.class, longName, longName));
    }

    // ---------- Whitespace Cases ----------
    private static Stream<Arguments> provideWhitespaceCases() {
        return Stream.of(Arguments.of(String.class, "  leading and trailing  ", "  leading and trailing  "));
    }

    // ---------- Control Characters ----------
    private static Stream<Arguments> provideControlCharacters() {
        return Stream.of(Arguments.of(String.class, "line1\nline2\tend", "line1\nline2\tend"));
    }

    @Test
    void getPropertyName_ShouldReturnProvidedName() {
        // given – instance created in @BeforeEach
        // when
        String result = hostClassAndPropertyDouble.getPropertyName();
        // then
        assertEquals(TEST_PROPERTY_NAME, result, "getPropertyName() must return the property name supplied to the constructor");
    }

    @Test
    void getPropertyName_WhenPropertyNameIsNull_ShouldReturnNull() {
        // given
        HostClassAndPropertyDouble instanceWithNull = new HostClassAndPropertyDouble(testHostClass, null);
        // when
        String result = instanceWithNull.getPropertyName();
        // then
        assertNull(result, "getPropertyName() should return null when the property name supplied is null");
    }

    @ParameterizedTest(name = "[Normal] hostClass={0}, propertyName=''{1}''")
    @MethodSource("provideNormalCases")
    void getPropertyName_NormalCases(Class<?> hostClass, String propertyName, String expected) {
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        assertEquals(expected, instance.getPropertyName(), "Property name should be returned unchanged for normal cases");
    }

    @ParameterizedTest(name = "[HostClass] hostClass={0}, propertyName=''{1}''")
    @MethodSource("provideDifferentHostClasses")
    void getPropertyName_DifferentHostClasses(Class<?> hostClass, String propertyName, String expected) {
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        assertEquals(expected, instance.getPropertyName(), "Property name must be independent of the host class");
    }

    @ParameterizedTest(name = "[SpecialChars] propertyName=''{1}''")
    @MethodSource("provideSpecialCharacters")
    void getPropertyName_SpecialCharacters(Class<?> hostClass, String propertyName, String expected) {
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        assertEquals(expected, instance.getPropertyName(), "Special characters must be preserved");
    }

    @ParameterizedTest(name = "[Unicode] propertyName=''{1}''")
    @MethodSource("provideUnicodeCharacters")
    void getPropertyName_UnicodeCharacters(Class<?> hostClass, String propertyName, String expected) {
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        assertEquals(expected, instance.getPropertyName(), "Unicode characters must be preserved");
    }

    @ParameterizedTest(name = "[Long] propertyName length={1}.length()")
    @MethodSource("provideLongPropertyName")
    void getPropertyName_LongPropertyName(Class<?> hostClass, String propertyName, String expected) {
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        assertEquals(expected, instance.getPropertyName(), "A very long property name should be returned unchanged");
    }

    @ParameterizedTest(name = "[Whitespace] propertyName=''{1}''")
    @MethodSource("provideWhitespaceCases")
    void getPropertyName_WhitespaceCases(Class<?> hostClass, String propertyName, String expected) {
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        assertEquals(expected, instance.getPropertyName(), "Leading/trailing spaces must be preserved");
    }

    @ParameterizedTest(name = "[ControlChars] propertyName=''{1}''")
    @MethodSource("provideControlCharacters")
    void getPropertyName_ControlCharacters(Class<?> hostClass, String propertyName, String expected) {
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        assertEquals(expected, instance.getPropertyName(), "Newline and tab characters must be preserved");
    }
}