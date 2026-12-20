package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class SystemInfo_getJavaVendor_Test {

    /**
     * Mocked static for {@link OptionHelper}.
     */
//     private MockedStatic<OptionHelper> optionHelperMock;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test interference.
//         optionHelperMock = Mockito.mockStatic(OptionHelper.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that other tests (or the JVM) are not affected.
        if (optionHelperMock != null) {
            optionHelperMock.close();
        }
    }

    /**
     * Returns the value of the {@code java.vendor} system property, or {@code null}
     * if the property is not set or cannot be accessed due to a
     * {@link SecurityException}.
     *
     * @return the Java vendor string, or {@code null} if unavailable
     */
    public static String getJavaVendor() {
        try {
            // Delegate to OptionHelper which safely handles default values.
            return OptionHelper.getSystemProperty("java.vendor", null);
        } catch (SecurityException e) {
            // When a security manager blocks access, we treat the property as absent.
            return null;
        }
    }

    public static String getJavaVersion() {
        try {
            return OptionHelper.getSystemProperty("java.version", null);
        } catch (SecurityException e) {
            return null;
        }
    }

    public static String getOsName() {
        try {
            return OptionHelper.getSystemProperty("os.name", null);
        } catch (SecurityException e) {
            return null;
        }
    }

//     @Test
//     void getJavaVendor_returnsConfiguredVendor() {
//         // given
//         String expectedVendor = "Oracle Corporation";
//         optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(expectedVendor);
//         // when
//         String actualVendor = SystemInfo.getJavaVendor();
//         // then
//         assertEquals(expectedVendor, actualVendor, "SystemInfo.getJavaVendor() should return the value provided by OptionHelper");
//     }

//     @Test
//     void getJavaVendor_returnsNullWhenPropertyNotSet() {
//         // given
//         optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(null);
//         // when
//         String actualVendor = SystemInfo.getJavaVendor();
//         // then
//         assertNull(actualVendor, "SystemInfo.getJavaVendor() should return null when OptionHelper returns null");
//     }

//     @Test
//     void getJavaVendor_returnsEmptyStringWhenPropertyIsEmpty() {
//         // given
//         optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn("");
//         // when
//         String actualVendor = SystemInfo.getJavaVendor();
//         // then
//         assertEquals("", actualVendor, "SystemInfo.getJavaVendor() should return the empty string when the property value is empty");
//     }

//     @Test
//     void getJavaVendor_returnsNullWhenSecurityExceptionThrown() {
//         // given
//         optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenThrow(new SecurityException("access denied"));
//         // when
//         String actualVendor = SystemInfo.getJavaVendor();
//         // then
//         assertNull(actualVendor, "SystemInfo.getJavaVendor() should return null when a SecurityException occurs");
//     }

//     @Test
//     void getJavaVendor_returnsAnotherTypicalVendor() {
//         // given
//         String expectedVendor = "Oracle Corp";
//         optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(expectedVendor);
//         // when
//         String actualVendor = SystemInfo.getJavaVendor();
//         // then
//         assertEquals(expectedVendor, actualVendor, "SystemInfo.getJavaVendor() should correctly return another typical vendor name");
//     }
}