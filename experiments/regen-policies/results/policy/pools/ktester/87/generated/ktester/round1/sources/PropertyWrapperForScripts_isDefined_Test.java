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
class PropertyWrapperForScripts_isDefined_Test {

    private PropertyWrapperForScripts wrapper;

    @Mock
    private PropertyContainer local;

    @Mock
    private PropertyContainer context;

    private MockedStatic<OptionHelper> optionHelperMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create the instance under test and inject the mocked containers
        wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        // Mock the static OptionHelper class for each test
        optionHelperMock = mockStatic(OptionHelper.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // close the static mock to avoid leaking it into other tests
        optionHelperMock.close();
    }

    private static Stream<Arguments> definedPropertiesProvider() {
        return Stream.of(// key present in local container
        Arguments.of("app.name", "MyApp"), // key present only in context container
        Arguments.of("user.id", "12345"));
    }

    private static Stream<Arguments> undefinedPropertiesProvider() {
        return Stream.of(Arguments.of("missing.key"), Arguments.of("nonexistent"));
    }

    private static Stream<Arguments> nullOrEmptyKeyProvider() {
        return Stream.of(// null key
        Arguments.of((String) null), // empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "));
    }

    @Test
    void isDefined_returnsTrue_whenPropertyLookupFindsValue() {
        // given
        String key = "existingKey";
        String expectedValue = "someValue";
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(expectedValue);
        // when
        boolean actual = wrapper.isDefined(key);
        // then
        assertTrue(actual, "isDefined should return true when a non‑null value is found");
        optionHelperMock.verify(() -> OptionHelper.propertyLookup(key, local, context));
    }

    @Test
    void isDefined_returnsFalse_whenPropertyLookupReturnsNull() {
        // given
        String key = "missingKey";
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(null);
        // when
        boolean actual = wrapper.isDefined(key);
        // then
        assertFalse(actual, "isDefined should return false when the lookup yields null");
        optionHelperMock.verify(() -> OptionHelper.propertyLookup(key, local, context));
    }

    @ParameterizedTest(name = "[{index}] key={0} → defined")
    @MethodSource("definedPropertiesProvider")
    void isDefined_returnsTrue_whenLookupFindsNonNull(String key, String lookupResult) {
        // Arrange: mock OptionHelper to return a non‑null value (could be empty string)
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(lookupResult);
        // Act
        boolean actual = wrapper.isDefined(key);
        // Assert
        assertTrue(actual, () -> "isDefined should return true for key \"" + key + "\" when lookup yields non‑null");
        optionHelperMock.verify(() -> OptionHelper.propertyLookup(key, local, context));
    }

    @ParameterizedTest(name = "[{index}] key={0} → undefined")
    @MethodSource("undefinedPropertiesProvider")
    void isDefined_returnsFalse_whenLookupReturnsNull(String key) {
        // Arrange: mock OptionHelper to return null
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(null);
        // Act
        boolean actual = wrapper.isDefined(key);
        // Assert
        assertFalse(actual, () -> "isDefined should return false for key \"" + key + "\" when lookup yields null");
        optionHelperMock.verify(() -> OptionHelper.propertyLookup(key, local, context));
    }

    @ParameterizedTest(name = "[{index}] key={0} (null/empty/blank) → false")
    @MethodSource("nullOrEmptyKeyProvider")
    void isDefined_returnsFalse_forNullOrEmptyKey(String key) {
        // Arrange: OptionHelper should be called with the supplied key and return null
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(null);
        // Act
        boolean actual = wrapper.isDefined(key);
        // Assert
        assertFalse(actual, () -> "isDefined should return false for null/empty/blank key \"" + key + "\"");
        optionHelperMock.verify(() -> OptionHelper.propertyLookup(key, local, context));
    }

    @Test
    void isDefined_returnsFalse_whenBothContainersAreNull() {
        // Arrange: set both containers to null on the wrapper
        wrapper.setPropertyContainers(null, null);
        String key = "any.key";
        // Even though containers are null, we still need to mock the static call
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, null, null)).thenReturn(null);
        // Act
        boolean actual = wrapper.isDefined(key);
        // Assert
        assertFalse(actual, "isDefined should return false when both PropertyContainers are null and lookup returns null");
        optionHelperMock.verify(() -> OptionHelper.propertyLookup(key, null, null));
    }

    @Test
    void isDefined_returnsTrue_whenLookupReturnsEmptyString() {
        // Arrange: property exists but its value is the empty string (still non‑null)
        String key = "empty.value";
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(// empty string, non‑null
        "");
        // Act
        boolean actual = wrapper.isDefined(key);
        // Assert
        assertTrue(actual, "isDefined should return true when propertyLookup returns an empty string (non‑null)");
        optionHelperMock.verify(() -> OptionHelper.propertyLookup(key, local, context));
    }
}
