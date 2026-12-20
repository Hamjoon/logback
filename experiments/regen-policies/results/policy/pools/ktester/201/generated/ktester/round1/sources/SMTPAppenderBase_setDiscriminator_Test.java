package ch.qos.logback.core.net;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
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
     * Minimal concrete implementation of the abstract class – only the abstract methods are stubbed.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op – not needed for discriminator tests
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Not needed for this test suite
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Not needed for this test suite
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op – not needed for discriminator tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    /**
     * Supplies a {@code null} discriminator and a regular mock discriminator for the parameterised test.
     */
    private static Stream<Discriminator<Object>> nullAndNonNullDiscriminators() {
        @SuppressWarnings("unchecked")
        Discriminator<Object> mock = mock(Discriminator.class);
        return Stream.of(null, mock);
    }

    @Test
    void defaultDiscriminatorIsInstanceOfDefaultDiscriminator() {
        // The SMTPAppenderBase constructor initialises the discriminator with DefaultDiscriminator
        assertNotNull(appender.getDiscriminator(), "Discriminator should be non‑null after construction");
        assertTrue(appender.getDiscriminator() instanceof DefaultDiscriminator, "Default discriminator should be an instance of DefaultDiscriminator");
    }

    @Test
    void setDiscriminatorReplacesExistingDiscriminator() {
        // Given: a mock discriminator
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = mock(Discriminator.class);
        // When: setDiscriminator is invoked
        appender.setDiscriminator(mockDiscriminator);
        // Then: the internal discriminator reference should be the mock we supplied
        assertSame(mockDiscriminator, appender.getDiscriminator(), "The discriminator set via setDiscriminator should be returned by getDiscriminator");
    }

    @Test
    void successiveSetDiscriminatorCallsReplacePreviousOne() {
        // First discriminator
        @SuppressWarnings("unchecked")
        Discriminator<Object> first = mock(Discriminator.class);
        appender.setDiscriminator(first);
        assertSame(first, appender.getDiscriminator(), "First discriminator should be stored");
        // Second discriminator
        @SuppressWarnings("unchecked")
        Discriminator<Object> second = mock(Discriminator.class);
        appender.setDiscriminator(second);
        assertSame(second, appender.getDiscriminator(), "Second discriminator should replace the first one");
    }

    /**
     * Parameterised test that verifies the behaviour when {@code null} is supplied.
     * The current implementation does not guard against {@code null}, so the internal
     * reference becomes {@code null}. This test documents that behaviour.
     */
    @ParameterizedTest
    @MethodSource("nullAndNonNullDiscriminators")
    void setDiscriminatorHandlesNullAndNonNull(Discriminator<Object> discriminator) {
        // When
        appender.setDiscriminator(discriminator);
        // Then
        assertSame(discriminator, appender.getDiscriminator(), "getDiscriminator should return exactly the instance supplied to setDiscriminator");
    }
}
