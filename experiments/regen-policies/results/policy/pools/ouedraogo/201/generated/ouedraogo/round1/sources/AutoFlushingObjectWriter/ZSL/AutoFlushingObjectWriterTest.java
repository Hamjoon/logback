package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.Objects;

/**
 * Unit tests for {@link AutoFlushingObjectWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful writing of a serializable object and immediate flushing.</li>
 *   <li>Correct reset behaviour according to the supplied {@code resetFrequency}.</li>
 *   <li>Propagation of {@link IOException} from the underlying {@link ObjectOutputStream}.</li>
 * </ul>
 */
public class AutoFlushingObjectWriterTest {

    /** Simple serializable POJO used in the tests. */
    private static class TestData implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String payload;

        TestData(String payload) {
            this.payload = payload;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TestData)) return false;
            TestData that = (TestData) o;
            return Objects.equals(payload, that.payload);
        }

        @Override
        public int hashCode() {
            return Objects.hash(payload);
        }

        @Override
        public String toString() {
            return "TestData{" + "payload='" + payload + '\'' + '}';
        }
    }

    /**
     * Verify that {@link AutoFlushingObjectWriter#write(Object)} actually writes the
     * object to the underlying stream and that the stream is flushed (i.e. the data
     * is available in the backing {@link ByteArrayOutputStream}).
     */
    @Test
    public void testWriteFlushesAndWritesObject() throws Exception {
        // Arrange
        ByteArrayOutputStream backingStream = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(backingStream);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 10); // high reset frequency

        TestData original = new TestData("hello world");

        // Act
        writer.write(original);

        // Assert that something was written
        byte[] serialized = backingStream.toByteArray();
        assertThat("Serialized byte array should not be empty", serialized.length, greaterThan(0));

        // Deserialize and verify object equality
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(serialized))) {
            Object read = ois.readObject();
            assertTrue("Deserialized object should be instance of TestData", read instanceof TestData);
            assertEquals("Deserialized object should equal original", original, read);
        }
    }

    /**
     * Verify that the internal reset logic is triggered after the configured number
     * of writes. The test inspects the size of the serialized data after each write.
     * When a reset occurs, the next write will serialize the full object again,
     * resulting in a larger byte array compared to the back‑reference produced
     * when no reset happens.
     */
    @Test
    public void testResetFrequencyTriggersReset() throws Exception {
        // Arrange: reset after every 2 writes
        ByteArrayOutputStream backingStream = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(backingStream);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 2);

        TestData data = new TestData("repeat");

        // Helper to capture size after each write
        int sizeAfterFirst, sizeAfterSecond, sizeAfterThird;

        // Act & Assert
        writer.write(data);
        sizeAfterFirst = backingStream.size();

        writer.write(data);
        sizeAfterSecond = backingStream.size();

        writer.write(data);
        sizeAfterThird = backingStream.size();

        // After first write we have the baseline size
        assertThat("First write should produce some bytes", sizeAfterFirst, greaterThan(0));

        // After the second write a reset should have occurred, so the serialized
        // size grows by roughly the full object size again (i.e., larger than after first).
        assertThat("Second write (with reset) should increase size more than first",
                sizeAfterSecond, greaterThan(sizeAfterFirst + sizeAfterFirst / 2));

        // After the third write, no reset yet (counter is 1), so ObjectOutputStream
        // will write a back‑reference, leading to a smaller growth.
        assertThat("Third write (no reset) should increase size less than second write",
                sizeAfterThird - sizeAfterSecond, lessThan(sizeAfterSecond - sizeAfterFirst));
    }

    /**
     * Verify that an {@link IOException} thrown by the underlying {@link ObjectOutputStream}
     * propagates out of {@link AutoFlushingObjectWriter#write(Object)}.
     */
    @Test(expected = IOException.class)
    public void testWritePropagatesIOException() throws Exception {
        // Arrange: an OutputStream that always throws IOException on write
        OutputStream failingStream = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }
        };
        ObjectOutputStream oos = new ObjectOutputStream(failingStream);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 5);

        // Act: this should throw IOException
        writer.write(new TestData("will fail"));
    }

    /**
     * Verify that a resetFrequency of 1 forces a reset on **every** write.
     */
    @Test
    public void testResetFrequencyOfOneResetsEveryWrite() throws Exception {
        // Arrange
        ByteArrayOutputStream backingStream = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(backingStream);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 1); // reset each write

        TestData data = new TestData("freq1");

        // Capture sizes after each write
        writer.write(data);
        int sizeAfterFirst = backingStream.size();

        writer.write(data);
        int sizeAfterSecond = backingStream.size();

        // With a reset after each write, each write serializes the full object.
        // Therefore the increase from first to second should be roughly the same as the first write size.
        int increase = sizeAfterSecond - sizeAfterFirst;
        assertThat("Increase after second write should be close to first write size",
                increase, closeTo((double) sizeAfterFirst, (double) sizeAfterFirst * 0.2));
    }

    /**
     * Helper matcher that checks a numeric value is within a tolerance.
     */
    private static org.hamcrest.Matcher<Integer> closeTo(double expected, double tolerance) {
        return new org.hamcrest.TypeSafeMatcher<Integer>() {
            @Override
            protected boolean matchesSafely(Integer item) {
                return Math.abs(item - expected) <= tolerance;
            }

            @Override
            public void describeTo(org.hamcrest.Description description) {
                description.appendText("a value within ")
                           .appendValue(tolerance)
                           .appendText(" of ")
                           .appendValue(expected);
            }
        };
    }
}
