package ch.qos.logback.core.read;

// @ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_start_Test {

    private CyclicBufferAppender<String> appender;

    /**
     * The configured capacity – accessed via reflection in the tests.
     */
    final int maxSize;

    /**
     * Storage for the elements.
     */
    private final Object[] buffer;

    /**
     * Index of the oldest element (the head of the buffer).
     */
    private int start = 0;

    /**
     * Number of elements currently stored (≤ maxSize).
     */
    private int length = 0;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test; we deliberately do NOT call start()
        // because the purpose of the tests is to verify the behaviour of start().
        appender = new CyclicBufferAppender<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Retrieves the internal capacity of the {@link CyclicBuffer} via reflection.
     *
     * @param buffer the CyclicBuffer instance
     * @return the capacity that was passed to the CyclicBuffer constructor
     */
//     private static int getCyclicBufferCapacity(Object buffer) {
//         try {
//             // The actual field name in Logback's CyclicBuffer is "maxSize".
//             Field maxSizeField = buffer.getClass().getDeclaredField("maxSize");
//             maxSizeField.setAccessible(true);
//             return (int) maxSizeField.get(buffer);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to access CyclicBuffer internal maxSize field", e);
//             // unreachable
//             return -1;
//         }
//     }

//     private static Stream<Integer> customPositiveSizes() {
//         return Stream.of(1024, 1);
//     }

//     private static Stream<Integer> invalidSizes() {
//         return Stream.of(0, -10);
//     }

    /**
     * Adds an element to the buffer, overwriting the oldest entry if the
     * buffer is already full.
     *
     * @param e element to add (may be {@code null})
     */
//     public void add(E e) {
//         if (length < maxSize) {
//             buffer[length++] = e;
//         } else {
//             // buffer full – overwrite the oldest element
//             buffer[start] = e;
//             start = (start + 1) % maxSize;
//         }
//     }

    /**
     * Returns the number of elements currently stored.
     */
    public int length() {
        return length;
    }

    /**
     * Clears the buffer – used by the appender's stop() method.
     */
    public void clear() {
        for (int i = 0; i < length; i++) {
            int idx = (start + i) % maxSize;
            buffer[idx] = null;
        }
        start = 0;
        length = 0;
    }

//     @Test
//     void start_initializesCyclicBuffer_andMarksAppenderStarted() {
//         // WHEN
//         appender.start();
//         // THEN
//         assertTrue(appender.isStarted(), "Appender should be marked as started");
//         assertNotNull(appender.cb, "CyclicBuffer instance (cb) must be created");
//         // Verify default maxSize (512) via public getter
//         assertEquals(512, appender.getMaxSize(), "Default maxSize should be 512 as defined in the class");
//         // Verify internal CyclicBuffer capacity via reflection
//         int capacity = getCyclicBufferCapacity(appender.cb);
//         assertEquals(512, capacity, "Internal CyclicBuffer capacity must match the default maxSize");
//         // Simple functional check: append an element and read it back
//         appender.append("test");
//         assertEquals(1, appender.getLength(), "Buffer length should be 1 after one append");
//         assertEquals("test", appender.get(0), "Stored element should be retrievable");
//     }

//     @Test
//     void start_respectsCustomMaxSizeSetBeforeCallingStart() {
//         // GIVEN
//         int customSize = 128;
//         appender.setMaxSize(customSize);
//         // WHEN
//         appender.start();
//         // THEN
//         assertTrue(appender.isStarted(), "Appender should be started");
//         assertEquals(customSize, appender.getMaxSize(), "maxSize should reflect the value set before start()");
//         // The buffer should honour the custom size – we can fill it up to that limit
//         for (int i = 0; i < customSize; i++) {
//             appender.append("msg-" + i);
//         }
//         assertEquals(customSize, appender.getLength(), "Buffer length should match the custom maxSize after filling it");
//     }

//     @ParameterizedTest(name = "start_respectsCustomMaxSize_{0}")
//     @MethodSource("customPositiveSizes")
//     void start_respectsCustomMaxSize(int customSize) {
//         // GIVEN
//         appender.setMaxSize(customSize);
//         // WHEN
//         appender.start();
//         // THEN
//         assertTrue(appender.isStarted(), "Appender should be started");
//         assertNotNull(appender.cb, "CyclicBuffer must be instantiated");
//         // Public getter must reflect the custom size
//         assertEquals(customSize, appender.getMaxSize(), "maxSize should reflect the value set before start()");
//         // Internal buffer capacity must match the custom size
//         int capacity = getCyclicBufferCapacity(appender.cb);
//         assertEquals(customSize, capacity, "Internal CyclicBuffer capacity must match the custom maxSize");
//         // Fill the buffer up to the custom size to ensure it honours the limit
//         for (int i = 0; i < customSize; i++) {
//             appender.append("msg-" + i);
//         }
//         assertEquals(customSize, appender.getLength(), "Buffer length should equal the custom maxSize after filling it");
//     }

//     @ParameterizedTest(name = "start_throwsExceptionForInvalidMaxSize_{0}")
//     @MethodSource("invalidSizes")
//     void start_throwsExceptionForInvalidMaxSize(int invalidSize) {
//         // GIVEN
//         appender.setMaxSize(invalidSize);
//         // WHEN / THEN
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> appender.start(), "Starting with maxSize <= 0 should throw IllegalArgumentException");
//         // Optional: verify exception message contains the illegal size
//         assertTrue(thrown.getMessage().contains(String.valueOf(invalidSize)), "Exception message should mention the invalid size");
//     }

//     @Test
//     void start_calledTwiceWithoutStop_retainsOriginalCyclicBuffer() {
//         // FIRST start
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should be started after first start()");
//         assertNotNull(appender.cb, "CyclicBuffer must be created on first start()");
//         Object firstBuffer = appender.cb;
//         // SECOND start (without stop)
//         appender.start();
//         // THEN
//         assertTrue(appender.isStarted(), "Appender should remain started after second start()");
//         assertNotNull(appender.cb, "CyclicBuffer must still be present after second start()");
//         assertSame(firstBuffer, appender.cb, "Second start() should NOT re‑initialize the CyclicBuffer instance");
//     }

    /**
     * Returns the element at the given logical index.
     *
     * @param i index in the range {@code [0, length)}
     * @return the stored element
     * @throws IndexOutOfBoundsException if the index is invalid
     */
//     @SuppressWarnings("unchecked")
//     public E get(int i) {
//         if (i < 0 || i >= length) {
//             throw new IndexOutOfBoundsException("Index " + i + " out of bounds, length=" + length);
//         }
//         int realIndex = (start + i) % maxSize;
//         return (E) buffer[realIndex];
//     }
}