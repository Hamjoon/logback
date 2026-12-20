package ch.qos.logback.core.net;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setDiscriminator_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used for testing the abstract {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for test
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<Object> cb, Object lastEventObject) {
            // no‑op for test
        }
    }

    /**
     * Simple concrete {@link Discriminator} implementation used in several tests.
     */
    private static class TestDiscriminator implements Discriminator<Object> {

        @Override
        public String getDiscriminatingValue(Object event) {
            return "test";
        }

        @Override
        public String getKey() {
            // The key used for sifting; any non‑null value is acceptable for the test.
            return "testKey";
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    /**
     * Another simple {@link Discriminator} implementation to verify replacement semantics.
     */
    private static class AnotherTestDiscriminator implements Discriminator<Object> {

        @Override
        public String getDiscriminatingValue(Object event) {
            return "another";
        }

        @Override
        public String getKey() {
            return "anotherKey";
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // Ensure the appender is in a started state if any internal logic depends on it.
        // For the setDiscriminator test, start is not mandatory, but calling it does not hurt.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources it might have allocated.
        appender.stop();
    }

    /**
     * Provides a stream of non‑null discriminator instances for parameterised tests.
     */
    private static Stream<Discriminator<Object>> nonNullDiscriminators() {
        return Stream.of(new TestDiscriminator(), new AnotherTestDiscriminator());
    }

    @Test
    void discriminatorIsReplacedByProvidedInstance(@Mock Discriminator<Object> mockDiscriminator) {
        // Verify the default discriminator is a DefaultDiscriminator instance.
        assertNotNull(appender.getDiscriminator(), "Default discriminator should not be null");
        assertTrue(appender.getDiscriminator() instanceof DefaultDiscriminator, "Default discriminator should be a DefaultDiscriminator");
        // When a custom discriminator is supplied…
        appender.setDiscriminator(mockDiscriminator);
        // Then the same reference must be returned by getDiscriminator().
        assertSame(mockDiscriminator, appender.getDiscriminator(), "The discriminator set via setDiscriminator should be returned by getDiscriminator");
    }

    @Test
    void setDiscriminatorAcceptsNull() {
        // When a null discriminator is supplied, the field should simply become null.
        // This behaviour is allowed by the current implementation (no null‑check).
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminator(), "Discriminator should be null after setting a null value");
    }

    @ParameterizedTest(name = "[{index}] setDiscriminator with non‑null instance")
    @MethodSource("nonNullDiscriminators")
    void setDiscriminatorStoresProvidedInstance(Discriminator<Object> discriminator) {
        // When
        appender.setDiscriminator(discriminator);
        // Then
        assertSame(discriminator, appender.getDiscriminator(), "getDiscriminator should return the exact instance that was set");
    }

    @Test
    void replaceExistingDiscriminator() {
        // First set a TestDiscriminator…
        TestDiscriminator first = new TestDiscriminator();
        appender.setDiscriminator(first);
        assertSame(first, appender.getDiscriminator(), "First assignment should be stored");
        // …then replace it with AnotherTestDiscriminator.
        AnotherTestDiscriminator second = new AnotherTestDiscriminator();
        appender.setDiscriminator(second);
        assertSame(second, appender.getDiscriminator(), "Second assignment should overwrite the first");
        assertNotSame(first, appender.getDiscriminator(), "The discriminator should no longer be the first instance");
    }

    @Test
    void nullAfterNonNullClearsDiscriminator() {
        // Set a non‑null discriminator first.
        TestDiscriminator nonNull = new TestDiscriminator();
        appender.setDiscriminator(nonNull);
        assertSame(nonNull, appender.getDiscriminator(), "Non‑null discriminator should be stored");
        // Now set null.
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminator(), "Discriminator should become null after setting null");
    }

    @Test
    void sameInstanceSetTwiceKeepsReference() {
        // Create a shared discriminator instance.
        TestDiscriminator shared = new TestDiscriminator();
        // Set it twice.
        appender.setDiscriminator(shared);
        appender.setDiscriminator(shared);
        // Verify the reference is unchanged.
        assertSame(shared, appender.getDiscriminator(), "Repeated setting of the same instance must keep the same reference");
    }

    @Test
    void anonymousImplementationIsStoredCorrectly() {
        // Create an anonymous Discriminator implementation.
        Discriminator<Object> anonymous = new Discriminator<>() {

            @Override
            public String getDiscriminatingValue(Object event) {
                return "anon";
            }

            @Override
            public String getKey() {
                return "anonKey";
            }

            @Override
            public void start() {
            }

            @Override
            public void stop() {
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };
        // Store it.
        appender.setDiscriminator(anonymous);
        // Retrieve and verify characteristics.
        Discriminator<Object> retrieved = appender.getDiscriminator();
        assertSame(anonymous, retrieved, "Anonymous discriminator instance should be stored verbatim");
        assertTrue(retrieved.getClass().getName().contains("$"), "Class name of an anonymous class contains '$'");
        assertEquals("anon", retrieved.getDiscriminatingValue(new Object()), "The discriminating value method of the anonymous instance should return \"anon\"");
    }

    @Test
    void mockDiscriminatorIsStoredWithoutInteraction(@Mock Discriminator<Object> mockDiscriminator) {
        // Store the Mockito mock.
        appender.setDiscriminator(mockDiscriminator);
        // Retrieve and assert reference equality.
        assertSame(mockDiscriminator, appender.getDiscriminator(), "Mockito mock should be stored unchanged");
        // Verify that setDiscriminator did not invoke any method on the mock.
        verifyNoInteractions(mockDiscriminator);
    }
}
