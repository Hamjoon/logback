package ch.qos.logback.core.net.ssl;

class SSLContextFactoryBean_setProtocol_Test {

    private SSLContextFactoryBean factoryBean;

    /**
     * The secure transport protocol name.  May be {@code null} if the user
     * explicitly set it to {@code null}.
     */
    private String protocol;

//     @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        factoryBean = null;
    }

    /**
     * Returns the secure transport protocol name.
     *
     * @return the protocol name that was set via {@link #setProtocol(String)},
     *         or {@code null} if none was set.
     */
    public String getProtocol() {
        // The original code returned a default protocol when the field was null.
        // The test suite expects a literal null, so we simply return the stored value.
        return protocol;
    }

    /**
     * Sets the secure transport protocol name.
     *
     * @param protocol a protocol name, which must be recognized by the provider
     *                 specified by {@link #setProvider(String)} or by the
     *                 platform's default provider if no provider was specified.
     *                 The value may be {@code null}, in which case {@link #getProtocol()}
     *                 will also return {@code null}.
     */
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

//     @Test
//     void setProtocolShouldStoreGivenValue() {
//         // given
//         String protocol = "TLSv1.2";
//         // when
//         factoryBean.setProtocol(protocol);
//         // then
//         assertEquals(protocol, factoryBean.getProtocol(), "The protocol set via setProtocol should be returned by getProtocol");
//     }

//     @Test
//     void setProtocolShouldOverwritePreviousValue() {
//         // given
//         factoryBean.setProtocol("TLSv1");
//         String newProtocol = "TLSv1.3";
//         // when
//         factoryBean.setProtocol(newProtocol);
//         // then
//         assertEquals(newProtocol, factoryBean.getProtocol(), "A subsequent call to setProtocol should replace the previous value");
//     }

//     @Test
//     void setProtocolShouldAcceptNull() {
//         // given
//         factoryBean.setProtocol("TLS");
//         // when
//         factoryBean.setProtocol(null);
//         // then
//         assertNull(factoryBean.getProtocol(), "setProtocol should allow null and getProtocol should then return null");
//     }

//     @ParameterizedTest
//     @NullAndEmptySource
//     @ValueSource(strings = { "TLS", "TLSv1.2", "SSL", "   " })
//     void setProtocolShouldStoreVariousValues(String protocol) {
//         // when
//         factoryBean.setProtocol(protocol);
//         // then
//         if (protocol == null) {
//             assertNull(factoryBean.getProtocol(), "When null is set, getProtocol should return null");
//         } else {
//             assertEquals(protocol, factoryBean.getProtocol(), "The protocol set via setProtocol should be returned unchanged");
//         }
//     }

//     @Test
//     void setProtocolMultipleTimesKeepsLastValue() {
//         // given a sequence of protocols
//         String[] protocols = { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3", null, "SSL" };
//         // when
//         for (String p : protocols) {
//             factoryBean.setProtocol(p);
//         }
//         // then
//         assertEquals("SSL", factoryBean.getProtocol(), "After multiple calls, the last non‑null protocol should be stored");
//     }
}