package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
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
class SiftingAppenderBase_setSiftModel_Test {

    private TestSiftingAppender appender;

    /**
     * Concrete implementation of the abstract SiftingAppenderBase used for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // No‑op for test
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
    }

    /**
     * Parameter source for {@link #setSiftModel_storesProvidedInstance(SiftModel)}.
     *
     * <p>Covers:
     * <ul>
     *   <li>non‑null concrete {@code SiftModel}</li>
     *   <li>{@code null} value</li>
     *   <li>mocked {@code SiftModel}</li>
     * </ul>
     * </p>
     */
    private static Stream<SiftModel> siftModelProvider() {
        // non‑null instance
        SiftModel concrete = new SiftModel();
        // Mockito mock
        SiftModel mock = mock(SiftModel.class);
        return Stream.of(concrete, null, mock);
    }

    @Test
    void setSiftModel_assignsModelCorrectly() {
        // given
        SiftModel mockModel = mock(SiftModel.class);
        // when
        appender.setSiftModel(mockModel);
        // then
        assertSame(mockModel, appender.getSiftModel(), "The SiftModel set via setSiftModel should be returned by getSiftModel");
    }

    @ParameterizedTest
    @MethodSource("siftModelProvider")
    @DisplayName("setSiftModel should store the exact reference (including null)")
    void setSiftModel_storesProvidedInstance(SiftModel model) {
        // given – model supplied by the parameter source
        // when
        appender.setSiftModel(model);
        // then
        assertSame(model, appender.getSiftModel(), "The SiftModel set via setSiftModel should be returned unchanged by getSiftModel");
    }

    @Test
    @DisplayName("setSiftModel called twice overwrites the previous value")
    void setSiftModel_overwritesPreviousValue() {
        // given
        SiftModel firstModel = new SiftModel();
        SiftModel secondModel = mock(SiftModel.class);
        // first assignment
        appender.setSiftModel(firstModel);
        assertSame(firstModel, appender.getSiftModel(), "First assignment should be stored");
        // when – second assignment
        appender.setSiftModel(secondModel);
        // then – the getter must now return the second instance
        assertSame(secondModel, appender.getSiftModel(), "Second call to setSiftModel should replace the previously stored model");
    }
}
