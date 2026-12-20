package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

@ExtendWith(MockitoExtension.class)
class DirectJson_openObject_2_Test {

    /**
     * Instance of the class under test.
     */
    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson for every test to avoid state leakage.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing specific to clean up; the DirectJson instance will be garbage‑collected.
        directJson = null;
    }

    /**
     * Helper to set the private {@code buffer} field via reflection.
     */
    private static void setBuffer(DirectJson instance, ByteBuffer buffer) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(instance, buffer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that {@link DirectJson#openObject(String)} writes the expected JSON
     * representation into the internal buffer.
     *
     * Expected format (based on the contract of {@code writeString} and {@code writeEntrySep}):
     *   "<key>":{
     *
     * where the key is quoted and the entry separator is a colon.
     */
    @Test
    void openObject_writesKeyAndOpeningBrace() {
        // given
        String key = "myKey";
        // when
        directJson.openObject(key);
        // obtain the bytes written so far
        byte[] resultBytes = directJson.flush();
        String result = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        // The expected JSON fragment is: "\"myKey\":{"
        String expected = "\"" + key + "\":{";
        assertEquals(expected, result, () -> "The buffer content after openObject(String) should be " + expected);
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @CsvSource({ // key , expected JSON fragment
    "'name',   \"\\\"name\\\":{\"", "'',       \"\\\"\\\":{\"", // a string containing a null character – the null is encoded as \\u0000
    "'a\\u0000b', \"\\\"a\\\\u0000b\\\":{\"" })
    void openObject_writesKeyAndOpeningBrace_normal(String key, String expectedJson) {
        // given – a sufficiently large buffer
        ByteBuffer buf = ByteBuffer.allocate(256);
        setBuffer(directJson, buf);
        // when
        directJson.openObject(key);
        byte[] resultBytes = directJson.flush();
        String result = new String(resultBytes, StandardCharsets.UTF_8);
        // then – the buffer must contain exactly the expected JSON fragment
        assertEquals(expectedJson, result, () -> "Buffer content after openObject(\"" + key + "\")");
    }

    @Test
    void openObject_nullArgument_throwsNPE() {
        // given
        ByteBuffer buf = ByteBuffer.allocate(64);
        setBuffer(directJson, buf);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.openObject(null), "Passing null to openObject should result in NullPointerException");
    }

    @Test
    void openObject_insufficientSpaceForBrace_throwsBufferOverflow() {
        // given – capacity exactly fits the quoted key and entry separator,
        //         leaving no room for the opening brace.
        String key = "key";
        // quoted key + colon = 2 (quotes) + 3 (key) + 1 (colon) = 6 bytes
        ByteBuffer buf = ByteBuffer.allocate(6);
        setBuffer(directJson, buf);
        // when / then
        assertThrows(java.nio.BufferOverflowException.class, () -> directJson.openObject(key), "When the buffer has no remaining space for '{' a BufferOverflowException must be thrown");
    }

    @Test
    void openObject_uninitialisedBuffer_throwsNPE() throws Exception {
        // given – force the private buffer field to null
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(directJson, null);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.openObject("any"), "Calling openObject when internal buffer is null must throw NullPointerException");
    }

    @Test
    void openObject_invalidSurrogate_throwsIllegalArgumentException() {
        // given – a buffer large enough to hold the (failing) write attempt
        ByteBuffer buf = ByteBuffer.allocate(64);
        setBuffer(directJson, buf);
        String loneHighSurrogate = "\uD800";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> directJson.openObject(loneHighSurrogate), "A string with an unmatched high surrogate should cause IllegalArgumentException");
    }

    @Test
    void openObject_checkSpaceInvokedWhenBufferTooSmall_throwsIllegalState() {
        // given – a tiny buffer that will cause checkSpace to be called
        ByteBuffer buf = ByteBuffer.allocate(1);
        setBuffer(directJson, buf);
        // Spy on the instance to stub checkSpace()
        DirectJson spy = org.mockito.Mockito.spy(directJson);
        org.mockito.Mockito.doThrow(new IllegalStateException("not enough space")).when(spy).checkSpace(org.mockito.Mockito.anyInt());
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.openObject("x"), "When the buffer cannot accommodate the data, checkSpace should cause IllegalStateException");
        assertTrue(ex.getMessage().contains("not enough space"));
    }
}
