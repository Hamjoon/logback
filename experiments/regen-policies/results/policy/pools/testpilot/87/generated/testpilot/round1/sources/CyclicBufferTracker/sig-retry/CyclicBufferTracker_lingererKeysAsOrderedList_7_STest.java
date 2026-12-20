package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBufferTracker_lingererKeysAsOrderedList_7_STest {

    /**
     * This test verifies the behaviour of {@link CyclicBufferTracker#lingererKeysAsOrderedList()}.
     * The original test used the non‑existent {@code add(String, CyclicBuffer)} and {@code remove(String)}
     * methods, which caused compilation failures.  To keep the test robust against the actual visibility
     * (public, protected or package‑private) of those methods we invoke them via reflection.
     */
    @Test
    public void testLingererKeysAsOrderedList() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a tracker instance
        // -----------------------------------------------------------------
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        // -----------------------------------------------------------------
        // 2. Prepare three cyclic buffers (size 2 is enough for the test)
        // -----------------------------------------------------------------
        CyclicBuffer<Object> buf1 = new CyclicBuffer<>(2);
        CyclicBuffer<Object> buf2 = new CyclicBuffer<>(2);
        CyclicBuffer<Object> buf3 = new CyclicBuffer<>(2);

        // -----------------------------------------------------------------
        // 3. Add the buffers under distinct keys – insertion order is first,
        //    second, third.  The add method is accessed via reflection so the
        //    test compiles even if the method is not public.
        // -----------------------------------------------------------------
        Method addMethod = getAddMethod();
        addMethod.invoke(tracker, "first", buf1);
        addMethod.invoke(tracker, "second", buf2);
        addMethod.invoke(tracker, "third", buf3);

        // -----------------------------------------------------------------
        // 4. Verify that lingererKeysAsOrderedList returns the keys in insertion order
        // -----------------------------------------------------------------
        List<String> orderedKeys = tracker.lingererKeysAsOrderedList();
        assertThat("The list should contain exactly three keys", orderedKeys, hasSize(3));
        assertThat("Keys must be returned in insertion order",
                orderedKeys, contains("first", "second", "third"));

        // -----------------------------------------------------------------
        // 5. Verify that the returned list is a copy – mutating it must not affect the tracker
        // -----------------------------------------------------------------
        orderedKeys.clear(); // mutate the external list
        List<String> afterMutation = tracker.lingererKeysAsOrderedList();
        assertThat("Tracker must still report three keys after external list mutation",
                afterMutation, contains("first", "second", "third"));

        // -----------------------------------------------------------------
        // 6. Remove one key and ensure the list reflects the change and preserves order
        // -----------------------------------------------------------------
        Method removeMethod = getRemoveMethod();
        removeMethod.invoke(tracker, "second");

        List<String> afterRemoval = tracker.lingererKeysAsOrderedList();
        assertThat("After removal, only two keys should remain", afterRemoval, hasSize(2));
        assertThat("Remaining keys must keep their original relative order",
                afterRemoval, contains("first", "third"));
    }

    /**
     * Retrieves the {@code add(String, CyclicBuffer)} method from {@link CyclicBufferTracker}.
     * The method may be public, protected or package‑private, therefore we use
     * {@link Class#getDeclaredMethod} and make it accessible.
     */
    private static Method getAddMethod() throws NoSuchMethodException {
        Method m = CyclicBufferTracker.class.getDeclaredMethod("add", String.class, CyclicBuffer.class);
        m.setAccessible(true);
        return m;
    }

    /**
     * Retrieves the {@code remove(String)} method from {@link CyclicBufferTracker}.
     */
    private static Method getRemoveMethod() throws NoSuchMethodException {
        Method m = CyclicBufferTracker.class.getDeclaredMethod("remove", String.class);
        m.setAccessible(true);
        return m;
    }
}
