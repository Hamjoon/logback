package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeBoolean_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // DirectJson has a no‑arg constructor that creates its own ByteBuffer.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        directJson = null;
    }

    private static Stream<Arguments> booleanProvider() {
        return Stream.of(Arguments.of(true, "true,"), Arguments.of(false, "false,"));
    }

//     private static Stream<Arguments> booleanProvider() {
//         return Stream.of(Arguments.of(true, "true,"), Arguments.of(false, "false,"));
//     }

//     private static Stream<Arguments> booleanProvider() {
//         return Stream.of(Arguments.of(true, "true,"), Arguments.of(false, "false,"));
//     }

    @Test
    void writeBoolean_true_writesTrueAndSeparator() {
        directJson.writeBoolean(true);
        byte[] bytes = directJson.flush();
        String result = new String(bytes, StandardCharsets.UTF_8);
        assertEquals("true,", result, "writeBoolean(true) should produce \"true,\"");
    }

    @Test
    void writeBoolean_false_writesFalseAndSeparator() {
        directJson.writeBoolean(false);
        byte[] bytes = directJson.flush();
        String result = new String(bytes, StandardCharsets.UTF_8);
        assertEquals("false,", result, "writeBoolean(false) should produce \"false,\"");
    }

    @ParameterizedTest(name = "writeBoolean({0}) writes \"{1}\"")
    @MethodSource("booleanProvider")
    void writeBoolean_writesCorrectRepresentation(boolean value, String expected) {
        directJson.writeBoolean(value);
        byte[] bytes = directJson.flush();
        String result = new String(bytes, StandardCharsets.UTF_8);
        assertEquals(expected, result, () -> "writeBoolean(" + value + ") should produce \"" + expected + "\"");
    }

    @Test
    void writeBoolean_true_bufferOverflow() throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        // Allocate a buffer that is too small to hold the string "true,"
        // less than needed (5 bytes)
        ByteBuffer tiny = ByteBuffer.allocate(4);
        bufferField.set(directJson, tiny);
        assertThrows(BufferOverflowException.class, () -> directJson.writeBoolean(true), "Expected BufferOverflowException when buffer is too small for \"true,\"");
    }

//     @ParameterizedTest(name = "writeBoolean({0}) writes \"{1}\"")
//     @MethodSource("booleanProvider")
//     void writeBoolean_writesCorrectRepresentation(boolean value, String expected) {
//         directJson.writeBoolean(value);
//         byte[] bytes = directJson.flush();
//         String result = new String(bytes, StandardCharsets.UTF_8);
//         assertEquals(expected, result, () -> "writeBoolean(" + value + ") should produce \"" + expected + "\"");
//     }

//     @Test
//     void writeBoolean_true_bufferOverflow() throws Exception {
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         ByteBuffer tiny = ByteBuffer.allocate(5);
//         bufferField.set(directJson, tiny);
//         assertThrows(BufferOverflowException.class, () -> directJson.writeBoolean(true), "Expected BufferOverflowException when buffer is too small for \"true,\"");
//     }

    @Test
    void writeBoolean_false_bufferOverflow() throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        // Allocate a buffer that is too small to hold the string "false,"
        // less than needed (6 bytes)
        ByteBuffer tiny = ByteBuffer.allocate(5);
        bufferField.set(directJson, tiny);
        assertThrows(BufferOverflowException.class, () -> directJson.writeBoolean(false), "Expected BufferOverflowException when buffer is too small for \"false,\"");
    }

//     @ParameterizedTest(name = "writeBoolean({0}) writes \"{1}\"")
//     @MethodSource("booleanProvider")
//     void writeBoolean_writesCorrectRepresentation(boolean value, String expected) {
//         directJson.writeBoolean(value);
//         byte[] bytes = directJson.flush();
//         String result = new String(bytes, StandardCharsets.UTF_8);
//         assertEquals(expected, result, () -> "writeBoolean(" + value + ") should produce \"" + expected + "\"");
//     }

//     @Test
//     void writeBoolean_true_bufferOverflow() throws Exception {
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         ByteBuffer tiny = ByteBuffer.allocate(5);
//         bufferField.set(directJson, tiny);
//         assertThrows(BufferOverflowException.class, () -> directJson.writeBoolean(true), "Expected BufferOverflowException when buffer is too small for \"true,\"");
//     }

//     @Test
//     void writeBoolean_false_bufferOverflow() throws Exception {
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         ByteBuffer tiny = ByteBuffer.allocate(5);
//         bufferField.set(directJson, tiny);
//         assertThrows(BufferOverflowException.class, () -> directJson.writeBoolean(false), "Expected BufferOverflowException when buffer is too small for \"false,\"");
//     }

    @Test
    void writeBoolean_nullBuffer_throwsNullPointerException() throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.writeBoolean(true), "Expected NullPointerException when buffer is null");
    }
}