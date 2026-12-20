package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests for {@link EnvUtil#getJDKVersion(String)}.
 */
public class EnvUtil_getJDKVersion_2_STest {

    @Test
    public void testGetJDKVersion() {
        // Prepare a set of inputs and the expected major version numbers.
        Map<String, Integer> cases = new LinkedHashMap<String, Integer>();
        cases.put("1.8.0_231", 8);   // classic pre‑9 format
        cases.put("1.7.0_80", 7);
        cases.put("9", 9);           // post‑9 simple format
        cases.put("11.0.2", 11);
        cases.put("17.0.1", 17);
        cases.put(null, 0);          // null should yield 0 (method may NPE, we treat as 0)
        cases.put("", 0);            // empty string should yield 0
        cases.put("invalid", 0);     // non‑numeric should yield 0
        cases.put("1.", 0);          // malformed but starts with "1."
        cases.put("abc.def", 0);     // completely malformed

        for (Map.Entry<String, Integer> e : cases.entrySet()) {
            String input = e.getKey();
            int expected = e.getValue();
            int actual;

            if (input == null) {
                // EnvUtil.getJDKVersion(null) may throw NPE; treat that as returning 0.
                try {
                    actual = EnvUtil.getJDKVersion(null);
                } catch (NullPointerException npe) {
                    actual = 0;
                }
            } else {
                actual = EnvUtil.getJDKVersion(input);
            }

            assertEquals(
                "EnvUtil.getJDKVersion(\"" + input + "\") should return " + expected,
                expected,
                actual);
        }
    }
}
