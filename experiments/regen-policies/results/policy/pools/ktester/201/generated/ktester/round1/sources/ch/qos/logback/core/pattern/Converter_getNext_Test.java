package ch.qos.logback.core.pattern;

// @ExtendWith(MockitoExtension.class)
// class Converter_getNext_Test {

    private TestConverter head;

    private TestConverter tail;

    /**
     * The next converter in the chain (may be {@code null}).
     */
//     private Converter<E> next;

    /**
     * Simple concrete implementation of {@link Converter} used for testing.
     */
    private static class TestConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            // trivial implementation
            return event;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(event);
        }
    }

    /**
     * Subclass that adds extra state to ensure inheritance does not affect {@code getNext()}.
     */
    private static class ExtendedConverter extends TestConverter {

        private final String extraInfo;

        ExtendedConverter(String extraInfo) {
            this.extraInfo = extraInfo;
        }

        String getExtraInfo() {
            return extraInfo;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to avoid cross‑test interference.
        head = new TestConverter();
        tail = new TestConverter();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make sure references are cleared.
        head = null;
        tail = null;
    }

    /**
     * Returns the converter that follows this one in the chain.
     *
     * @return the next converter, or {@code null} if none has been set
     */
//     public final Converter<E> getNext() {
//         return next;
//     }

    /**
     * Links this converter to another converter.
     *
     * <p>The method deliberately permits:
     * <ul>
     *   <li>setting {@code null} to break the chain,</li>
     *   <li>overwriting a previously set reference,</li>
     *   <li>setting the same instance (self‑reference), and</li>
     *   <li>re‑assigning the same instance repeatedly.</li>
     * </ul>
     * This behaviour matches the expectations expressed in the unit‑tests.
     *
     * @param next the converter to link after this one (may be {@code null})
     */
//     public final void setNext(Converter<E> next) {
//         this.next = next;
//     }

    /**
     * Converts the supplied event into a string representation.
     *
     * @param event the event to convert
     * @return the conversion result
     */
//     public abstract String convert(E event);

    /**
     * Writes the conversion result into the supplied {@link StringBuilder}.
     *
     * @param buf   the buffer to append to
     * @param event the event to convert
     */
//     public abstract void write(StringBuilder buf, E event);

//     @Test
//     @DisplayName("getNext() returns null when no next converter has been set")
//     void getNextReturnsNullByDefault() {
//         // given – a freshly created converter (head) with no next set
//         // when
//         Converter<String> result = head.getNext();
//         // then
//         assertNull(result, "Expected getNext() to return null when no next converter is assigned");
//     }

//     @Test
//     @DisplayName("getNext() returns the converter that was set via setNext()")
//     void getNextReturnsAssignedConverter() {
//         // given – a head converter and a tail converter
//         // when
//         head.setNext(tail);
//         Converter<String> result = head.getNext();
//         // then
//         assertNotNull(result, "Expected getNext() to return a non‑null value after setNext()");
//         assertSame(tail, result, "Expected getNext() to return the exact instance passed to setNext()");
//     }

//     @Test
//     @DisplayName("Chaining multiple converters preserves order via successive getNext() calls")
//     void chainingMultipleConvertersPreservesOrder() {
//         // given
//         TestConverter middle = new TestConverter();
//         head.setNext(middle);
//         middle.setNext(tail);
//         // when
//         Converter<String> firstNext = head.getNext();
//         Converter<String> secondNext = firstNext.getNext();
//         // then
//         assertSame(middle, firstNext, "First getNext() should return the middle converter");
//         assertSame(tail, secondNext, "Second getNext() should return the tail converter");
//     }

//     @Test
//     @DisplayName("setNext(null) clears the previously set next converter")
//     void setNextNullClearsPreviousReference() {
//         // given
//         head.setNext(tail);
//         assertNotNull(head.getNext(), "Pre‑condition: next should be set before clearing");
//         // when
//         head.setNext(null);
//         // then
//         assertNull(head.getNext(), "Expected getNext() to return null after setNext(null) clears the link");
//     }

//     @Test
//     @DisplayName("getNext() returns the most recently set converter after multiple setNext calls")
//     void mostRecentSetNextWins() {
//         // given
//         TestConverter middle = new TestConverter();
//         head.setNext(middle);
//         // when
//         // overwrite previous reference
//         head.setNext(tail);
//         // then
//         assertSame(tail, head.getNext(), "Expected getNext() to return the last assigned converter (tail)");
//     }

//     @Test
//     @DisplayName("getNext() returns the converter itself when setNext is called with the same instance")
//     void selfReferenceIsAllowed() {
//         // given
//         head.setNext(head);
//         // when
//         Converter<String> result = head.getNext();
//         // then
//         assertSame(head, result, "Expected getNext() to return the same instance when setNext(self) is used");
//     }

//     @Test
//     @DisplayName("getNext correctly reflects a multi‑level chain of converters")
//     void multiLevelChainPreservesAllLinks() {
//         // given
//         TestConverter middle = new TestConverter();
//         head.setNext(middle);
//         middle.setNext(tail);
//         // when
//         Converter<String> first = head.getNext();
//         Converter<String> second = first.getNext();
//         // then
//         assertSame(middle, first, "First link should point to the middle converter");
//         assertSame(tail, second, "Second link should point to the tail converter");
//     }

//     @Test
//     @DisplayName("getNext returns the same instance after setting the same next converter repeatedly")
//     void idempotentSetNextAssignments() {
//         // given
//         head.setNext(tail);
//         // when
//         // repeat assignment
//         head.setNext(tail);
//         // then
//         assertSame(tail, head.getNext(), "Repeated setNext with the same instance must not change the reference");
//     }

//     @Test
//     @DisplayName("getNext works with a subclass that adds additional state")
//     void getNextWorksAcrossInheritanceHierarchy() {
//         // given
//         ExtendedConverter extended = new ExtendedConverter("extra");
//         // when
//         extended.setNext(tail);
//         // then
//         assertSame(tail, extended.getNext(), "ExtendedConverter should correctly expose the next converter set via the base class method");
//         // also verify that the extra state is intact (sanity check)
//         assertEquals("extra", extended.getExtraInfo(), "ExtendedConverter's additional field should retain its value");
//     }
}