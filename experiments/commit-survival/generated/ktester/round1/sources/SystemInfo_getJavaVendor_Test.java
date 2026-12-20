package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SystemInfo_getJavaVendor_Test {

    /**
     * Mocked static for {@link OptionHelper}.
     */
    private MockedStatic<OptionHelper> optionHelperMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test interference.
        optionHelperMock = Mockito.mockStatic(OptionHelper.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that other tests (or the JVM) are not affected.
        if (optionHelperMock != null) {
            optionHelperMock.close();
        }
    }

    @Test
    void getJavaVendor_returnsConfiguredVendor() {
        // given
        String expectedVendor = "Oracle Corporation";
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(expectedVendor);
        // when
        String actualVendor = SystemInfo.getJavaVendor();
        // then
        assertEquals(expectedVendor, actualVendor, "SystemInfo.getJavaVendor() should return the value provided by OptionHelper");
    }

    @Test
    void getJavaVendor_returnsNullWhenPropertyNotSet() {
        // given
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(null);
        // when
        String actualVendor = SystemInfo.getJavaVendor();
        // then
        assertNull(actualVendor, "SystemInfo.getJavaVendor() should return null when OptionHelper returns null");
    }

    /**
     * When the system property {@code java.vendor} is defined as an empty string,
     * the method should return that empty string (no default substitution).
     */
    @Test
    void getJavaVendor_returnsEmptyStringWhenPropertyIsEmpty() {
        // given
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn("");
        // when
        String actualVendor = SystemInfo.getJavaVendor();
        // then
        assertEquals("", actualVendor, "SystemInfo.getJavaVendor() should return the empty string when the property value is empty");
    }

    /**
     * When a {@link SecurityException} is thrown while accessing the system property,
     * {@code getJavaVendor()} should fall back to the default value {@code null}.
     */
    @Test
    void getJavaVendor_returnsNullWhenSecurityExceptionThrown() {
        // given
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenThrow(new SecurityException("access denied"));
        // when
        String actualVendor = SystemInfo.getJavaVendor();
        // then
        assertNull(actualVendor, "SystemInfo.getJavaVendor() should return null when a SecurityException occurs");
    }

    /**
     * Additional sanity check with a different, typical vendor name.
     */
    @Test
    void getJavaVendor_returnsAnotherTypicalVendor() {
        // given
        String expectedVendor = "Oracle Corp";
        optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(expectedVendor);
        // when
        String actualVendor = SystemInfo.getJavaVendor();
        // then
        assertEquals(expectedVendor, actualVendor, "SystemInfo.getJavaVendor() should correctly return another typical vendor name");
    }
}
