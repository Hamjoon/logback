package ch.qos.logback.core.net;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;
import jakarta.mail.Session;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setDiscriminator_Test {

    private TestSMTPAppender appender;

    @Mock
    private Discriminator<String> mockDiscriminator;

    @Mock
    private Discriminator<String> anotherMockDiscriminator;

    @Mock
    private Layout<String> mockLayout;

    @Mock
    private EventEvaluator<String> mockEvaluator;

    @Mock
    private CyclicBufferTracker<String> mockTracker;

    @Mock
    private Session mockSession;

    /**
     * Concrete subclass used only for testing the base class behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Not required for this test
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Not required for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
        // Populate a few optional dependencies so that the appender is in a
        // consistent state (not strictly required for setDiscriminator, but
        // mirrors realistic usage).
        appender.setLayout(mockLayout);
        appender.setEvaluator(mockEvaluator);
        appender.setCyclicBufferTracker(mockTracker);
        // No need to set a mail Session for the discriminator tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started; safe even if never started.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    @DisplayName("Default discriminator is an instance of DefaultDiscriminator")
    void defaultDiscriminator_isDefaultDiscriminator() {
        // The base class initialises the discriminator field with DefaultDiscriminator.
        Discriminator<String> defaultDisc = appender.getDiscriminator();
        assertNotNull(defaultDisc, "Discriminator should not be null by default");
        assertTrue(defaultDisc instanceof DefaultDiscriminator, "Default discriminator should be of type DefaultDiscriminator");
    }

    @Test
    @DisplayName("setDiscriminator replaces the existing discriminator")
    void setDiscriminator_replacesExistingDiscriminator() {
        // Given: a mock discriminator (mockDiscriminator) that is not the default one.
        assertNotSame(mockDiscriminator, appender.getDiscriminator(), "Pre‑condition: mockDiscriminator must be different from the default");
        // When: the discriminator is set via the public API.
        appender.setDiscriminator(mockDiscriminator);
        // Then: getDiscriminator should return the same instance that was set.
        assertSame(mockDiscriminator, appender.getDiscriminator(), "The discriminator set via setDiscriminator should be returned by getDiscriminator");
    }

    @Test
    @DisplayName("setDiscriminator can be called multiple times with different instances")
    void setDiscriminator_multipleCallsReplaceEachTime() {
        // First assignment
        appender.setDiscriminator(mockDiscriminator);
        assertSame(mockDiscriminator, appender.getDiscriminator(), "First setDiscriminator call should store mockDiscriminator");
        // Second assignment with a different mock
        appender.setDiscriminator(anotherMockDiscriminator);
        assertSame(anotherMockDiscriminator, appender.getDiscriminator(), "Second setDiscriminator call should replace the previous discriminator");
    }

    @Test
    @DisplayName("Assign a non‑null DefaultDiscriminator instance")
    void assignNonNullDefaultDiscriminator() {
        // Create a fresh DefaultDiscriminator (different from the one created by the base class)
        Discriminator<String> newDefault = new DefaultDiscriminator<>();
        appender.setDiscriminator(newDefault);
        assertSame(newDefault, appender.getDiscriminator(), "The discriminator set should be the same instance that was provided");
    }

    @Test
    @DisplayName("Assign a custom discriminator implementation (anonymous class)")
    void assignCustomDiscriminator() {
        Discriminator<String> custom = new DefaultDiscriminator<String>() {

            @Override
            public String getDiscriminatingValue(String event) {
                return "CUSTOM";
            }

            @Override
            public String getKey() {
                return "customKey";
            }
        };
        appender.setDiscriminator(custom);
        assertSame(custom, appender.getDiscriminator(), "Custom discriminator should be stored unchanged");
    }

    @Test
    @DisplayName("Assign null discriminator")
    void assignNullDiscriminator() {
        // Setting null should be allowed – the field becomes null.
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminator(), "Discriminator should be null after setting null");
    }

    @Test
    @DisplayName("Reassign discriminator: default then custom")
    void reassignDiscriminator_initialThenCustom() {
        Discriminator<String> first = new DefaultDiscriminator<>();
        Discriminator<String> second = new DefaultDiscriminator<String>() {

            @Override
            public String getDiscriminatingValue(String event) {
                return "SECOND";
            }

            @Override
            public String getKey() {
                return "secondKey";
            }
        };
        appender.setDiscriminator(first);
        assertSame(first, appender.getDiscriminator(), "First assignment should be stored");
        appender.setDiscriminator(second);
        assertSame(second, appender.getDiscriminator(), "Second assignment should overwrite the first");
    }

    @Test
    @DisplayName("Set discriminator after appender.start()")
    void setDiscriminatorAfterStart() {
        // Provide the minimal configuration that start() expects.
        appender.setSMTPHost("localhost");
        appender.setSMTPPort(25);
        appender.setFrom("test@example.com");
        appender.setSubject("TestSubject");
        // start() may launch background threads; we simply ensure it does not throw.
        assertDoesNotThrow(() -> appender.start(), "Calling start() with minimal configuration should not throw");
        // Now replace the discriminator.
        Discriminator<String> newDisc = new DefaultDiscriminator<String>() {

            @Override
            public String getDiscriminatingValue(String event) {
                return "AFTER_START";
            }

            @Override
            public String getKey() {
                return "afterStartKey";
            }
        };
        appender.setDiscriminator(newDisc);
        assertSame(newDisc, appender.getDiscriminator(), "Discriminator should be replaceable after start()");
    }

    @Test
    @DisplayName("Assign the same discriminator instance twice")
    void assignSameInstanceTwice() {
        Discriminator<String> shared = new DefaultDiscriminator<>();
        appender.setDiscriminator(shared);
        assertSame(shared, appender.getDiscriminator(), "First assignment should store the shared instance");
        // Second call with the exact same reference
        appender.setDiscriminator(shared);
        assertSame(shared, appender.getDiscriminator(), "Second assignment with same instance should leave reference unchanged");
    }

    @Test
    @DisplayName("Concurrent discriminator assignment does not corrupt state")
    void concurrentDiscriminatorAssignment() throws InterruptedException, ExecutionException {
        // Prepare three distinct discriminators.
        Discriminator<String> d1 = new DefaultDiscriminator<>();
        Discriminator<String> d2 = new DefaultDiscriminator<String>() {

            @Override
            public String getDiscriminatingValue(String event) {
                return "D2";
            }

            @Override
            public String getKey() {
                return "d2Key";
            }
        };
        Discriminator<String> d3 = new DefaultDiscriminator<String>() {

            @Override
            public String getDiscriminatingValue(String event) {
                return "D3";
            }

            @Override
            public String getKey() {
                return "d3Key";
            }
        };
        List<Discriminator<String>> candidates = Arrays.asList(d1, d2, d3);
        ExecutorService executor = Executors.newFixedThreadPool(3);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (Discriminator<String> disc : candidates) {
            tasks.add(() -> {
                // ensure all threads start at the same time
                startLatch.await();
                appender.setDiscriminator(disc);
                return null;
            });
        }
        // Submit tasks
        List<Future<Void>> futures = new ArrayList<>();
        for (Callable<Void> task : tasks) {
            futures.add(executor.submit(task));
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion and propagate any unexpected exception.
        for (Future<Void> f : futures) {
            f.get();
        }
        executor.shutdownNow();
        // The final discriminator should be one of the three we supplied.
        Discriminator<String> finalDisc = appender.getDiscriminator();
        assertTrue(candidates.contains(finalDisc), "After concurrent assignments the final discriminator should be one of the provided instances");
    }
}