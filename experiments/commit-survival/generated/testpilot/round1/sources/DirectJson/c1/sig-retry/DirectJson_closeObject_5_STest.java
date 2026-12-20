package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#writeObjectEnd()} (the method that closes an object).
 *
 * The {@code DirectJson} class in this project provides a no‑argument constructor and
 * uses the {@code writeObjectStart()} / {@code writeObjectEnd()} pair to delimit a JSON
 * object. The JSON representation can be obtained via {@code toString()}.
 */
public class DirectJson_closeObject_5_STest {

    @Test
    public void testCloseObject() {
        // Arrange: create a DirectJson instance (no‑arg constructor)
        DirectJson directJson = new DirectJson();

        // Act: start an object and then close it using the available API
        directJson.writeObjectStart();   // writes '{'
        directJson.writeObjectEnd();     // writes '}'

        // Assert: the resulting JSON must be exactly "{}"
        String result = directJson.toString();
        assertEquals("{}", result);
    }
}
