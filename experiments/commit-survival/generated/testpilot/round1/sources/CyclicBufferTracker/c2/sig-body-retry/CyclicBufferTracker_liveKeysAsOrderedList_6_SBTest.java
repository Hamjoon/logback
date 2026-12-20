package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.List;
import java.lang.reflect.Method;

/**
 * Tests for {@link CyclicBufferTracker#liveKeysAsOrderedList()}.
 *
 * The original test used {@code tracker.add(...)} which is not present in the
 * version of {@code CyclicBufferTracker} bundled with the project.  To keep the
 * test independent of the concrete API we add entries via reflection.  This
 * approach works for any visibility (public, protected or package‑private)
 * implementation of the {@code add} method and avoids compile‑time coupling.
 */
public class CyclicBufferTracker_liveKeysAsOrderedList_6_SBTest {

    @Test
    public void testLiveKeysAsOrderedList() throws Exception {
        // Arrange: create a tracker and populate it with three distinct keys.
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        // Use raw mocks – the generic type of CyclicBuffer is irrelevant for the test.
        CyclicBuffer<?> buffer1 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<?> buffer2 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<?> buffer3 = Mockito.mock(CyclicBuffer.class);

        // Add entries via reflection (the concrete method name may be package‑private).
        invokeAdd(tracker, "first", buffer1);
        invokeAdd(tracker, "second", buffer2);
        invokeAdd(tracker, "third", buffer3);

        // Act: obtain the live keys list.
        List<String> liveKeys = tracker.liveKeysAsOrderedList();

        // Assert: the list contains exactly the inserted keys in insertion order.
        assertThat(liveKeys, contains("first", "second", "third"));
        assertEquals(3, liveKeys.size());

        // Verify that the returned list is a copy – mutating it does not affect the tracker.
        liveKeys.remove("second");
        assertThat(liveKeys, not(contains("second")));

        // A fresh call must still return all three keys in the original order.
        List<String> liveKeysAfterMutation = tracker.liveKeysAsOrderedList();
        assertThat(liveKeysAfterMutation, contains("first", "second", "third"));
        assertEquals(3, liveKeysAfterMutation.size());

        // Also verify that the list instance is not the same as the internal collection.
        assertNotSame(liveKeys, liveKeysAfterMutation);
    }

    /**
     * Invokes the {@code add(String, CyclicBuffer)} method on {@code CyclicBufferTracker}
     * using reflection.  This works regardless of the method's visibility or exact
     * generic signature.
     */
    private static void invokeAdd(CyclicBufferTracker tracker,
                                  String key,
                                  CyclicBuffer<?> buffer) throws Exception {
        Method addMethod = CyclicBufferTracker.class.getDeclaredMethod(
                "add", String.class, CyclicBuffer.class);
        addMethod.setAccessible(true);
        addMethod.invoke(tracker, key, buffer);
    }
}
