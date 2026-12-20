package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.Mockito;
import java.io.*;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.*;

class ObjectWriterFactory_newAutoFlushingObjectWriter_Test {

    private ObjectWriterFactory factory;

    private ByteArrayOutputStream byteArrayOutputStream;

    private AutoFlushingObjectWriter writer;

    @BeforeEach
    void setupBeforeEach() {
        factory = new ObjectWriterFactory();
        byteArrayOutputStream = new ByteArrayOutputStream();
        writer = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // The writer (if any) does not need explicit closing for the tests – the
        // underlying ByteArrayOutputStream will be closed below.
        try {
            byteArrayOutputStream.close();
        } catch (IOException ignored) {
            // ignore – test cleanup
        }
    }

    /**
     * Verifies that {@code newAutoFlushingObjectWriter} returns a non‑null writer,
     * that the writer can serialize an object, and that the serialized form can be
     * deserialized back to the original value.
     */
//     @Test
//     void newAutoFlushingObjectWriter_ShouldCreateWriterThatSerialisesObjects() throws Exception {
//         // when – the factory creates an AutoFlushingObjectWriter
//         writer = factory.newAutoFlushingObjectWriter(byteArrayOutputStream);
//         // then – the writer must not be null
//         assertNotNull(writer, "Factory should return a non‑null AutoFlushingObjectWriter");
//         // and – it should be able to write an object that can be read back
//         String original = "test-string";
//         writer.writeObject(original);
//         // read the object back from the byte array
//         try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(byteArrayOutputStream.toByteArray()))) {
//             Object deserialized = ois.readObject();
//             assertEquals(original, deserialized, "The object written by AutoFlushingObjectWriter should be readable and equal to the original");
//         }
//     }

    /**
     * The factory method should fail fast when a {@code null} {@link OutputStream}
     * is supplied. {@link ObjectOutputStream} throws a {@link NullPointerException}
     * in that situation, which we assert here.
     */
    @ParameterizedTest
    @NullSource
    void newAutoFlushingObjectWriter_NullOutputStream_ShouldThrowNullPointerException(OutputStream nullStream) {
        assertThrows(NullPointerException.class, () -> factory.newAutoFlushingObjectWriter(nullStream), "Passing a null OutputStream must result in NullPointerException");
    }

    /**
     * If the underlying {@link OutputStream} throws an {@link IOException}
     * while the {@link ObjectOutputStream} writes its stream header,
     * the factory must propagate that exception.
     */
//     @Test
//     void newAutoFlushingObjectWriter_OutputStreamThrowsIOException_ShouldPropagate() throws IOException {
//         // Mock an OutputStream that throws IOException on any write operation.
//         OutputStream faultyStream = mock(OutputStream.class);
//         doThrow(new IOException("forced I/O error")).when(faultyStream).write(any(byte[].class), anyInt(), anyInt());
//         // The constructor of ObjectOutputStream writes the stream header immediately,
//         // which will trigger the mocked exception.
//         IOException thrown = assertThrows(IOException.class, () -> factory.newAutoFlushingObjectWriter(faultyStream), "IOException from the underlying stream should be propagated");
//         assertTrue(thrown.getMessage().contains("forced I/O error"));
//     }

    /**
     * {@link AutoFlushingObjectWriter} receives the reset frequency from
     * {@link ch.qos.logback.core.CoreConstants#OOS_RESET_FREQUENCY}.  This test
     * uses reflection to verify that the internal field (named {@code resetFrequency})
     * matches the constant value.
     */
    @Test
    void newAutoFlushingObjectWriter_ShouldConfigureResetFrequencyFromCoreConstants() throws Exception {
        writer = factory.newAutoFlushingObjectWriter(byteArrayOutputStream);
        assertNotNull(writer, "Writer must not be null");
        // The concrete implementation keeps the reset frequency in a private field.
        // We obtain it via reflection – this does not break encapsulation of the
        // production code but allows the test to verify the contract.
        Field resetFreqField = writer.getClass().getDeclaredField("resetFrequency");
        resetFreqField.setAccessible(true);
        int actualResetFreq = (int) resetFreqField.get(writer);
        int expectedResetFreq = ch.qos.logback.core.CoreConstants.OOS_RESET_FREQUENCY;
        assertEquals(expectedResetFreq, actualResetFreq, "AutoFlushingObjectWriter should be initialised with CoreConstants.OOS_RESET_FREQUENCY");
    }
}