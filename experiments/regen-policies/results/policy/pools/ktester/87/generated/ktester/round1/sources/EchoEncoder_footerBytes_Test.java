package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class EchoEncoder_footerBytes_Test{

    private EchoEncoder<Object> encoder;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance before each test
        encoder = new EchoEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        encoder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void whenFileFooterIsNull_thenFooterBytesReturnsNull() {
        // given: fileFooter is left as null (default state)
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNull(result, "footerBytes() should return null when fileFooter is null");
    }

    @Test
    void whenFileFooterIsSet_thenFooterBytesReturnsCorrectBytes() {
        // given
        String footer = "my-footer";
        encoder.fileFooter = footer; // package‑private field, accessible in the same package

        // when
        byte[] result = encoder.footerBytes();

        // then
        assertNotNull(result, "footerBytes() should not return null when fileFooter is set");
        assertArrayEquals(footer.getBytes(), result,
                "footerBytes() should return the UTF‑8 bytes of the fileFooter string");
    }
}