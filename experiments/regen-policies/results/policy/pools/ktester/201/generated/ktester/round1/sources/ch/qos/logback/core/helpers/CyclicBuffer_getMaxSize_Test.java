package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_getMaxSize_Test {

    // illustration and possible future extensions.
    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh buffer before each test where needed.
        buffer = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the
        // pattern consistent.
        buffer = null;
    }

    private static Stream<Arguments> initialStateProvider() {
        return Stream.of(Arguments.of("Default (zero) maxSize", 0, 0), Arguments.of("Explicit maxSize of 10", 10, 10));
    }

    private static Stream<Arguments> afterResizeProvider() {
        return Stream.of(Arguments.of("Resize to a smaller size (5)", 10, 5, 5), Arguments.of("Resize to a larger size (20)", 5, 20, 20));
    }

    private static Stream<Arguments> afterAddElementsProvider() {
        return Stream.of(Arguments.of("Add exactly maxSize elements", 3, 3, 3), Arguments.of("Add more than maxSize (overwrites oldest)", 3, 4, 3));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        // Using a very large but still allocatable size instead of Integer.MAX_VALUE
        // to avoid OOM errors during the test run.
        int hugeSize = 1_000_000;
        return Stream.of(Arguments.of("Resize to a huge size (1_000_000)", 1, hugeSize, hugeSize), Arguments.of("Resize to 0 (allowed)", 5, 0, 0));
    }

    private static Stream<Arguments> constructorVariationsProvider() {
        return Stream.of(Arguments.of("Create with capacity 1", 1, 1), Arguments.of("Create with capacity 0", 0, 0));
    }

    private static Stream<Arguments> afterOperationsProvider() {
        return Stream.of(Arguments.of("asList() does not modify maxSize", (Consumer<CyclicBuffer<String>>) buf -> {
            List<String> list = buf.asList();
            assertNotNull(list);
        }), Arguments.of("length() does not modify maxSize", (Consumer<CyclicBuffer<String>>) buf -> {
            int len = buf.length();
            assertTrue(len >= 0);
        }), Arguments.of("get() (most recent) does not modify maxSize", (Consumer<CyclicBuffer<String>>) buf -> {
            String recent = buf.get();
            assertTrue(recent == null || recent instanceof String);
        }));
    }

    @Test
    @DisplayName("getMaxSize() returns the value supplied to the primary constructor")
    void getMaxSize_returnsConstructorValue() {
        // given
        int expectedMaxSize = 5;
        buffer = new CyclicBuffer<>(expectedMaxSize);
        // when
        int actualMaxSize = buffer.getMaxSize();
        // then
        assertEquals(expectedMaxSize, actualMaxSize, "The maxSize reported by getMaxSize() should match the constructor argument");
    }

    @Test
    @DisplayName("Copy‑constructor preserves the original maxSize")
    void copyConstructor_preservesMaxSize() {
        // given
        int originalMaxSize = 3;
        CyclicBuffer<String> original = new CyclicBuffer<>(originalMaxSize);
        original.add("a");
        original.add("b");
        // when
        CyclicBuffer<String> copy = new CyclicBuffer<>(original);
        int copyMaxSize = copy.getMaxSize();
        // then
        assertEquals(originalMaxSize, copyMaxSize, "The copy constructor should retain the same maxSize as the source buffer");
    }

    @Test
    @DisplayName("Constructor throws IllegalArgumentException for non‑positive maxSize")
    void constructor_invalidArgument_throwsException() {
        // given
        int[] illegalValues = { -1, -10 };
        for (int illegal : illegalValues) {
            // when / then
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new CyclicBuffer<String>(illegal), "Expected constructor to reject maxSize = " + illegal);
            assertTrue(thrown.getMessage().contains(String.valueOf(illegal)), "Exception message should contain the illegal value");
        }
    }

    // ---------- InitialState ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("initialStateProvider")
    void initialState_getMaxSize(String description, int constructorSize, int expectedMaxSize) {
        // given
        buffer = new CyclicBuffer<>(constructorSize);
        // when
        int actual = buffer.getMaxSize();
        // then
        assertEquals(expectedMaxSize, actual, "Initial maxSize should be " + expectedMaxSize + " for constructor argument " + constructorSize);
    }

    // ---------- AfterResize ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterResizeProvider")
    void afterResize_getMaxSize(String description, int initialSize, int newSize, int expectedMaxSize) {
        // given
        buffer = new CyclicBuffer<>(initialSize);
        // when
        buffer.resize(newSize);
        // then
        assertEquals(expectedMaxSize, buffer.getMaxSize(), description);
    }

    // ---------- AfterAddElements ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterAddElementsProvider")
    void afterAddElements_getMaxSize(String description, int maxSize, int elementsToAdd, int expectedMaxSize) {
        // given
        buffer = new CyclicBuffer<>(maxSize);
        for (int i = 0; i < elementsToAdd; i++) {
            buffer.add("e" + i);
        }
        // when
        int actual = buffer.getMaxSize();
        // then
        assertEquals(expectedMaxSize, actual, description);
    }

    // ---------- EdgeCases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCasesProvider")
    void edgeCases_resizeAndCheckMaxSize(String description, int initialSize, int resizeTo, int expectedMaxSize) {
        // given
        buffer = new CyclicBuffer<>(initialSize);
        // when
        buffer.resize(resizeTo);
        // then
        assertEquals(expectedMaxSize, buffer.getMaxSize(), description);
    }

    // ---------- ConstructorVariations ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("constructorVariationsProvider")
    void constructorVariations_getMaxSize(String description, int ctorSize, int expectedMaxSize) {
        // given / when
        buffer = new CyclicBuffer<>(ctorSize);
        // then
        assertEquals(expectedMaxSize, buffer.getMaxSize(), description);
    }

    // ---------- SequentialResizes ----------
    @Test
    @DisplayName("Sequential resizes – final size is reported")
    void sequentialResizes_finalSize() {
        // given
        buffer = new CyclicBuffer<>(10);
        // when
        buffer.resize(15);
        buffer.resize(8);
        // then
        assertEquals(8, buffer.getMaxSize(), "After two resizes (15 then 8) the reported maxSize must be the last size 8");
    }

    // ---------- ResizeToSameSize ----------
    @Test
    @DisplayName("Resize to the same size does not change maxSize")
    void resizeToSameSize_noChange() {
        // given
        buffer = new CyclicBuffer<>(12);
        // when
        buffer.resize(12);
        // then
        assertEquals(12, buffer.getMaxSize(), "Resizing to the same size should leave maxSize unchanged");
    }

    // ---------- InvalidResize ----------
    @Test
    @DisplayName("Resize to a negative value throws IllegalArgumentException")
    void invalidResize_throwsException() {
        // given
        buffer = new CyclicBuffer<>(5);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> buffer.resize(-5), "Resizing to a negative size must throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("-5"), "Exception message should contain the illegal resize value");
    }

    // ---------- AfterClear ----------
    @Test
    @DisplayName("clear() does not affect maxSize")
    void afterClear_maxSizeUnchanged() {
        // given
        buffer = new CyclicBuffer<>(7);
        buffer.add("a");
        buffer.add("b");
        // when
        buffer.clear();
        // then
        assertEquals(7, buffer.getMaxSize(), "Clearing the buffer must not modify its configured maxSize");
    }

    // ---------- LargeResizeBoundary ----------
    @Test
    @DisplayName("Resize to Integer.MAX_VALUE - 1 works without overflow")
    void largeResizeBoundary() {
        // given
        buffer = new CyclicBuffer<>(2);
        int target = Integer.MAX_VALUE - 1;
        // when
        buffer.resize(target);
        // then
        assertEquals(target, buffer.getMaxSize(), "Resizing to Integer.MAX_VALUE - 1 should be reflected exactly in getMaxSize()");
    }
}
