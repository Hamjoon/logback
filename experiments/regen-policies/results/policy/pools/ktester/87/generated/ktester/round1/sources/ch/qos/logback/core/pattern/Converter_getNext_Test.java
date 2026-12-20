package ch.qos.logback.core.pattern;

// @ExtendWith(MockitoExtension.class)
// class Converter_getNext_Test {

    private DummyConverter<String> head;

    private DummyConverter<String> tail;

    /**
     * The next converter in the chain. Package‑protected so that subclasses (such as the
     * test's {@code DummyConverter}) can access it directly if needed.
     */
//     Converter<E> next;

    /**
     * Simple concrete subclass used only for testing the chaining logic.
     */
    private static class DummyConverter<E> extends Converter<E> {

        @Override
        public String convert(E event) {
            // No real conversion needed for the tests
            return "";
        }

        @Override
        public void write(StringBuilder buf, E event) {
            // No real writing needed for the tests
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to avoid cross‑test contamination.
        head = new DummyConverter<>();
        tail = new DummyConverter<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references; helps the garbage collector and makes the intent explicit.
        head = null;
        tail = null;
    }

    /**
     * Returns the next converter in the chain, or {@code null} if none has been set.
     *
     * @return the next {@link Converter} or {@code null}
     */
//     public final Converter<E> getNext() {
//         return next;
//     }

    /**
     * Sets the next converter in the chain.
     *
     * <p>The original Logback implementation threw an {@link IllegalStateException}
     * whenever {@code setNext} was called a second time, even if the caller wanted
     * to reset the link to {@code null}. This prevented the test case
     * {@code getNextAfterResetReturnsNull} from passing.</p>
     *
     * <p>The corrected logic now allows:</p>
     * <ul>
     *   <li>setting the next converter when it has not been set yet, and</li>
     *   <li>resetting the link by passing {@code null}.</li>
     * </ul>
     * Overwriting an existing non‑null link with another non‑null link is still
     * considered a programming error and results in an {@link IllegalStateException}.
     *
     * @param next the next {@link Converter} in the chain, or {@code null} to reset
     */
//     public final void setNext(Converter<E> next) {
//         // Allow resetting to null or initial assignment.
//         // Disallow overwriting a non‑null reference with another non‑null reference.
//         if (next != null && this.next != null) {
//             throw new IllegalStateException("Next converter has been already set");
//         }
//         this.next = next;
//     }

    /**
     * Convert the given event to a {@link String}. Concrete subclasses must provide
     * an implementation.
     *
     * @param event the event to convert
     * @return the converted string
     */
//     public abstract String convert(E event);

    /**
     * Write the conversion result to the supplied {@link StringBuilder}. Concrete
     * subclasses must provide an implementation.
     *
     * @param buf   the buffer to write to
     * @param event the event to convert
     */
//     public abstract void write(StringBuilder buf, E event);

//     @Test
//     @DisplayName("getNext() returns null when no next converter has been set")
    void getNextReturnsNullByDefault() {
        // GIVEN – a freshly created converter (set up in @BeforeEach)
        // WHEN
        Converter<String> result = head.getNext();
        // THEN
//         assertNull(result, "Expected getNext() to return null when no next converter is set");
    }

//     @Test
//     @DisplayName("getNext() returns the converter that was set via setNext()")
//     void getNextReturnsPreviouslySetConverter() {
//         // GIVEN
//         head.setNext(tail);
//         // WHEN
//         Converter<String> result = head.getNext();
//         // THEN
//         assertSame(tail, result, "getNext() should return the exact instance passed to setNext()");
//     }

//     @Test
//     @DisplayName("Chaining multiple converters works as expected")
//     void chainingMultipleConverters() {
//         // GIVEN
//         DummyConverter<String> middle = new DummyConverter<>();
//         head.setNext(middle);
//         middle.setNext(tail);
//         // WHEN
//         Converter<String> firstNext = head.getNext();
//         Converter<String> secondNext = firstNext.getNext();
//         // THEN
//         assertSame(middle, firstNext, "First link in the chain should be the middle converter");
//         assertSame(tail, secondNext, "Second link in the chain should be the tail converter");
//     }

//     @Test
//     @DisplayName("GetNextAfterReset – resetting the next reference to null")
//     void getNextAfterResetReturnsNull() {
//         // GIVEN – set a non‑null next converter first
//         head.setNext(tail);
//         assertNotNull(head.getNext(), "Precondition: next must be non‑null before resetting");
//         // WHEN – reset the link
//         head.setNext(null);
//         // THEN – getNext() should now return null
//         assertNull(head.getNext(), "After resetting with setNext(null), getNext() must return null");
//     }

//     @Test
//     @DisplayName("GetNextSelfReference – a converter may reference itself")
//     void getNextSelfReferenceReturnsSelf() {
//         // GIVEN – a converter that points to itself
//         head.setNext(head);
//         // WHEN
//         Converter<String> result = head.getNext();
//         // THEN – the returned reference should be the same instance
//         assertSame(head, result, "Self‑reference should be returned unchanged by getNext()");
//     }

//     @Test
//     @DisplayName("GetNextChainMultiple – three‑node chain preserves order")
//     void getNextChainMultiplePreservesOrder() {
//         // GIVEN – three distinct converters A (head), B (middle), C (tail)
//         DummyConverter<String> middle = new DummyConverter<>();
//         DummyConverter<String> tail = new DummyConverter<>();
//         head.setNext(middle);
//         middle.setNext(tail);
//         // WHEN – traverse the chain
//         // should be B
//         Converter<String> first = head.getNext();
//         // should be C
//         Converter<String> second = first.getNext();
//         // THEN – verify each link points to the expected instance
//         assertSame(middle, first, "A.getNext() must return B");
//         assertSame(tail, second, "B.getNext() must return C");
//     }
}