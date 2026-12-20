package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RandomUtil_getRandomServerPort_Test {

    /**
     * Holds the original Random instance so we can restore it after each test that mutates it.
     */
    private static Random originalRandom;

    /**
     * Cached reflective access to the private static field {@code RandomUtil.random}.
     */
    private static Field randomField;

    @BeforeAll
    static void setupBeforeAll()throws Exception {
        // Obtain the private static field once.
        randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        // Preserve the original Random instance for later restoration.
        originalRandom = (Random) randomField.get(null);
    }

    @AfterEach
    void restoreRandom() throws Exception {
        // After each test we go back to the original Random to avoid cross‑test contamination.
        randomField.set(null, originalRandom);
    }

    @AfterAll
    static void teardownAfterAll()throws Exception {
        // Ensure the original Random is restored after the whole suite.
        randomField.set(null, originalRandom);
    }

    /**
     * Utility to replace the static Random field with a custom implementation.
     */
    private void injectRandom(Random custom) throws Exception {
        randomField.set(null, custom);
    }

    // Demonstrates the use of a parameterized test for the two boundary cases.
    static Stream<Arguments> boundaryProvider() {
        return Stream.of(Arguments.of(0, 1024, "lower bound when Random yields 0"), Arguments.of(19999, 21023, "upper bound when Random yields 19999"));
    }

    @Test
    @DisplayName("getRandomServerPort() should return a port within the allowed range")
    void getRandomServerPort_returnsPortWithinRange() {
        int port = RandomUtil.getRandomServerPort();
        assertTrue(port >= 1024 && port <= 21023, () -> "Returned port " + port + " is outside the expected range [1024, 21023]");
    }

    @Test
    @DisplayName("Multiple invocations of getRandomServerPort() should always stay within the range")
    void getRandomServerPort_multipleCallsStayWithinRange() {
        for (int i = 0; i < 100; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue(port >= 1024 && port <= 21023, "Iteration " + i + ": port " + port + " is outside the expected range [1024, 21023]");
        }
    }

    @Test
    @DisplayName("Boundary: smallest possible random value yields lower bound 1024")
    void getRandomServerPort_boundaryLower() throws Exception {
        // Random that always returns 0 for nextInt(20000)
        Random zeroRandom = new Random() {

            @Override
            public int nextInt(int bound) {
                assertEquals(20000, bound);
                return 0;
            }
        };
        injectRandom(zeroRandom);
        int port = RandomUtil.getRandomServerPort();
        assertEquals(1024, port, "Port should be the lower bound when Random yields 0");
    }

    @Test
    @DisplayName("Boundary: largest possible random value yields upper bound 21023")
    void getRandomServerPort_boundaryUpper() throws Exception {
        // Random that always returns 19999 for nextInt(20000)
        Random maxRandom = new Random() {

            @Override
            public int nextInt(int bound) {
                assertEquals(20000, bound);
                return 19999;
            }
        };
        injectRandom(maxRandom);
        int port = RandomUtil.getRandomServerPort();
        assertEquals(21023, port, "Port should be the upper bound when Random yields 19999");
    }

    @Test
    @DisplayName("Deterministic sequence {5,10,15} yields ports 1029,1034,1039")
    void getRandomServerPort_deterministicSequence() throws Exception {
        // Custom Random that returns 5, then 10, then 15, then falls back to 0.
        Random seqRandom = new Random() {

            private final int[] seq = { 5, 10, 15 };

            private int idx = 0;

            @Override
            public int nextInt(int bound) {
                assertEquals(20000, bound);
                int value = (idx < seq.length) ? seq[idx++] : 0;
                return value;
            }
        };
        injectRandom(seqRandom);
        assertEquals(1029, RandomUtil.getRandomServerPort(), "First call should be 1024+5");
        assertEquals(1034, RandomUtil.getRandomServerPort(), "Second call should be 1024+10");
        assertEquals(1039, RandomUtil.getRandomServerPort(), "Third call should be 1024+15");
    }

    @Test
    @DisplayName("Deterministic seed 12345L produces identical ports on repeated runs")
    void getRandomServerPort_deterministicSeed() throws Exception {
        Random seeded = new Random(12345L);
        injectRandom(seeded);
        int first = RandomUtil.getRandomServerPort();
        int second = RandomUtil.getRandomServerPort();
        assertEquals(first, second, "With a fixed seed the first two ports must be identical");
    }

    @Test
    @DisplayName("Random implementation throwing IllegalStateException propagates")
    void getRandomServerPort_throwsIllegalStateException() throws Exception {
        Random badRandom = new Random() {

            @Override
            public int nextInt(int bound) {
                throw new IllegalStateException("malicious");
            }
        };
        injectRandom(badRandom);
        assertThrows(IllegalStateException.class, RandomUtil::getRandomServerPort, "The IllegalStateException should propagate unchanged");
    }

    @Test
    @DisplayName("Random implementation throwing IllegalArgumentException propagates")
    void getRandomServerPort_throwsIllegalArgumentException() throws Exception {
        Random badRandom = new Random() {

            @Override
            public int nextInt(int bound) {
                throw new IllegalArgumentException("bad bound");
            }
        };
        injectRandom(badRandom);
        assertThrows(IllegalArgumentException.class, RandomUtil::getRandomServerPort, "The IllegalArgumentException should propagate unchanged");
    }

    @Test
    @DisplayName("Random implementation throwing SecurityException propagates")
    void getRandomServerPort_throwsSecurityException() throws Exception {
        Random badRandom = new Random() {

            @Override
            public int nextInt(int bound) {
                throw new SecurityException("security breach");
            }
        };
        injectRandom(badRandom);
        assertThrows(SecurityException.class, RandomUtil::getRandomServerPort, "The SecurityException should propagate unchanged");
    }

    @Test
    @DisplayName("Null Random instance leads to NullPointerException")
    void getRandomServerPort_nullRandom() throws Exception {
        injectRandom(null);
        assertThrows(NullPointerException.class, RandomUtil::getRandomServerPort, "Calling with a null Random should throw NPE");
    }

    @Test
    @DisplayName("Typical usage: value always within range")
    void getRandomServerPort_typicalValue() {
        int port = RandomUtil.getRandomServerPort();
        assertTrue(port >= 1024 && port <= 21023, () -> "Port " + port + " should be within [1024,21023]");
    }

    @Test
    @DisplayName("1000 successive calls stay inside the valid range")
    void getRandomServerPort_1000CallsInRange() {
        for (int i = 0; i < 1000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue(port >= 1024 && port <= 21023, "Call " + i + " produced out‑of‑range port " + port);
        }
    }

    @Test
    @DisplayName("At least one pair of consecutive calls differ in a tight loop")
    void getRandomServerPort_consecutiveDiffer() {
        int previous = RandomUtil.getRandomServerPort();
        boolean foundDifferent = false;
        for (int i = 0; i < 99; i++) {
            int current = RandomUtil.getRandomServerPort();
            if (current != previous) {
                foundDifferent = true;
                break;
            }
            previous = current;
        }
        assertTrue(foundDifferent, "In 100 invocations at least one consecutive pair should differ, proving new randomness");
    }

    @Test
    @DisplayName("Concurrent invocations from many threads stay within range and throw no exception")
    void getRandomServerPort_concurrentAccess() throws Exception {
        final int threadCount = 20;
        final int callsPerThread = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<List<Integer>>> futures = new ArrayList<>();
        Callable<List<Integer>> task = () -> {
            List<Integer> ports = new ArrayList<>(callsPerThread);
            for (int i = 0; i < callsPerThread; i++) {
                ports.add(RandomUtil.getRandomServerPort());
            }
            return ports;
        };
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(task));
        }
        // Collect results and verify
        for (Future<List<Integer>> f : futures) {
            // re‑throws any exception from the task
            List<Integer> ports = f.get();
            for (int port : ports) {
                assertTrue(port >= 1024 && port <= 21023, () -> "Concurrent port " + port + " out of range");
            }
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not shut down in time");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("boundaryProvider")
    @DisplayName("Parameterized boundary checks")
    void getRandomServerPort_parameterizedBoundary(int randomValue, int expectedPort, String description) throws Exception {
        Random custom = new Random() {

            @Override
            public int nextInt(int bound) {
                assertEquals(20000, bound);
                return randomValue;
            }
        };
        injectRandom(custom);
        int actual = RandomUtil.getRandomServerPort();
        assertEquals(expectedPort, actual, "Port mismatch for " + description);
    }
}