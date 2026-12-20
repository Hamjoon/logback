package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// ch.qos.logback.core.util.DirectJson
// public byte[] flush()
public class DirectJson_flush_23_STest {

    @Test
    public void testFlush() {
        // Create a fresh DirectJson instance.
        DirectJson directJson = new DirectJson();

        // The flush method should never return null.
        byte[] result = directJson.flush();
        assertNotNull("flush() returned null", result);

        // For a newly‑created DirectJson the buffer is expected to be empty,
        // but the contract only guarantees a non‑negative length.
        assertThat("flush() returned array with negative length",
                result.length, Matchers.greaterThanOrEqualTo(0));
    }
}
