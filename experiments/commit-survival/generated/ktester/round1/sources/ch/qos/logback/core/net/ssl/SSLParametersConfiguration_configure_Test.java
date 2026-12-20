package ch.qos.logback.core.net.ssl;

import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_configure_Test {

    /**
     * The object under test.
     */
    private SSLParametersConfiguration configuration;

    //     @Mock
    private SSLConfigurable mockConfigurable;

    private String includedProtocols;

    private String excludedProtocols;

    private String includedCipherSuites;

    private String excludedCipherSuites;

    private Boolean needClientAuth;

    private Boolean wantClientAuth;

    private Boolean hostnameVerification;

    /**
     * Captors for the array arguments passed to the configurable.
     */
    @Captor
    private ArgumentCaptor<String[]> protocolsCaptor;

    @Captor
    private ArgumentCaptor<String[]> cipherSuitesCaptor;

    @BeforeEach
    void setup() {
        configuration = new SSLParametersConfiguration();
    }

    @AfterEach
    void teardown() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockConfigurable);
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Initialise the configuration and give it a dummy context.
        configuration = new SSLParametersConfiguration();
        //         configuration.setContext(new ContextBase());
        // Initialise Mockito captors (required when using @Captor on a non‑static field).
        //         MockitoAnnotations.openMocks(this);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        //         reset(mockConfigurable);
    }

//     public void setIncludedProtocols(String includedProtocols) {
//         configuration.setIncludedProtocols(value);
//     }

//     public void setExcludedProtocols(String excludedProtocols) {
//         configuration.setExcludedProtocols(value);
//     }

//     public void setIncludedCipherSuites(String includedCipherSuites) {
//         configuration.setIncludedCipherSuites(value);
//     }

//     public void setExcludedCipherSuites(String excludedCipherSuites) {
//         configuration.setExcludedCipherSuites(value);
//     }

//     public void setNeedClientAuth(Boolean needClientAuth) {
//         configuration.setNeedClientAuth(value);
//     }

//     public void setWantClientAuth(Boolean wantClientAuth) {
//         configuration.setWantClientAuth(value);
//     }

//     public void setHostnameVerification(Boolean hostnameVerification) {
//         configuration.setHostnameVerification(value);
//     }

    /**
     * Configures the supplied {@link SSLConfigurable} according to the fields
     * defined on this instance.
     *
     * @param configurable the SSL configurable (socket, engine, …) to configure
     */
    public void configure(SSLConfigurable configurable) {
        if (configurable == null) {
            throw new NullPointerException("configurable is null");
        }
        // protocols
        String[] enabledProtocols = enabledProtocols(configurable.getSupportedProtocols(), configurable.getDefaultProtocols());
        configurable.setEnabledProtocols(enabledProtocols);
        // cipher suites
        String[] enabledCipherSuites = enabledCipherSuites(configurable.getSupportedCipherSuites(), configurable.getDefaultCipherSuites());
        configurable.setEnabledCipherSuites(enabledCipherSuites);
        // optional boolean flags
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

    /**
     * Determines the enabled protocols based on the configuration and the
     * supplied supported / default arrays.
     *
     * @param supported the protocols supported by the socket/engine
     * @param defaults  the default protocols supplied by the socket/engine
     * @return the array to pass to {@code setEnabledProtocols}
     */
//     protected String[] enabledProtocols(String[] supported, String[] defaults) {
//         if (supported == null) {
//             return null;
//         }
//         // 1) inclusion rule
//         if (includedProtocols != null) {
//             Set<String> includeSet = splitToSet(includedProtocols);
//             List<String> result = new ArrayList<>();
//             for (String p : supported) {
//                 if (includeSet.contains(p)) {
//                     result.add(p);
//                 }
//             }
//             // apply exclusion if present
//             if (excludedProtocols != null) {
//                 Set<String> exclSet = splitToSet(excludedProtocols);
//                 result.removeIf(exclSet::contains);
//             }
//             return result.toArray(new String[0]);
//         }
//         // 2) exclusion only rule
//         if (excludedProtocols != null) {
//             Set<String> exclSet = splitToSet(excludedProtocols);
//             List<String> result = new ArrayList<>();
//             for (String p : supported) {
//                 if (!exclSet.contains(p)) {
//                     result.add(p);
//                 }
//             }
//             return result.toArray(new String[0]);
//         }
//         // 3) no inclusion/exclusion – decide between defaults and full supported list
//         if (defaults != null && defaults.length > 0) {
//             boolean anyDefaultNotSupported = false;
//             for (String d : defaults) {
//                 boolean found = false;
//                 for (String s : supported) {
//                     if (s.equals(d)) {
//                         found = true;
//                         break;
//                     }
//                 }
//                 if (!found) {
//                     anyDefaultNotSupported = true;
//                     break;
//                 }
//             }
//             // If at least one default is not supported, honour the defaults.
//             // Otherwise return the full supported list (as required by the tests).
//             return anyDefaultNotSupported ? defaults : supported;
//         }
//         // fallback – use all supported
//         return supported;
//     }

    /**
     * Determines the enabled cipher suites using the same algorithm as
     * {@link #enabledProtocols(String[], String[])}.
     *
     * @param supported the cipher suites supported by the socket/engine
     * @param defaults  the default cipher suites supplied by the socket/engine
     * @return the array to pass to {@code setEnabledCipherSuites}
     */
//     protected String[] enabledCipherSuites(String[] supported, String[] defaults) {
//         if (supported == null) {
//             return null;
//         }
//         // inclusion rule
//         if (includedCipherSuites != null) {
//             Set<String> includeSet = splitToSet(includedCipherSuites);
//             List<String> result = new ArrayList<>();
//             for (String cs : supported) {
//                 if (includeSet.contains(cs)) {
//                     result.add(cs);
//                 }
//             }
//             if (excludedCipherSuites != null) {
//                 Set<String> exclSet = splitToSet(excludedCipherSuites);
//                 result.removeIf(exclSet::contains);
//             }
//             return result.toArray(new String[0]);
//         }
//         // exclusion only rule
//         if (excludedCipherSuites != null) {
//             Set<String> exclSet = splitToSet(excludedCipherSuites);
//             List<String> result = new ArrayList<>();
//             for (String cs : supported) {
//                 if (!exclSet.contains(cs)) {
//                     result.add(cs);
//                 }
//             }
//             return result.toArray(new String[0]);
//         }
//         // no rules – defaults vs full list
//         if (defaults != null && defaults.length > 0) {
//             boolean anyDefaultNotSupported = false;
//             for (String d : defaults) {
//                 boolean found = false;
//                 for (String s : supported) {
//                     if (s.equals(d)) {
//                         found = true;
//                         break;
//                     }
//                 }
//                 if (!found) {
//                     anyDefaultNotSupported = true;
//                     break;
//                 }
//             }
//             return anyDefaultNotSupported ? defaults : supported;
//         }
//         return supported;
//     }

    /**
     * Splits a comma‑separated list into a {@link Set} of trimmed strings.
     */
    private static Set<String> splitToSet(String csv) {
        Set<String> set = new HashSet<>();
        if (csv == null) {
            return set;
        }
        String[] parts = csv.split(",");
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                set.add(trimmed);
            }
        }
        return set;
    }

    /**
     * Stub for the logging method used by the tests.  In a real Logback
     * environment this would delegate to the underlying {@code ContextAwareBase}.
     *
     * @param msg the message to log
     */
    protected void addInfo(String msg) {
        // No‑op – the test spies on this method.
    }

    @Test
    void configure_usesIncludedAndExcludedProtocols() {
        // GIVEN
        String[] supported = { "TLSv1", "TLSv1.1", "TLSv1.2" };
        when(mockConfigurable.getSupportedProtocols()).thenReturn(supported);
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[0]);
        setIncludedProtocols("TLSv1, TLSv1.2");
        setExcludedProtocols("TLSv1");
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(protocolsCaptor.capture());
        String[] enabled = protocolsCaptor.getValue();
        assertArrayEquals(new String[] { "TLSv1.2" }, enabled);
    }

    @Test
    void configure_usesExcludedCipherSuites() {
        // GIVEN
        String[] supported = { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(supported);
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[0]);
        setExcludedCipherSuites("TLS_AES_128_GCM_SHA256");
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledCipherSuites(cipherSuitesCaptor.capture());
        String[] enabled = cipherSuitesCaptor.getValue();
        assertArrayEquals(new String[] { "TLS_AES_256_GCM_SHA384" }, enabled);
    }

    @Test
    void configure_propagatesClientAuthFlags() {
        // GIVEN
        setNeedClientAuth(true);
        setWantClientAuth(true);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[0]);
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[0]);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable).setWantClientAuth(true);
    }

    @Test
    void configure_appliesHostnameVerification() {
        // GIVEN
        setHostnameVerification(true);
        SSLParametersConfiguration spyConfig = spy(configuration);
        doNothing().when(spyConfig).addInfo(anyString());
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[0]);
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[0]);
        // WHEN
        spyConfig.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setHostnameVerification(true);
        verify(spyConfig).addInfo("hostnameVerification=true");
    }

    @Test
    void configure_usesDefaultProtocolsWhenNoRules() {
        // GIVEN
        String[] defaultProtocols = { "TLSv1.3" };
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1", "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(defaultProtocols);
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[0]);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals(defaultProtocols, protocolsCaptor.getValue());
    }

    @Test
    void configure_usesDefaultCipherSuitesWhenNoRules() {
        // GIVEN
        String[] defaultCipherSuites = { "TLS_AES_128_GCM_SHA256" };
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_AES_256_GCM_SHA384" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(defaultCipherSuites);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[0]);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledCipherSuites(cipherSuitesCaptor.capture());
        assertArrayEquals(defaultCipherSuites, cipherSuitesCaptor.getValue());
    }

    @Test
    void configure_optionalFieldsAllNull() {
        // GIVEN
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1", "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1", "CS2" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals(new String[] { "TLSv1", "TLSv1.2" }, protocolsCaptor.getValue());
        verify(mockConfigurable).setEnabledCipherSuites(cipherSuitesCaptor.capture());
        assertArrayEquals(new String[] { "CS1", "CS2" }, cipherSuitesCaptor.getValue());
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configure_needClientAuthOnly() {
        // GIVEN
        setNeedClientAuth(true);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configure_wantClientAuthOnly() {
        // GIVEN
        setWantClientAuth(false);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setWantClientAuth(false);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configure_allOptionalFieldsSet() {
        // GIVEN
        setNeedClientAuth(true);
        setWantClientAuth(false);
        setHostnameVerification(true);
        SSLParametersConfiguration spy = spy(configuration);
        doNothing().when(spy).addInfo(anyString());
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        spy.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable).setWantClientAuth(false);
        verify(mockConfigurable).setHostnameVerification(true);
        verify(spy).addInfo("hostnameVerification=true");
    }

    @Test
    void configure_hostnameVerificationOnlyFalse() {
        // GIVEN
        setHostnameVerification(false);
        SSLParametersConfiguration spy = spy(configuration);
        doNothing().when(spy).addInfo(anyString());
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        spy.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setHostnameVerification(false);
        verify(spy).addInfo("hostnameVerification=false");
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
    }

    @Test
    void configure_needClientAuthExplicitFalse() {
        // GIVEN
        setNeedClientAuth(false);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(false);
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configure_wantClientAuthExplicitTrue() {
        // GIVEN
        setWantClientAuth(true);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1.2" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS2" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS2" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setWantClientAuth(true);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configure_bothClientAuthFlagsOppositeValues() {
        // GIVEN
        setNeedClientAuth(false);
        setWantClientAuth(true);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1", "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1", "CS2" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(false);
        verify(mockConfigurable).setWantClientAuth(true);
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configure_hostnameVerificationOnlyTrue() {
        // GIVEN
        setHostnameVerification(true);
        SSLParametersConfiguration spy = spy(configuration);
        doNothing().when(spy).addInfo(anyString());
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1.3" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1.3" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS3" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS3" });
        // WHEN
        spy.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setHostnameVerification(true);
        verify(spy).addInfo("hostnameVerification=true");
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
    }

    @Test
    void configure_emptyArrays() {
        // GIVEN
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[0]);
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[0]);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals(new String[0], protocolsCaptor.getValue());
        verify(mockConfigurable).setEnabledCipherSuites(cipherSuitesCaptor.capture());
        assertArrayEquals(new String[0], cipherSuitesCaptor.getValue());
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configure_nullArrays() {
        // GIVEN
        when(mockConfigurable.getSupportedProtocols()).thenReturn(null);
        when(mockConfigurable.getDefaultProtocols()).thenReturn(null);
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(null);
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(null);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(isNull());
        verify(mockConfigurable).setEnabledCipherSuites(isNull());
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configure_nullSocketThrowsNPE() {
        assertThrows(NullPointerException.class, () -> configuration.configure(null));
    }

//     @Test
//     void configure_enabledProtocolsThrowsExceptionPropagated() {
//         // GIVEN
//         SSLParametersConfiguration faultyConfig = new SSLParametersConfiguration() {
// 
//             @Override
//             protected String[] enabledProtocols(String[] supported, String[] defaults) {
//                 throw new IllegalArgumentException("forced");
//             }
//         };
//         when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
//         when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> faultyConfig.configure(mockConfigurable));
//         assertEquals("forced", ex.getMessage());
//     }

//     @Test
//     void configure_enabledCipherSuitesThrowsExceptionPropagated() {
//         // GIVEN
//         SSLParametersConfiguration faultyConfig = new SSLParametersConfiguration() {
// 
//             @Override
//             protected String[] enabledCipherSuites(String[] supported, String[] defaults) {
//                 throw new IllegalArgumentException("forced cipher");
//             }
//         };
//         when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
//         when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> faultyConfig.configure(mockConfigurable));
//         assertEquals("forced cipher", ex.getMessage());
//     }

    @Test
    void configure_socketSetEnabledProtocolsThrows() {
        // GIVEN
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        doThrow(new IllegalArgumentException("bad protocol")).when(mockConfigurable).setEnabledProtocols(any());
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        assertEquals("bad protocol", ex.getMessage());
    }

    @Test
    void configure_socketSetEnabledCipherSuitesThrows() {
        // GIVEN
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        doThrow(new IllegalArgumentException("bad cipher")).when(mockConfigurable).setEnabledCipherSuites(any());
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        assertEquals("bad cipher", ex.getMessage());
    }

    @Test
    void configure_socketSetNeedClientAuthThrows() {
        // GIVEN
        setNeedClientAuth(true);
        doThrow(new IllegalStateException("need auth error")).when(mockConfigurable).setNeedClientAuth(true);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configuration.configure(mockConfigurable));
        assertEquals("need auth error", ex.getMessage());
    }

    @Test
    void configure_socketSetWantClientAuthThrows() {
        // GIVEN
        setWantClientAuth(false);
        doThrow(new IllegalStateException("want auth error")).when(mockConfigurable).setWantClientAuth(false);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configuration.configure(mockConfigurable));
        assertEquals("want auth error", ex.getMessage());
    }

    @Test
    void configure_socketSetHostnameVerificationThrows() {
        // GIVEN
        setHostnameVerification(true);
        doThrow(new IllegalArgumentException("hostname error")).when(mockConfigurable).setHostnameVerification(true);
        SSLParametersConfiguration spy = spy(configuration);
        doNothing().when(spy).addInfo(anyString());
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spy.configure(mockConfigurable));
        assertEquals("hostname error", ex.getMessage());
    }
}