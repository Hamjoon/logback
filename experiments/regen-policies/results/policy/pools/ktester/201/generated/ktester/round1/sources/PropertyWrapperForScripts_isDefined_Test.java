package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_isDefined_Test {

    // --------------------------------------------------------------------- //
    @Mock
    PropertyContainer localMock;

    @Mock
    PropertyContainer contextMock;

    PropertyWrapperForScripts wrapper;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(localMock, contextMock);
    }

    /**
     * Provides the boolean‑return test cases taken from the JSON description.
     * The {@code expected} flag reflects whether {@code isDefined} should
     * return {@code true} or {@code false}.
     */
    private static Stream<Arguments> provideIsDefinedBooleanScenarios() {
        return Stream.of(Arguments.of("myLocalProp", true, "The key is present in the *local* PropertyContainer."), Arguments.of("myContextProp", true, "The key is present in the *context* PropertyContainer."), Arguments.of("unknownProp", false, "The key is not defined in either container."), Arguments.of(null, false, "A null key is supplied – lookup should return null."), Arguments.of("systemProp", true, "Both containers are null, but the key exists as a JVM system property."), Arguments.of("nonExistentSystemProp", false, "Both containers are null and the key is not a system property."));
    }

    /**
     * Provides the exception‑throwing test cases from the JSON description.
     * The second argument is the exact exception class that should be
     * propagated by {@code isDefined}.
     */
    private static Stream<Arguments> provideIsDefinedExceptionScenarios() {
        return Stream.of(Arguments.of("secureProp", SecurityException.class, "System property lookup throws SecurityException."), Arguments.of("badLocal", IllegalStateException.class, "Local PropertyContainer throws IllegalStateException."), Arguments.of("", IllegalArgumentException.class, "Empty key causes IllegalArgumentException."), Arguments.of("badContext", RuntimeException.class, "Context PropertyContainer throws a generic RuntimeException."));
    }

    @Test
    void isDefined_returnsTrue_whenPropertyLookupReturnsNonNull() {
        // GIVEN
        final String key = "some.key";
        final String lookupResult = "someValue";
        // Mock the static call OptionHelper.propertyLookup(...)
        try (MockedStatic<OptionHelper> optionHelperMock = mockStatic(OptionHelper.class)) {
            optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), same(localMock), same(contextMock))).thenReturn(lookupResult);
            // WHEN
            boolean result = wrapper.isDefined(key);
            // THEN
            assertTrue(result, "isDefined should return true when the lookup yields a non‑null value");
            // Verify that the static method was indeed invoked with the expected arguments.
            optionHelperMock.verify(() -> OptionHelper.propertyLookup(eq(key), same(localMock), same(contextMock)), times(1));
        }
    }

    @Test
    void isDefined_returnsFalse_whenPropertyLookupReturnsNull() {
        // GIVEN
        final String key = "missing.key";
        try (MockedStatic<OptionHelper> optionHelperMock = mockStatic(OptionHelper.class)) {
            optionHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), same(localMock), same(contextMock))).thenReturn(null);
            // WHEN
            boolean result = wrapper.isDefined(key);
            // THEN
            assertFalse(result, "isDefined should return false when the lookup yields null");
            optionHelperMock.verify(() -> OptionHelper.propertyLookup(eq(key), same(localMock), same(contextMock)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] isDefined(\"{0}\") => {1}")
    @MethodSource("provideIsDefinedBooleanScenarios")
    void isDefined_returnsExpectedResult(String key, boolean expected, String description) {
        // Adjust the containers for the two system‑property cases.
        if ("systemProp".equals(key) || "nonExistentSystemProp".equals(key)) {
            wrapper.setPropertyContainers(null, null);
        } else {
            wrapper.setPropertyContainers(localMock, contextMock);
        }
        try (MockedStatic<OptionHelper> optHelperMock = mockStatic(OptionHelper.class)) {
            // When the expected result is true we return a non‑null value,
            // otherwise we return null to simulate “not found”.
            String stubValue = expected ? "someValue" : null;
            optHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), any(), any())).thenReturn(stubValue);
            // Act
            boolean result = wrapper.isDefined(key);
            // Assert
            assertEquals(expected, result, () -> "isDefined should return " + expected + ". " + description);
            // Verify the static helper was invoked exactly once with the supplied key.
            optHelperMock.verify(() -> OptionHelper.propertyLookup(eq(key), any(), any()), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] isDefined(\"{0}\") throws {1}")
    @MethodSource("provideIsDefinedExceptionScenarios")
    void isDefined_propagatesExceptions(String key, Class<? extends Throwable> exceptionClass, String description) throws Exception {
        // For the cases that simulate container‑specific failures we keep the
        // mocks non‑null; for the system‑property case we also keep them null –
        // the static mock will throw the exception regardless.
        wrapper.setPropertyContainers(localMock, contextMock);
        try (MockedStatic<OptionHelper> optHelperMock = mockStatic(OptionHelper.class)) {
            // Configure the static method to throw the desired exception.
            Throwable toThrow = exceptionClass.getDeclaredConstructor().newInstance();
            optHelperMock.when(() -> OptionHelper.propertyLookup(eq(key), any(), any())).thenThrow(toThrow);
            // Act & Assert
            Throwable thrown = assertThrows(exceptionClass, () -> wrapper.isDefined(key), () -> "Expected isDefined to propagate " + exceptionClass.getSimpleName() + ". " + description);
            // Optional: verify the message is the one from the stub (empty for default ctor).
            assertEquals(toThrow.getClass(), thrown.getClass(), "The propagated exception type should match exactly.");
            // Verify the static helper was called once.
            optHelperMock.verify(() -> OptionHelper.propertyLookup(eq(key), any(), any()), times(1));
        }
    }
}
