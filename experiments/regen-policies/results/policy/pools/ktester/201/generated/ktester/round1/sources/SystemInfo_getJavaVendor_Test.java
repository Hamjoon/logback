package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// No other external resources are required for this test.
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SystemInfo_getJavaVendor_Test {

    // Mocked static reference to OptionHelper
    private MockedStatic<OptionHelper> optionHelperMock;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock before each test.
        optionHelperMock = Mockito.mockStatic(OptionHelper.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid side‑effects on other tests.
        if (optionHelperMock != null) {
            optionHelperMock.close();
        }
    }

    /**
     * Supplies the arguments for {@link #testGetJavaVendor_NormalScenarios}.
     */
    private static Stream<Arguments> provideVendorValues() {
        return Stream.of(Arguments.of("Oracle Corporation", "Oracle Corporation", "System property 'java.vendor' is set to a typical vendor name."), Arguments.of(null, null, "System property 'java.vendor' is cleared (not defined)."), Arguments.of("", "", "System property 'java.vendor' is set to an empty string."), Arguments.of("A very long vendor name with special characters !@#$%^&*()_+-=[]{}|;':\",.<>/?", "A very long vendor name with special characters !@#$%^&*()_+-=[]{}|;':\",.<>/?", "System property 'java.vendor' contains a long string with whitespace and special characters."));
    }

    @Test
    void shouldReturnJavaVendorWhenOptionHelperProvidesValue() {
        // given
        String expectedVendor = "Oracle Corporation";
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(expectedVendor);
        // when
        String actualVendor = SystemInfo.getJavaVendor();
        // then
        assertEquals(expectedVendor, actualVendor);
    }

    @Test
    void shouldReturnNullWhenOptionHelperReturnsNull() {
        // given
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(null);
        // when
        String actualVendor = SystemInfo.getJavaVendor();
        // then
        assertNull(actualVendor);
    }

    /**
     * Parameterized test covering the normal return‑value scenarios:
     * <ul>
     *   <li>Typical vendor name ("Oracle Corporation")</li>
     *   <li>Null value (property not defined)</li>
     *   <li>Empty string</li>
     *   <li>Very long string with whitespace and special characters</li>
     * </ul>
     *
     * @param mockedReturn the value that {@code OptionHelper.getSystemProperty} should return
     * @param expected     the expected result from {@code SystemInfo.getJavaVendor()}
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideVendorValues")
    void testGetJavaVendor_NormalScenarios(String mockedReturn, String expected, String description) {
        // Arrange – configure the static mock to return the supplied value.
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(mockedReturn);
        // Act – invoke the method under test.
        String actual = SystemInfo.getJavaVendor();
        // Assert – the method should return exactly what the mock supplied (or null).
        assertEquals(expected, actual, description);
    }

    /**
     * Test that a {@link SecurityException} thrown by {@code OptionHelper.getSystemProperty}
     * is handled gracefully and results in the default value (null).
     */
    @Test
    void testGetJavaVendor_SecurityExceptionReturnsDefault() {
        // Arrange – make the static call throw a SecurityException.
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenThrow(new SecurityException("Access denied"));
        // Act – invoke the method under test.
        String actual = SystemInfo.getJavaVendor();
        // Assert – the method should swallow the exception and return the default (null).
        assertNull(actual, "When a SecurityException occurs, getJavaVendor should return null.");
    }
}
