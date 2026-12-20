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
 */
public class SSLParametersConfiguration_setIncludedProtocols_5_STest {

    @Test
    public void testSetIncludedProtocols() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Null input should result in a null/empty stored value.
        cfg.setIncludedProtocols(null);
        Method getter = SSLParametersConfiguration.class.getMethod("getIncludedProtocols");
        Object nullResult = getter.invoke(cfg);
        // The implementation may return null or an empty array/list – both are acceptable.
        if (nullResult != null) {
            if (nullResult instanceof String[]) {
                assertEquals("Expected empty array for null input", 0, ((String[]) nullResult).length);
            } else if (nullResult instanceof List) {
                assertTrue("Expected empty list for null input", ((List<?>) nullResult).isEmpty());
            } else {
                fail("Unexpected return type from getIncludedProtocols(): " + nullResult.getClass());
            }
        }

        // 2. Normal, comma‑separated input with surrounding whitespace.
        String protocolSpec = " TLSv1.2 , TLSv1.3 ,TLSv1.1 ";
        cfg.setIncludedProtocols(protocolSpec);
        Object result = getter.invoke(cfg);
        assertNotNull("Result should not be null after setting a valid string", result);

        // Expected order after parsing (the implementation keeps the order it receives).
        String[] expected = new String[] { "TLSv1.2", "TLSv1.3", "TLSv1.1" };

        if (result instanceof String[]) {
            assertArrayEquals("Parsed protocols do not match expected values", expected, (String[]) result);
        } else if (result instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) result;
            assertEquals("Parsed protocol count differs", expected.length, list.size());
            assertArrayEquals("Parsed protocols do not match expected values",
                    expected, list.toArray(new String[0]));
        } else {
            fail("Unexpected return type from getIncludedProtocols(): " + result.getClass());
        }

        // 3. Single protocol (no commas) – should still be stored as a single element.
        cfg.setIncludedProtocols("TLSv1.2");
        Object singleResult = getter.invoke(cfg);
        assertNotNull(singleResult);
        if (singleResult instanceof String[]) {
            assertArrayEquals(new String[] { "TLSv1.2" }, (String[]) singleResult);
        } else if (singleResult instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) singleResult;
            assertEquals(1, list.size());
            assertEquals("TLSv1.2", list.get(0));
        } else {
            fail("Unexpected return type from getIncludedProtocols(): " + singleResult.getClass());
        }
    }
}
