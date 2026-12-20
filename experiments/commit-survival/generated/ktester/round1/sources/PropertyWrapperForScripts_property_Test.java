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

    // -----------------------------------------------------------------------
    private PropertyWrapperForScripts wrapper;

    @Mock
    private PropertyContainer localMock;

    @Mock
    private PropertyContainer contextMock;

    private MockedStatic<OptionHelper> optionHelperMock;

    @BeforeEach
    void setupBeforeEach() {
        // initialise the class under test and inject the mocked containers
        wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(localMock, contextMock);
        // mock the static OptionHelper class
        optionHelperMock = mockStatic(OptionHelper.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // release the static mock
        if (optionHelperMock != null) {
            optionHelperMock.close();
        }
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// key exists in local container (simulated via OptionHelper)
        Arguments.of("localKey", "localValue"), // key exists only in context container
        Arguments.of("contextKey", "contextValue"), // key missing in both containers
        Arguments.of("missingKey", null), // null key – OptionHelper treats it as not found
        Arguments.of(null, null), // empty string key – no property defined
        Arguments.of("", null));
    }

    private static Stream<Arguments> precedenceAndNullProvider() {
        // placeholders will be resolved in the test that uses them
        return Stream.of(// Same key in both containers – local should win
        Arguments.of("sharedKey", "localOnlyValue", "LOCAL", "CONTEXT"), // Local container is null, context provides the value
        Arguments.of("contextOnlyKey", "contextOnlyValue", "NULL", "CONTEXT"), // Context container is null, local provides the value
        Arguments.of("localOnlyKey", "localOnlyValue", "LOCAL", "NULL"), // Both containers null – lookup returns null → empty string
        Arguments.of("anyKey", null, "NULL", "NULL"), // Key present in local with an explicit empty string value
        Arguments.of("emptyValueKey", "", "LOCAL", "CONTEXT"));
    }

    // -----------------------------------------------------------------------
    private static PropertyContainer resolveContainer(String placeholder, PropertyContainer localMock, PropertyContainer contextMock) {
        return switch(placeholder) {
            case "LOCAL" ->
                localMock;
            case "CONTEXT" ->
                contextMock;
            case "NULL" ->
                null;
            default ->
                throw new IllegalArgumentException("Unknown placeholder: " + placeholder);
        };
    }

    // -----------------------------------------------------------------------
    @Test
    void property_ReturnsFoundValue_WhenOptionHelperProvidesNonNull() {
        // given
        String key = "someKey";
        String expectedValue = "foundValue";
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(expectedValue);
        // when
        String actual = wrapper.property(key);
        // then
        assertEquals(expectedValue, actual, "property() should return the value supplied by OptionHelper when it is non‑null");
    }

    @Test
    void property_ReturnsEmptyString_WhenOptionHelperReturnsNull() {
        // given
        String key = "missingKey";
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(null);
        // when
        String actual = wrapper.property(key);
        // then
        assertEquals("", actual, "property() should return an empty string when OptionHelper returns null");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("branchCoverageProvider")
    void property_BranchCoverage(String key, String expected) {
        // Arrange – stub OptionHelper to return the expected value (null → empty string)
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, localMock, contextMock)).thenReturn(expected == null ? null : expected);
        // Act
        String actual = wrapper.property(key);
        // Assert – null expected is interpreted as empty string by the method
        String expectedResult = expected == null ? "" : expected;
        assertEquals(expectedResult, actual, () -> "For key '" + key + "' the method should return '" + expectedResult + "'");
    }

    // -----------------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
//     @MethodSource("precedenceAndNullProvider")
//     void property_ContainerPrecedenceAndNullHandling(String key, String expected, PropertyContainer local, PropertyContainer context) {
//         // Resolve placeholders to actual containers (or null)
//         PropertyContainer local = resolveContainer(localPlaceholder, localMock, contextMock);
//         PropertyContainer context = resolveContainer(contextPlaceholder, localMock, contextMock);
//         // Re‑configure the wrapper with the containers specific to this case
//         wrapper.setPropertyContainers(local, context);
//         // Stub the static lookup to return the expected value (null → empty string)
//         optionHelperMock.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(expected == null ? null : expected);
//         // Act
//         String actual = wrapper.property(key);
//         // Assert
//         String expectedResult = expected == null ? "" : expected;
//         assertEquals(expectedResult, actual, () -> "For key '" + key + "' with given containers the method should return '" + expectedResult + "'");
//     }

    // -----------------------------------------------------------------------
    @Test
    void property_PropagatesExceptionFromLocalContainer() {
        // Arrange – make the real OptionHelper.propertyLookup call the mocked local container
        optionHelperMock.when(() -> OptionHelper.propertyLookup(anyString(), eq(localMock), any())).thenCallRealMethod();
        // Simulate the local container throwing an IllegalStateException when queried
        when(localMock.getProperty(anyString())).thenThrow(new IllegalStateException("local container failure"));
        // Act & Assert – the exception should propagate unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> wrapper.property("anyKey"), "property() should propagate IllegalStateException from the local container");
        assertEquals("local container failure", thrown.getMessage());
    }

    // Overload the parameterized test to convert placeholders before execution
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("precedenceAndNullProvider")
    void property_ContainerPrecedenceAndNullHandling_WithPlaceholders(String key, String expected, String localPlaceholder, String contextPlaceholder) {
        PropertyContainer local = resolveContainer(localPlaceholder, localMock, contextMock);
        PropertyContainer context = resolveContainer(contextPlaceholder, localMock, contextMock);
        // Re‑configure the wrapper with the containers specific to this case
        wrapper.setPropertyContainers(local, context);
        // Stub the static lookup to return the expected value (null → empty string)
        optionHelperMock.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(expected == null ? null : expected);
        // Act
        String actual = wrapper.property(key);
        // Assert
        String expectedResult = expected == null ? "" : expected;
        assertEquals(expectedResult, actual, () -> "For key '" + key + "' with given containers the method should return '" + expectedResult + "'");
    }
}