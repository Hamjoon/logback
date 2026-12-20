package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.Duration;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getDiscriminatorKey_Test {

    private TestSiftingAppenderBase<Object> appender;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestSiftingAppenderBase<E> extends SiftingAppenderBase<E> {

        @Override
        protected void append(E event) {
            // No‑op – not needed for the getDiscriminatorKey tests
        }

        @Override
        protected boolean eventMarksEndOfLife(E event) {
            return false;
        }

        @Override
        protected long getTimestamp(E event) {
            return 0L;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        appender = new TestSiftingAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice)
        appender.stop();
    }

    @Test
    void getDiscriminatorKey_returnsKeyWhenDiscriminatorIsSet() {
        // given
        @SuppressWarnings("unchecked")
        Discriminator<Object> discriminator = mock(Discriminator.class);
        when(discriminator.getKey()).thenReturn("myKey");
        appender.setDiscriminator(discriminator);
        // when
        String result = appender.getDiscriminatorKey();
        // then
        assertEquals("myKey", result, "The discriminator key should be returned unchanged");
    }

    @Test
    void getDiscriminatorKey_returnsNullWhenDiscriminatorIsNotSet() {
        // given – no discriminator is set on the appender
        // when
        String result = appender.getDiscriminatorKey();
        // then
        assertNull(result, "When discriminator is null, getDiscriminatorKey should return null");
    }
}
