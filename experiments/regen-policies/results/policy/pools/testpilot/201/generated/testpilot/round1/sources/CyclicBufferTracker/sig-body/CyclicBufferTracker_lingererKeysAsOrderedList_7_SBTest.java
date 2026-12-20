package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link CyclicBufferTracker#lingererKeysAsOrderedList()}.
 */
public class CyclicBufferTracker_lingererKeysAsOrderedList_7_SBTest {

    @Test
    public void testLingererKeysAsOrderedList() {
        // Arrange – create a tracker and populate it with three lingerers
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        CyclicBuffer<Object> buffer1 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<Object> buffer2 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<Object> buffer3 = Mockito.mock(CyclicBuffer.class);

        tracker.addLingerer("first", buffer1);
        tracker.addLingerer("second", buffer2);
        tracker.addLingerer("third", buffer3);

        // Act – obtain the ordered list of keys
        List<String> keys = tracker.lingererKeysAsOrderedList();

        // Assert – the list reflects insertion order
        assertThat(keys, Matchers.contains("first", "second", "third"));

        // Assert – the returned list is a copy; mutating it does not affect the tracker
        keys.remove("first");
        List<String> keysAfterExternalModification = tracker.lingererKeysAsOrderedList();
        assertThat(keysAfterExternalModification, Matchers.contains("first", "second", "third"));

        // Act – remove a lingerer from the tracker
        tracker.removeLingerer("second");

        // Assert – the list no longer contains the removed key and preserves order of the remaining keys
        List<String> keysAfterRemoval = tracker.lingererKeysAsOrderedList();
        assertThat(keysAfterRemoval, Matchers.contains("first", "third"));
        assertThat(keysAfterRemoval, Matchers.not(Matchers.hasItem("second")));
    }
}
