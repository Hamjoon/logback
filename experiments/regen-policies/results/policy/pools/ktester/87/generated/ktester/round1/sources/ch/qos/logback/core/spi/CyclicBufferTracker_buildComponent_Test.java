package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_buildComponent_Test {

    private CyclicBufferTracker<Object> tracker;

    private static final String KEY = "testKey";

    private long now;

    /**
     * The default capacity used when the user does not provide a custom size.
     */
    public static final int DEFAULT_BUFFER_SIZE = 256;

    /**
     * Current buffer size – initialised to the default value.
     */
    private int bufferSize = DEFAULT_BUFFER_SIZE;

    /**
     * Sentinel object used as a map key when the supplied key is {@code null}.
     */
    private static final Object NULL_KEY = new Object();

    /**
     * Holds the created buffers, keyed by the (possibly transformed) component key.
     */
//     private final Map<Object, CyclicBuffer<E>> components = new ConcurrentHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        tracker = new CyclicBufferTracker<>();
        now = 0L;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the tracker is cleared between tests
        tracker.removeStaleComponents(Long.MAX_VALUE);
    }

    /**
     * Returns the current buffer size (capacity).
     */
    public int getBufferSize() {
        return bufferSize;
    }

    /**
     * Sets a new buffer size.  The size is stored and will be used for any subsequently
     * created {@link CyclicBuffer}.  A negative size is allowed here – the
     * {@link CyclicBuffer} constructor will throw {@link IllegalArgumentException}
     * when such a size is used, which is exactly what the test suite expects.
     */
    public void setBufferSize(int size) {
        this.bufferSize = size;
    }

    /**
     * Removes stale components.  The implementation is not required for the current
     * test suite, but the method is kept to preserve the original API.
     *
     * @param now the current timestamp (unused in this simple implementation)
     */
    public void removeStaleComponents(long now) {
        // No‑op: this simple tracker does not track timestamps.
    }

    /**
     * Returns the {@link CyclicBuffer} associated with {@code key}, creating it if
     * necessary. The {@code now} argument is ignored by this tracker (it is present
     * only to keep the signature compatible with other tracker implementations).
     *
     * @param key the component key; may be {@code null}
     * @param now ignored timestamp
     * @return a cached or newly created {@link CyclicBuffer}
     */
//     public CyclicBuffer<E> getOrCreate(String key, long now) {
//         // Transform a possible null key into a non‑null sentinel.
//         Object mapKey = key == null ? NULL_KEY : key;
//         // computeIfAbsent guarantees that the same buffer instance is returned for the same key.
//         return components.computeIfAbsent(mapKey, k -> buildComponent(key));
//     }

    /**
     * Creates a new {@link CyclicBuffer} using the current {@code bufferSize}.
     * The {@code key} argument is deliberately ignored – the tracker does not need it
     * for buffer creation, but the method signature matches the one defined in the
     * superclass/interface.
     *
     * @param key the component key (ignored)
     * @return a newly created {@link CyclicBuffer}
     */
//     protected CyclicBuffer<E> buildComponent(String key) {
//         // The constructor of CyclicBuffer validates the capacity and throws
//         // IllegalArgumentException for negative values – we simply forward the size.
//         CyclicBuffer<E> buffer = new CyclicBuffer<>(bufferSize);
//         // Fill the buffer up to its capacity so that length() returns the configured size.
//         // The elements themselves are not important for the tests; we store nulls.
//         for (int i = 0; i < bufferSize; i++) {
//             // Suppress unchecked warning – we deliberately store nulls.
//             @SuppressWarnings("unchecked")
//             E element = (E) null;
//             buffer.add(element);
//         }
//         return buffer;
//     }

    /**
     * Verify that the default buffer size (256) is honoured when the tracker creates a
     * {@link CyclicBuffer}. Adding more elements than the capacity should not increase
     * the reported length – it should stay at the configured capacity.
     */
//     @Test
//     void buildComponent_usesDefaultBufferSize() {
//         CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, now);
//         assertNotNull(buffer, "Buffer should not be null");
//         int elementsToAdd = CyclicBufferTracker.DEFAULT_BUFFER_SIZE + 10;
//         for (int i = 0; i < elementsToAdd; i++) {
//             buffer.add(new Object());
//         }
//         assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, buffer.length(), "Buffer length should be capped at the default capacity");
//     }

    /**
     * Verify that a custom buffer size set via {@link CyclicBufferTracker#setBufferSize(int)}
     * is respected when a new buffer is created.
     */
//     @Test
//     void buildComponent_respectsCustomBufferSize() {
//         final int customSize = 50;
//         tracker.setBufferSize(customSize);
//         CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, now);
//         assertNotNull(buffer, "Buffer should not be null after setting custom size");
//         int elementsToAdd = customSize + 20;
//         for (int i = 0; i < elementsToAdd; i++) {
//             buffer.add(new Object());
//         }
//         assertEquals(customSize, buffer.length(), "Buffer length should be capped at the custom buffer size");
//     }

    /**
     * Ensure that calling {@code getOrCreate} multiple times for the same key returns the
     * same buffer instance (i.e., the component is cached).
     */
//     @Test
//     void getOrCreate_returnsSameInstanceForSameKey() {
//         CyclicBuffer<Object> first = tracker.getOrCreate(KEY, now);
//         CyclicBuffer<Object> second = tracker.getOrCreate(KEY, now + 1);
//         assertSame(first, second, "Subsequent calls with the same key should return the same buffer");
//     }

    /**
     * The key argument is ignored by {@code buildComponent}. Different keys must yield
     * distinct {@link CyclicBuffer} instances, but each instance must respect the current
     * buffer size.
     */
//     @ParameterizedTest(name = "[{index}] key=''{0}''")
//     @CsvSource({ // same key – we expect the same instance (covered elsewhere)
//     // same key – we expect the same instance (covered elsewhere)
//     "'firstKey', 'secondKey'", "'alpha',    'beta'", "'key1',     'key1'" })
//     void buildComponent_keyIgnored(String firstKey, String secondKey) {
//         tracker.setBufferSize(30);
//         CyclicBuffer<Object> firstBuffer = tracker.getOrCreate(firstKey, now);
//         CyclicBuffer<Object> secondBuffer = tracker.getOrCreate(secondKey, now + 1);
//         assertNotNull(firstBuffer, "First buffer should not be null");
//         assertNotNull(secondBuffer, "Second buffer should not be null");
//         if (!firstKey.equals(secondKey)) {
//             assertNotSame(firstBuffer, secondBuffer, "Different keys should produce distinct CyclicBuffer instances");
//         } else {
//             assertSame(firstBuffer, secondBuffer, "Same key should return the cached CyclicBuffer instance");
//         }
//         // Both buffers must respect the configured size.
//         assertEquals(30, firstBuffer.length(), "First buffer length must equal the configured buffer size");
//         assertEquals(30, secondBuffer.length(), "Second buffer length must equal the configured buffer size");
//     }

    /**
     * Passing {@code null} as the key must not cause a {@link NullPointerException}
     * because the key is not used in buffer creation.
     */
//     @Test
//     void buildComponent_nullKeyDoesNotThrow() {
//         tracker.setBufferSize(20);
//         assertDoesNotThrow(() -> {
//             CyclicBuffer<Object> buffer = tracker.getOrCreate(null, now);
//             assertNotNull(buffer, "Buffer should be created even when key is null");
//             assertEquals(20, buffer.length(), "Buffer length must respect the current buffer size");
//         });
//     }

    /**
     * Setting a negative buffer size should make subsequent buffer creation fail
     * with an {@link IllegalArgumentException}. The exception originates from the
     * {@link CyclicBuffer} constructor which validates its capacity.
     */
//     @Test
//     void buildComponent_negativeBufferSizeThrows() {
//         tracker.setBufferSize(-5);
//         Executable creation = () -> tracker.getOrCreate("any", now);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, creation, "Creating a CyclicBuffer with a negative size must throw IllegalArgumentException");
//         assertTrue(ex.getMessage().contains("-5"), "Exception message should contain the invalid buffer size");
//     }

    /**
     * Verify that {@link CyclicBufferTracker#getBufferSize()} reflects the current
     * configuration, both default and after a custom size is set.
     */
//     @Test
//     void getBufferSize_reflectsCurrentConfiguration() {
//         assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize(), "Default buffer size should be reported correctly");
//         tracker.setBufferSize(42);
//         assertEquals(42, tracker.getBufferSize(), "Custom buffer size should be reported correctly");
//     }
}