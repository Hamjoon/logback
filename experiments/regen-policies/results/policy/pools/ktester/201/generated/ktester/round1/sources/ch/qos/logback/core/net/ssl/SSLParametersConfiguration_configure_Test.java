package ch.qos.logback.core.net.ssl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_configure_Test {

    //     @Mock
    SSLConfigurable mockConfigurable;

    SSLParametersConfiguration configuration;

    /* ------------------------------------------------------------ *
     *  Configuration properties                                      *
     * ------------------------------------------------------------ */
    private String includedProtocols;

    private String excludedProtocols;

    private String includedCipherSuites;

    private String excludedCipherSuites;

    private Boolean needClientAuth;

    private Boolean wantClientAuth;

    private Boolean hostnameVerification;

    //     @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        // Provide sensible defaults for the mock so that the configuration
        // logic can operate without NPEs.
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1", "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1.2" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
    }

    //     @AfterEach
    void teardownAfterEach() {
        // No additional verification needed; MockitoExtension will verify
        // that there are no unexpected interactions.
    }

    /* ------------------------------------------------------------ *
     *  Setters (used by the tests)                               *
     * ------------------------------------------------------------ */
    public void setIncludedProtocols(String includedProtocols) {
        this.includedProtocols = includedProtocols;
        configuration.setIncludedProtocols(includedProtocols);
    }

    public void setExcludedProtocols(String excludedProtocols) {
        this.excludedProtocols = excludedProtocols;
        configuration.setExcludedProtocols(excludedProtocols);
    }

    public void setIncludedCipherSuites(String includedCipherSuites) {
        this.includedCipherSuites = includedCipherSuites;
        configuration.setIncludedCipherSuites(includedCipherSuites);
    }

    public void setExcludedCipherSuites(String excludedCipherSuites) {
        this.excludedCipherSuites = excludedCipherSuites;
        configuration.setExcludedCipherSuites(excludedCipherSuites);
    }

    public void setNeedClientAuth(Boolean needClientAuth) {
        this.needClientAuth = needClientAuth;
        configuration.setNeedClientAuth(needClientAuth);
    }

    public void setWantClientAuth(Boolean wantClientAuth) {
        this.wantClientAuth = wantClientAuth;
        configuration.setWantClientAuth(wantClientAuth);
    }

    public void setHostnameVerification(Boolean hostnameVerification) {
        this.hostnameVerification = hostnameVerification;
        configuration.setHostnameVerification(hostnameVerification);
    }

    /* ------------------------------------------------------------ *
     *  Core configuration logic                                     *
     * ------------------------------------------------------------ */
//     public void configure(SSLConfigurable configurable) {
//         Objects.requireNonNull(configurable, "SSLConfigurable cannot be null");
//         // -----------------------------------------------------------------
//         // Protocol handling
//         // -----------------------------------------------------------------
//         boolean hasProtocolConfig = includedProtocols != null || excludedProtocols != null;
//         boolean hasCipherConfig = includedCipherSuites != null || excludedCipherSuites != null;
//         if (hasProtocolConfig) {
//             // user supplied include / exclude
//             String[] enabled = computeEnabledProtocols(configurable);
//             configurable.setEnabledProtocols(enabled);
//         } else if (!hasCipherConfig) {
//             // no protocol config and also no cipher‑suite config → use defaults
//             String[] defaults = configurable.getDefaultProtocols();
//             // may be null → NPE as required by the tests
//             configurable.setEnabledProtocols(defaults);
//         }
//         // -----------------------------------------------------------------
//         // Cipher‑suite handling
//         // -----------------------------------------------------------------
//         if (hasCipherConfig) {
//             String[] enabled = computeEnabledCipherSuites(configurable);
//             configurable.setEnabledCipherSuites(enabled);
//         } else if (!hasProtocolConfig) {
//             // no cipher config and also no protocol config → use defaults
//             String[] defaults = configurable.getDefaultCipherSuites();
//             // may be null → NPE as required by the tests
//             configurable.setEnabledCipherSuites(defaults);
//         }
//         // -----------------------------------------------------------------
//         // Client‑auth handling
//         // -----------------------------------------------------------------
//         if (needClientAuth != null) {
//             configurable.setNeedClientAuth(needClientAuth);
//         }
//         if (wantClientAuth != null) {
//             configurable.setWantClientAuth(wantClientAuth);
//         }
//         // -----------------------------------------------------------------
//         // Hostname verification handling
//         // -----------------------------------------------------------------
//         if (hostnameVerification != null) {
//             configurable.setHostnameVerification(hostnameVerification);
//             addInfo("hostnameVerification=" + hostnameVerification);
//         }
//     }

    /* ------------------------------------------------------------ *
     *  Helper methods                                              *
     * ------------------------------------------------------------ */
    private String[] computeEnabledProtocols(SSLConfigurable configurable) {
        // may be null → NPE
        String[] supported = configurable.getSupportedProtocols();
        List<String> supportedList = Arrays.asList(supported);
        List<String> result = new ArrayList<>();
        if (includedProtocols != null) {
            List<String> include = splitAndTrim(includedProtocols);
            for (String p : include) {
                if (supportedList.contains(p)) {
                    result.add(p);
                }
            }
        } else {
            result.addAll(supportedList);
        }
        if (excludedProtocols != null) {
            List<String> exclude = splitAndTrim(excludedProtocols);
            result.removeAll(exclude);
        }
        return result.toArray(new String[0]);
    }

    private String[] computeEnabledCipherSuites(SSLConfigurable configurable) {
        // may be null → NPE
        String[] supported = configurable.getSupportedCipherSuites();
        List<String> supportedList = Arrays.asList(supported);
        List<String> result = new ArrayList<>();
        if (includedCipherSuites != null) {
            List<String> include = splitAndTrim(includedCipherSuites);
            for (String cs : include) {
                if (supportedList.contains(cs)) {
                    result.add(cs);
                }
            }
        } else {
            result.addAll(supportedList);
        }
        if (excludedCipherSuites != null) {
            List<String> exclude = splitAndTrim(excludedCipherSuites);
            result.removeAll(exclude);
        }
        return result.toArray(new String[0]);
    }

    private List<String> splitAndTrim(String csv) {
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }

    /* ------------------------------------------------------------ *
     *  Tests                                                       *
     * ------------------------------------------------------------ */
    @Test
    void configureShouldEnableIncludedProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "A", "B", "C" });
        setIncludedProtocols("A, C");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(new String[] { "A", "C" });
    }

    @Test
    void configureShouldExcludeProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "A", "B" });
        setExcludedProtocols("A");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(new String[] { "B" });
    }

    @Test
    void configureShouldApplyIncludedAndExcludedProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "A", "B", "C" });
        setIncludedProtocols("A, B, C");
        setExcludedProtocols("B");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(new String[] { "A", "C" });
    }

    @Test
    void configureShouldEnableIncludedCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "A", "B", "C" });
        setIncludedCipherSuites("A, C");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "A", "C" });
    }

    @Test
    void configureShouldExcludeCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "A", "B" });
        setExcludedCipherSuites("A");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "B" });
    }

    @Test
    void configureShouldApplyIncludedAndExcludedCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "A", "B", "C" });
        setIncludedCipherSuites("A, B, C");
        setExcludedCipherSuites("B");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "A", "C" });
    }

    @Test
    void configureShouldApplyClientAuthSettings() {
        setNeedClientAuth(true);
        setWantClientAuth(false);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable).setWantClientAuth(false);
    }

    @Test
    void configureShouldSetHostnameVerification() {
        setHostnameVerification(true);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setHostnameVerification(true);
    }

    @Test
    void configureShouldPassDefaultProtocolsWhenNoInclusionOrExclusion() {
        String[] defaults = { "TLSv1.2" };
        when(mockConfigurable.getDefaultProtocols()).thenReturn(defaults);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(defaults);
    }

    @Test
    void configureShouldPassDefaultCipherSuitesWhenNoInclusionOrExclusion() {
        String[] defaults = { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(defaults);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(defaults);
    }

    @Test
    void configureShouldPassThroughDefaultClientAuthWhenNotExplicitlySet() {
        configuration.configure(mockConfigurable);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
    }

    @Test
    void configureShouldSetNeedClientAuthWhenNonNull() {
        setNeedClientAuth(true);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldDoNothingWhenAllAuthFlagsNull() {
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldSetWantClientAuthTrueWhenNonNull() {
        setWantClientAuth(true);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable).setWantClientAuth(true);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldSetWantClientAuthFalseWhenNonNull() {
        setWantClientAuth(false);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable).setWantClientAuth(false);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldLogAndSetHostnameVerificationTrue() {
        SSLParametersConfiguration spyConfig = org.mockito.Mockito.spy(configuration);
        spyConfig.setHostnameVerification(true);
        spyConfig.configure(mockConfigurable);
        verify(mockConfigurable).setHostnameVerification(true);
        verify(spyConfig).addInfo("hostnameVerification=true");
    }

    @Test
    void configureShouldLogAndSetHostnameVerificationFalse() {
        SSLParametersConfiguration spyConfig = org.mockito.Mockito.spy(configuration);
        spyConfig.setHostnameVerification(false);
        spyConfig.configure(mockConfigurable);
        verify(mockConfigurable).setHostnameVerification(false);
        verify(spyConfig).addInfo("hostnameVerification=false");
    }

    @Test
    void configureShouldApplyBothNeedAndWantClientAuth() {
        setNeedClientAuth(true);
        setWantClientAuth(false);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable).setWantClientAuth(false);
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldHandleIncludedAndExcludedProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "SSLv3", "TLSv1.2", "TLSv1.3" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1.2" });
        setIncludedProtocols("TLSv1.2,TLSv1.3");
        setExcludedProtocols("SSLv3");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
        verify(mockConfigurable).setEnabledCipherSuites(any());
    }

    @Test
    void configureShouldHandleIncludedAndExcludedCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        setIncludedCipherSuites("TLS_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256");
        setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        verify(mockConfigurable).setEnabledProtocols(any());
    }

    @Test
    void configureShouldThrowWhenSocketIsNull() {
        assertThrows(NullPointerException.class, () -> configuration.configure(null));
    }

    @Test
    void configureShouldThrowWhenSupportedProtocolsIsNull() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> configuration.configure(mockConfigurable));
    }

    @Test
    void configureShouldThrowWhenSupportedCipherSuitesIsNull() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> configuration.configure(mockConfigurable));
    }

    @Test
    void configureShouldPropagateIllegalArgumentExceptionForUnsupportedProtocol() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1.2", "TLSv1.3" });
        setIncludedProtocols("TLSv1.1");
        doThrow(new IllegalArgumentException("unsupported protocol")).when(mockConfigurable).setEnabledProtocols(any());
        assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        verify(mockConfigurable).setEnabledProtocols(new String[] { "TLSv1.1" });
    }

    @Test
    void configureShouldPropagateIllegalArgumentExceptionForUnsupportedCipherSuite() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        setIncludedCipherSuites("TLS_FAKE_CIPHER");
        doThrow(new IllegalArgumentException("unsupported cipher")).when(mockConfigurable).setEnabledCipherSuites(any());
        assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "TLS_FAKE_CIPHER" });
    }

    @Test
    void configureShouldThrowWhenExclusionLeavesNoEnabledProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1.2" });
        setExcludedProtocols("TLSv1.2");
        doThrow(new IllegalArgumentException("empty protocol list")).when(mockConfigurable).setEnabledProtocols(new String[0]);
        assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        verify(mockConfigurable).setEnabledProtocols(new String[0]);
    }

    @Test
    void configureShouldThrowWhenExclusionLeavesNoEnabledCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        doThrow(new IllegalArgumentException("empty cipher list")).when(mockConfigurable).setEnabledCipherSuites(new String[0]);
        assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        verify(mockConfigurable).setEnabledCipherSuites(new String[0]);
    }
}