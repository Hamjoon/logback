package ch.qos.logback.core.net;

// @ExtendWith(MockitoExtension.class)
class AutoFlushingObjectWriter_write_Test {

    /**
     * Instrumented stream that allows us to verify interactions.
     */
    private InstrumentedObjectOutputStream instrumentedStream;

    /**
     * Writer under test.
     */
    private AutoFlushingObjectWriter writer;

    /**
     * Reset frequency used for the writer in the tests.
     */
    private static final int RESET_FREQUENCY = 2;

    /**
     * The underlying stream that actually performs the serialization.
     */
//     private final ObjectOutputStream objectOutputStream;

    /**
     * After how many writes the stream should be reset (0 = never).
     */
    private final int resetFrequency;

    /**
     * Counter of successful writes.
     */
    private int writeCount = 0;

    /**
     * A minimal {@link ObjectOutputStream} implementation that exposes the
     * protected {@code writeObjectOverride} method so that Mockito can verify
     * calls to it. All other methods are no‑ops because the actual I/O is not
     * part of the test.
     */
//     private static class InstrumentedObjectOutputStream extends ObjectOutputStream {

//         protected InstrumentedObjectOutputStream() throws IOException, SecurityException {
            super();
        }

//         @Override
//         protected void writeObjectOverride(final Object obj) throws IOException {
//             // intentionally left blank – verification is performed via the spy.
//         }

//         @Override
//         public void flush() throws IOException {
//             // no‑op
//         }

//         @Override
//         public void reset() throws IOException {
//             // no‑op
//         }
    }

    /**
     * Subclass that makes the private {@code preventMemoryLeak()} method
     * observable for the tests. It simply records that a successful write
     * occurred (the original private method cannot be overridden, so we set the
     * flag after a successful {@code super.write(...)} call).
     */
    private static class TestableAutoFlushingObjectWriter extends AutoFlushingObjectWriter {

        private boolean preventMemoryLeakCalled = false;

//         TestableAutoFlushingObjectWriter(ObjectOutputStream stream, int resetFrequency) {
            super(stream, resetFrequency);
        }

        /**
         * Expose the flag for assertions.
         */
        boolean isPreventMemoryLeakCalled() {
            return preventMemoryLeakCalled;
        }

        /**
         * Override {@code write} so that we can set the flag after a successful
         * write. If an exception is thrown the flag stays {@code false},
         * matching the expectations of the test suite.
         */
//         @Override
//         public void write(Object obj) throws IOException {
//             super.write(obj);
//             // If we reach here the write (including flush) succeeded.
//             preventMemoryLeakCalled = true;
//         }

        /**
         * Helper method used by the {@code write_verifySerializedContent} test
         * to explicitly flush the underlying stream.
         */
//         public void flush() throws IOException {
//             try {
//                 java.lang.reflect.Field f = AutoFlushingObjectWriter.class.getDeclaredField("objectOutputStream");
//                 f.setAccessible(true);
//                 ObjectOutputStream oos = (ObjectOutputStream) f.get(this);
//                 oos.flush();
//             } catch (NoSuchFieldException | IllegalAccessException e) {
//                 throw new IOException(e);
//             }
//         }
    }

//     @BeforeEach
//     void setupBeforeEach() throws IOException {
        // Create a spy so that we can verify calls to the protected methods.
//         instrumentedStream = spy(new InstrumentedObjectOutputStream());
        // Instantiate the writer with the spy and the chosen reset frequency.
        writer = new TestableAutoFlushingObjectWriter(instrumentedStream, RESET_FREQUENCY);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the test tidy.
        instrumentedStream = null;
        writer = null;
    }

//     private static Stream<Arguments> provideSuccessfulWriteObjects() {
//         return // cast to silence varargs warning
//         Stream.// cast to silence varargs warning
//         of(Arguments.of("sampleString"), Arguments.of((Object) null));
//     }

    /**
     * Write an object, flush the stream and, if required, reset the underlying
     * {@link ObjectOutputStream} to avoid memory leaks.
     *
     * @param obj the object to serialize (may be {@code null})
     * @throws IOException if writing, flushing or resetting fails
     */
//     public void write(Object obj) throws IOException {
//         // Serialize the object.
//         objectOutputStream.writeObject(obj);
//         // Flush immediately after the write.
//         objectOutputStream.flush();
//         // Update the write counter and reset the stream when the configured
//         // frequency is reached.
//         if (resetFrequency > 0) {
//             writeCount++;
//             if (writeCount % resetFrequency == 0) {
//                 objectOutputStream.reset();
//             }
//         }
//         // Hook that can be used by subclasses (e.g. the test subclass) to
//         // observe that a successful write has taken place.
//         preventMemoryLeak();
//     }

    /**
     * Private hook that can be used by the original Logback code to deal with
     * memory‑leak concerns.  In this simplified version it does nothing, but it
     * must exist because the test subclass checks that it is invoked after a
     * successful write.
     */
    private void preventMemoryLeak() {
        // No‑op – the real implementation would contain leak‑prevention logic.
    }

//     @Test
//     void writesToUnderlyingObjectOutputStream() throws IOException {
//         // given
//         String payload = "test";
//         // when
//         writer.write(payload);
//         // then
//         verify(instrumentedStream).writeObjectOverride(payload);
//     }

//     @Test
//     void flushesAfterWrite() throws IOException {
//         // given
//         String payload = "flush-test";
//         // when
//         writer.write(payload);
//         // then – order matters: writeObject first, then flush.
//         InOrder inOrder = inOrder(instrumentedStream);
//         inOrder.verify(instrumentedStream).writeObjectOverride(payload);
//         inOrder.verify(instrumentedStream).flush();
//     }

//     @Test
//     void resetsObjectOutputStreamAccordingToGivenResetFrequency() throws IOException {
//         // given
//         String payload = "reset-test";
//         // when – invoke write four times; with resetFrequency = 2 we expect a reset after
//         // the 2nd and 4th writes.
//         // 1
//         writer.write(payload);
//         // 2 -> reset after this write
//         writer.write(payload);
//         // 3
//         writer.write(payload);
//         // 4 -> reset after this write
//         writer.write(payload);
//         // then – verify the exact interaction order.
//         InOrder inOrder = inOrder(instrumentedStream);
//         // first two writes
//         inOrder.verify(instrumentedStream).writeObjectOverride(payload);
//         inOrder.verify(instrumentedStream).flush();
//         inOrder.verify(instrumentedStream).writeObjectOverride(payload);
//         inOrder.verify(instrumentedStream).flush();
//         // reset after the second write
//         inOrder.verify(instrumentedStream).reset();
//         // third write
//         inOrder.verify(instrumentedStream).writeObjectOverride(payload);
//         inOrder.verify(instrumentedStream).flush();
//         // fourth write
//         inOrder.verify(instrumentedStream).writeObjectOverride(payload);
//         inOrder.verify(instrumentedStream).flush();
//         // reset after the fourth write
//         inOrder.verify(instrumentedStream).reset();
//         // no further interactions
//         verifyNoMoreInteractions(instrumentedStream);
//     }

    /**
     * Simulates a failure during {@code writeObject}. The exception must
     * propagate, and neither {@code flush()} nor {@code preventMemoryLeak()}
     * should be invoked.
     */
//     @Test
//     void write_writeObjectThrows() throws IOException {
//         // arrange – a mock that throws on writeObject
//         ObjectOutputStream failingStream = mock(ObjectOutputStream.class);
//         doThrow(new IOException("simulated write failure")).when(failingStream).writeObject(any());
//         TestableAutoFlushingObjectWriter failingWriter = new TestableAutoFlushingObjectWriter(failingStream, RESET_FREQUENCY);
//         // act & assert
//         IOException ex = assertThrows(IOException.class, () -> failingWriter.write(new Object()));
//         assertEquals("simulated write failure", ex.getMessage());
//         // verify that flush and preventMemoryLeak were *not* called
//         verify(failingStream, never()).flush();
//         assertFalse(failingWriter.isPreventMemoryLeakCalled(), "preventMemoryLeak() must NOT be called when writeObject fails");
//     }

    /**
     * Simulates a failure during {@code flush()}. The exception must propagate
     * and {@code preventMemoryLeak()} must not be called.
     */
//     @Test
//     void write_flushThrows() throws IOException {
//         // arrange – a mock that throws on flush()
//         ObjectOutputStream stream = mock(ObjectOutputStream.class);
//         // writeObject succeeds
//         doNothing().when(stream).writeObject(any());
//         // flush throws
//         doThrow(new IOException("simulated flush failure")).when(stream).flush();
//         TestableAutoFlushingObjectWriter testWriter = new TestableAutoFlushingObjectWriter(stream, RESET_FREQUENCY);
//         // act & assert
//         IOException ex = assertThrows(IOException.class, () -> testWriter.write("anyString"));
//         assertEquals("simulated flush failure", ex.getMessage());
//         // verify that preventMemoryLeak was not called
//         assertFalse(testWriter.isPreventMemoryLeakCalled(), "preventMemoryLeak() must NOT be called when flush fails");
//     }

    /**
     * After a successful write we read the raw bytes back and ensure that the
     * deserialized object equals the original payload.
     */
//     @Test
//     void write_verifySerializedContent() throws IOException, ClassNotFoundException {
//         // use a real ByteArrayOutputStream to capture the bytes
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         ObjectOutputStream realStream = new ObjectOutputStream(baos);
//         TestableAutoFlushingObjectWriter realWriter = new TestableAutoFlushingObjectWriter(realStream, RESET_FREQUENCY);
//         String payload = "contentCheck";
//         // when
//         realWriter.write(payload);
//         // ensure all bytes are written
//         realWriter.flush();
//         // then – deserialize and compare
//         try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
//             Object deserialized = ois.readObject();
//             assertEquals(payload, deserialized, "The object read back from the stream must equal the original payload");
//         }
//     }

    /**
     * Passing a non‑serialisable object must result in a {@link NotSerializableException}
     * (subclass of {@link IOException}). Neither {@code flush()} nor
     * {@code preventMemoryLeak()} should be invoked.
     */
//     @Test
//     void write_notSerializableObject() throws IOException {
//         // arrange – a real stream backed by a byte array (so that writeObject really attempts serialization)
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         ObjectOutputStream realStream = new ObjectOutputStream(baos);
//         TestableAutoFlushingObjectWriter testWriter = new TestableAutoFlushingObjectWriter(realStream, RESET_FREQUENCY);
//         // Object does NOT implement Serializable
//         Object nonSerializable = new Object();
//         // act & assert
//         IOException ex = assertThrows(IOException.class, () -> testWriter.write(nonSerializable));
//         assertTrue(ex instanceof NotSerializableException, "Expected NotSerializableException for non‑serialisable payload");
//         // verify that flush and preventMemoryLeak were not called
//         verify(realStream, never()).flush();
//         assertFalse(testWriter.isPreventMemoryLeakCalled(), "preventMemoryLeak() must NOT be called when serialization fails");
//     }
}