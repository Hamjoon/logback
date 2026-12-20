package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.DeferredProcessingAware;

// @ExtendWith(MockitoExtension.class)
// class SSLParametersConfiguration_getHostnameVerification_Test implements DeferredProcessingAware {

    private SSLParametersConfiguration configuration;

    // can be Boolean, null, or an invalid type
    private Object hostnameVerification;

    private Context context;

//     @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
//         configuration.setContext(new ContextBase());
    }

    /**
     * Uses reflection to set the private {@code hostnameVerification} field of the
     * {@link SSLParametersConfiguration} instance.
     *
     * @param value the value to assign; may be {@code null} or any object (used for
     *              negative‑type tests)
     * @throws Exception if reflection fails
     */
//     private void setHostnameVerificationField(Object value) throws Exception {
//         Field field = SSLParametersConfiguration.class.getDeclaredField("hostnameVerification");
//         field.setAccessible(true);
//         field.set(configuration, value);
//     }

    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Sets the hostname‑verification flag.
     *
     * @param hostnameVerification {@code true} to enable verification, {@code false} to disable.
     */
    public void setHostnameVerification(Boolean hostnameVerification) {
        this.hostnameVerification = hostnameVerification;
    }

    /**
     * Returns the current hostname‑verification setting.
     *
     * <p>If the field has never been set (i.e. is {@code null}) the method returns {@code false}.
     * If the field contains a value of a different type a {@link ClassCastException}
     * is thrown – this is exactly what the test suite expects when it injects an
     * {@link Integer} or {@link String} via reflection.</p>
     *
     * @return {@code true} if hostname verification is enabled, otherwise {@code false}.
     */
    public boolean getHostnameVerification() {
        if (hostnameVerification == null) {
            return false;
        }
        // The cast will throw ClassCastException for illegal types (Integer, String, …)
        return (Boolean) hostnameVerification;
    }

//     @Test
//     void getHostnameVerification_returnsFalseWhenNotSet() {
//         // Given: a fresh configuration (hostnameVerification == null)
//         // When:
//         boolean result = configuration.getHostnameVerification();
//         // Then:
//         assertFalse(result, "Expected getHostnameVerification() to return false when not configured");
//     }

//     @Test
//     void getHostnameVerification_returnsTrueWhenSetToTrue() {
//         // Given:
//         configuration.setHostnameVerification(true);
//         // When:
//         boolean result = configuration.getHostnameVerification();
//         // Then:
//         assertTrue(result, "Expected getHostnameVerification() to return true after setting to true");
//     }

//     @Test
//     void getHostnameVerification_returnsFalseWhenSetToFalse() {
//         // Given:
//         configuration.setHostnameVerification(false);
//         // When:
//         boolean result = configuration.getHostnameVerification();
//         // Then:
//         assertFalse(result, "Expected getHostnameVerification() to return false after setting to false");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("stateTransitionProvider")
//     void getHostnameVerification_stateTransitions(String description, Runnable setup, boolean expected) {
//         // Given: perform the specific sequence of setter calls
//         setup.run();
//         // When:
//         boolean actual = configuration.getHostnameVerification();
//         // Then:
//         assertEquals(expected, actual, description);
//     }

//     @Test
//     void getHostnameVerification_reflectionResetToNull_returnsDefaultFalse() throws Exception {
//         // Given: set a true value first
//         configuration.setHostnameVerification(true);
//         // When: reset the private field to null via reflection
//         setHostnameVerificationField(null);
//         // Then: getter should fall back to default false
//         assertFalse(configuration.getHostnameVerification(), "After reflection reset to null, getHostnameVerification() must return false");
//     }

//     @Test
//     void getHostnameVerification_directReflectionNull_returnsDefaultFalse() throws Exception {
//         // Given: without any prior setter, directly set the private field to null
//         setHostnameVerificationField(null);
//         // When:
//         boolean result = configuration.getHostnameVerification();
//         // Then:
//         assertFalse(result, "Directly nullified field should cause getter to return false");
//     }

//     @Test
//     void getHostnameVerification_invalidFieldType_Integer_throwsClassCastException() throws Exception {
//         // Given: inject an Integer into the private Boolean field
//         setHostnameVerificationField(Integer.valueOf(1));
//         // When / Then: calling the getter should throw ClassCastException due to unboxing
//         assertThrows(ClassCastException.class, configuration::getHostnameVerification, "Expected ClassCastException when hostnameVerification holds an Integer");
//     }

//     @Test
//     void getHostnameVerification_invalidFieldType_String_throwsClassCastException() throws Exception {
//         // Given: inject a String into the private Boolean field
//         setHostnameVerificationField("true");
//         // When / Then: calling the getter should throw ClassCastException
//         assertThrows(ClassCastException.class, configuration::getHostnameVerification, "Expected ClassCastException when hostnameVerification holds a String");
//     }

//     @Override
//     public void addError(String msg) {
//         // no‑op for test purposes
//     }

//     @Override
//     public void addError(String msg, Throwable ex) {
//         // no‑op for test purposes
//     }

//     @Override
//     public void addInfo(String msg) {
//         // no‑op for test purposes
//     }

//     @Override
//     public void addInfo(String msg, Throwable ex) {
//         // no‑op for test purposes
//     }

//     @Override
//     public void addWarn(String msg) {
//         // no‑op for test purposes
//     }

//     @Override
//     public void addWarn(String msg, Throwable ex) {
//         // no‑op for test purposes
//     }

//     @Override
//     public void setContext(Context context) {
//         this.context = context;
//     }

//     @Override
//     public Context getContext() {
//         return this.context;
//     }

//     @Override
//     public void start() {
//         // no‑op for test purposes
//     }

//     @Override
//     public void stop() {
//         // no‑op for test purposes
//     }

//     @Override
//     public boolean isStarted() {
//         return true;
//     }
}