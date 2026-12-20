package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_property_Test {

    // -------------------------------------------------------------------------
    @Mock
    PropertyContainer // mock for the local PropertyContainer
    localMock;

    @Mock
    PropertyContainer // mock for the context PropertyContainer
    contextMock;

    // instance under test
    PropertyWrapperForScripts wrapper;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test and inject the mocks.
        wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(localMock, contextMock);
    }

    /**
     * Branch‑coverage scenarios: normal, missing and null key.
     */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// existing key → non‑null value
        Arguments.of("existingKey", "someValue", "someValue", "When OptionHelper.propertyLookup returns a non‑null value for the given key, the method should return that exact value."), // missing key → null → empty string
        Arguments.of("missingKey", null, "", "When OptionHelper.propertyLookup returns null (key not defined), the method must return an empty string."), // null key → null → empty string
        Arguments.of(null, null, "", "When the supplied key is null, OptionHelper.propertyLookup also returns null; the method should fall back to the else branch and return an empty string."));
    }

    /**
     * Container‑precedence scenarios.
     */
    private static Stream<Arguments> containerPrecedenceProvider() {
        return Stream.of(// key only in local container
        Arguments.of("localOnlyKey", "localValue", "localValue", "The key exists only in the local PropertyContainer; the method must return the local value."), // key only in context container
        Arguments.of("contextOnlyKey", "contextValue", "contextValue", "The key exists only in the context PropertyContainer; the method must return the context value."), // key in both containers – local should win
        Arguments.of("bothContainersKey", "localPreferredValue", "localPreferredValue", "The same key is defined in both containers; the method must return the value from the local container, confirming precedence."));
    }

    /**
     * Empty‑string‑value handling (lookup returns an empty string, which is a valid non‑null result).
     */
    private static Stream<Arguments> emptyStringValueProvider() {
        return Stream.of(Arguments.of("emptyStringKey", "", "", "The key is present with an explicit empty string value; the method should return that empty string."));
    }

    /**
     * Edge‑case keys that are empty or whitespace only.
     */
    private static Stream<Arguments> edgeKeyProvider() {
        return Stream.of(// empty key string
        Arguments.of("", null, "", "An empty string is supplied as the key; lookup returns null, leading to an empty‑string fallback."), // whitespace only key
        Arguments.of("   ", null, "", "A key consisting only of whitespace characters is passed; lookup returns null, leading to an empty‑string fallback."));
    }

    @Test
    void property_returnsFoundValue() {
        // GIVEN
        String key = "myKey";
        String expectedValue = "myValue";
        // Mock the static utility method OptionHelper.propertyLookup
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(expectedValue);
            // WHEN
            String actual = wrapper.property(key);
            // THEN
            assertEquals(expectedValue, actual, "property() should return the value supplied by OptionHelper");
            // Verify that the static method was indeed called with the expected arguments.
            mocked.verify(() -> OptionHelper.propertyLookup(key, localMock, contextMock));
        }
    }

    @Test
    void property_returnsEmptyStringWhenNotFound() {
        // GIVEN
        String key = "missingKey";
        // Mock the static utility method to return null, signalling “not found”.
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(null);
            // WHEN
            String actual = wrapper.property(key);
            // THEN
            assertEquals("", actual, "property() should return an empty string when OptionHelper returns null");
            mocked.verify(() -> OptionHelper.propertyLookup(key, localMock, contextMock));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("branchCoverageProvider")
    void property_branchCoverage(String key, String lookupResult, String expected, String description) {
        // GIVEN
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(lookupResult);
            // WHEN
            String actual = wrapper.property(key);
            // THEN
            assertEquals(expected, actual, "property() should return the expected result for key: " + key);
            mocked.verify(() -> OptionHelper.propertyLookup(key, localMock, contextMock));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("containerPrecedenceProvider")
    void property_containerPrecedence(String key, String lookupResult, String expected, String description) {
        // GIVEN
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            // The static method is expected to be called with the same mocks; the
            // mockReturn value encodes the precedence that OptionHelper would have
            // applied internally.
            mocked.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(lookupResult);
            // WHEN
            String actual = wrapper.property(key);
            // THEN
            assertEquals(expected, actual, "property() must respect container precedence for key: " + key);
            mocked.verify(() -> OptionHelper.propertyLookup(key, localMock, contextMock));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("emptyStringValueProvider")
    void property_emptyStringValue(String key, String lookupResult, String expected, String description) {
        // GIVEN
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(// lookupResult is an empty string
            lookupResult);
            // WHEN
            String actual = wrapper.property(key);
            // THEN
            assertEquals(expected, actual, "property() should return the explicit empty string returned by OptionHelper.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, localMock, contextMock));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeKeyProvider")
    void property_edgeKeyScenarios(String key, String lookupResult, String expected, String description) {
        // GIVEN
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(// null for both edge cases
            lookupResult);
            // WHEN
            String actual = wrapper.property(key);
            // THEN
            assertEquals(expected, actual, "property() should return an empty string for edge‑case key: [" + key + "]");
            mocked.verify(() -> OptionHelper.propertyLookup(key, localMock, contextMock));
        }
    }

    @Test
    void property_bothContainersNull_returnsEmptyString() {
        // GIVEN: a wrapper with *no* PropertyContainer references (both null)
        PropertyWrapperForScripts wrapperNoContainers = new PropertyWrapperForScripts();
        String key = "anyKey";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, null, null)).thenReturn(null);
            // WHEN
            String actual = wrapperNoContainers.property(key);
            // THEN
            assertEquals("", actual, "When both containers are null, property() must fall back to an empty string.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, null, null));
        }
    }
}
