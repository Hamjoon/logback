package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Filter_setName_Test {

    private Filter<String> filter;

    /**
     * Concrete implementation of the abstract Filter for testing purposes
     */
    private static class TestFilter extends Filter<String> {

        @Override
        public FilterReply decide(String event) {
            // Simple neutral reply – the behaviour of decide is irrelevant for setName tests
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh filter before each test
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guarantee isolation between tests
        filter = null;
    }

    // ---------- group: setName - basic functionality ----------
    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("MyFilter", "MyFilter", "Set a regular non‑empty name and verify that getName() returns the same value."), Arguments.of("", "", "Set an empty string as the name and verify that getName() returns an empty string."), Arguments.of(null, null, "Set the name to null and verify that getName() returns null (the method should accept null without throwing)."));
    }

    // ---------- group: setName - whitespace handling ----------
    static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of("   leading and trailing   ", "   leading and trailing   ", "Preserve leading and trailing spaces."), Arguments.of("\t\t\t", "\t\t\t", "Preserve a string consisting solely of tab characters."), Arguments.of("\nNewLine", "\nNewLine", "Preserve a string that starts with a newline character."));
    }

    @Test
    @DisplayName("setName should store the provided name and getName should return it")
    void testSetNameStoresName() {
        // given
        String expectedName = "myCustomFilter";
        // when
        filter.setName(expectedName);
        // then
        assertEquals(expectedName, filter.getName(), "The name set via setName should be returned by getName");
    }

    @Test
    @DisplayName("setName should accept null values without throwing")
    void testSetNameAcceptsNull() {
        // given
        String expectedName = null;
        // when
        filter.setName(expectedName);
        // then
        assertNull(filter.getName(), "When null is passed to setName, getName should return null");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicFunctionalityProvider")
    @DisplayName("setName - basic functionality")
    void testBasicFunctionality(String input, String expected, String description) {
        filter.setName(input);
        assertEquals(expected, filter.getName(), description);
    }

    @Test
    @DisplayName("setName - overwrite previous value")
    void testOverwriteName() {
        filter.setName("FirstName");
        filter.setName("SecondName");
        assertEquals("SecondName", filter.getName(), "The second call to setName should overwrite the first value.");
    }

    // ---------- group: setName - side‑effects verification ----------
    @Test
    @DisplayName("setName should not start the filter (side‑effects verification)")
    void testSetNameDoesNotStartFilter() {
        filter.setName("SideEffectTest");
        assertFalse(filter.isStarted(), "After calling setName, the filter's started flag must remain false.");
    }

    // ---------- group: setName - special characters ----------
    @Test
    @DisplayName("setName with a variety of punctuation and special symbols")
    void testSpecialCharacters() {
        String special = "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~";
        filter.setName(special);
        assertEquals(special, filter.getName(), "The name containing special characters must be stored unchanged.");
    }

    // ---------- group: setName - Unicode characters ----------
    @Test
    @DisplayName("setName with non‑ASCII Unicode characters and an emoji")
    void testUnicodeCharacters() {
        String unicode = "过滤器测试🚀";
        filter.setName(unicode);
        assertEquals(unicode, filter.getName(), "Unicode and emoji characters must be preserved.");
    }

    // ---------- group: setName - extremely long name ----------
    @Test
    @DisplayName("setName with an extremely long string (10,000 characters)")
    void testExtremelyLongName() {
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        filter.setName(longName);
        assertEquals(longName, filter.getName(), "The long name should be stored and returned without truncation.");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("whitespaceProvider")
    @DisplayName("setName - whitespace handling")
    void testWhitespaceHandling(String input, String expected, String description) {
        filter.setName(input);
        assertEquals(expected, filter.getName(), description);
    }

    // ---------- group: setName - idempotent set ----------
    @Test
    @DisplayName("setName called twice with the same value should be idempotent")
    void testIdempotentSet() {
        filter.setName("SameName");
        filter.setName("SameName");
        assertEquals("SameName", filter.getName(), "Calling setName twice with the same value must leave the name unchanged.");
    }

    // ---------- group: setName - lifecycle interaction ----------
    @Test
    @DisplayName("setName after filter.start() should keep the filter started")
    void testSetNameAfterStart() {
        // puts the filter into started state
        filter.start();
        assertTrue(filter.isStarted(), "Pre‑condition: filter must be started.");
        filter.setName("AfterStart");
        assertAll(() -> assertTrue(filter.isStarted(), "Filter must remain started after setName."), () -> assertEquals("AfterStart", filter.getName(), "Name must be updated correctly."));
    }

    @Test
    @DisplayName("setName after filter.stop() should keep the filter stopped")
    void testSetNameAfterStop() {
        filter.start();
        // puts the filter into stopped state
        filter.stop();
        assertFalse(filter.isStarted(), "Pre‑condition: filter must be stopped.");
        filter.setName("AfterStop");
        assertAll(() -> assertFalse(filter.isStarted(), "Filter must remain stopped after setName."), () -> assertEquals("AfterStop", filter.getName(), "Name must be updated correctly."));
    }

    // ---------- group: setName - concurrent updates ----------
    @Test
    @DisplayName("Concurrent setName invocations should not corrupt the internal state")
    void testConcurrentSetName() throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        Callable<Void> taskA = () -> {
            // signal ready
            readyLatch.countDown();
            // wait for the start signal
            startLatch.await();
            filter.setName("ThreadA");
            return null;
        };
        Callable<Void> taskB = () -> {
            // signal ready
            readyLatch.countDown();
            // wait for the start signal
            startLatch.await();
            filter.setName("ThreadB");
            return null;
        };
        // Submit both tasks
        Future<Void> futureA = executor.submit(taskA);
        Future<Void> futureB = executor.submit(taskB);
        // Wait until both threads are ready
        readyLatch.await();
        // Release them simultaneously
        startLatch.countDown();
        // Wait for completion
        futureA.get();
        futureB.get();
        executor.shutdownNow();
        String resultingName = filter.getName();
        assertTrue("ThreadA".equals(resultingName) || "ThreadB".equals(resultingName), "After concurrent updates, getName() should be either \"ThreadA\" or \"ThreadB\".");
    }
}