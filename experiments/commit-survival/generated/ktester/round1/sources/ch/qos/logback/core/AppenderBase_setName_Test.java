package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

class AppenderBase_setName_Test {

    private TestAppender appender;

    /**
     * Simple concrete subclass used only for testing the setter/getter.
     */
    private static class TestAppender extends AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for the setName test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary but keeps the pattern
        appender = null;
    }

    private static Stream<Arguments> provideSimpleNames() {
        return Stream.of(Arguments.of("SimpleAppender", "SimpleAppender"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null));
    }

    @Test
    void setName_assignsProvidedValue() {
        // given
        String expectedName = "myAppender";
        // when
        appender.setName(expectedName);
        // then
        assertEquals(expectedName, appender.getName(), "Appender name should be the value supplied to setName");
    }

    @Test
    void setName_allowsNullValue() {
        // given
        String expectedName = null;
        // when
        appender.setName(expectedName);
        // then
        assertNull(appender.getName(), "Appender name should be null when setName is called with null");
    }

    @Test
    void setName_overwritesPreviousValue() {
        // given
        appender.setName("FirstName");
        // when
        appender.setName("SecondName");
        // then
        assertEquals("SecondName", appender.getName(), "The second call to setName should overwrite the first value");
    }

    @Test
    void setName_idempotentWhenSameValue() {
        // given
        appender.setName("Idempotent");
        // when
        appender.setName("Idempotent");
        // then
        assertEquals("Idempotent", appender.getName(), "Setting the same value twice must leave the name unchanged");
    }

    @Test
    void setName_acceptsWhitespaceOnlyString() {
        String ws = "   ";
        appender.setName(ws);
        assertEquals(ws, appender.getName(), "Whitespace‑only string must be stored unchanged");
    }

    @Test
    void setName_handlesVeryLongString() {
        String longName = "x".repeat(10_000);
        appender.setName(longName);
        assertEquals(longName, appender.getName(), "The full long string should be stored without truncation");
        assertEquals(10_000, appender.getName().length(), "Length of stored name must match the input length");
    }

    @Test
    void setName_preservesSpecialCharacters() {
        String special = "Name\nWith\tTabs\rCarriageReturn";
        appender.setName(special);
        assertEquals(special, appender.getName(), "Special characters must be preserved exactly");
    }

    @Test
    void setName_whileStartedDoesNotAffectStartedFlag() {
        // start the appender – this sets started = true
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started before setName");
        // change the name
        appender.setName("NoEffectOnStarted");
        // verify name and that started flag is still true
        assertEquals("NoEffectOnStarted", appender.getName(), "Name must be updated even when appender is started");
        assertTrue(appender.isStarted(), "setName must not modify the started flag");
    }

    @Test
    void setName_multipleLifecycleChanges() {
        // before any lifecycle change
        appender.setName("BeforeStart");
        assertEquals("BeforeStart", appender.getName());
        // start, then change name
        appender.start();
        assertTrue(appender.isStarted());
        appender.setName("AfterStart");
        assertEquals("AfterStart", appender.getName());
        // stop, then change name again
        appender.stop();
        assertFalse(appender.isStarted());
        appender.setName("FinalName");
        assertEquals("FinalName", appender.getName(), "Name must be mutable throughout the lifecycle");
    }

    @Test
    void setName_concurrentUpdatesResultInOneOfTheValues() throws Exception {
        final String[] names = { "ThreadA", "ThreadB" };
        final CountDownLatch ready = new CountDownLatch(2);
        final CountDownLatch start = new CountDownLatch(1);
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            for (String n : names) {
                executor.submit(() -> {
                    // signal that this thread is ready
                    ready.countDown();
                    try {
                        // wait for the go‑signal
                        start.await();
                    } catch (InterruptedException ignored) {
                    }
                    appender.setName(n);
                });
            }
            // Wait until both threads are ready
            assertTrue(ready.await(5, TimeUnit.SECONDS), "Threads did not become ready in time");
            // Release both threads simultaneously
            start.countDown();
            // Give them a moment to finish
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Threads did not finish in time");
        } finally {
            executor.shutdownNow();
        }
        String resultingName = appender.getName();
        assertTrue(resultingName.equals("ThreadA") || resultingName.equals("ThreadB"), "Resulting name must be one of the concurrently set values, got: " + resultingName);
    }

    @Test
    void setName_assignsProvidedValue_explicit() {
        // given
        String expectedName = "myAppender";
        // when
        appender.setName(expectedName);
        // then
        assertEquals(expectedName, appender.getName(), "Appender name should be the value supplied to setName");
    }

    @Test
    void setName_allowsNullValue_explicit() {
        // given
        String expectedName = null;
        // when
        appender.setName(expectedName);
        // then
        assertNull(appender.getName(), "Appender name should be null when setName is called with null");
    }
}
