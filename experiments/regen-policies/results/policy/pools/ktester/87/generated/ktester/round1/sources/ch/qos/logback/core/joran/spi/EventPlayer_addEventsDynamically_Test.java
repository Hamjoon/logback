package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class EventPlayer_addEventsDynamically_Test {

    @Mock
    SaxEventInterpreter // not used by the method under test
    interpreter;

    private List<SaxEvent> initialEvents;

    private EventPlayer player;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a mutable list that will be shared with the EventPlayer.
        initialEvents = new ArrayList<>();
        // Populate the list with a few dummy SaxEvent mock instances.
        for (int i = 0; i < 5; i++) {
//             SaxEvent mockEvent = mock(SaxEvent.class);
//             when(mockEvent.toString()).thenReturn("event-" + i);
            initialEvents.add(mockEvent);
        }
        // Create the EventPlayer with the mock interpreter and the mutable list.
        player = new EventPlayer(interpreter, initialEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid side‑effects between tests.
        initialEvents.clear();
    }

    /**
     * Verify that a null {@code eventList} argument results in a {@link NullPointerException}.
     * The underlying {@code List.addAll} call does not accept a null collection.
     */
    @Test
    void test_addEventsDynamically_nullEventList() {
        // GIVEN
        player.currentIndex = 0;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> player.addEventsDynamically(null, 0));
    }

    /**
     * Insertion with zero offset should place the new events directly after the
     * current index.
     */
//     @Test
//     void addsEventsAtCurrentIndexPlusZeroOffset() {
//         // GIVEN
//         // package‑private, accessible because test is in same package
//         player.currentIndex = 2;
//         SaxEvent new0 = mock(SaxEvent.class);
//         when(new0.toString()).thenReturn("new-0");
//         SaxEvent new1 = mock(SaxEvent.class);
//         when(new1.toString()).thenReturn("new-1");
//         List<SaxEvent> toAdd = List.of(new0, new1);
//         // WHEN
//         player.addEventsDynamically(toAdd, 0);
//         // THEN
//         // Expected order: 0,1,2, new-0, new-1, 3,4
//         List<String> expected = List.of("event-0", "event-1", "event-2", "new-0", "new-1", "event-3", "event-4");
//         List<String> actual = player.saxEvents.stream().map(Object::toString).toList();
//         assertEquals(expected, actual);
//     }

    /**
     * Positive offset moves the insertion point further to the right.
     */
//     @Test
//     void addsEventsAtCurrentIndexPlusPositiveOffset() {
//         // GIVEN
//         // insertion point = 3 (1 + 2)
//         player.currentIndex = 1;
//         int offset = 2;
//         SaxEvent inserted = mock(SaxEvent.class);
//         when(inserted.toString()).thenReturn("inserted");
//         List<SaxEvent> toAdd = List.of(inserted);
//         // WHEN
//         player.addEventsDynamically(toAdd, offset);
//         // THEN
//         // Expected order: 0,1,2, inserted, 3,4
//         List<String> expected = List.of("event-0", "event-1", "event-2", "inserted", "event-3", "event-4");
//         List<String> actual = player.saxEvents.stream().map(Object::toString).toList();
//         assertEquals(expected, actual);
//     }

    /**
     * When the calculated insertion point equals the list size, the new events
     * are appended at the end.
     */
//     @Test
//     void addsEventsAtEndWhenIndexEqualsSize() {
//         // GIVEN
//         // insertion point = 5 (size of list)
//         player.currentIndex = 4;
//         int offset = 1;
//         SaxEvent tail = mock(SaxEvent.class);
//         when(tail.toString()).thenReturn("tail");
//         List<SaxEvent> toAdd = List.of(tail);
//         // WHEN
//         player.addEventsDynamically(toAdd, offset);
//         // THEN
//         // Expected order: 0,1,2,3,4, tail
//         List<String> expected = List.of("event-0", "event-1", "event-2", "event-3", "event-4", "tail");
//         List<String> actual = player.saxEvents.stream().map(Object::toString).toList();
//         assertEquals(expected, actual);
//     }

    /**
     * An insertion point that is negative must cause {@link IndexOutOfBoundsException}
     * because {@code List.addAll(int, Collection)} validates the index.
     */
//     @Test
//     void throwsIndexOutOfBoundsWhenInsertionPointIsInvalid() {
//         // GIVEN
//         // insertion point = -1 (0 + -1)
//         player.currentIndex = 0;
//         int offset = -1;
//         SaxEvent bad = mock(SaxEvent.class);
//         when(bad.toString()).thenReturn("bad");
//         List<SaxEvent> toAdd = List.of(bad);
//         // WHEN / THEN
//         assertThrows(IndexOutOfBoundsException.class, () -> player.addEventsDynamically(toAdd, offset));
//     }
}