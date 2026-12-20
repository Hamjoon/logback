package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.boolex.EventEvaluator;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getToList_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete test implementation of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for this test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Return a mock – the actual content of the pattern is irrelevant for getToList()
            @SuppressWarnings("unchecked")
            PatternLayoutBase<String> mock = mock(PatternLayoutBase.class);
            // Store the pattern string in the mock's toString() for possible debugging
            when(mock.toString()).thenReturn("PatternLayoutBase[" + toPattern + "]");
            return mock;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            @SuppressWarnings("unchecked")
            Layout<String> mock = mock(Layout.class);
            return mock;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        appender = null;
    }

    @Test
    @DisplayName("getToList() returns an empty list for a newly created appender")
    void getToListInitiallyEmpty() {
        // given
        // (appender already created in @BeforeEach)
        // when
        List<PatternLayoutBase<String>> toList = appender.getToList();
        // then
        assertNotNull(toList, "The returned list should never be null");
        assertTrue(toList.isEmpty(), "A newly created appender should have an empty 'to' list");
    }

    @Test
    @DisplayName("getToList() returns the same mutable list instance")
    void getToListIsMutableAndConsistent() {
        // given
        List<PatternLayoutBase<String>> firstCall = appender.getToList();
        assertNotNull(firstCall, "First call must not return null");
        // when
        PatternLayoutBase<String> mockPattern = mock(PatternLayoutBase.class);
        firstCall.add(mockPattern);
        // then
        List<PatternLayoutBase<String>> secondCall = appender.getToList();
        assertSame(firstCall, secondCall, "Subsequent calls should return the same list instance");
        assertEquals(1, secondCall.size(), "The list should contain the element that was added");
        assertSame(mockPattern, secondCall.get(0), "The stored element should be the one that was added");
    }

    @Test
    @DisplayName("addTo() stores multiple patterns preserving insertion order")
    void addMultiplePatternsPreserveOrder() {
        // add three distinct patterns
        appender.addTo("%logger");
        appender.addTo("%msg");
        appender.addTo("%thread");
        List<PatternLayoutBase<String>> list = appender.getToList();
        assertEquals(3, list.size(), "List should contain three elements");
        // The mock's toString() contains the pattern, allowing a cheap verification
        assertEquals("PatternLayoutBase[%logger]", list.get(0).toString());
        assertEquals("PatternLayoutBase[%msg]", list.get(1).toString());
        assertEquals("PatternLayoutBase[%thread]", list.get(2).toString());
    }

    @Test
    @DisplayName("addTo() allows duplicate patterns")
    void addDuplicatePatterns() {
        appender.addTo("%logger");
        // duplicate
        appender.addTo("%logger");
        List<PatternLayoutBase<String>> list = appender.getToList();
        assertEquals(2, list.size(), "Duplicate patterns should result in two distinct entries");
        assertEquals("PatternLayoutBase[%logger]", list.get(0).toString());
        assertEquals("PatternLayoutBase[%logger]", list.get(1).toString());
        assertNotSame(list.get(0), list.get(1), "Each call to addTo should create a new object");
    }

    @Test
    @DisplayName("addTo(\"\") throws IllegalArgumentException and leaves list unchanged")
    void addEmptyPatternThrows() {
        List<PatternLayoutBase<String>> before = new ArrayList<>(appender.getToList());
        Executable call = () -> appender.addTo("");
        assertThrows(IllegalArgumentException.class, call, "Adding an empty pattern should raise IllegalArgumentException");
        // verify list unchanged
        assertEquals(before, appender.getToList(), "The internal list must remain unchanged after a failed addTo");
    }

    @Test
    @DisplayName("addTo(null) throws IllegalArgumentException and leaves list unchanged")
    void addNullPatternThrows() {
        List<PatternLayoutBase<String>> before = new ArrayList<>(appender.getToList());
        Executable call = () -> appender.addTo(null);
        assertThrows(IllegalArgumentException.class, call, "Adding a null pattern should raise IllegalArgumentException");
        assertEquals(before, appender.getToList(), "The internal list must remain unchanged after a failed addTo");
    }

    @Test
    @DisplayName("External modification via returned list is reflected in subsequent calls")
    void externalModificationIsReflected() {
        List<PatternLayoutBase<String>> external = appender.getToList();
        PatternLayoutBase<String> mock = mock(PatternLayoutBase.class);
        external.add(mock);
        List<PatternLayoutBase<String>> later = appender.getToList();
        assertSame(external, later, "Returned list should be the actual internal list");
        assertEquals(1, later.size(), "External addition must be visible");
        assertSame(mock, later.get(0));
    }

    @Test
    @DisplayName("Clearing the list obtained from getToList() clears the internal collection")
    void clearReturnedListClearsInternal() {
        appender.addTo("%logger");
        assertFalse(appender.getToList().isEmpty(), "Pre‑condition: list should contain an element");
        List<PatternLayoutBase<String>> returned = appender.getToList();
        returned.clear();
        assertTrue(appender.getToList().isEmpty(), "Clearing the returned list must clear the internal list");
    }

    @Test
    @DisplayName("List content survives start() and stop() lifecycle calls")
    void listSurvivesStartStop() {
        appender.addTo("%logger");
        List<PatternLayoutBase<String>> before = new ArrayList<>(appender.getToList());
        appender.start();
        appender.stop();
        List<PatternLayoutBase<String>> after = appender.getToList();
        assertEquals(before.size(), after.size(), "Size must be unchanged after start/stop");
        assertEquals(before.get(0).toString(), after.get(0).toString(), "Element must be the same after start/stop");
    }

    @Test
    @DisplayName("Empty list remains empty after start() and stop()")
    void emptyListUnchangedByLifecycle() {
        assertTrue(appender.getToList().isEmpty(), "Pre‑condition: list is empty");
        appender.start();
        appender.stop();
        assertTrue(appender.getToList().isEmpty(), "Empty list must stay empty after lifecycle");
    }

    @Test
    @DisplayName("Concurrent reads of getToList() while addTo() is executed do not throw CME")
    @Execution(ExecutionMode.CONCURRENT)
    void concurrentReadWhileAdding() throws Exception {
        final int iterations = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>(null);
        // Thread 1 – repeatedly adds a pattern
        Runnable adder = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    appender.addTo("%logger" + i);
                }
            } catch (Throwable t) {
                error.set(t);
            }
        };
        // Thread 2 – repeatedly reads the list
        Runnable reader = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    // The call must never throw ConcurrentModificationException
                    List<PatternLayoutBase<String>> list = appender.getToList();
                    // Access size to force iteration over the internal structure
                    int size = list.size();
                    // No further assertions – we only care about the absence of exceptions
                    assertTrue(size >= 0);
                }
            } catch (Throwable t) {
                error.set(t);
            }
        };
        executor.submit(adder);
        executor.submit(reader);
        // Release both threads
        startLatch.countDown();
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Threads should finish within timeout");
        // If any thread captured an exception, re‑throw it to fail the test
        if (error.get() != null) {
            fail("Concurrent access caused exception: " + error.get());
        }
        // After all additions, the list size should be exactly 'iterations'
        assertEquals(iterations, appender.getToList().size(), "All addTo calls should have been recorded");
    }
}