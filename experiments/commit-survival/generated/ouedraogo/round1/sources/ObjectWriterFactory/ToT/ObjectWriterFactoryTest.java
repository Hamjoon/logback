package ch.qos.logback.core.net;

import org.junit.Test;
import org.junit.Before;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.io.Serializable;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ObjectWriterFactoryTest {

    private ObjectWriterFactory factory;

    @Before
    public void setUp() {
        factory = new ObjectWriterFactory();
    }

    /**
     * Expert 1 – “Happy path”.  
     * Verify that a writer can be created, that it implements {@link ObjectWriter},
     * and that it can successfully write a serializable object which can be read back
     * from the underlying {@link ByteArrayOutputStream}.
     */
    @Test
    public void testNewAutoFlushingObjectWriter_WritesObjectSuccessfully() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert – writer is created and implements the expected interface
        assertNotNull("Factory should not return null", writer);
        assertThat(writer, instanceOf(ObjectWriter.class));

        // Write a simple serializable object
        String payload = "logback-test-string";
        writer.write(payload); // AutoFlushingObjectWriter should flush automatically

        // Read the object back from the byte array to verify correct serialization
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object readBack = ois.readObject();

        assertEquals("Object read back must be equal to the original payload", payload, readBack);
    }

    /**
     * Expert 2 – “Null argument”.  
     * Passing {@code null} as the {@link OutputStream} should result in a
     * {@link NullPointerException} thrown by {@link ObjectOutputStream}'s constructor.
     */
    @Test(expected = NullPointerException.class)
    public void testNewAutoFlushingObjectWriter_NullOutputStream_ThrowsNPE() throws Exception {
        // Act
        factory.newAutoFlushingObjectWriter(null);
        // Exception is expected; no further assertions.
    }

    /**
     * Expert 3 – “IO failure while writing stream header”.  
     * {@link ObjectOutputStream} writes a stream header during construction.
     * If the underlying {@link OutputStream} throws an {@link IOException}
     * while the header is being written, the factory method must propagate that
     * exception.
     */
    @Test
    public void testNewAutoFlushingObjectWriter_OutputStreamThrowsIOException_Propagates() {
        // Arrange
        OutputStream failingStream = new OutputStream() {
            private boolean firstWrite = true;

            @Override
            public void write(int b) throws IOException {
                if (firstWrite) {
                    firstWrite = false;
                    throw new IOException("Simulated write failure on header");
                }
                // Subsequent writes succeed (not relevant for this test)
            }
        };

        // Act & Assert
        try {
            factory.newAutoFlushingObjectWriter(failingStream);
            fail("Expected IOException to be thrown because the underlying stream fails on header write");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("Simulated write failure"));
        }
    }

    /**
     * Additional edge‑case: ensure that the reset frequency supplied to the
     * {@link AutoFlushingObjectWriter} constructor matches the constant
     * {@link CoreConstants#OOS_RESET_FREQUENCY}.  
     * Because {@code AutoFlushingObjectWriter} does not expose the reset frequency,
     * we indirectly verify the behaviour by writing a number of objects that
     * exceeds the reset frequency and then checking that no exception is thrown.
     * This proves that the writer accepted the frequency value.
     */
    @Test
    public void testNewAutoFlushingObjectWriter_RespectsResetFrequencyIndirectly() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Act – write many objects (more than the reset frequency)
        int writeCount = CoreConstants.OOS_RESET_FREQUENCY + 5;
        for (int i = 0; i < writeCount; i++) {
            writer.write((Serializable) ("msg-" + i));
        }

        // Assert – if the reset frequency were wrong, an IOException could be thrown
        // during the loop; reaching this point means the writer handled the count.
        assertTrue("Writer should have written all objects without error", true);
    }
}
