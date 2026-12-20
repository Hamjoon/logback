package ch.qos.logback.core.net;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getDiscriminator_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the protected API of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for the test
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
            // No‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The appender is intentionally not started – we are only testing getter/setter behaviour.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary
        appender = null;
    }

    @Test
    void defaultDiscriminator_isInstanceOfDefaultDiscriminator() {
        // Given: a freshly constructed appender (setup in @BeforeEach)
        // When
        Discriminator<Object> discriminator = appender.getDiscriminator();
        // Then
        assertNotNull(discriminator, "Default discriminator should not be null");
        assertTrue(discriminator instanceof DefaultDiscriminator, "Default discriminator should be an instance of DefaultDiscriminator");
    }

    @Test
    void setDiscriminator_thenGetDiscriminator_returnsSameInstance() {
        // Given a mock discriminator
        @SuppressWarnings("unchecked")
        Discriminator<Object> customDiscriminator = mock(Discriminator.class);
        appender.setDiscriminator(customDiscriminator);
        // When
        Discriminator<Object> retrieved = appender.getDiscriminator();
        // Then
        assertSame(customDiscriminator, retrieved, "Getter should return the discriminator that was set via setDiscriminator");
    }

    @Test
    void setDiscriminatorToNull_thenGetDiscriminator_returnsNull() {
        // Given: the discriminator is explicitly set to null
        appender.setDiscriminator(null);
        // When
        Discriminator<Object> result = appender.getDiscriminator();
        // Then
        assertNull(result, "After setting discriminator to null, getDiscriminator() should return null");
    }
}