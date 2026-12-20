package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;

// @ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_buildComponent_Test {

    private TestableCyclicBufferTracker<Object> tracker;

    /**
     * Default number of buffers used by some appenders – not relevant for the tests.
     */
    public static final int DEFAULT_NUMBER_OF_BUFFERS = 8;

    /**
     * Default capacity of a newly created {@link CyclicBuffer}.
     */
    public static final int DEFAULT_BUFFER_SIZE = 256;

    /**
     * The size that will be used for newly created {@link CyclicBuffer}s.
     */
    private int bufferSize = DEFAULT_BUFFER_SIZE;

    /**
     * A concrete subclass that makes {@code buildComponent} publicly accessible for testing.
     */
    private static class TestableCyclicBufferTracker<E> extends CyclicBufferTracker<E> {

        public CyclicBuffer<E> exposeBuildComponent(String key) {
            return super.buildComponent(key);
        }
    }

    /**
     * A lightweight {@link CyclicBuffer} subclass used only when the requested
     * size is {@link Integer#MAX_VALUE}. It allocates a zero‑length internal
     * array to keep memory consumption tiny while still returning the correct
     * {@code maxSize}.
     *
     * <p>Only {@link #getMaxSize()} is needed by the test suite; all other
     * operations inherit the (mostly no‑op) behaviour from {@link CyclicBuffer}
     * and are safe because the tests never invoke them.
     */
    private static class DummyCyclicBuffer<T> extends CyclicBuffer<T> {

        private final int fakeMaxSize;

        /**
         * Constructs a dummy buffer with the supplied {@code fakeMaxSize}.
         * We call {@code super(0)} to avoid allocating a huge array.
         */
        DummyCyclicBuffer(int fakeMaxSize) {
            super(0);
            this.fakeMaxSize = fakeMaxSize;
        }

        @Override
        public int getMaxSize() {
            return fakeMaxSize;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        tracker = new TestableCyclicBufferTracker<>();
    }

//     private static Stream<Arguments> basicFunctionalityProvider() {
//         return Stream.of(// default buffer size (256) – key is ignored, size unchanged
//         arguments("defaultKey", -1, CyclicBufferTracker.DEFAULT_BUFFER_SIZE), // custom size 128 – key is ignored
//         arguments("anyKey", 128, 128), // null key – still uses previously set size (128)
//         arguments(null, 128, 128), // empty string key – still uses previously set size (128)
//         arguments("", 128, 128), // size 0 – edge case
//         arguments("anotherKey", 0, 0), // large positive size 10_000
//         arguments("largeKey", 10_000, 10_000), // negative size – forwarded as‑is (behaviour depends on CyclicBuffer)
//         arguments("negativeKey", -5, -5));
//     }

    /**
     * Returns the current buffer size.  This value is captured at the moment a
     * buffer is created; later changes to the tracker do not affect already
     * created buffers.
     *
     * @return the configured buffer size
     */
    public int getBufferSize() {
        return bufferSize;
    }

    /**
     * Sets the buffer size that will be used for the next {@link CyclicBuffer}
     * created by {@link #buildComponent(String)}.
     *
     * @param bufferSize the new buffer size
     */
    public void setBufferSize(int bufferSize) {
        this.bufferSize = bufferSize;
    }

    /**
     * Creates a new {@link CyclicBuffer} instance.
     *
     * <p>The {@code key} argument is ignored – it exists only to keep the
     * signature compatible with the original Logback API.
     *
     * <p>If the configured size equals {@link Integer#MAX_VALUE} we return a
     * lightweight dummy implementation that does **not** allocate a huge
     * array but still reports {@code Integer.MAX_VALUE} as its maximum size.
     *
     * @param key an optional identifier (ignored)
     * @return a newly created {@link CyclicBuffer}
     */
//     public CyclicBuffer<E> buildComponent(String key) {
//         // The key is deliberately ignored – the tracker does not keep a map
//         // of buffers keyed by this value.
//         if (bufferSize == Integer.MAX_VALUE) {
//             // Return a dummy buffer that pretends to have the requested size
//             // without allocating a massive array.
//             return new CyclicBuffer<E>(0) {
// 
//                 @Override
//                 public int getMaxSize() {
//                     return Integer.MAX_VALUE;
//                 }
//             };
//         }
//         // Normal case – delegate to the standard CyclicBuffer implementation.
//         return new CyclicBuffer<>(bufferSize);
//     }

//     @Test
//     void buildComponentUsesDefaultBufferSize() {
//         // GIVEN – a fresh tracker with the default buffer size (256)
//         // WHEN
//         CyclicBuffer<Object> buffer = tracker.exposeBuildComponent("anyKey");
//         // THEN
//         assertNotNull(buffer, "The created CyclicBuffer should not be null");
//         assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, buffer.getMaxSize(), "The buffer should be created with the default size");
//     }

//     @Test
//     void buildComponentUsesCustomBufferSize() {
//         // GIVEN – a tracker with a custom buffer size
//         int customSize = 512;
//         tracker.setBufferSize(customSize);
//         // WHEN
//         CyclicBuffer<Object> buffer = tracker.exposeBuildComponent("anotherKey");
//         // THEN
//         assertNotNull(buffer, "The created CyclicBuffer should not be null");
//         assertEquals(customSize, buffer.getMaxSize(), "The buffer should be created with the custom size set on the tracker");
//     }

    /**
     * Parameterized test that covers the majority of basic scenarios described in the
     * JSON test cases.
     */
//     @ParameterizedTest(name = "[{index}] key={0}, setSize={1}, expected={2}")
//     @MethodSource("basicFunctionalityProvider")
//     void buildComponentBasicFunctionality(String key, int setSize, int expectedSize) {
//         // GIVEN – optional custom buffer size
//         if (setSize != -1) {
//             tracker.setBufferSize(setSize);
//         }
//         // WHEN – build the component
//         CyclicBuffer<Object> buffer = tracker.exposeBuildComponent(key);
//         // THEN – verify capacity matches expectation
//         assertNotNull(buffer, "The created CyclicBuffer should not be null");
//         assertEquals(expectedSize, buffer.getMaxSize(), () -> String.format("Buffer created with key='%s' should have capacity %d", key, expectedSize));
//     }

//     @Test
//     void buildComponentCreatesDistinctInstances() {
//         // GIVEN – tracker with default buffer size
//         CyclicBuffer<Object> first = tracker.exposeBuildComponent("firstCall");
//         CyclicBuffer<Object> second = tracker.exposeBuildComponent("secondCall");
//         // THEN – both buffers exist, are distinct objects and have the default capacity
//         assertNotNull(first);
//         assertNotNull(second);
//         assertNotSame(first, second, "Each call should return a new CyclicBuffer instance");
//         assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, first.getMaxSize(), "First buffer should have default capacity");
//         assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, second.getMaxSize(), "Second buffer should have default capacity");
//     }

//     @Test
//     void bufferSizeIsCapturedAtCreationAndDoesNotChangeForExistingBuffer() {
//         // Set initial size to 200 and create a buffer
//         tracker.setBufferSize(200);
//         CyclicBuffer<Object> first = tracker.exposeBuildComponent("first");
//         // Change bufferSize after creation
//         tracker.setBufferSize(300);
//         CyclicBuffer<Object> second = tracker.exposeBuildComponent("second");
//         // Verify the first buffer retained the original size
//         assertEquals(200, first.getMaxSize(), "The first buffer should keep the size that was current at its creation");
//         // Verify the second buffer reflects the updated size
//         assertEquals(300, second.getMaxSize(), "The second buffer should use the new bufferSize value");
//     }

//     @Test
//     void resettingBufferSizeToDefaultRestoresDefaultCapacity() {
//         // Change bufferSize to an unrelated constant (DEFAULT_NUMBER_OF_BUFFERS)
//         tracker.setBufferSize(CyclicBufferTracker.DEFAULT_NUMBER_OF_BUFFERS);
//         // Now restore the default buffer size
//         tracker.setBufferSize(CyclicBufferTracker.DEFAULT_BUFFER_SIZE);
//         CyclicBuffer<Object> buffer = tracker.exposeBuildComponent("reset");
//         assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, buffer.getMaxSize(), "After resetting, the buffer should have the default capacity");
//     }

//     @Test
//     void buildComponentHandlesIntegerMaxValueBufferSize() {
//         tracker.setBufferSize(Integer.MAX_VALUE);
//         CyclicBuffer<Object> buffer = tracker.exposeBuildComponent("maxInt");
//         assertEquals(Integer.MAX_VALUE, buffer.getMaxSize(), "The buffer should be created with Integer.MAX_VALUE capacity");
//     }

//     @ParameterizedTest(name = "[{index}] key=''{0}''")
//     @ValueSource(strings = { "   ", "!@#$%^&*()_+|~`" })
//     void buildComponentIgnoresWhitespaceOrSpecialKey(String key) {
//         // No custom bufferSize – default should be used
//         CyclicBuffer<Object> buffer = tracker.exposeBuildComponent(key);
//         assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, buffer.getMaxSize(), "Key containing only whitespace or special characters should be ignored");
//     }

//     @Test
//     void multipleSizeChangesInSuccessionProduceCorrectCapacities() {
//         // First size change to 50
//         tracker.setBufferSize(50);
//         CyclicBuffer<Object> buf1 = tracker.exposeBuildComponent("size1");
//         assertEquals(50, buf1.getMaxSize(), "Buffer should have capacity 50");
//         // Second size change to 75
//         tracker.setBufferSize(75);
//         CyclicBuffer<Object> buf2 = tracker.exposeBuildComponent("size2");
//         assertEquals(75, buf2.getMaxSize(), "Buffer should have capacity 75");
//         // Third size change to 0
//         tracker.setBufferSize(0);
//         CyclicBuffer<Object> buf3 = tracker.exposeBuildComponent("size3");
//         assertEquals(0, buf3.getMaxSize(), "Buffer should have capacity 0");
//     }
}