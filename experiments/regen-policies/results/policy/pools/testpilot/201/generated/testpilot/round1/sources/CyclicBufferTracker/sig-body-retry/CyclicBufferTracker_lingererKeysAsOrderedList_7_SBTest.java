package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests for {@link CyclicBufferTracker#lingererKeysAsOrderedList()}.
 *
 * The original test used the non‑existent public methods {@code addLingerer} and {@code removeLingerer}.
 * Those methods exist only as package‑private members in the current Logback version.
 * To keep the test in the same package while still compiling, we invoke them via reflection.
 */
public class CyclicBufferTracker_lingererKeysAsOrderedList_7_SBTest {

    @Test
    public void testLingererKeysAsOrderedList() throws Exception {
        // Arrange – create a tracker and populate it with three lingerers
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        CyclicBuffer<Object> buffer1 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<Object> buffer2 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<Object> buffer3 = Mockito.mock(CyclicBuffer.class);

        // Use reflection to call the package‑private addLingerer method
        Method addMethod = CyclicBufferTracker.class.getDeclaredMethod(
                "addLingerer", String.class, CyclicBuffer.class);
        addMethod.setAccessible(true);
        addMethod.invoke(tracker, "first",  buffer1);
        addMethod.invoke(tracker, "second", buffer2);
        addMethod.invoke(tracker, "third",  buffer3);

        // Act – obtain the ordered list of keys
        List<String> keys = tracker.lingererKeysAsOrderedList();

        // Assert – the list reflects insertion order
        assertThat(keys, Matchers.contains("first", "second", "third"));

        // Assert – the returned list is a copy; mutating it does not affect the tracker
        keys.remove("first");
        List<String> keysAfterExternalModification = tracker.lingererKeysAsOrderedList();
        assertThat(keysAfterExternalModification, Matchers.contains("first", "second", "third"));

        // Act – remove a lingerer from the tracker (again via reflection)
        Method removeMethod = CyclicBufferTracker.class.getDeclaredMethod(
                "removeLingerer", String.class);
        removeMethod.setAccessible(true);
        removeMethod.invoke(tracker, "second");

        // Assert – the list no longer contains the removed key and preserves order of the remaining keys
        List<String> keysAfterRemoval = tracker.lingererKeysAsOrderedList();
        assertThat(keysAfterRemoval, Matchers.contains("first", "third"));
        assertThat(keysAfterRemoval, Matchers.not(Matchers.hasItem("second")));
    }
}
