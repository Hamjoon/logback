package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

class RandomUtil_getRandomServerPort_Test {

    /* -------------------------------------------------------------
     *  Test fixture handling for the private static Random field
     * ------------------------------------------------------------- */
    private static Field randomField;

    @BeforeAll
    static void setupBeforeAll()throws Exception {
        // Obtain a reference to the private static field once.
        randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the original Random instance is restored after each test.
        // (Only tests that change the field will restore it themselves,
        //  but this is a safety net in case a test forgets.)
        try {
            // a fresh instance – the exact value is irrelevant.
            Random original = new Random();
            randomField.set(null, original);
        } catch (IllegalAccessException ignored) {
        }
    }

    /**
     * Replace the private static Random with the supplied instance.
     */
    private void setRandom(Random newRandom) throws IllegalAccessException {
        randomField.set(null, newRandom);
    }

    /**
     * Retrieve the current Random instance (used for restoring).
     */
    private Random getCurrentRandom() throws IllegalAccessException {
        return (Random) randomField.get(null);
    }

    @Test
    void getRandomServerPort_ShouldReturnValueWithinValidRange() {
        // Arrange
        // first non‑reserved port
        final int lowerBound = 1024;
        // exclusive upper bound
        final int upperBound = 1024 + 20000;
        // Act & Assert
        for (int i = 0; i < 1_000; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue(port >= lowerBound, () -> "Port " + port + " is below the lower bound of " + lowerBound);
            assertTrue(port < upperBound, () -> "Port " + port + " is above or equal to the upper bound of " + upperBound);
        }
    }

    @Test
    void getRandomServerPort_ShouldProduceDifferentValuesOverMultipleInvocations() {
        // Arrange
        Set<Integer> observedPorts = new HashSet<>();
        // Act
        for (int i = 0; i < 500; i++) {
            observedPorts.add(RandomUtil.getRandomServerPort());
        }
        // Assert
        // With a uniform distribution over 20,000 possible values, seeing only a single
        // distinct value in 500 draws is astronomically unlikely; we therefore assert
        // that we observed more than one distinct port.
        assertTrue(observedPorts.size() > 1, () -> "Expected more than one distinct port, but only observed " + observedPorts.size());
    }

    /* -------------------------------------------------------------
     *  Deterministic seed / forced values via custom Random
     * ------------------------------------------------------------- */
    @Test
    void getRandomServerPort_ForceZero_ReturnsLowestPort() throws Exception {
        // Custom Random that always returns 0 for nextInt(bound)
        Random stub = new Random() {

            @Override
            public int nextInt(int bound) {
                // forces the minimum value
                return 0;
            }
        };
        Random original = getCurrentRandom();
        try {
            setRandom(stub);
            int port = RandomUtil.getRandomServerPort();
            assertEquals(1024, port, "When Random.nextInt returns 0, the method should return 1024.");
        } finally {
            // restore original Random
            setRandom(original);
        }
    }

    @Test
    void getRandomServerPort_ForceMax_ReturnsHighestPort() throws Exception {
        // Custom Random that always returns 19999 (max bound - 1)
        Random stub = new Random() {

            @Override
            public int nextInt(int bound) {
                // 19999 for bound 20000
                return bound - 1;
            }
        };
        Random original = getCurrentRandom();
        try {
            setRandom(stub);
            int port = RandomUtil.getRandomServerPort();
            assertEquals(1024 + 19999, port, "When Random.nextInt returns 19999, the method should return 21023.");
        } finally {
            setRandom(original);
        }
    }

    @Test
    void getRandomServerPort_ForceMiddle_ReturnsCorrectPort() throws Exception {
        // Custom Random that returns a fixed middle value (5000)
        Random stub = new Random() {

            @Override
            public int nextInt(int bound) {
                return 5000;
            }
        };
        Random original = getCurrentRandom();
        try {
            setRandom(stub);
            int port = RandomUtil.getRandomServerPort();
            assertEquals(5000 + 1024, port, "When Random.nextInt returns 5000, the method should return 6024.");
        } finally {
            setRandom(original);
        }
    }

    /* -------------------------------------------------------------
     *  Exception propagation test
     * ------------------------------------------------------------- */
    @Test
    void getRandomServerPort_WhenRandomThrows_PropagatesException() throws Exception {
        Random throwingRandom = new Random() {

            @Override
            public int nextInt(int bound) {
                throw new IllegalStateException("forced");
            }
        };
        Random original = getCurrentRandom();
        try {
            setRandom(throwingRandom);
            assertThrows(IllegalStateException.class, RandomUtil::getRandomServerPort, "The IllegalStateException from Random.nextInt should propagate.");
        } finally {
            setRandom(original);
        }
    }

    /* -------------------------------------------------------------
     *  Null Random field test
     * ------------------------------------------------------------- */
    @Test
    void getRandomServerPort_WithNullRandom_ThrowsNullPointerException() throws Exception {
        Random original = getCurrentRandom();
        try {
            setRandom(null);
            assertThrows(NullPointerException.class, RandomUtil::getRandomServerPort, "Calling the method with a null Random should throw NPE.");
        } finally {
            // Restore a functional Random to avoid affecting other tests.
            setRandom(original);
        }
    }

    /* -------------------------------------------------------------
     *  Concurrency safety test
     * ------------------------------------------------------------- */
    @Test
    void getRandomServerPort_ConcurrentInvocations_AllValuesInRange() throws Exception {
        final int threadCount = 20;
        final int callsPerThread = 500;
        final int lowerBound = 1024;
        // exclusive
        final int upperBound = 1024 + 20000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<List<Integer>>> futures = new ArrayList<>();
        // Submit tasks
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                List<Integer> ports = new ArrayList<>(callsPerThread);
                for (int j = 0; j < callsPerThread; j++) {
                    ports.add(RandomUtil.getRandomServerPort());
                }
                return ports;
            }));
        }
        // Collect results and verify
        Set<Integer> allPorts = new HashSet<>();
        for (Future<List<Integer>> f : futures) {
            // rethrows any exception from the task
            List<Integer> ports = f.get();
            for (int p : ports) {
                assertTrue(p >= lowerBound, () -> "Port " + p + " is below the lower bound of " + lowerBound);
                assertTrue(p < upperBound, () -> "Port " + p + " is above or equal to the upper bound of " + upperBound);
                allPorts.add(p);
            }
        }
        // Simple sanity check: we should have observed more than one distinct value.
        assertTrue(allPorts.size() > 1, () -> "Expected more than one distinct port across threads, but observed only " + allPorts.size());
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time.");
    }

    /* -------------------------------------------------------------
     *  Deterministic seed via reflection (alternative approach)
     * ------------------------------------------------------------- */
    @Test
    void getRandomServerPort_DeterministicSeed_MinimumPort() throws Exception {
        // Seed 0 guarantees the first nextInt(20000) is 0 for java.util.Random.
        Random seededRandom = new Random(0L);
        Random original = getCurrentRandom();
        try {
            setRandom(seededRandom);
            int port = RandomUtil.getRandomServerPort();
            assertEquals(1024, port, "With seed 0, the first nextInt(20000) should be 0, yielding port 1024.");
        } finally {
            setRandom(original);
        }
    }

    @Test
    void getRandomServerPort_DeterministicSeed_MaximumPort() throws Exception {
        // Find a seed that makes the first nextInt(20000) return 19999.
        // Instead of searching, we use a custom Random subclass for clarity.
        Random maxStub = new Random() {

            @Override
            public int nextInt(int bound) {
                // 19999
                return bound - 1;
            }
        };
        Random original = getCurrentRandom();
        try {
            setRandom(maxStub);
            int port = RandomUtil.getRandomServerPort();
            assertEquals(1024 + 19999, port, "Custom Random returns bound-1, so port should be 21023.");
        } finally {
            setRandom(original);
        }
    }
}