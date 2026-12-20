package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;

class UnsynchronizedAppenderBase_setName_Test {

    private TestAppender<Object> appender;

    /* --------------------------------------------------- *
     *  Minimal concrete subclass used only for testing.   *
     * --------------------------------------------------- */
    private static class TestAppender<E> extends UnsynchronizedAppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op – not needed for setName tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance before each test.
        appender = new TestAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        appender = null;
    }

    /**
     * Provides a stream of name values together with a short description.
     * The expected behaviour is that {@code getName()} returns the exact same value
     * that was supplied to {@code setName()}.
     */
    private static Stream<Arguments> simpleNameProvider() {
        return Stream.of(Arguments.of("MyAppender", "Typical non‑null name"), Arguments.of("", "Empty string"), Arguments.of("   ", "String consisting of three spaces"), Arguments.of("!@#$%^&*()_+[]{}|;:',.<>/?`~", "Special characters"), Arguments.of("テスト🚀", "Unicode characters and emoji"), Arguments.of("Line1\nLine2\tTabbed", "Control characters (newline & tab)"));
    }

    @Test
    void setName_assignsGivenName() {
        // given
        String expectedName = "myAppender";
        // when
        appender.setName(expectedName);
        // then
        assertEquals(expectedName, appender.getName(), "The name set via setName should be returned by getName");
    }

    @Test
    void setName_allowsNullValue() {
        // given
        String expectedName = null;
        // when
        appender.setName(expectedName);
        // then
        assertNull(appender.getName(), "Setting the name to null should result in a null value from getName");
    }

    @Test
    void setName_overwritesPreviousValue() {
        // given
        appender.setName("firstName");
        // when
        String newName = "secondName";
        appender.setName(newName);
        // then
        assertEquals(newName, appender.getName(), "Subsequent calls to setName should overwrite the previous name");
    }

    @ParameterizedTest(name = "[{index}] setName(''{0}'') – {1}")
    @MethodSource("simpleNameProvider")
    void setName_variousInputs(String name, String description) {
        // when
        appender.setName(name);
        // then
        assertEquals(name, appender.getName(), "Getter should return the exact value that was set (" + description + ")");
    }

    @Test
    void getName_beforeAnySet_returnsNull() {
        // No call to setName()
        assertNull(appender.getName(), "Before any call to setName the name should be null");
    }

    @Test
    void setName_longString_5kCharacters() {
        String longString = "X".repeat(5_000);
        appender.setName(longString);
        assertEquals(longString, appender.getName(), "A 5,000‑character string should be stored unchanged");
    }

    @Test
    void setName_veryLongString_100kCharacters() {
        String veryLong = "X".repeat(100_000);
        appender.setName(veryLong);
        assertEquals(veryLong, appender.getName(), "A 100,000‑character string should be stored unchanged");
    }

    @Test
    void setName_idempotentSameValue() {
        String value = "RepeatedName";
        appender.setName(value);
        // second identical call
        appender.setName(value);
        assertEquals(value, appender.getName(), "Calling setName twice with the same value should leave the name unchanged");
    }

    @Test
    void setName_lifecycleStartStopDoesNotChangeName() {
        String name = "StartedAppender";
        appender.setName(name);
        // inherited implementation – safe for test
        appender.start();
        appender.stop();
        assertEquals(name, appender.getName(), "The name must survive start() and stop() calls");
    }

    @Test
    void setName_usingSystemProperty() {
        String sysName = System.getProperty("user.name");
        appender.setName(sysName);
        assertEquals(sysName, appender.getName(), "The name set from a system property should be returned unchanged");
    }

    @Test
    void setName_concurrentCalls_resultIsOneOfTheValues() throws InterruptedException {
        final String nameA = "ConcurrentA";
        final String nameB = "ConcurrentB";
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Runnable taskA = () -> {
            ready.countDown();
            try {
                start.await();
            } catch (InterruptedException ignored) {
            }
            appender.setName(nameA);
        };
        Runnable taskB = () -> {
            ready.countDown();
            try {
                start.await();
            } catch (InterruptedException ignored) {
            }
            appender.setName(nameB);
        };
        exec.submit(taskA);
        exec.submit(taskB);
        // Wait until both threads are ready, then let them run simultaneously.
        ready.await();
        start.countDown();
        exec.shutdown();
        assertTrue(exec.awaitTermination(5, TimeUnit.SECONDS), "Threads should finish within timeout");
        String finalName = appender.getName();
        assertTrue(nameA.equals(finalName) || nameB.equals(finalName), "Final name must be one of the values set concurrently");
    }

    @Test
    void setName_visibilityAcrossThreads() throws Exception {
        final String newName = "Mutable";
        // Writer thread
        Thread writer = new Thread(() -> appender.setName(newName));
        // Reader thread – reads after a tiny pause
        Callable<String> readerTask = () -> {
            // Small sleep to increase chance that writer has already set the value
            Thread.sleep(10);
            return appender.getName();
        };
        ExecutorService exec = Executors.newSingleThreadExecutor();
        writer.start();
        // ensure write happens before we submit the read
        writer.join();
        Future<String> readFuture = exec.submit(readerTask);
        String readValue = readFuture.get(1, TimeUnit.SECONDS);
        exec.shutdownNow();
        assertEquals(newName, readValue, "Reader thread must see the value written by the writer thread because the field is volatile");
    }
}
