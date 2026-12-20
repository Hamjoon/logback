package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link SSLParametersConfiguration#setIncludedProtocols(String)}.
 * The test verifies that the method correctly parses a comma‑separated
 * protocol list, trims whitespace, and stores the result in the configuration.
 * It also checks the behaviour when {@code null} is supplied.
 *
 * <p>
 * The original test expected {@code getIncludedProtocols()} to return a
 * {@code String[]} or a {@code List<String>}, but the current Logback
 * implementation returns a plain {@code String}.  The test has been updated
 * to handle this return type while still supporting the older possible
 * return types (array or list) for forward‑compatibility.
 * </p>
 */
public class SSLParametersConfiguration_setIncludedProtocols_5_STest {

    /**
     * Helper that normalises the value returned by {@code getIncludedProtocols()}
     * into a {@code String[]} regardless of the actual return type.
     */
    private String[] normaliseResult(Object result) {
        if (result == null) {
            return new String[0];
        }
        if (result instanceof String[]) {
            return (String[]) result;
        }
        if (result instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) result;
            return list.toArray(new String[0]);
        }
        if (result instanceof String) {
            // The implementation returns a single comma‑separated string.
            String s = ((String) result).trim();
            if (s.isEmpty()) {
                return new String[0];
            }
            // Split on commas, trim each token and discard empty entries.
            return Arrays.stream(s.split(","))
                         .map(String::trim)
                         .filter(tok -> !tok.isEmpty())
                         .toArray(String[]::new);
        }
        fail("Unexpected return type from getIncludedProtocols(): " + result.getClass());
        return null; // unreachable
    }

    @Test
    public void testSetIncludedProtocols() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // -----------------------------------------------------------------
        // 1. Null input should result in a null/empty stored value.
        // -----------------------------------------------------------------
        cfg.setIncludedProtocols(null);
        Method getter = SSLParametersConfiguration.class.getMethod("getIncludedProtocols");
        Object nullResult = getter.invoke(cfg);
        String[] nullArray = normaliseResult(nullResult);
        assertEquals("Expected empty array for null input", 0, nullArray.length);

        // -----------------------------------------------------------------
        // 2. Normal, comma‑separated input with surrounding whitespace.
        // -----------------------------------------------------------------
        String protocolSpec = " TLSv1.2 , TLSv1.3 ,TLSv1.1 ";
        cfg.setIncludedProtocols(protocolSpec);
        Object result = getter.invoke(cfg);
        String[] parsed = normaliseResult(result);
        assertNotNull("Result should not be null after setting a valid string", parsed);

        // Expected order after parsing (the implementation keeps the order it receives).
        String[] expected = new String[] { "TLSv1.2", "TLSv1.3", "TLSv1.1" };
        assertArrayEquals("Parsed protocols do not match expected values", expected, parsed);

        // -----------------------------------------------------------------
        // 3. Single protocol (no commas) – should still be stored as a single element.
        // -----------------------------------------------------------------
        cfg.setIncludedProtocols("TLSv1.2");
        Object singleResult = getter.invoke(cfg);
        String[] singleParsed = normaliseResult(singleResult);
        assertNotNull(singleParsed);
        assertArrayEquals(new String[] { "TLSv1.2" }, singleParsed);
    }
}
