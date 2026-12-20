package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_addEventsDynamically_3_SBTest {

    @Test
    public void testAddEventsDynamically() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare an EventPlayer with an initial list of SaxEvents.
        // -----------------------------------------------------------------
        EventPlayer player = new EventPlayer();

        // Use reflection to inject a mutable list into the private field `saxEvents`.
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        List<SaxEvent> initialEvents = new ArrayList<>();
        StartEvent startA = new StartEvent("a");
        EndEvent   endA   = new EndEvent("a");
        initialEvents.add(startA);
        initialEvents.add(endA);
        saxEventsField.set(player, initialEvents);

        // Set the private `currentIndex` to 1 (i.e. after the first event).
        Field currentIndexField = EventPlayer.class.getDeclaredField("currentIndex");
        currentIndexField.setAccessible(true);
        currentIndexField.setInt(player, 1);

        // -----------------------------------------------------------------
        // 2. Create a list of events that will be added dynamically.
        // -----------------------------------------------------------------
        List<SaxEvent> toAdd = new ArrayList<>();
        StartEvent startX = new StartEvent("x");
        BodyEvent  bodyX  = new BodyEvent("x");
        EndEvent   endX   = new EndEvent("x");
        toAdd.add(startX);
        toAdd.add(bodyX);
        toAdd.add(endX);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test with offset = 0.
        //    Expected insertion point: currentIndex + offset = 1.
        // -----------------------------------------------------------------
        player.addEventsDynamically(toAdd, 0);

        // -----------------------------------------------------------------
        // 4. Verify that the internal list now contains the new events at
        //    the correct position while preserving the original order.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<SaxEvent> afterFirstInsert = (List<SaxEvent>) saxEventsField.get(player);
        List<SaxEvent> expectedAfterFirstInsert = new ArrayList<>();
        expectedAfterFirstInsert.add(startA);          // index 0
        expectedAfterFirstInsert.add(startX);          // index 1 (inserted)
        expectedAfterFirstInsert.add(bodyX);           // index 2
        expectedAfterFirstInsert.add(endX);            // index 3
        expectedAfterFirstInsert.add(endA);            // index 4 (original second element)

        assertEquals("Events should be inserted at currentIndex when offset is 0",
                expectedAfterFirstInsert, afterFirstInsert);

        // -----------------------------------------------------------------
        // 5. Add another batch with a positive offset (offset = 2).
        //    Now currentIndex is still 1, so insertion point = 1 + 2 = 3.
        // -----------------------------------------------------------------
        List<SaxEvent> secondBatch = new ArrayList<>();
        StartEvent startY = new StartEvent("y");
        EndEvent   endY   = new EndEvent("y");
        secondBatch.add(startY);
        secondBatch.add(endY);

        player.addEventsDynamically(secondBatch, 2);

        // -----------------------------------------------------------------
        // 6. Verify final ordering.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<SaxEvent> finalList = (List<SaxEvent>) saxEventsField.get(player);
        List<SaxEvent> expectedFinal = new ArrayList<>();
        // original startA
        expectedFinal.add(startA);          // 0
        // first batch (startX, bodyX, endX)
        expectedFinal.add(startX);          // 1
        expectedFinal.add(bodyX);           // 2
        // second batch inserted at index 3
        expectedFinal.add(startY);          // 3
        expectedFinal.add(endY);            // 4
        // remaining of first batch
        expectedFinal.add(endX);            // 5
        // original endA
        expectedFinal.add(endA);            // 6

        assertEquals("Events should be inserted at currentIndex + offset when offset > 0",
                expectedFinal, finalList);
    }
}
