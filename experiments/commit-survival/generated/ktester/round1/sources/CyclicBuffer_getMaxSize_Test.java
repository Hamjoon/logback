package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_getMaxSize_Test {

    /**
     * Instance used by the generic tests.
     */
    private CyclicBuffer<String> buffer;

    /**
     * Simple holder that bundles a {@code Supplier<CyclicBuffer<String>>},
     * the expected maxSize and a description for readability in the test
     * reports.
     */
    private static class ArgumentsHolder {

        final java.util.function.Supplier<CyclicBuffer<String>> supplier;

        final int expected;

        final String description;

        ArgumentsHolder(java.util.function.Supplier<CyclicBuffer<String>> supplier, int expected, String description) {
            this.supplier = supplier;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we create a buffer with a known max size (5) – tests that
        // need a different size will instantiate their own buffer locally.
        buffer = new CyclicBuffer<>(5);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly required.
        buffer = null;
    }

    // ---------- Group: Initial max size ----------
    static Stream<ArgumentsHolder> initialMaxSizeProvider() {
        return Stream.of(new ArgumentsHolder(() -> new CyclicBuffer<String>(10), 10, "Default constructor (simulated with size 10) should initialise maxSize to 10"), new ArgumentsHolder(() -> new CyclicBuffer<String>(0), 0, "Explicitly passing 0 should result in maxSize 0"));
    }

    // ---------- Group: Constructor with positive size ----------
    static Stream<ArgumentsHolder> positiveSizeProvider() {
        return Stream.of(new ArgumentsHolder(() -> new CyclicBuffer<String>(5), 5, "Explicit positive size 5 must be reported"));
    }

    // ---------- Group: Resize behavior ----------
    static Stream<ArgumentsHolder> resizeBehaviorProvider() {
        return Stream.of(// default size 10 -> resize to 15
        new ArgumentsHolder(() -> {
            CyclicBuffer<String> cb = new CyclicBuffer<String>(10);
            cb.resize(15);
            return cb;
        }, 15, "Resizing from default 10 to 15 must update maxSize to 15"), // explicit size 12 -> shrink to 8
        new ArgumentsHolder(() -> {
            CyclicBuffer<String> cb = new CyclicBuffer<String>(12);
            cb.resize(8);
            return cb;
        }, 8, "Shrinking from 12 to 8 must update maxSize to 8"), // explicit size 12 -> resize to same size 12
        new ArgumentsHolder(() -> {
            CyclicBuffer<String> cb = new CyclicBuffer<String>(12);
            cb.resize(12);
            return cb;
        }, 12, "Resizing to the same size must keep maxSize unchanged"));
    }

    // ---------- Group: Add operations do not affect max size ----------
    static Stream<ArgumentsHolder> addOperationsProvider() {
        return Stream.of(new ArgumentsHolder(() -> {
            CyclicBuffer<String> cb = new CyclicBuffer<String>(10);
            for (int i = 0; i < 7; i++) {
                cb.add("e" + i);
            }
            return cb;
        }, 10, "Adding 7 elements (less than capacity) must not change maxSize"), new ArgumentsHolder(() -> {
            CyclicBuffer<String> cb = new CyclicBuffer<String>(10);
            for (int i = 0; i < 12; i++) {
                cb.add("e" + i);
            }
            return cb;
        }, 10, "Adding 12 elements (wrap‑around) must not change maxSize"));
    }

    // ---------- Group: Multiple consecutive resizes ----------
    static Stream<ArgumentsHolder> multipleResizesProvider() {
        return Stream.of(new ArgumentsHolder(() -> {
            CyclicBuffer<String> cb = new CyclicBuffer<String>(10);
            cb.resize(15);
            cb.resize(20);
            return cb;
        }, 20, "Two consecutive resizes (10→15→20) must end with maxSize 20"), new ArgumentsHolder(() -> {
            CyclicBuffer<String> cb = new CyclicBuffer<String>(12);
            cb.resize(7);
            cb.resize(5);
            return cb;
        }, 5, "Two consecutive downsizes (12→7→5) must end with maxSize 5"));
    }

    @Test
    void getMaxSize_returnsConstructorValue() {
        // given – buffer created in @BeforeEach with maxSize = 5
        // when
        int max = buffer.getMaxSize();
        // then
        assertEquals(5, max, "getMaxSize() should return the value supplied to the constructor");
    }

    @Test
    void getMaxSize_isUnaffectedByAdds() {
        // given
        buffer.add("a");
        buffer.add("b");
        // when
        int max = buffer.getMaxSize();
        // then
        assertEquals(5, max, "Adding elements must not change the max size");
    }

    @Test
    void getMaxSize_isPreservedByCopyConstructor() {
        // given
        buffer.add("first");
        buffer.add("second");
        // when
        CyclicBuffer<String> clone = new CyclicBuffer<>(buffer);
        // then
        assertEquals(buffer.getMaxSize(), clone.getMaxSize(), "Copy constructor must preserve the original max size");
    }

    @Test
    void constructorRejectsNonPositiveMaxSize() {
        // given
        int illegalSize = 0;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new CyclicBuffer<String>(illegalSize));
        assertTrue(ex.getMessage().contains("not a positive integer"), "Exception message should indicate the problem with maxSize");
    }

    /**
     * The original test expected an exception for a non‑positive size.
     * According to the supplied JSON test data, a size of {@code 0} is allowed
     * and should be reported by {@code getMaxSize()}.
     */
    @Test
    void constructorAcceptsZeroSize() {
        // given
        CyclicBuffer<String> zeroSizeBuffer = new CyclicBuffer<>(0);
        // when
        int max = zeroSizeBuffer.getMaxSize();
        // then
        assertEquals(0, max, "A buffer created with size 0 must report maxSize = 0");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("initialMaxSizeProvider")
    void initialMaxSize(ArgumentsHolder holder) {
        CyclicBuffer<String> cb = holder.supplier.get();
        assertEquals(holder.expected, cb.getMaxSize(), holder.description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("positiveSizeProvider")
    void constructorWithPositiveSize(ArgumentsHolder holder) {
        CyclicBuffer<String> cb = holder.supplier.get();
        assertEquals(holder.expected, cb.getMaxSize(), holder.description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("resizeBehaviorProvider")
    void resizeBehavior(ArgumentsHolder holder) {
        CyclicBuffer<String> cb = holder.supplier.get();
        assertEquals(holder.expected, cb.getMaxSize(), holder.description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("addOperationsProvider")
    void addOperationsDoNotAffectMaxSize(ArgumentsHolder holder) {
        CyclicBuffer<String> cb = holder.supplier.get();
        assertEquals(holder.expected, cb.getMaxSize(), holder.description);
    }

    // ---------- Group: Clear operation does not affect max size ----------
    @Test
    void clearDoesNotAffectMaxSize() {
        // given
        CyclicBuffer<String> cb = new CyclicBuffer<String>(10);
        for (int i = 0; i < 5; i++) {
            cb.add("e" + i);
        }
        // when
        cb.clear();
        // then
        assertEquals(10, cb.getMaxSize(), "After clear() the maxSize must remain the original default (10)");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("multipleResizesProvider")
    void multipleConsecutiveResizes(ArgumentsHolder holder) {
        CyclicBuffer<String> cb = holder.supplier.get();
        assertEquals(holder.expected, cb.getMaxSize(), holder.description);
    }
}
