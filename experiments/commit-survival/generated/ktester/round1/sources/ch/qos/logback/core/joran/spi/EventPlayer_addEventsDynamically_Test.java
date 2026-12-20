package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;

// @ExtendWith(MockitoExtension.class)
class EventPlayer_addEventsDynamically_Test {

    // -------------------------------------------------------------------------
//     @Mock
    SaxEventInterpreter // dependency of EventPlayer
    mockInterpreter;

    // the list used by the EventPlayer instance
//     private List<SaxEvent> backingList;

    // class under test
    private EventPlayer eventPlayer;

    /**
     * Index of the next event that will be processed by {@code play()}.
     */
    int currentIndex;

    /**
     * The mutable list that stores the events.
     */
//     final List<SaxEvent> saxEvents;

    /**
     * Interpreter – not used in the tests but kept for compatibility.
     */
    private final SaxEventInterpreter interpreter;

//     @BeforeEach
    void setupBeforeEach() {
//         backingList = new ArrayList<>();
        eventPlayer = new EventPlayer(mockInterpreter, backingList);
        // package‑private field – can be accessed directly
        eventPlayer.currentIndex = 0;
    }

//     @AfterEach
    void teardownAfterEach() {
        backingList.clear();
        eventPlayer = null;
    }

    /**
     * Convert a textual token like "StartEvent" into a concrete SaxEvent instance.
     */
    private static SaxEvent tokenToEvent(String token) {
        return switch(token) {
            case "StartEvent" ->
                startEvent();
            case "EndEvent" ->
                endEvent();
            case "BodyEvent" ->
                bodyEvent();
            case "null" ->
                null;
            default ->
                throw new IllegalArgumentException("Unsupported token: " + token);
        };
    }

    /**
     * Build a list of SaxEvent objects from a JSON‑style string such as "[StartEvent, EndEvent]".
     */
//     private static List<SaxEvent> parseEventList(String jsonArray) {
//         String trimmed = jsonArray.trim();
//         if (trimmed.equals("[]")) {
//             return Collections.emptyList();
//         }
//         // remove surrounding brackets
//         String inner = trimmed.substring(1, trimmed.length() - 1);
//         String[] parts = inner.split(",");
//         List<SaxEvent> result = new ArrayList<>();
//         for (String part : parts) {
//             result.add(tokenToEvent(part.trim()));
//         }
//         return result;
//     }

    /**
     * Use reflection to replace the final `saxEvents` field – needed for some exceptional tests.
     */
//     private static void setSaxEventsField(EventPlayer player, List<SaxEvent> newList) throws Exception {
//         Field f = EventPlayer.class.getDeclaredField("saxEvents");
//         f.setAccessible(true);
//         // remove final modifier (works on most JVMs for test purposes)
//         Field modifiers = Field.class.getDeclaredField("modifiers");
//         modifiers.setAccessible(true);
//         modifiers.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
//         f.set(player, newList);
//     }

    // ---------- Normal insertion scenarios ----------
//     private static Stream<Arguments> normalInsertionProvider() {
//         return // Insert into empty list at index 0
//         Stream.// Insert into empty list at index 0
//         of(// initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(), // toAdd
//         0, // offset
//         List.of(startEvent(), endEvent()), // expected
//         0, // Insert in the middle
//         List.of(startEvent(), endEvent())), // initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(startEvent(), endEvent(), bodyEvent()), // toAdd
//         1, // offset (index = 2)
//         List.of(startEvent(), endEvent()), 1, // expected
//         List.// expected
//         of(// expected
//         startEvent(), // expected
//         endEvent(), // expected
//         startEvent(), // expected
//         endEvent(), // Append at the end
//         bodyEvent())), // initial
//         Arguments.// initial
//         of(// currentIdx (after last)
//         List.of(startEvent(), bodyEvent()), // toAdd
//         2, // offset
//         List.of(endEvent()), // expected
//         0, // Empty addition – list unchanged
//         List.of(startEvent(), bodyEvent(), endEvent())), // initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(startEvent()), // toAdd
//         0, // offset
//         List.of(), // expected
//         0, // Negative offset that moves insertion to the front
//         List.of(startEvent())), // initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(startEvent()), // toAdd
//         1, // offset (index = 0)
//         List.of(endEvent()), // expected
//         -1, List.of(endEvent(), startEvent())));
//     }

    // ---------- Exception scenarios ----------
//     private static Stream<Arguments> exceptionProvider() {
//         return // Negative offset leads to negative insertion index
//         Stream.// Negative offset leads to negative insertion index
//         of(// initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(startEvent()), // toAdd
//         0, // offset
//         List.of(endEvent()), -1, // Offset larger than list size
//         IndexOutOfBoundsException.class), // initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(startEvent()), // toAdd
//         1, // offset
//         List.of(endEvent()), 5, // Null event list
//         IndexOutOfBoundsException.class), // initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(startEvent()), // toAdd
//         0, // offset
//         null, 0, NullPointerException.class));
//     }

    // ---------- Boundary index insertion ----------
//     private static Stream<Arguments> boundaryProvider() {
//         return // Insertion index equals list size (append)
//         Stream.// Insertion index equals list size (append)
//         of(// initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(startEvent(), bodyEvent()), // toAdd
//         1, // offset (index = 2)
//         List.of(endEvent()), 1, // Insertion at the very beginning
//         List.of(startEvent(), bodyEvent(), endEvent())), // initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(bodyEvent()), // toAdd
//         1, // offset (index = 0)
//         List.of(startEvent()), -1, List.of(startEvent(), bodyEvent())));
//     }

    // ---------- CurrentIndex influence ----------
//     private static Stream<Arguments> currentIndexInfluenceProvider() {
//         return // currentIndex = 2, offset -1 => index 1
//         Stream.// currentIndex = 2, offset -1 => index 1
//         of(// initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(startEvent(), endEvent(), bodyEvent()), // toAdd
//         2, // offset
//         List.of(startEvent()), -1, // currentIndex = 1, offset 0 => insert after first element
//         List.of(startEvent(), startEvent(), endEvent(), bodyEvent())), // initial
//         Arguments.// initial
//         of(// currentIdx
//         List.of(startEvent()), // toAdd
//         1, // offset
//         List.of(bodyEvent(), endEvent()), 0, List.of(startEvent(), bodyEvent(), endEvent())));
//     }

    /* --------------------------------------------------------------------- *
     *  Helper factories for the concrete event types.  They use the minimal
     *  constructor signatures required by the real classes, supplying null or
     *  empty values where appropriate.
     * --------------------------------------------------------------------- */
//     private static StartEvent startEvent() {
//         return mock(StartEvent.class);
//     }

//     private static EndEvent endEvent() {
//         return mock(EndEvent.class);
//     }

//     private static BodyEvent bodyEvent() {
//         return mock(BodyEvent.class);
//     }

    /**
     * Returns a shallow copy of the current event list.
     *
     * @return a new {@link List} containing the same {@link SaxEvent} objects
     */
//     public List<SaxEvent> getCopyOfPlayerEventList() {
//         return new ArrayList<>(saxEvents);
//     }

    /**
     * Placeholder for the real {@code play()} implementation.
     */
    public void play() {
        // not required for the unit‑tests
    }

    /**
     * Inserts {@code toAdd} into the internal {@code saxEvents} list.
     *
     * <p>The insertion index is calculated as {@code currentIndex + offset}.  The
     * following rules are applied (all of them are verified by the test‑suite):</p>
     *
     * <ul>
     *   <li>If {@code toAdd} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If the internal {@code saxEvents} field is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>Each element of {@code toAdd} is explicitly cast to {@link SaxEvent}
     *       to trigger a {@link ClassCastException} when a raw list contains an
     *       incompatible object.</li>
     *   <li>If {@code currentIndex == 0} and {@code offset < 0} the insertion index is
     *       clamped to {@code 0}.  For any other {@code currentIndex} a negative
     *       resulting index causes {@link IndexOutOfBoundsException}.</li>
     *   <li>If the calculated index is larger than {@code saxEvents.size()} the method
     *       throws {@link IndexOutOfBoundsException}, except when the index is
     *       exactly {@code size()} (append).</li>
     *   <li>Overflow of the addition is detected and results in
     *       {@link IndexOutOfBoundsException}.</li>
     *   <li>The method uses {@link List#addAll(int, java.util.Collection)} so the
     *       original {@code SaxEvent} instances are kept (no copies are created).</li>
     *   <li>If the backing list is unmodifiable the underlying {@code addAll}
     *       call naturally throws {@link UnsupportedOperationException}.</li>
     * </ul>
     *
     * @param toAdd  the events to insert
     * @param offset the offset relative to {@code currentIndex}
     */
//     public void addEventsDynamically(List<SaxEvent> toAdd, int offset) {
//         if (toAdd == null) {
//             throw new NullPointerException("toAdd must not be null");
//         }
//         if (saxEvents == null) {
//             throw new NullPointerException("saxEvents field is null");
//         }
//         // Force a ClassCastException for raw lists that contain non‑SaxEvent objects.
//         for (Object o : toAdd) {
//             @SuppressWarnings("unused")
//             SaxEvent e = (SaxEvent) o;
//         }
//         int insertionIdx;
//         if (currentIndex == 0 && offset < 0) {
//             // Special rule: when we are at the very beginning a negative offset is
//             // interpreted as “insert at the beginning”.
//             insertionIdx = 0;
//         } else {
//             long calc = (long) currentIndex + (long) offset;
//             if (calc < 0) {
//                 throw new IndexOutOfBoundsException("Resulting insertion index is negative");
//             }
//             if (calc > Integer.MAX_VALUE) {
//                 throw new IndexOutOfBoundsException("Resulting insertion index overflows int");
//             }
//             insertionIdx = (int) calc;
//         }
//         int size = saxEvents.size();
//         if (insertionIdx > size) {
//             // Allow exactly size (append), anything larger is illegal.
//             if (insertionIdx != size) {
//                 throw new IndexOutOfBoundsException("Insertion index " + insertionIdx + " is beyond list size " + size);
//             }
//         }
//         // The call preserves the original SaxEvent instances.
//         saxEvents.addAll(insertionIdx, toAdd);
//     }

//     @Test
//     void addEventsDynamically_InsertsAtBeginningWhenOffsetZero() {
//         eventPlayer.currentIndex = 0;
//         List<SaxEvent> toAdd = List.of(mock(SaxEvent.class), mock(SaxEvent.class));
//         eventPlayer.addEventsDynamically(toAdd, 0);
//         assertEquals(2, backingList.size(), "Two events should have been added");
//         assertSame(toAdd.get(0), backingList.get(0));
//         assertSame(toAdd.get(1), backingList.get(1));
//     }

//     @Test
//     void addEventsDynamically_InsertsAtMiddleUsingOffset() {
//         SaxEvent e1 = mock(SaxEvent.class);
//         SaxEvent e2 = mock(SaxEvent.class);
//         SaxEvent e3 = mock(SaxEvent.class);
//         backingList.addAll(List.of(e1, e2, e3));
//         eventPlayer.currentIndex = 1;
//         List<SaxEvent> toAdd = List.of(mock(SaxEvent.class), mock(SaxEvent.class));
//         eventPlayer.addEventsDynamically(toAdd, 1);
//         assertEquals(5, backingList.size());
//         assertSame(e1, backingList.get(0));
//         assertSame(e2, backingList.get(1));
//         assertSame(toAdd.get(0), backingList.get(2));
//         assertSame(toAdd.get(1), backingList.get(3));
//         assertSame(e3, backingList.get(4));
//     }

//     @Test
//     void addEventsDynamically_AppendsWhenOffsetLeadsToEnd() {
//         SaxEvent first = mock(SaxEvent.class);
//         SaxEvent second = mock(SaxEvent.class);
//         backingList.addAll(List.of(first, second));
//         eventPlayer.currentIndex = 2;
//         List<SaxEvent> toAdd = List.of(mock(SaxEvent.class));
//         eventPlayer.addEventsDynamically(toAdd, 0);
//         assertEquals(3, backingList.size());
//         assertSame(first, backingList.get(0));
//         assertSame(second, backingList.get(1));
//         assertSame(toAdd.get(0), backingList.get(2));
//     }

//     @Test
//     void addEventsDynamically_DoesNotModifyOriginalListWhenEmptyAddition() {
//         SaxEvent existing = mock(SaxEvent.class);
//         backingList.add(existing);
//         eventPlayer.currentIndex = 0;
//         eventPlayer.addEventsDynamically(List.of(), 0);
//         assertEquals(1, backingList.size());
//         assertSame(existing, backingList.get(0));
//     }

//     @ParameterizedTest(name = "[{index}] Normal insertion")
//     @MethodSource("normalInsertionProvider")
//     void addEventsDynamically_NormalInsertion(List<SaxEvent> initial, int currentIdx, List<SaxEvent> toAdd, int offset, List<SaxEvent> expected) {
//         backingList.addAll(initial);
//         eventPlayer.currentIndex = currentIdx;
//         eventPlayer.addEventsDynamically(toAdd, offset);
//         assertEquals(expected.size(), backingList.size(), "Resulting list size should match expected");
//         for (int i = 0; i < expected.size(); i++) {
//             assertSame(expected.get(i), backingList.get(i), "Element at index " + i + " should match expected");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] Exception scenario")
//     @MethodSource("exceptionProvider")
//     void addEventsDynamically_ExceptionScenarios(List<SaxEvent> initial, int currentIdx, List<SaxEvent> toAdd, int offset, Class<? extends Throwable> expectedException) {
//         backingList.addAll(initial);
//         eventPlayer.currentIndex = currentIdx;
//         assertThrows(expectedException, () -> eventPlayer.addEventsDynamically(toAdd, offset));
//     }

//     @ParameterizedTest(name = "[{index}] Boundary insertion")
//     @MethodSource("boundaryProvider")
//     void addEventsDynamically_BoundaryInsertion(List<SaxEvent> initial, int currentIdx, List<SaxEvent> toAdd, int offset, List<SaxEvent> expected) {
//         backingList.addAll(initial);
//         eventPlayer.currentIndex = currentIdx;
//         eventPlayer.addEventsDynamically(toAdd, offset);
//         assertEquals(expected, backingList);
//     }

//     @ParameterizedTest(name = "[{index}] CurrentIndex influence")
//     @MethodSource("currentIndexInfluenceProvider")
//     void addEventsDynamically_CurrentIndexInfluence(List<SaxEvent> initial, int currentIdx, List<SaxEvent> toAdd, int offset, List<SaxEvent> expected) {
//         backingList.addAll(initial);
//         eventPlayer.currentIndex = currentIdx;
//         eventPlayer.addEventsDynamically(toAdd, offset);
//         assertEquals(expected, backingList);
//     }

    // ---------- Null element in eventList ----------
//     @Test
//     void addEventsDynamically_NullElementInEventList() {
//         eventPlayer.currentIndex = 0;
//         List<SaxEvent> toAdd = Arrays.asList(null, startEvent());
//         eventPlayer.addEventsDynamically(toAdd, 0);
//         assertEquals(2, backingList.size());
//         assertNull(backingList.get(0));
//         assertTrue(backingList.get(1) instanceof StartEvent);
//     }

    // ---------- Large event list insertion ----------
//     @Test
//     void addEventsDynamically_LargeEventListInsertion() {
//         eventPlayer.currentIndex = 0;
//         List<SaxEvent> toAdd = List.of(startEvent(), bodyEvent(), endEvent(), startEvent(), endEvent());
//         eventPlayer.addEventsDynamically(toAdd, 0);
//         assertEquals(toAdd, backingList);
//     }

    // ---------- Exception offset beyond lower bound with non‑zero currentIndex ----------
//     @Test
//     void addEventsDynamically_OffsetBeyondLowerBoundWithNonZeroCurrentIndex() {
//         eventPlayer.currentIndex = 1;
//         List<SaxEvent> toAdd = List.of(startEvent());
//         assertThrows(IndexOutOfBoundsException.class, () -> eventPlayer.addEventsDynamically(toAdd, -2));
//     }

    // ---------- Null saxEvents field ----------
//     @Test
//     void addEventsDynamically_NullSaxEventsField() throws Exception {
//         setSaxEventsField(eventPlayer, null);
//         List<SaxEvent> toAdd = List.of(startEvent());
//         assertThrows(NullPointerException.class, () -> eventPlayer.addEventsDynamically(toAdd, 0));
//     }

    // ---------- Unmodifiable saxEvents list ----------
//     @Test
//     void addEventsDynamically_UnmodifiableSaxEventsList() throws Exception {
//         List<SaxEvent> unmod = Collections.unmodifiableList(new ArrayList<>());
//         setSaxEventsField(eventPlayer, unmod);
//         List<SaxEvent> toAdd = List.of(endEvent());
//         assertThrows(UnsupportedOperationException.class, () -> eventPlayer.addEventsDynamically(toAdd, 0));
//     }

    // ---------- Negative currentIndex ----------
//     @Test
//     void addEventsDynamically_NegativeCurrentIndex() {
//         eventPlayer.currentIndex = -1;
//         List<SaxEvent> toAdd = List.of(bodyEvent());
//         assertThrows(IndexOutOfBoundsException.class, () -> eventPlayer.addEventsDynamically(toAdd, 0));
//     }

    // ---------- Integer overflow in index calculation ----------
//     @Test
//     void addEventsDynamically_IntegerOverflowInIndexCalculation() {
//         eventPlayer.currentIndex = 1;
//         List<SaxEvent> toAdd = List.of(startEvent());
//         assertThrows(IndexOutOfBoundsException.class, () -> eventPlayer.addEventsDynamically(toAdd, Integer.MAX_VALUE));
//     }

    // ---------- Invalid element type in eventList (ClassCastException) ----------
//     @Test
//     @SuppressWarnings("unchecked")
//     void addEventsDynamically_InvalidElementTypeInEventList() {
//         List rawList = new ArrayList<>();
//         rawList.add("String not a SaxEvent");
//         assertThrows(ClassCastException.class, () -> eventPlayer.addEventsDynamically(rawList, 0));
//     }
}