package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SBTest {

    @Test
    public void testSetExcludedCipherSuites() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Default state – the internal field should be null
        Field f = SSLParametersConfiguration.class.getDeclaredField("excludedCipherSuites");
        f.setAccessible(true);
        assertNull("Initially excludedCipherSuites must be null", f.get(cfg));

        // 2. Set a normal comma‑separated list and verify the stored string
        String csv = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        cfg.setExcludedCipherSuites(csv);
        assertEquals("The raw string must be stored unchanged", csv, f.get(cfg));

        // 3. Verify that the helper method returns the expected array
        //    SSLParametersConfiguration splits the string using OptionHelper.toStringArray,
        //    which trims whitespace and discards empty entries.
        String[] arr = cfg.getExcludedCipherSuitesArray();
        assertNotNull("Array view must not be null after setting a value", arr);
        assertEquals("Array length must match number of non‑empty tokens", 2, arr.length);
        assertThat(Arrays.asList(arr), Matchers.containsInAnyOrder(
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"));

        // 4. Edge case – extra whitespace, empty tokens and trailing comma
        String messy = "  TLS_RSA_WITH_AES_128_CBC_SHA  , ,TLS_RSA_WITH_AES_256_CBC_SHA,";
        cfg.setExcludedCipherSuites(messy);
        // raw string stored should be exactly what we passed
        assertEquals("Raw string should be stored exactly as supplied", messy, f.get(cfg));

        // array view must contain only the two real cipher suite names
        arr = cfg.getExcludedCipherSuitesArray();
        assertNotNull(arr);
        assertEquals(2, arr.length);
        assertThat(Arrays.asList(arr), Matchers.containsInAnyOrder(
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"));

        // 5. Null handling – setting null should clear the field
        cfg.setExcludedCipherSuites(null);
        assertNull("Field must be null after setting null", f.get(cfg));
        assertNull("Array view must be null after clearing", cfg.getExcludedCipherSuitesArray());
    }
}
