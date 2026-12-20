package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Random;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RandomUtil_getRandomServerPort_Test {

    /**
     * Reflection handle to the private static {@code Random} field.
     */
    private static Field randomField;

    /**
     * The original Random instance – restored after each test.
     */
    private Random originalRandom;

    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
    }

    @BeforeEach
    void captureOriginalRandom() throws IllegalAccessException {
        originalRandom = (Random) randomField.get(null);
    }

    @AfterEach
    void restoreOriginalRandom() throws IllegalAccessException {
        randomField.set(null, originalRandom);
    }

    /**
     * Replaces the static {@code random} field with the supplied instance.
     *
     * @param replacement the {@link Random} (or mock) to install
     */
    private void setStaticRandom(Random replacement) throws IllegalAccessException {
        randomField.set(null, replacement);
    }

    @Test
    @DisplayName("getRandomServerPort() returns values within expected range and varies across calls")
    void testRandomServerPortRangeAndVariability() {
        final int MIN_PORT = 1024;
        // 21023
        final int MAX_PORT = 1024 + 20000 - 1;
        // Collect a sample of returned ports.
        Set<Integer> observedPorts = new HashSet<>();
        // Perform enough iterations to make it extremely unlikely that
        // we would see only a single value if the method were truly random.
        int iterations = 1_000;
        for (int i = 0; i < iterations; i++) {
            int port = RandomUtil.getRandomServerPort();
            // Verify the bounds.
            assertTrue(port >= MIN_PORT, () -> "Port " + port + " is below the minimum allowed value of " + MIN_PORT);
            assertTrue(port <= MAX_PORT, () -> "Port " + port + " exceeds the maximum allowed value of " + MAX_PORT);
            observedPorts.add(port);
        }
        // Ensure we observed more than one distinct port.
        assertTrue(observedPorts.size() > 1, "Expected more than one distinct port value across " + iterations + " calls, but only " + observedPorts.size() + " unique value(s) were observed.");
    }

    @Test
    @DisplayName("lowerBound – stub Random.nextInt(20000) to 0 → port = 1024")
    void lowerBound() throws IllegalAccessException {
        // Arrange: mock Random to always return 0 for nextInt(20000)
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt(20000)).thenReturn(0);
        setStaticRandom(mockRandom);
        // Act
        int port = RandomUtil.getRandomServerPort();
        // Assert
        assertEquals(1024, port, "When Random.nextInt returns 0, the port should be the minimum (1024).");
    }

    @Test
    @DisplayName("upperBound – stub Random.nextInt(20000) to 19999 → port = 21023")
    void upperBound() throws IllegalAccessException {
        // Arrange: mock Random to always return 19999
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt(20000)).thenReturn(19999);
        setStaticRandom(mockRandom);
        // Act
        int port = RandomUtil.getRandomServerPort();
        // Assert
        assertEquals(21023, port, "When Random.nextInt returns 19999, the port should be the maximum (21023).");
    }

    @Test
    @DisplayName("midValue – stub Random.nextInt(20000) to 10000 → port = 11024")
    void midValue() throws IllegalAccessException {
        // Arrange: mock Random to always return 10000
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt(20000)).thenReturn(10000);
        setStaticRandom(mockRandom);
        // Act
        int port = RandomUtil.getRandomServerPort();
        // Assert
        assertEquals(11024, port, "When Random.nextInt returns 10000, the port should be 10000 + 1024 = 11024.");
    }

    @Test
    @DisplayName("deterministicSeedConsistency – fixed seed yields a predictable sequence")
    void deterministicSeedConsistency() throws IllegalAccessException {
        // Arrange: replace the static Random with one that has a known seed
        long seed = 12345L;
        Random seededRandom = new Random(seed);
        setStaticRandom(seededRandom);
        // Compute the expected sequence using a separate Random with the same seed
        Random verifier = new Random(seed);
        int expected1 = 1024 + verifier.nextInt(20000);
        int expected2 = 1024 + verifier.nextInt(20000);
        int expected3 = 1024 + verifier.nextInt(20000);
        // Act: invoke three times
        int actual1 = RandomUtil.getRandomServerPort();
        int actual2 = RandomUtil.getRandomServerPort();
        int actual3 = RandomUtil.getRandomServerPort();
        // Assert: the three values match the pre‑computed expectations
        assertAll(() -> assertEquals(expected1, actual1, "First call mismatch"), () -> assertEquals(expected2, actual2, "Second call mismatch"), () -> assertEquals(expected3, actual3, "Third call mismatch"));
    }

    @Test
    @DisplayName("nullRandomField – setting static Random to null should throw NPE")
    void nullRandomField() throws IllegalAccessException {
        // Arrange: set the static field to null
        setStaticRandom(null);
        // Act & Assert
        assertThrows(NullPointerException.class, RandomUtil::getRandomServerPort, "Calling getRandomServerPort with a null Random should throw NullPointerException.");
    }

    @Test
    @DisplayName("rangeValidityMultipleCalls – many real‑random invocations stay within bounds")
    void rangeValidityMultipleCalls() {
        final int MIN_PORT = 1024;
        // 21023
        final int MAX_PORT = 1024 + 20000 - 1;
        final int ITERATIONS = 10_000;
        Set<Integer> observed = new HashSet<>();
        for (int i = 0; i < ITERATIONS; i++) {
            int port = RandomUtil.getRandomServerPort();
            assertTrue(port >= MIN_PORT, () -> "Port " + port + " is below the minimum allowed value of " + MIN_PORT);
            assertTrue(port <= MAX_PORT, () -> "Port " + port + " exceeds the maximum allowed value of " + MAX_PORT);
            observed.add(port);
        }
        // The test is not about randomness quality, just that we see at least two different ports.
        assertTrue(observed.size() > 1, "Expected more than one distinct port value across " + ITERATIONS + " calls.");
    }
}
