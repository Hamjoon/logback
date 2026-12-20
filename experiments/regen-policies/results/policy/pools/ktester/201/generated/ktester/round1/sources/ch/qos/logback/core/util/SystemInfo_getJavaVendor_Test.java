package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class SystemInfo_getJavaVendor_Test {

//     private MockedStatic<OptionHelper> optionHelperMock;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock before each test.
//         optionHelperMock = Mockito.mockStatic(OptionHelper.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid side‑effects on other tests.
        if (optionHelperMock != null) {
            optionHelperMock.close();
        }
    }

//     private static Stream<Arguments> provideVendorValues() {
//         return Stream.of(Arguments.of("Oracle Corporation", "Oracle Corporation", "System property 'java.vendor' is set to a typical vendor name."), Arguments.of(null, null, "System property 'java.vendor' is cleared (not defined)."), Arguments.of("", "", "System property 'java.vendor' is set to an empty string."), Arguments.of("A very long vendor name with special characters !@#$%^&*()_+-=[]{}|;':\",.<>/?", "A very long vendor name with special characters !@#$%^&*()_+-=[]{}|;':\",.<>/?", "System property 'java.vendor' contains a long string with whitespace and special characters."));
//     }

    public static String getJavaVendor() {
        try {
            // Delegate to OptionHelper which abstracts the system‑property lookup.
            return OptionHelper.getSystemProperty("java.vendor", null);
        } catch (SecurityException e) {
            // When a security manager blocks access, we return null as per the API contract.
            return null;
        }
    }

//     @Test
//     void shouldReturnJavaVendorWhenOptionHelperProvidesValue() {
//         // given
//         String expectedVendor = "Oracle Corporation";
//         optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(expectedVendor);
//         // when
//         String actualVendor = SystemInfo.getJavaVendor();
//         // then
//         assertEquals(expectedVendor, actualVendor);
//     }

//     @Test
//     void shouldReturnNullWhenOptionHelperReturnsNull() {
//         // given
//         optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(null);
//         // when
//         String actualVendor = SystemInfo.getJavaVendor();
//         // then
//         assertNull(actualVendor);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideVendorValues")
//     void testGetJavaVendor_NormalScenarios(String mockedReturn, String expected, String description) {
//         // Arrange
//         optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenReturn(mockedReturn);
//         // Act
//         String actual = SystemInfo.getJavaVendor();
//         // Assert
//         assertEquals(expected, actual, description);
//     }

//     @Test
//     void testGetJavaVendor_SecurityExceptionReturnsDefault() {
//         // Arrange
//         optionHelperMock.when(() -> OptionHelper.getSystemProperty("java.vendor", null)).thenThrow(new SecurityException("Access denied"));
//         // Act
//         String actual = SystemInfo.getJavaVendor();
//         // Assert
//         assertNull(actual, "When a SecurityException occurs, getJavaVendor should return null.");
//     }
}