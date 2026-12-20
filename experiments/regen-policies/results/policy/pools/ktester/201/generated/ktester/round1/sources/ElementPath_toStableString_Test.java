package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class ElementPath_toStableString_Test {

    private static Stream<Arguments> listConstructorProvider() {
        return Stream.of(Arguments.of(Arrays.asList("x", "y", "z"), "[x][y][z]"));
    }

    private static Stream<Arguments> stringConstructorProvider() {
        return Stream.of(Arguments.of("p/q", "[p][q]"), Arguments.of("/p//q/", "[p][q]"), Arguments.of(null, ""));
    }

    @Test
    void emptyPathReturnsEmptyString() {
        // given
        ElementPath path = new ElementPath();
        // when
        String stable = path.toStableString();
        // then
        assertEquals("", stable, "An empty ElementPath should produce an empty string");
    }

    @Test
    void singleElementIsWrappedInBrackets() {
        // given
        ElementPath path = new ElementPath();
        path.push("foo");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[foo]", stable, "A single pushed element must be surrounded by brackets.");
    }

    @Test
    void multipleElementsAreConcatenatedInOrder() {
        // given
        ElementPath path = new ElementPath();
        path.push("a");
        path.push("b");
        path.push("c");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[a][b][c]", stable, "Elements must appear in the order they were pushed.");
    }

    @Test
    void constructorWithListCreatesCorrectStableString() {
        // given
        List<String> list = Arrays.asList("x", "y", "z");
        ElementPath path = new ElementPath(list);
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[x][y][z]", stable);
    }

//     @Test
//     void constructorWithStringParsesPathCorrectly() {
//         // given
//         ElementPath path = new ElementPath(pathString);
//         // when
//         String stable = path.toStableString();
//         // then
//         assertEquals(expected, stable);
//     }

    @Test
    void constructorWithStringIgnoresEmptySegments() {
        // given a path that contains leading, trailing and duplicate slashes
        ElementPath path = new ElementPath("/p//q/");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[p][q]", stable, "Empty segments produced by consecutive or leading/trailing slashes must be ignored");
    }

    @Test
    void nullStringConstructorLeavesPathEmpty() {
        // given
        ElementPath path = new ElementPath((String) null);
        // when
        String stable = path.toStableString();
        // then
        assertEquals("", stable);
    }

    @Test
    void emptyPartListReturnsEmptyString() {
        // given
        ElementPath path = new ElementPath();
        // when
        String stable = path.toStableString();
        // then
        assertEquals("", stable, "When `partList` is empty, `toStableString()` should return an empty string.");
    }

    @Test
    void elementsWithSpecialCharactersAreHandledLiterally() {
        // given
        ElementPath path = new ElementPath();
        path.push("a-b");
        path.push("c d");
        path.push("e_f");
        // brackets inside the element itself
        path.push("[g]");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[a-b][c d][e_f][[g]]", stable, "Special characters must be treated as literal content.");
    }

    @Test
    void nullElementIsRenderedAsStringNull() {
        // given
        ElementPath path = new ElementPath();
        // first case – only a null element
        path.push(null);
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[null]", stable, "StringBuilder.append(null) yields the literal \"null\".");
    }

    @Test
    void nullElementAfterNonNullPreservesOrder() {
        // given
        ElementPath path = new ElementPath();
        path.push("x");
        // second case – non‑null followed by null
        path.push(null);
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[x][null]", stable, "The order of elements must be preserved even when some are null.");
    }

    @Test
    void emptyStringElementProducesEmptyBrackets() {
        // given
        ElementPath path = new ElementPath();
        // empty string
        path.push("");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[]", stable, "An empty string element should result in an empty pair of brackets.");
    }

    @Test
    void repeatedElementsAreRepresentedSeparately() {
        // given
        ElementPath path = new ElementPath();
        path.push("dup");
        path.push("dup");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[dup][dup]", stable, "Duplicate values must each be rendered in their own brackets.");
    }

    @Test
    void unicodeCharactersAreHandledCorrectly() {
        // given
        ElementPath path = new ElementPath();
        path.push("α");
        path.push("βγ");
        path.push("δ");
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[α][βγ][δ]", stable, "Unicode characters should be concatenated without loss or transformation.");
    }

    @Test
    void largerListOfTenElementsScalesProperly() {
        // given
        ElementPath path = new ElementPath();
        for (int i = 0; i < 10; i++) {
            path.push("i" + i);
        }
        // when
        String stable = path.toStableString();
        // then
        assertEquals("[i0][i1][i2][i3][i4][i5][i6][i7][i8][i9]", stable, "The method must work correctly with a larger number of entries.");
    }

    @Test
    void nullPartListHandlingThrowsNPE() throws Exception {
        // given
        ElementPath path = new ElementPath();
        path.push("something");
        // use reflection to set the private field `partList` to null
        Field field = ElementPath.class.getDeclaredField("partList");
        field.setAccessible(true);
        field.set(path, null);
        // when / then
        assertThrows(NullPointerException.class, path::toStableString, "If `partList` is null, iterating over it must throw a NullPointerException.");
    }

    @Test
    void concurrentModificationDuringIterationThrowsCME() throws Exception {
        // given a path with a few elements
        ElementPath path = new ElementPath();
        path.push("a");
        path.push("b");
        path.push("c");
        // synchronization helpers
        CountDownLatch startIteration = new CountDownLatch(1);
        CountDownLatch modificationDone = new CountDownLatch(1);
        // background thread that mutates the list while the main thread iterates
        Thread modifier = new Thread(() -> {
            try {
                // Wait until the main thread has started the iteration
                startIteration.await();
                // Small pause to increase the chance that modification happens
                // after the iterator has been created but before it finishes.
                Thread.sleep(1);
                // mutate the internal list
                path.push("d");
                modificationDone.countDown();
            } catch (InterruptedException ignored) {
            }
        });
        modifier.start();
        // when / then
        assertThrows(ConcurrentModificationException.class, () -> {
            // Signal the background thread that we are about to start iterating
            startIteration.countDown();
            // The call below should encounter the concurrent modification
            path.toStableString();
        }, "Concurrent modification of `partList` must result in a ConcurrentModificationException.");
        // Ensure the modifier thread finishes before the test ends
        modificationDone.await(1, TimeUnit.SECONDS);
        modifier.join();
    }
}