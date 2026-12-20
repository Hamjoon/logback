package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;

// @ExtendWith(MockitoExtension.class)
// class CyclicBufferAppender_get_Test extends AppenderBase<E> {

    private CyclicBufferAppender<String> appender;

    /**
     * Default size used by Logback – the exact value is not important for the tests.
     */
    private static final int DEFAULT_MAX_SIZE = 128;

    /**
     * The maximum number of events the buffer can hold.
     */
    private int maxSize = DEFAULT_MAX_SIZE;

    /**
     * The cyclic buffer that holds the events.
     */
//     protected CyclicBuffer<E> cb;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and start it so that the
        // internal CyclicBuffer is instantiated.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources it may hold.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Append {@code count} events named "event-0", "event-1", …
     */
    private void appendEvents(int count) {
        for (int i = 0; i < count; i++) {
            appender.append("event-" + i);
        }
    }

    /**
     * Set the internal CyclicBuffer's max size before the buffer is created.
     */
    private void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
        if (cb != null) {
            // replace the buffer – tests do not need to preserve existing elements
            cb = new CyclicBuffer<>(maxSize);
        }
    }

    /**
     * Force the private field {@code cb} to {@code null} via reflection.
     */
//     private void nullifyInternalBuffer() throws Exception {
//         Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
//         cbField.setAccessible(true);
//         cbField.set(appender, null);
//     }

    /**
     * Clear the internal buffer via reflection (used by a few tests).
     */
//     private void resetAppender() throws Exception {
//         Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
//         cbField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         CyclicBuffer<String> cb = (CyclicBuffer<String>) cbField.get(appender);
//         if (cb != null) {
//             cb.clear();
//         }
//     }

//     private static Stream<Arguments> provideStartedSuccessCases() {
//         return Stream.of(Arguments.of(0, "event-0", 1), Arguments.of(2, "event-2", 3));
//     }

//     private static Stream<Arguments> provideStartedExceptionCases() {
//         return Stream.of(Arguments.of(-1, IndexOutOfBoundsException.class, 3), Arguments.of(10, IndexOutOfBoundsException.class, 5));
//     }

//     private static Stream<Arguments> provideNotStartedCases() {
//         return Stream.of(Arguments.of(0), Arguments.of(5));
//     }

    /**
     * Returns the element at the supplied logical index.
     *
     * <p>When the appender is not started {@code null} is returned.
     *
     * <p>If the internal buffer is {@code null}, a {@link NullPointerException}
     * is thrown.
     *
     * <p>If the buffer is empty, index {@code 0} returns {@code null};
     * any other index results in {@link IndexOutOfBoundsException}.
     *
     * @param i logical index, where {@code 0} is the most recent element
     * @return the element at the given index or {@code null} as described
     * @throws IndexOutOfBoundsException if {@code i} is negative or not
     *                                   within the current buffer size
     * @throws NullPointerException      if the internal buffer has been set
     *                                   to {@code null}
     */
//     public E get(int i) {
//         // 1. Not started → null per test expectation
//         if (!isStarted()) {
//             return null;
//         }
//         // 2. Internal buffer deliberately null → NPE
//         if (cb == null) {
//             throw new NullPointerException("CyclicBuffer is null");
//         }
//         int length = cb.length();
//         // 3. Empty buffer – special case for index 0
//         if (length == 0) {
//             if (i == 0) {
//                 return null;
//             }
//             throw new IndexOutOfBoundsException("Index: " + i + " out of bounds for empty buffer");
//         }
//         // 4. General bounds checking
//         if (i < 0 || i >= length) {
//             throw new IndexOutOfBoundsException("Index: " + i + " out of bounds, length=" + length);
//         }
//         // 5. CyclicBuffer#get(i) returns the i‑th most recent element
//         return cb.get(i);
//     }

//     @Test
//     void getReturnsElementWhenStarted() {
//         // given
//         String expected = "test-event";
//         appender.append(expected);
//         // when
//         String actual = appender.get(0);
//         // then
//         assertEquals(expected, actual, "get(0) should return the appended element when the appender is started");
//     }

//     @Test
//     void getReturnsNullWhenNotStarted() {
//         // given
//         // ensure the appender is not started
//         appender.stop();
//         // when
//         String result = appender.get(0);
//         // then
//         assertNull(result, "get(i) should return null when the appender has not been started");
//     }

//     @ParameterizedTest(name = "[started] get({0}) returns \"{1}\" after {2} appends")
//     @MethodSource("provideStartedSuccessCases")
//     void getReturnsCorrectElementWhenStarted(int index, String expected, int eventsToAppend) {
//         // given
//         appendEvents(eventsToAppend);
//         // when
//         String actual = appender.get(index);
//         // then
//         assertEquals(expected, actual, () -> String.format("Expected get(%d) to return \"%s\" after %d appends", index, expected, eventsToAppend));
//     }

//     @ParameterizedTest(name = "[started] get({0}) throws {1}")
//     @MethodSource("provideStartedExceptionCases")
//     void getThrowsWhenIndexInvalid(int index, Class<? extends Throwable> exception, int eventsToAppend) {
//         // given
//         appendEvents(eventsToAppend);
//         // when / then
//         assertThrows(exception, () -> appender.get(index), () -> String.format("Expected get(%d) to throw %s", index, exception.getSimpleName()));
//     }

//     @Test
//     void getReturnsNullAfterResetForIndexZero() throws Exception {
//         // given
//         appendEvents(3);
//         // clears the buffer
//         resetAppender();
//         // when
//         String result = appender.get(0);
//         // then
//         assertNull(result, "After reset, get(0) should return null because the buffer is empty");
//     }

//     @Test
//     void getThrowsAfterResetForNonZeroIndex() throws Exception {
//         // given
//         appendEvents(3);
//         // clears the buffer
//         resetAppender();
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> appender.get(1), "After reset, any index > 0 should throw IndexOutOfBoundsException");
//     }

//     @Test
//     void getReturnsCorrectElementsAfterWrap() {
//         // given
//         // buffer can hold 5 elements
//         setMaxSize(5);
//         // event-0 … event-5, oldest (event-0) overwritten
//         appendEvents(6);
//         // when / then
//         assertEquals("event-5", appender.get(0), "After overflow, get(0) should return the newest element (event-5)");
//         assertEquals("event-1", appender.get(4), "After overflow, get(4) should return the element that is now at logical index 4 (event-1)");
//         assertEquals("event-3", appender.get(2), "After overflow, get(2) should return the third newest element (event-3)");
//     }

//     @Test
//     void getFirstAndLastWhenBufferExactlyFull() {
//         // given
//         int maxSize = 512;
//         // explicit max size
//         setMaxSize(maxSize);
//         // fills buffer completely
//         appendEvents(maxSize);
//         // when / then
//         assertEquals("event-0", appender.get(0), "With a full buffer, get(0) should return the first inserted event");
//         assertEquals("event-511", appender.get(511), "With a full buffer, get(511) should return the last inserted event");
//     }

//     @Test
//     void getThrowsWhenIndexEqualsMaxSize() {
//         // given
//         int maxSize = 512;
//         setMaxSize(maxSize);
//         // buffer is full
//         appendEvents(maxSize);
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> appender.get(512), "Index equal to maxSize should be out of bounds and throw IndexOutOfBoundsException");
//     }

//     @Test
//     void getThrowsNullPointerExceptionWhenInternalBufferIsNull() throws Exception {
//         // given
//         // force internal buffer to null
//         nullifyInternalBuffer();
//         // when / then
//         assertThrows(NullPointerException.class, () -> appender.get(0), "If internal CyclicBuffer is null, get(0) should throw NullPointerException");
//     }

    @Override
    public void start() {
        // Initialise the buffer before the superclass marks the appender as started.
        if (!isStarted()) {
            cb = new CyclicBuffer<>(maxSize);
        }
        super.start();
    }

    @Override
    public void stop() {
        // The superclass handles the started flag; we keep the buffer so that
        // callers can still invoke get() after stop (the contract of the tests
        // expects a null result when not started).
        super.stop();
    }

//     @Override
//     protected void append(E eventObject) {
//         if (cb != null) {
//             cb.add(eventObject);
//         }
//     }
}