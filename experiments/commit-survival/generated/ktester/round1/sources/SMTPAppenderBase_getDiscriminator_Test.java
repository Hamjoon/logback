package ch.qos.logback.core.net;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SMTPAppenderBase_getDiscriminator_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation used for the tests.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for the current tests
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for the current tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for test
        }
    }

    /**
     * A very small {@link Discriminator} implementation used to verify that
     * {@code setDiscriminator(..)} really stores the supplied instance.
     */
    private static class MyTestDiscriminator implements Discriminator<String> {

        // optional, can stay null for the test
        private String key;

        @Override
        public String getDiscriminatingValue(String event) {
            return null;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

//         @Override
//         public void setContext(ch.qos.logback.core.Context context) {
//             // no‑op
//         }

        // --- methods required by the Discriminator interface ---
        @Override
        public String getKey() {
            return key;
        }

//         @Override
//         public void setKey(String key) {
//             this.key = key;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        appender.stop();
    }

    @Test
    void defaultDiscriminator_isNotNull_andIsInstanceOfDefaultDiscriminator() {
        // When the appender is freshly created, the discriminator field should be
        // initialized to a DefaultDiscriminator instance.
        Discriminator<String> discriminator = appender.getDiscriminator();
        assertNotNull(discriminator, "Discriminator should not be null by default");
        assertTrue(discriminator instanceof DefaultDiscriminator, "Default discriminator should be an instance of DefaultDiscriminator");
    }

    @Test
    void setDiscriminator_returnsSameInstance() {
        // Arrange: create a custom discriminator (different from the default)
        Discriminator<String> custom = new MyTestDiscriminator();
        // Act: set the custom discriminator on the appender
        appender.setDiscriminator(custom);
        Discriminator<String> retrieved = appender.getDiscriminator();
        // Assert: the retrieved discriminator is exactly the one we set
        assertSame(custom, retrieved, "getDiscriminator should return the discriminator that was set via setDiscriminator");
    }

    @Test
    void setDiscriminator_toNull_returnsNull() {
        // Arrange: explicitly set the discriminator to null
        appender.setDiscriminator(null);
        // Act: retrieve the discriminator
        Discriminator<String> retrieved = appender.getDiscriminator();
        // Assert: the getter should now return null (no defensive check in the setter)
        assertNull(retrieved, "When setDiscriminator(null) is called, getDiscriminator() should return null");
    }
}