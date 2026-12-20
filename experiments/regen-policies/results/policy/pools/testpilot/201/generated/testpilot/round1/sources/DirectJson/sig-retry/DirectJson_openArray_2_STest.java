package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#openArray()}.
 */
public class DirectJson_openArray_2_STest {

    @Test
    public void testOpenArray() {
        // Arrange: a DirectJson instance that builds JSON in memory
        DirectJson directJson = new DirectJson();

        // Act & Assert: first call to openArray writes a single '['
        directJson.openArray();
        assertEquals("[", directJson.toString());

        // Act & Assert: a second nested call writes another '[' (i.e. "[[")
        directJson.openArray();
        assertEquals("[[", directJson.toString());
    }
}
