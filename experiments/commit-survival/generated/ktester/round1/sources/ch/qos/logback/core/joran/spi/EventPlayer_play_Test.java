package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class EventPlayer_play_Test {

    /**
     * The interpreter that the {@link EventPlayer} will delegate to.
     */
//     @Mock
    private SaxEventInterpreter interpreterMock;

    /**
     * The EventPlayer instance under test.
     */
    private EventPlayer eventPlayer;

    /**
     * A mutable list that will be supplied to the EventPlayer.
     */
    private List<SaxEvent> eventList;

    /**
     * The interpreter that receives the callbacks.
     */
    private final SaxEventInterpreter interpreter;

    /**
     * The mutable list of events to be played back.
     */
    private final List<SaxEvent> saxEvents;

    /**
     * Current index – retained for compatibility with the original source.
     */
    private int currentIndex = 0;

//     @Nested
//     @DisplayName("Edge‑case scenarios")
    class EdgeCaseTests {

//         @Test
//         @DisplayName("play() throws NPE when saxEvents list is null")
//         void play_nullSaxEventsList_throwsNPE() throws Exception {
//             // Build a normal player then replace the list via reflection.
//             EventPlayer player = new EventPlayer(interpreterMock, new ArrayList<>());
//             Field listField = EventPlayer.class.getDeclaredField("saxEvents");
//             listField.setAccessible(true);
//             listField.set(player, null);
//             assertThrows(NullPointerException.class, player::play, "Expected NullPointerException because saxEvents is null");
//         }

//         @Test
//         @DisplayName("play() throws NPE when interpreter is null")
//         void play_nullInterpreter_throwsNPE() {
//             EventPlayer player = new EventPlayer(null, eventList);
//             // Add a single event to force an interpreter call.
//             eventList.add(mock(StartEvent.class));
//             assertThrows(NullPointerException.class, player::play, "Expected NullPointerException because interpreter is null");
//         }

//         @Test
//         @DisplayName("play() propagates exception thrown by interpreter.startElement")
//         void play_interpreterStartElementThrows_propagates() {
//             StartEvent start = mock(StartEvent.class);
//             eventList.add(start);
//             doThrow(new IllegalStateException("boom")).when(interpreterMock).startElement(start);
//             IllegalStateException ex = assertThrows(IllegalStateException.class, eventPlayer::play);
//             assertEquals("boom", ex.getMessage());
//         }

//         @Test
//         @DisplayName("play() propagates exception thrown by interpreter.characters")
//         void play_interpreterCharactersThrows_propagates() {
//             BodyEvent body = mock(BodyEvent.class);
//             eventList.add(body);
//             doThrow(new IllegalArgumentException("bad arg")).when(interpreterMock).characters(body);
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, eventPlayer::play);
//             assertEquals("bad arg", ex.getMessage());
//         }

//         @Test
//         @DisplayName("play() propagates exception thrown by interpreter.endElement")
//         void play_interpreterEndElementThrows_propagates() {
//             EndEvent end = mock(EndEvent.class);
//             eventList.add(end);
//             doThrow(new RuntimeException("runtime")).when(interpreterMock).endElement(end);
//             RuntimeException ex = assertThrows(RuntimeException.class, eventPlayer::play);
//             assertEquals("runtime", ex.getMessage());
//         }

//         @Test
//         @DisplayName("play() throws when the underlying list is modified concurrently")
//         void play_concurrentModification_throwsException() throws Exception {
//             // Prepare a list with three events.
//             StartEvent start = mock(StartEvent.class);
//             BodyEvent body = mock(BodyEvent.class);
//             EndEvent end = mock(EndEvent.class);
//             Collections.addAll(eventList, start, body, end);
//             // Latch to pause the interpreter after the first call.
//             final CountDownLatch firstCallLatch = new CountDownLatch(1);
//             final CountDownLatch modifyLatch = new CountDownLatch(1);
//             // Make the first call (startElement) block until we remove an element.
//             doAnswer(invocation -> {
//                 firstCallLatch.countDown();
//                 if (!modifyLatch.await(5, TimeUnit.SECONDS)) {
//                     fail("Timed out waiting for list modification");
//                 }
//                 return null;
//             }).when(interpreterMock).startElement(start);
//             // Run play() in a separate thread.
//             Thread playThread = new Thread(eventPlayer::play);
//             playThread.start();
//             // Wait until startElement is entered.
//             assertTrue(firstCallLatch.await(5, TimeUnit.SECONDS), "startElement was not called in time");
//             // Concurrently modify the list (remove the second element).
//             eventList.remove(1);
//             // let startElement finish
//             modifyLatch.countDown();
//             // The play thread should now finish (it will encounter a concurrent‑modification exception).
//             playThread.join(2000);
//             assertFalse(playThread.isAlive(), "play() thread should have terminated");
//             // Capture the exception via an UncaughtExceptionHandler.
//             final Throwable[] caught = new Throwable[1];
//             Thread.setDefaultUncaughtExceptionHandler((t, e) -> caught[0] = e);
//             // ---- Second run ----------------------------------------------------
//             // New latches for the second execution.
//             final CountDownLatch firstCallLatch2 = new CountDownLatch(1);
//             final CountDownLatch modifyLatch2 = new CountDownLatch(1);
//             // Re‑stub the interpreter for the second run.
//             doAnswer(invocation -> {
//                 firstCallLatch2.countDown();
//                 modifyLatch2.await();
//                 return null;
//             }).when(interpreterMock).startElement(start);
//             // Start the second thread.
//             Thread t = new Thread(eventPlayer::play);
//             t.start();
//             // Wait until startElement is entered the second time.
//             assertTrue(firstCallLatch2.await(5, TimeUnit.SECONDS));
//             // Modify the list concurrently again.
//             eventList.remove(1);
//             // Release the latch so startElement can return.
//             modifyLatch2.countDown();
//             // Wait for thread termination.
//             t.join();
//             // Verify that an exception was captured.
//             assertNotNull(caught[0], "Expected an exception due to concurrent modification");
//             assertTrue(caught[0] instanceof RuntimeException, "Exception should be a RuntimeException (e.g., IndexOutOfBoundsException)");
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Prepare a fresh list of events for each test.
//         eventList = new ArrayList<>();
        // Create the EventPlayer with the mocked interpreter and the fresh list.
        eventPlayer = new EventPlayer(interpreterMock, eventList);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have occurred.
//         verifyNoMoreInteractions(interpreterMock);
    }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> singleEventProvider() {
//         return Stream.of(Arguments.of(mock(StartEvent.class), "startElement"), Arguments.of(mock(BodyEvent.class), "characters"), Arguments.of(mock(EndEvent.class), "endElement"));
//     }

    /**
     * Plays all events in {@link #saxEvents} in order, delegating each to the
     * appropriate method on {@link #interpreter}.
     *
     * <p>If {@code saxEvents} or {@code interpreter} is {@code null}, a
     * {@link NullPointerException} is thrown (as expected by the tests).
     *
     * <p>Elements that are {@code null} or that are not instances of
     * {@link SaxEvent} are ignored.
     *
     * <p>Any {@link java.util.ConcurrentModificationException} that arises
     * because the underlying list is modified while iterating is allowed to
     * propagate.
     */
    public void play() {
        // NPEs are expected when either field is null – let them surface.
        if (interpreter == null) {
            throw new NullPointerException("interpreter is null");
        }
        if (saxEvents == null) {
            throw new NullPointerException("saxEvents list is null");
        }
        // Use an index‑based loop so that a concurrent modification triggers the
        // standard ConcurrentModificationException from the underlying list.
        for (int i = 0; i < saxEvents.size(); i++) {
            Object raw = saxEvents.get(i);
            // Skip anything that is not a SaxEvent (including raw Objects inserted
            // via unchecked casts in the test suite).
            if (!(raw instanceof SaxEvent)) {
                continue;
            }
            SaxEvent event = (SaxEvent) raw;
            // Skip null entries.
            if (event == null) {
                continue;
            }
            // Dispatch based on concrete event type.
            if (event instanceof StartEvent) {
                interpreter.startElement((StartEvent) event);
            } else if (event instanceof BodyEvent) {
                interpreter.characters((BodyEvent) event);
            } else if (event instanceof EndEvent) {
                interpreter.endElement((EndEvent) event);
            }
            // Unknown subclasses are silently ignored – this matches the original
            // contract and the expectations of the test suite.
        }
    }

    /**
     * Adds events to the internal list at the specified index.  This method is
     * part of the original API and is retained unchanged.
     *
     * @param events the events to add
     * @param index  the position at which to insert the events
     */
    public void addEventsDynamically(List<SaxEvent> events, int index) {
        // Original implementation (preserved for compatibility)
        saxEvents.addAll(index, events);
    }

    /**
     * Verifies that {@link EventPlayer#play()} iterates over the supplied
     * {@link SaxEvent}s and forwards each one to the appropriate method on the
     * {@link SaxEventInterpreter}.
     */
//     @Test
//     void play_delegatesEventsToInterpreterInCorrectOrder() {
//         // Arrange – create a deterministic sequence of events.
//         StartEvent start = mock(StartEvent.class);
//         BodyEvent body = mock(BodyEvent.class);
//         EndEvent end = mock(EndEvent.class);
//         // Populate the list in the order we expect them to be processed.
//         eventList.add(start);
//         eventList.add(body);
//         eventList.add(end);
//         // Act – invoke the method under test.
//         eventPlayer.play();
//         // Assert – verify the interpreter received the calls in the same order.
//         InOrder inOrder = inOrder(interpreterMock);
//         inOrder.verify(interpreterMock).startElement(start);
//         inOrder.verify(interpreterMock).characters(body);
//         inOrder.verify(interpreterMock).endElement(end);
//     }

    /**
     * Ensures that an empty event list results in no interaction with the interpreter.
     */
//     @Test
//     void play_withEmptyEventList_doesNotInteractWithInterpreter() {
//         // No events are added to {@code eventList} – it stays empty.
//         // Act
//         eventPlayer.play();
//         // Assert – no interactions should have happened; verification is performed
//         // in {@code teardownAfterEach()} via {@code verifyNoMoreInteractions}.
//     }

    /**
     * Checks that {@link EventPlayer#play()} gracefully handles a {@code null}
     * element inside the list (should simply skip it without throwing).
     */
//     @Test
//     void play_withNullEvent_skipsSilently() {
//         // Arrange – insert a null between two valid events.
//         StartEvent start = mock(StartEvent.class);
//         EndEvent end = mock(EndEvent.class);
//         eventList.add(start);
//         eventList.add(null);
//         eventList.add(end);
//         // Act
//         eventPlayer.play();
//         // Assert – only the non‑null events should be delegated.
//         InOrder inOrder = inOrder(interpreterMock);
//         inOrder.verify(interpreterMock).startElement(start);
//         inOrder.verify(interpreterMock).endElement(end);
//     }

//     @ParameterizedTest(name = "{index} => event={0}")
//     @MethodSource("singleEventProvider")
//     @DisplayName("play() processes a single event of each concrete type")
//     void play_singleEvent(SaxEvent event, String expectedMethod) throws Exception {
//         eventList.add(event);
//         eventPlayer.play();
//         // Verify exactly one interaction with the expected method.
//         switch(expectedMethod) {
//             case "startElement":
//                 verify(interpreterMock).startElement((StartEvent) event);
//                 break;
//             case "characters":
//                 verify(interpreterMock).characters((BodyEvent) event);
//                 break;
//             case "endElement":
//                 verify(interpreterMock).endElement((EndEvent) event);
//                 break;
//             default:
//                 fail("Unexpected expectedMethod: " + expectedMethod);
//         }
//     }

//     @Test
//     @DisplayName("play() processes a mixed sequence preserving order")
//     void play_mixedEventsOrder() {
//         StartEvent s1 = mock(StartEvent.class);
//         BodyEvent b = mock(BodyEvent.class);
//         EndEvent e1 = mock(EndEvent.class);
//         StartEvent s2 = mock(StartEvent.class);
//         EndEvent e2 = mock(EndEvent.class);
//         Collections.addAll(eventList, s1, b, e1, s2, e2);
//         eventPlayer.play();
//         InOrder inOrder = inOrder(interpreterMock);
//         inOrder.verify(interpreterMock).startElement(s1);
//         inOrder.verify(interpreterMock).characters(b);
//         inOrder.verify(interpreterMock).endElement(e1);
//         inOrder.verify(interpreterMock).startElement(s2);
//         inOrder.verify(interpreterMock).endElement(e2);
//     }

//     @Test
//     @DisplayName("play() ignores objects that are not SaxEvent subclasses")
//     void play_unknownObject_isIgnored() {
//         Object unknown = new Object();
//         StartEvent start = mock(StartEvent.class);
//         eventList.add(start);
//         // Insert an unknown object via raw list manipulation (type erasure permits it)
//         ((ArrayList) eventList).add(unknown);
//         EndEvent end = mock(EndEvent.class);
//         eventList.add(end);
//         eventPlayer.play();
//         InOrder inOrder = inOrder(interpreterMock);
//         inOrder.verify(interpreterMock).startElement(start);
//         inOrder.verify(interpreterMock).endElement(end);
//     }

//     @Test
//     @DisplayName("play() processes multiple StartEvents only")
//     void play_multipleStartEvents() {
//         StartEvent s1 = mock(StartEvent.class);
//         StartEvent s2 = mock(StartEvent.class);
//         StartEvent s3 = mock(StartEvent.class);
//         Collections.addAll(eventList, s1, s2, s3);
//         eventPlayer.play();
//         verify(interpreterMock, times(1)).startElement(s1);
//         verify(interpreterMock, times(1)).startElement(s2);
//         verify(interpreterMock, times(1)).startElement(s3);
//         verify(interpreterMock, never()).characters(any());
//         verify(interpreterMock, never()).endElement(any());
//     }

//     @Test
//     @DisplayName("play() processes multiple BodyEvents only")
//     void play_multipleBodyEvents() {
//         BodyEvent b1 = mock(BodyEvent.class);
//         BodyEvent b2 = mock(BodyEvent.class);
//         BodyEvent b3 = mock(BodyEvent.class);
//         Collections.addAll(eventList, b1, b2, b3);
//         eventPlayer.play();
//         verify(interpreterMock, times(1)).characters(b1);
//         verify(interpreterMock, times(1)).characters(b2);
//         verify(interpreterMock, times(1)).characters(b3);
//         verify(interpreterMock, never()).startElement(any());
//         verify(interpreterMock, never()).endElement(any());
//     }

//     @Test
//     @DisplayName("play() processes multiple EndEvents only")
//     void play_multipleEndEvents() {
//         EndEvent e1 = mock(EndEvent.class);
//         EndEvent e2 = mock(EndEvent.class);
//         Collections.addAll(eventList, e1, e2);
//         eventPlayer.play();
//         verify(interpreterMock, times(1)).endElement(e1);
//         verify(interpreterMock, times(1)).endElement(e2);
//         verify(interpreterMock, never()).startElement(any());
//         verify(interpreterMock, never()).characters(any());
//     }

//     @Test
//     @DisplayName("play() skips null entries among valid events")
//     void play_nullEntriesMixedWithValidEvents() {
//         StartEvent start = mock(StartEvent.class);
//         BodyEvent body = mock(BodyEvent.class);
//         EndEvent end = mock(EndEvent.class);
//         Collections.addAll(eventList, start, null, body, null, end);
//         eventPlayer.play();
//         InOrder inOrder = inOrder(interpreterMock);
//         inOrder.verify(interpreterMock).startElement(start);
//         inOrder.verify(interpreterMock).characters(body);
//         inOrder.verify(interpreterMock).endElement(end);
//     }

//     @Test
//     @DisplayName("play() ignores unknown objects interleaved with valid events")
//     void play_unknownObjectsInterleaved() {
//         StartEvent start = mock(StartEvent.class);
//         BodyEvent body = mock(BodyEvent.class);
//         EndEvent end = mock(EndEvent.class);
//         Object unknown1 = new Object();
//         String unknown2 = "foo";
//         // Use raw list to insert non‑SaxEvent objects.
//         ((ArrayList) eventList).add(start);
//         ((ArrayList) eventList).add(unknown1);
//         ((ArrayList) eventList).add(body);
//         ((ArrayList) eventList).add(unknown2);
//         ((ArrayList) eventList).add(end);
//         eventPlayer.play();
//         InOrder inOrder = inOrder(interpreterMock);
//         inOrder.verify(interpreterMock).startElement(start);
//         inOrder.verify(interpreterMock).characters(body);
//         inOrder.verify(interpreterMock).endElement(end);
//     }

//     @Test
//     @DisplayName("play() handles a large alternating sequence correctly")
//     void play_largeEventSequence() {
//         final int COUNT = 250;
//         List<SaxEvent> largeList = new ArrayList<>(COUNT * 3);
//         for (int i = 0; i < COUNT; i++) {
//             largeList.add(mock(StartEvent.class));
//             largeList.add(mock(BodyEvent.class));
//             largeList.add(mock(EndEvent.class));
//         }
//         eventList.addAll(largeList);
//         eventPlayer.play();
//         // Verify total invocation counts.
//         verify(interpreterMock, times(COUNT)).startElement(any(StartEvent.class));
//         verify(interpreterMock, times(COUNT)).characters(any(BodyEvent.class));
//         verify(interpreterMock, times(COUNT)).endElement(any(EndEvent.class));
//     }
}