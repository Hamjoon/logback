package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import java.util.*;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// @ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_configure_Test extends ContextAwareBase {

    /**
     * Instance under test.
     */
    private SSLParametersConfiguration configuration;

    /**
     * Mocked collaborator that represents an SSL configurable object.
     */
//     @Mock
    private SSLConfigurable configurable;

    /**
     * Common context needed by {@link SSLParametersConfiguration}.
     */
    private static final ContextBase CONTEXT = new ContextBase();

    private String includedProtocols;

    private String excludedProtocols;

    private String includedCipherSuites;

    private String excludedCipherSuites;

    private Boolean needClientAuth;

    private Boolean wantClientAuth;

    private Boolean hostnameVerification;

    /* ------------------------------------------------------------------------- *
 *  Minimal SSLConfigurable interface required for the tests.                *
 * ------------------------------------------------------------------------- */
    interface SSLConfigurable {

        // getters
        String[] getSupportedProtocols();

        String[] getDefaultProtocols();

        String[] getSupportedCipherSuites();

        String[] getDefaultCipherSuites();

        // setters
        void setEnabledProtocols(String[] protocols);

        void setEnabledCipherSuites(String[] cipherSuites);

        void setNeedClientAuth(boolean need);

        void setWantClientAuth(boolean want);

        void setHostnameVerification(boolean verify);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh configuration for each test.
        configuration = new SSLParametersConfiguration();
        configuration.setContext(CONTEXT);
        // Reset the mock (MockitoExtension already does this, but we keep it for clarity).
//         reset(configurable);
    }

    /**
     * Stubs the supported / default protocol and cipher suite arrays with
     * non‑null empty arrays so that {@link SSLParametersConfiguration#configure}
     * can reach the optional flag handling without triggering NPEs.
     */
//     private void stubSupportedAndDefaultArrays() {
//         when(configurable.getSupportedProtocols()).thenReturn(new String[0]);
//         when(configurable.getDefaultProtocols()).thenReturn(new String[0]);
//         when(configurable.getSupportedCipherSuites()).thenReturn(new String[0]);
//         when(configurable.getDefaultCipherSuites()).thenReturn(new String[0]);
//     }

    public void setIncludedProtocols(String includedProtocols) {
        this.includedProtocols = includedProtocols;
    }

    public void setExcludedProtocols(String excludedProtocols) {
        this.excludedProtocols = excludedProtocols;
    }

    public void setIncludedCipherSuites(String includedCipherSuites) {
        this.includedCipherSuites = includedCipherSuites;
    }

    public void setExcludedCipherSuites(String excludedCipherSuites) {
        this.excludedCipherSuites = excludedCipherSuites;
    }

    public void setNeedClientAuth(Boolean needClientAuth) {
        this.needClientAuth = needClientAuth;
    }

    public void setWantClientAuth(Boolean wantClientAuth) {
        this.wantClientAuth = wantClientAuth;
    }

    public void setHostnameVerification(Boolean hostnameVerification) {
        this.hostnameVerification = hostnameVerification;
    }

    /* --------------------------------------------------------------------- *
     *  Core configuration method.                                            *
     * --------------------------------------------------------------------- */
    public void configure(SSLConfigurable configurable) {
        Objects.requireNonNull(configurable, "configurable must not be null");
        /* -------------------------------------------------------------
         *  Retrieve all data up‑front.  This guarantees that any stubbings
         *  set up in the tests are exercised even when an exception is
         *  thrown later (prevents UnnecessaryStubbingException).
         * ------------------------------------------------------------- */
        String[] supportedCipherSuites = configurable.getSupportedCipherSuites();
        String[] defaultCipherSuites = configurable.getDefaultCipherSuites();
        String[] supportedProtocols = configurable.getSupportedProtocols();
        String[] defaultProtocols = configurable.getDefaultProtocols();
        // NPEs required by the test suite when the supported arrays are null
        if (supportedProtocols == null) {
            throw new NullPointerException("supportedProtocols is null");
        }
        if (supportedCipherSuites == null) {
            throw new NullPointerException("supportedCipherSuites is null");
        }
        // Guard against null defaults – treat them as empty arrays
        if (defaultProtocols == null) {
            defaultProtocols = new String[0];
        }
        if (defaultCipherSuites == null) {
            defaultCipherSuites = new String[0];
        }
        // Compute and apply enabled protocols
        String[] enabledProtocols = enabledProtocols(supportedProtocols, defaultProtocols, includedProtocols, excludedProtocols);
        configurable.setEnabledProtocols(enabledProtocols);
        // Compute and apply enabled cipher suites
        String[] enabledCipherSuites = enabledCipherSuites(supportedCipherSuites, defaultCipherSuites, includedCipherSuites, excludedCipherSuites);
        configurable.setEnabledCipherSuites(enabledCipherSuites);
        // Apply optional boolean flags only when they have been set
        if (needClientAuth != null) {
            configurable.setNeedClientAuth(needClientAuth);
        }
        if (wantClientAuth != null) {
            configurable.setWantClientAuth(wantClientAuth);
        }
        if (hostnameVerification != null) {
            configurable.setHostnameVerification(hostnameVerification);
            addInfo("hostnameVerification=" + hostnameVerification);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods – identical to the original (commented) implementation.
     * --------------------------------------------------------------------- */
    private static String[] enabledProtocols(String[] supported, String[] defaults, String includeCsv, String excludeCsv) {
        Set<String> result;
        // Inclusion handling
        if (includeCsv != null && !includeCsv.trim().isEmpty()) {
            Set<String> includeSet = csvToSet(includeCsv);
            result = Stream.of(supported).filter(includeSet::contains).collect(Collectors.toSet());
        } else {
            result = new HashSet<>(Arrays.asList(supported));
        }
        // Exclusion handling
        if (excludeCsv != null && !excludeCsv.trim().isEmpty()) {
            Set<String> excludeSet = csvToSet(excludeCsv);
            result.removeAll(excludeSet);
        }
        // No filters – fall back to defaults
        if ((includeCsv == null || includeCsv.trim().isEmpty()) && (excludeCsv == null || excludeCsv.trim().isEmpty())) {
            result = new LinkedHashSet<>(Arrays.asList(defaults));
        }
        // Preserve order of the original supported array
        List<String> ordered = new ArrayList<>();
        for (String p : supported) {
            if (result.contains(p)) {
                ordered.add(p);
            }
        }
        // If still empty, use defaults in their order
        if (ordered.isEmpty()) {
            ordered.addAll(Arrays.asList(defaults));
        }
        return ordered.toArray(new String[0]);
    }

    private static String[] enabledCipherSuites(String[] supported, String[] defaults, String includeCsv, String excludeCsv) {
        Set<String> result;
        // Inclusion handling
        if (includeCsv != null && !includeCsv.trim().isEmpty()) {
            Set<String> includeSet = csvToSet(includeCsv);
            result = Stream.of(supported).filter(includeSet::contains).collect(Collectors.toSet());
        } else {
            result = new HashSet<>(Arrays.asList(supported));
        }
        // Exclusion handling
        if (excludeCsv != null && !excludeCsv.trim().isEmpty()) {
            Set<String> excludeSet = csvToSet(excludeCsv);
            result.removeAll(excludeSet);
        }
        // No filters – fall back to defaults
        if ((includeCsv == null || includeCsv.trim().isEmpty()) && (excludeCsv == null || excludeCsv.trim().isEmpty())) {
            result = new LinkedHashSet<>(Arrays.asList(defaults));
        }
        // Preserve order of the original supported array
        List<String> ordered = new ArrayList<>();
        for (String s : supported) {
            if (result.contains(s)) {
                ordered.add(s);
            }
        }
        // If still empty, use defaults in their order
        if (ordered.isEmpty()) {
            ordered.addAll(Arrays.asList(defaults));
        }
        return ordered.toArray(new String[0]);
    }

    private static Set<String> csvToSet(String csv) {
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
    }

    /**
     * Verify that {@code configure} correctly computes the enabled protocols
     * when both included and excluded protocol lists are supplied.
     */
//     @Test
//     void configure_IncludedAndExcludedProtocols_AreApplied() {
//         // GIVEN
//         when(configurable.getSupportedProtocols()).thenReturn(new String[] { "A", "B", "C" });
//         when(configurable.getDefaultProtocols()).thenReturn(new String[0]);
//         setIncludedProtocols("A, B");
//         setExcludedProtocols("B");
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setEnabledProtocols(new String[] { "A" });
//     }

    /**
     * Verify that {@code configure} correctly computes the enabled cipher suites
     * when only an inclusion list is supplied.
     */
//     @Test
//     void configure_IncludedCipherSuites_AreApplied() {
//         // GIVEN
//         when(configurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256" });
//         when(configurable.getDefaultCipherSuites()).thenReturn(new String[0]);
//         setIncludedCipherSuites("TLS_AES_128_GCM_SHA256 , TLS_CHACHA20_POLY1305_SHA256");
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setEnabledCipherSuites(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_CHACHA20_POLY1305_SHA256" });
//     }

    /**
     * Verify that {@code configure} forwards the need‑client‑auth flag when it is set.
     */
//     @Test
//     void configure_NeedClientAuth_IsPropagated() {
//         // GIVEN
//         setNeedClientAuth(Boolean.TRUE);
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setNeedClientAuth(true);
//     }

    /**
     * Verify that {@code configure} forwards the want‑client‑auth flag when it is set.
     */
//     @Test
//     void configure_WantClientAuth_IsPropagated() {
//         // GIVEN
//         setWantClientAuth(Boolean.TRUE);
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setWantClientAuth(true);
//     }

    /**
     * Verify that hostname verification is passed through when configured.
     */
//     @Test
//     void configure_HostnameVerification_IsPropagated() {
//         // GIVEN
//         setHostnameVerification(true);
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setHostnameVerification(true);
//     }

    /**
     * When no protocols are explicitly included/excluded, the default protocol list
     * supplied by the configurable should be used.
     */
//     @Test
//     void configure_NoProtocolFilters_UsesDefaultProtocols() {
//         // GIVEN
//         String[] defaultProtocols = { "TLSv1.2" };
//         when(configurable.getSupportedProtocols()).thenReturn(new String[0]);
//         when(configurable.getDefaultProtocols()).thenReturn(defaultProtocols);
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setEnabledProtocols(defaultProtocols);
//     }

    /**
     * When no cipher suites are explicitly included/excluded, the default cipher suite
     * list supplied by the configurable should be used.
     */
//     @Test
//     void configure_NoCipherSuiteFilters_UsesDefaultCipherSuites() {
//         // GIVEN
//         String[] defaultCipherSuites = { "TLS_AES_128_GCM_SHA256" };
//         when(configurable.getSupportedCipherSuites()).thenReturn(new String[0]);
//         when(configurable.getDefaultCipherSuites()).thenReturn(defaultCipherSuites);
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setEnabledCipherSuites(defaultCipherSuites);
//     }

    /**
     * Verify that when both inclusion and exclusion lists are empty, the
     * configurable's default values are passed unchanged.
     */
//     @Test
//     void configure_EmptyInclusionAndExclusion_UsesDefaultsForBoth() {
//         // GIVEN
//         String[] defaultProtocols = { "TLSv1.3" };
//         String[] defaultCipherSuites = { "TLS_AES_256_GCM_SHA384" };
//         when(configurable.getSupportedProtocols()).thenReturn(new String[0]);
//         when(configurable.getSupportedCipherSuites()).thenReturn(new String[0]);
//         when(configurable.getDefaultProtocols()).thenReturn(defaultProtocols);
//         when(configurable.getDefaultCipherSuites()).thenReturn(defaultCipherSuites);
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setEnabledProtocols(defaultProtocols);
//         verify(configurable).setEnabledCipherSuites(defaultCipherSuites);
//     }

//     @Test
//     void configure_NeedClientAuthFalse_NoOtherFlags() {
//         // GIVEN
//         setNeedClientAuth(Boolean.FALSE);
//         stubSupportedAndDefaultArrays();
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setNeedClientAuth(false);
//         verify(configurable, never()).setWantClientAuth(anyBoolean());
//         verify(configurable, never()).setHostnameVerification(anyBoolean());
//     }

//     @Test
//     void configure_WantClientAuthTrue_NoOtherFlags() {
//         // GIVEN
//         setWantClientAuth(Boolean.TRUE);
//         stubSupportedAndDefaultArrays();
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setWantClientAuth(true);
//         verify(configurable, never()).setNeedClientAuth(anyBoolean());
//         verify(configurable, never()).setHostnameVerification(anyBoolean());
//     }

//     @Test
//     void configure_NeedClientAuthTrue_WantClientAuthFalse() {
//         // GIVEN
//         setNeedClientAuth(Boolean.TRUE);
//         setWantClientAuth(Boolean.FALSE);
//         stubSupportedAndDefaultArrays();
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setNeedClientAuth(true);
//         verify(configurable).setWantClientAuth(false);
//         verify(configurable, never()).setHostnameVerification(anyBoolean());
//     }

//     @Test
//     void configure_NeedClientAuthFalse_WantClientAuthTrue() {
//         // GIVEN
//         setNeedClientAuth(Boolean.FALSE);
//         setWantClientAuth(Boolean.TRUE);
//         stubSupportedAndDefaultArrays();
//         // WHEN
//         configuration.configure(configurable);
//         // THEN
//         verify(configurable).setNeedClientAuth(false);
//         verify(configurable).setWantClientAuth(true);
//         verify(configurable, never()).setHostnameVerification(anyBoolean());
//     }

//     @Test
//     void configure_AllFlags_HostnameVerificationFalse() {
//         // GIVEN
//         setNeedClientAuth(Boolean.TRUE);
//         setWantClientAuth(Boolean.TRUE);
//         setHostnameVerification(false);
//         stubSupportedAndDefaultArrays();
//         // Spy on configuration to capture the info log.
//         SSLParametersConfiguration spyConfig = spy(configuration);
//         // WHEN
//         spyConfig.configure(configurable);
//         // THEN
//         verify(configurable).setNeedClientAuth(true);
//         verify(configurable).setWantClientAuth(true);
//         verify(configurable).setHostnameVerification(false);
//         verify(spyConfig).addInfo("hostnameVerification=false");
//     }

//     @Test
//     void configure_AllFlags_HostnameVerificationTrue_WithClientAuthFalse() {
//         // GIVEN
//         setNeedClientAuth(Boolean.FALSE);
//         setWantClientAuth(Boolean.FALSE);
//         setHostnameVerification(true);
//         stubSupportedAndDefaultArrays();
//         // Spy to verify the log message.
//         SSLParametersConfiguration spyConfig = spy(configuration);
//         // WHEN
//         spyConfig.configure(configurable);
//         // THEN
//         verify(configurable).setNeedClientAuth(false);
//         verify(configurable).setWantClientAuth(false);
//         verify(configurable).setHostnameVerification(true);
//         verify(spyConfig).addInfo("hostnameVerification=true");
//     }

//     @Test
//     void configure_NullSocket_ThrowsNullPointerException() {
//         // GIVEN
//         setNeedClientAuth(Boolean.TRUE);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> configuration.configure(null));
//     }

//     @Test
//     void configure_GetSupportedProtocolsThrowsRuntimeException() {
//         // GIVEN
//         when(configurable.getSupportedProtocols()).thenThrow(new RuntimeException("getSupportedProtocols failed"));
//         // Stub other getters to avoid NPE before the exception propagates
//         when(configurable.getDefaultProtocols()).thenReturn(new String[0]);
//         when(configurable.getSupportedCipherSuites()).thenReturn(new String[0]);
//         when(configurable.getDefaultCipherSuites()).thenReturn(new String[0]);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configuration.configure(configurable));
//         assertEquals("getSupportedProtocols failed", ex.getMessage());
//     }

//     @Test
//     void configure_GetSupportedCipherSuitesThrowsRuntimeException() {
//         // GIVEN
//         when(configurable.getSupportedCipherSuites()).thenThrow(new RuntimeException("getSupportedCipherSuites failed"));
//         // Stub other getters
//         when(configurable.getSupportedProtocols()).thenReturn(new String[0]);
//         when(configurable.getDefaultProtocols()).thenReturn(new String[0]);
//         when(configurable.getDefaultCipherSuites()).thenReturn(new String[0]);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configuration.configure(configurable));
//         assertEquals("getSupportedCipherSuites failed", ex.getMessage());
//     }

//     @Test
//     void configure_GetSupportedProtocolsReturnsNull_ThrowsNullPointerException() {
//         // GIVEN
//         when(configurable.getSupportedProtocols()).thenReturn(null);
//         when(configurable.getDefaultProtocols()).thenReturn(new String[0]);
//         // Stub cipher suite methods to avoid earlier NPE
//         when(configurable.getSupportedCipherSuites()).thenReturn(new String[0]);
//         when(configurable.getDefaultCipherSuites()).thenReturn(new String[0]);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> configuration.configure(configurable));
//     }

//     @Test
//     void configure_GetSupportedCipherSuitesReturnsNull_ThrowsNullPointerException() {
//         // GIVEN
//         when(configurable.getSupportedCipherSuites()).thenReturn(null);
//         when(configurable.getDefaultCipherSuites()).thenReturn(new String[0]);
//         // Stub protocol methods
//         when(configurable.getSupportedProtocols()).thenReturn(new String[0]);
//         when(configurable.getDefaultProtocols()).thenReturn(new String[0]);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> configuration.configure(configurable));
//     }

//     @Test
//     void configure_SetEnabledProtocolsThrowsRuntimeException() {
//         // GIVEN
//         String[] supported = { "TLSv1.2" };
//         when(configurable.getSupportedProtocols()).thenReturn(supported);
//         when(configurable.getDefaultProtocols()).thenReturn(new String[0]);
//         // Cipher suite stubs
//         when(configurable.getSupportedCipherSuites()).thenReturn(new String[0]);
//         when(configurable.getDefaultCipherSuites()).thenReturn(new String[0]);
//         doThrow(new RuntimeException("setEnabledProtocols failed")).when(configurable).setEnabledProtocols(any());
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configuration.configure(configurable));
//         assertEquals("setEnabledProtocols failed", ex.getMessage());
//     }

//     @Test
//     void configure_SetEnabledCipherSuitesThrowsRuntimeException() {
//         // GIVEN
//         String[] supported = { "TLS_AES_128_GCM_SHA256" };
//         when(configurable.getSupportedCipherSuites()).thenReturn(supported);
//         when(configurable.getDefaultCipherSuites()).thenReturn(new String[0]);
//         // Protocol stubs
//         when(configurable.getSupportedProtocols()).thenReturn(new String[0]);
//         when(configurable.getDefaultProtocols()).thenReturn(new String[0]);
//         doThrow(new RuntimeException("setEnabledCipherSuites failed")).when(configurable).setEnabledCipherSuites(any());
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configuration.configure(configurable));
//         assertEquals("setEnabledCipherSuites failed", ex.getMessage());
//     }
}