package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IdentityCompositeConverter#transform(Object, String)}.
 */
public class IdentityCompositeConverter_transform_1_SBTest {

    /**
     * Verifies that {@code transform} returns the input string unchanged,
     * regardless of the event object supplied. The test covers typical,
     * empty and {@code null} inputs.
     */
    @Test
    public void testTransform() {
        // Create a concrete instance of the generic converter.
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<Object>() {};

        // Use a mock event to emphasise that the event is ignored.
        Object mockEvent = Mockito.mock(Object.class);

        // 1. Normal non‑empty string
        String normal = "Hello, Logback!";
        String resultNormal = converter.transform(mockEvent, normal);
        assertEquals("The normal string should be returned unchanged", normal, resultNormal);

        // 2. Empty string
        String empty = "";
        String resultEmpty = converter.transform(mockEvent, empty);
        assertEquals("The empty string should be returned unchanged", empty, resultEmpty);

        // 3. Null input
        String resultNull = converter.transform(mockEvent, null);
        assertNull("A null input should result in null output", resultNull);
    }
}
