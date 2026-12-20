package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import java.lang.reflect.Method;
import java.util.concurrent.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
// added import
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ElementPath_toString_Test {

    /* -------------------------------------------------------------
     * Helper: invoke the protected toStableString() via reflection.
     * ------------------------------------------------------------- */
    private static String invokeToStableString(ElementPath path) throws Exception {
        Method m = ElementPath.class.getDeclaredMethod("toStableString");
        m.setAccessible(true);
        return (String) m.invoke(path);
    }

    /**
     * An {@code ElementPath} created with the no‑arg constructor should represent an
     * empty path. Its {@code toString()} representation is therefore the empty
     * string.
     */
    @Test
    void toString_returnsEmptyStringForEmptyPath() {
        // given
        ElementPath path = new ElementPath();
        // when
        String result = path.toString();
        // then
        assertEquals("", result, "An empty ElementPath should produce an empty string");
    }

    /**
     * When an {@code ElementPath} is built from a {@link List} of parts, the
     * {@code toString()} result must join the parts with a forward slash.
     */
    @Test
    void toString_joinsListElementsWithSlash() {
        // given
        List<String> parts = new ArrayList<>(Arrays.asList("configuration", "appender", "file"));
        ElementPath path = new ElementPath(parts);
        // when
        String result = path.toString();
        // then
        assertEquals("configuration/appender/file", result);
    }

    /**
     * The string‑based constructor splits on '/' and discards empty fragments.
     * The resulting {@code toString()} must reflect the non‑empty fragments only.
     */
    @Test
    void toString_ignoresEmptyFragmentsFromStringConstructor() {
        // given
        ElementPath path = new ElementPath("/configuration//appender/");
        // when
        String result = path.toString();
        // then
        assertEquals("configuration/appender", result);
    }

    /**
     * A normal, well‑formed path string should be reproduced unchanged by
     * {@code toString()}.
     */
    @Test
    void toString_preservesValidPathString() {
        // given
        String original = "root/child/grandchild";
        ElementPath path = new ElementPath(original);
        // when
        String result = path.toString();
        // then
        assertEquals(original, result);
    }

    /**
     * Passing {@code null} to the string constructor must result in an empty
     * path, whose {@code toString()} is the empty string.
     */
    @Test
    void toString_returnsEmptyStringWhenConstructedWithNull() {
        // given
        ElementPath path = new ElementPath((String) null);
        // when
        String result = path.toString();
        // then
        assertEquals("", result);
    }

    @Test
    @DisplayName("Empty ElementPath → toString() delegates to toStableString()")
    void toString_delegatesToStableStringWhenEmpty() throws Exception {
        // given
        ElementPath path = new ElementPath();
        // when
        String viaToString = path.toString();
        String viaReflection = invokeToStableString(path);
        // then
        assertEquals(viaReflection, viaToString, "toString() must return the same value as toStableString()");
    }

    @Test
    @DisplayName("Single element path → toString() returns the element")
    void toString_singleElement() {
        // given
        ElementPath path = new ElementPath();
        path.push("root");
        // when
        String result = path.toString();
        // then
        assertEquals("root", result, "A single‑element path should be represented by that element alone");
    }

    @Test
    @DisplayName("Single element path → toString() equals toStableString()")
    void toString_singleElement_delegatesToStableString() throws Exception {
        // given
        ElementPath path = new ElementPath();
        path.push("root");
        // when
        String viaToString = path.toString();
        String viaReflection = invokeToStableString(path);
        // then
        assertEquals(viaReflection, viaToString, "toString() must delegate to toStableString() for a single element");
    }

    @Test
    @DisplayName("Multiple elements → toString() joins parts with '/'")
    void toString_multipleElements() {
        // given
        ElementPath path = new ElementPath();
        List<String> parts = Arrays.asList("root", "child", "leaf");
        parts.forEach(path::push);
        // when
        String result = path.toString();
        // then
        assertEquals("root/child/leaf", result, "Multiple parts must be joined by '/'");
    }

    @Test
    @DisplayName("Multiple elements → toString() equals toStableString()")
    void toString_multipleElements_delegatesToStableString() throws Exception {
        // given
        ElementPath path = new ElementPath();
        List<String> parts = Arrays.asList("root", "child", "leaf");
        parts.forEach(path::push);
        // when
        String viaToString = path.toString();
        String viaReflection = invokeToStableString(path);
        // then
        assertEquals(viaReflection, viaToString, "toString() must return the same string as toStableString() for multi‑part paths");
    }

    @Test
    @DisplayName("After pop → toString() reflects shortened path")
    void toString_afterPop() {
        // given
        ElementPath path = new ElementPath();
        List<String> parts = Arrays.asList("a", "b", "c");
        parts.forEach(path::push);
        // remove "c"
        path.pop();
        // when
        String result = path.toString();
        // then
        assertEquals("a/b", result, "Path after popping the last element should contain the remaining parts");
    }

    @Test
    @DisplayName("After pop → toString() still delegates to toStableString()")
    void toString_afterPop_delegatesToStableString() throws Exception {
        // given
        ElementPath path = new ElementPath();
        List<String> parts = Arrays.asList("a", "b", "c");
        parts.forEach(path::push);
        path.pop();
        // when
        String viaToString = path.toString();
        String viaReflection = invokeToStableString(path);
        // then
        assertEquals(viaReflection, viaToString, "Even after a pop, toString() must delegate to toStableString()");
    }

    @Test
    @DisplayName("Idempotence – repeated calls return identical result")
    void toString_idempotent() {
        // given
        ElementPath path = new ElementPath();
        path.push("x");
        path.push("y");
        String first = path.toString();
        // when
        String second = path.toString();
        String third = path.toString();
        // then
        assertAll(() -> assertEquals(first, second, "Second call should match first call"), () -> assertEquals(first, third, "Third call should match first call"));
    }

    @Test
    @DisplayName("Pushing null element → toString() throws NPE")
    void toString_nullElement_throwsNPE() {
        // given
        ElementPath path = new ElementPath();
        // deliberately insert null
        path.push(null);
        // when / then
        assertThrows(NullPointerException.class, path::toString, "toString() should throw NullPointerException when a null part is present");
    }

    @Test
    @DisplayName("Mixed null element → toString() throws NPE")
    void toString_mixedNullElement_throwsNPE() {
        // given
        ElementPath path = new ElementPath();
        path.push("root");
        path.push(null);
        path.push("leaf");
        // when / then
        assertThrows(NullPointerException.class, path::toString, "toString() must fail with NPE when any part is null");
    }

    @Test
    @DisplayName("Concurrent modification while toString() runs → CME")
    void toString_concurrentModification_throwsCME() throws Exception {
        // given: populate the path with several elements
        ElementPath path = new ElementPath();
        List<String> parts = Arrays.asList("a", "b", "c", "d", "e");
        parts.forEach(path::push);
        // Synchronisation helpers
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(1);
        ExecutorService exec = Executors.newSingleThreadExecutor();
        // Task that will pop an element after the main thread has started iterating
        Future<?> modifier = exec.submit(() -> {
            try {
                // Wait until the main thread signals that toString() has begun
                startLatch.await();
                // Small pause to increase chance of overlap
                Thread.sleep(10);
                // structural modification
                path.pop();
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        // when: invoke toString() while the other thread may modify the list
        String result = null;
        Throwable thrown = null;
        try {
            // Signal the modifier thread that we are about to call toString()
            startLatch.countDown();
            // may throw CME
            result = path.toString();
        } catch (Throwable t) {
            thrown = t;
        } finally {
            // Ensure the modifier finishes before we assert
            doneLatch.await();
            exec.shutdownNow();
        }
        // then: either a ConcurrentModificationException is thrown,
        // or (if the timing was such that no modification happened) the result is correct.
        if (thrown != null) {
            assertTrue(thrown instanceof ConcurrentModificationException, "Expected ConcurrentModificationException, but got: " + thrown);
        } else {
            // No exception – the path should now be "a/b/c/d" (since one pop succeeded)
            assertEquals("a/b/c/d", result, "When no CME occurs, the resulting string should reflect the state after the pop");
        }
    }
}
