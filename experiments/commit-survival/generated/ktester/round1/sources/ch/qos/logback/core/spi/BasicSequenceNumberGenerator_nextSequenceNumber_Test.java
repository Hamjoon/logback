package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BasicSequenceNumberGenerator_nextSequenceNumber_Test{

    private BasicSequenceNumberGenerator generator;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise for this test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        generator = new BasicSequenceNumberGenerator();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        generator = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void shouldReturnIncrementingSequenceNumbers() {
        // given – a freshly created generator (handled in @BeforeEach)

        // when
        long first = generator.nextSequenceNumber();
        long second = generator.nextSequenceNumber();
        long third = generator.nextSequenceNumber();

        // then
        assertEquals(1L, first, "The first call should return 1");
        assertEquals(2L, second, "The second call should return 2");
        assertEquals(3L, third, "The third call should return 3");
    }

    @Test
    void shouldContinueIncrementingAfterMultipleCalls() {
        // given – a generator that has already produced some numbers
        for (int i = 0; i < 10; i++) {
            generator.nextSequenceNumber(); // advance the counter to 10
        }

        // when
        long next = generator.nextSequenceNumber();

        // then
        assertEquals(11L, next, "After 10 increments the next value should be 11");
    }
}