package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_isDefined_Test {

    /**
     * Mocked static helper for OptionHelper.propertyLookup(...)
     */
    private MockedStatic<OptionHelper> optionHelperMock;

    /**
     * Instance under test
     */
    private PropertyWrapperForScripts wrapper;

    /**
     * Mocks for the two PropertyContainer dependencies
     */
    private PropertyContainer localMock;

    private PropertyContainer contextMock;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mocks for each test case
        localMock = mock(PropertyContainer.class);
        contextMock = mock(PropertyContainer.class);
        wrapper = new PropertyWrapperForScripts();
        // By default we inject the mocks – individual tests may replace them with {@code null}
        wrapper.setPropertyContainers(localMock, contextMock);
        // Mock the static OptionHelper class
        optionHelperMock = Mockito.mockStatic(OptionHelper.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests
        if (optionHelperMock != null) {
            optionHelperMock.close();
        }
    }

    /**
     * Supplies all normal (non‑exception) test cases described in the JSON.
     */
    private static Stream<Arguments> provideNormalScenarios() {
        // Helper containers – they will be replaced with {@code null} where required
        PropertyContainer local = mock(PropertyContainer.class);
        PropertyContainer context = mock(PropertyContainer.class);
        String nonNull = "someValue";
        return Stream.of(// Group: isDefined - property lookup scenarios
        Arguments.of("myKey", null, null, null, false, "Both containers null → lookup returns null → false"), Arguments.of("myKey", local, context, nonNull, true, "Local container provides non‑null value → true"), Arguments.of("myKey", null, context, nonNull, true, "Local null, context provides value → true"), Arguments.of("myKey", local, context, null, false, "Both containers present but lookup returns null → false"), Arguments.of(null, local, context, null, false, "Key is null → lookup returns null → false"), Arguments.of("", local, context, null, false, "Key is empty string → lookup returns null → false"), // Group: isDefined - additional scenarios
        Arguments.of("myKey", local, context, nonNull, true, "Local returns null, context returns non‑null → true"), Arguments.of("myKey", local, context, nonNull, true, "Both containers have non‑null values (local takes precedence) → true"), Arguments.of("emptyValueKey", local, context, "", true, "Local contains empty string value (non‑null) → true"), Arguments.of(" ", local, context, null, false, "Key is a single whitespace → lookup returns null → false"), Arguments.of("my.key-1", null, context, nonNull, true, "Key with dot/hyphen present only in context → true"), Arguments.of("nullValueKey", local, null, null, false, "Local maps key to null, context null → false"));
    }

    @Test
    void isDefined_returnsTrueWhenPropertyExists() {
        // GIVEN
        String key = "existingKey";
        String expectedValue = "someValue";
        // Mock the static call to return a non‑null value
        optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), eq(localMock), eq(contextMock))).thenReturn(expectedValue);
        // WHEN
        boolean result = wrapper.isDefined(key);
        // THEN
        assertTrue(result, "isDefined should return true when the property lookup yields a non‑null value");
    }

    @Test
    void isDefined_returnsFalseWhenPropertyDoesNotExist() {
        // GIVEN
        String key = "missingKey";
        // Mock the static call to return null
        optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), eq(localMock), eq(contextMock))).thenReturn(null);
        // WHEN
        boolean result = wrapper.isDefined(key);
        // THEN
        assertFalse(result, "isDefined should return false when the property lookup returns null");
    }

    /**
     * Executes a matrix of {@code isDefined} calls with different
     * combinations of containers, keys and expected lookup results.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideNormalScenarios")
    void isDefined_normalScenarios(String key, PropertyContainer local, PropertyContainer context, String lookupResult, boolean expected, String description) {
        // Arrange – inject the containers required for this case
        wrapper.setPropertyContainers(local, context);
        // Mock the static lookup to return the supplied result (or throw if null is used as a sentinel)
        optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), same(local), same(context))).thenReturn(lookupResult);
        // Act
        boolean actual = wrapper.isDefined(key);
        // Assert
        assertEquals(expected, actual, () -> "Unexpected result for case: " + description);
    }

    @Test
    void isDefined_propagatesRuntimeExceptionFromLocalContainer() {
        // Arrange
        String key = "testKey";
        PropertyContainer badLocal = mock(PropertyContainer.class);
        // Simulate a RuntimeException when OptionHelper tries to use the local container
        optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), same(badLocal), isNull())).thenThrow(new RuntimeException("Local container failure"));
        wrapper.setPropertyContainers(badLocal, null);
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> wrapper.isDefined(key), "RuntimeException from local container should propagate");
        assertEquals("Local container failure", ex.getMessage());
    }

    @Test
    void isDefined_propagatesRuntimeExceptionFromContextContainer() {
        // Arrange
        String key = "testKey";
        PropertyContainer badContext = mock(PropertyContainer.class);
        optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), isNull(), same(badContext))).thenThrow(new RuntimeException("Context container failure"));
        wrapper.setPropertyContainers(null, badContext);
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> wrapper.isDefined(key), "RuntimeException from context container should propagate");
        assertEquals("Context container failure", ex.getMessage());
    }

    @Test
    void isDefined_propagatesSecurityExceptionWhenBothContainersNull() {
        // Arrange
        String key = "restricted.key";
        optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), isNull(), isNull())).thenThrow(new SecurityException("Access denied"));
        wrapper.setPropertyContainers(null, null);
        // Act & Assert
        SecurityException ex = assertThrows(SecurityException.class, () -> wrapper.isDefined(key), "SecurityException from System.getProperty should propagate");
        assertEquals("Access denied", ex.getMessage());
    }

    @Test
    void isDefined_propagatesSecurityExceptionWhenLookupReturnsNullFromBothContainers() {
        // Arrange
        String key = "nullKey";
        // Both containers exist but return null; we simulate OptionHelper falling back to System.getProperty
        optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), same(localMock), same(contextMock))).thenThrow(new SecurityException("System property access denied"));
        wrapper.setPropertyContainers(localMock, contextMock);
        // Act & Assert
        SecurityException ex = assertThrows(SecurityException.class, () -> wrapper.isDefined(key), "SecurityException from fallback System.getProperty should propagate");
        assertEquals("System property access denied", ex.getMessage());
    }
}