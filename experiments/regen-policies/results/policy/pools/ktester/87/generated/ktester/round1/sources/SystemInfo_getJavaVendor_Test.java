package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SystemInfo_getJavaVendor_Test {

    /**
     * Mocked static helper for OptionHelper
     */
    private MockedStatic<OptionHelper> optionHelperMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test interference.
        optionHelperMock = mockStatic(OptionHelper.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that other tests (if any) are not affected.
        if (optionHelperMock != null) {
            optionHelperMock.close();
        }
    }

    private static Stream<Arguments> provideVendorStrings() {
        return Stream.of(// description, mocked return value, expected result
        Arguments.of("System property is an empty string", "", ""), Arguments.of("System property contains only whitespace", "   ", "   "), Arguments.of("System property holds a custom non‑empty value", "OpenJDK Community", "OpenJDK Community"));
    }

    @Test
    void getJavaVendor_returnsValueProvidedByOptionHelper() {
        // given
        String expectedVendor = "Oracle Corporation";
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(expectedVendor);
        // when
        String actualVendor = SystemInfo.getJavaVendor();
        // then
        assertEquals(expectedVendor, actualVendor);
        optionHelperMock.verify(() -> OptionHelper.getSystemProperty("java.vendor", null));
    }

    @Test
    void getJavaVendor_returnsNullWhenOptionHelperReturnsNull() {
        // given
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(null);
        // when
        String actualVendor = SystemInfo.getJavaVendor();
        // then
        assertNull(actualVendor);
        optionHelperMock.verify(() -> OptionHelper.getSystemProperty("java.vendor", null));
    }

    /**
     * Parameterized test covering several valid return values from {@code OptionHelper},
     * including empty string, whitespace‑only string and a custom vendor name.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideVendorStrings")
    void getJavaVendor_returnsVariousStringValues(String description, String mockedReturn, String expected) {
        // given
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(mockedReturn);
        // when
        String actual = SystemInfo.getJavaVendor();
        // then
        assertEquals(expected, actual, description);
        optionHelperMock.verify(() -> OptionHelper.getSystemProperty("java.vendor", null));
    }

    /**
     * When a {@link SecurityException} is thrown while reading the system property,
     * {@code getJavaVendor()} should let the exception propagate.
     */
    @Test
    void getJavaVendor_propagatesSecurityException() {
        // given
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenThrow(new SecurityException("access denied"));
        // when / then
        SecurityException thrown = assertThrows(SecurityException.class, SystemInfo::getJavaVendor, "Expected getJavaVendor() to propagate SecurityException");
        assertEquals("access denied", thrown.getMessage());
        optionHelperMock.verify(() -> OptionHelper.getSystemProperty("java.vendor", null));
    }
}
