package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.Stream;

import static ch.qos.logback.core.CoreConstants.CODES_URL;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OutputStreamAppender_setLayout_Test {

    private Context context;
    private OutputStreamAppender<Object> appender;

    @Mock
    private Layout<Object> mockLayout; // mock layout – no behaviour required

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh Context and Appender instance
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid thread‑leaks in other tests
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies the two layout scenarios required by {@link #testSetLayoutAssignsLayoutWrappingEncoder}.
     *
     * @return a stream of arguments: the layout to pass and a textual description.
     */
    Stream<Arguments> layoutProvider() {
        return Stream.of(
                Arguments.of(mockLayout, "non‑null layout"),
                Arguments.of(null, "null layout")
        );
    }

    @Test
    void setLayoutCreatesLayoutWrappingEncoderAndAddsWarnings() {
        // GIVEN – a mock Layout (already provided by @Mock) and a fresh appender
        // WHEN
        appender.setLayout(mockLayout);
        // THEN – the encoder must be a LayoutWrappingEncoder
        Encoder<Object> encoder = appender.getEncoder();
        assertNotNull(encoder, "Encoder should not be null after setLayout");
        assertTrue(encoder instanceof LayoutWrappingEncoder,
                "Encoder should be an instance of LayoutWrappingEncoder");
        LayoutWrappingEncoder<Object> lwe = (LayoutWrappingEncoder<Object>) encoder;
        // the layout inside the encoder must be the one we passed
        assertSame(mockLayout, lwe.getLayout(),
                "LayoutWrappingEncoder should contain the layout supplied to setLayout");
        // the encoder's context must be the same as the appender's context
        assertSame(context, lwe.getContext(),
                "Encoder should inherit the appender's context");
        // three warnings must have been added to the context's status manager
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        long warnCount = statuses.stream().filter(s -> s instanceof WarnStatus).count();
        assertEquals(3, warnCount, "Exactly three warning statuses should have been added by setLayout");
        // verify the content of each warning (more explicit)
        assertTrue(statuses.stream()
                        .anyMatch(s -> s.getMessage() != null && s.getMessage()
                                .contains("This appender no longer admits a layout as a sub-component")),
                "First warning about layout deprecation must be present");
        assertTrue(statuses.stream()
                        .anyMatch(s -> s.getMessage() != null && s.getMessage()
                                .contains("wrapping your layout in LayoutWrappingEncoder")),
                "Second warning about LayoutWrappingEncoder must be present");
        assertTrue(statuses.stream()
                        .anyMatch(s -> s.getMessage() != null && s.getMessage()
                                .contains(CODES_URL) && s.getMessage().contains("#layoutInsteadOfEncoder")),
                "Third warning containing the documentation URL must be present");
    }

    /**
     * Verifies that {@code setLayout} creates a {@link LayoutWrappingEncoder},
     * stores the supplied layout (including {@code null}) inside it,
     * copies the appender's context to the encoder and adds exactly three
     * warning statuses.
     */
    @ParameterizedTest(name = "{index} => layout={1}")
    @MethodSource("layoutProvider")
    void testSetLayoutAssignsLayoutWrappingEncoder(Layout<Object> layout, String description) {
        // WHEN
        appender.setLayout(layout);
        // THEN – encoder must be a LayoutWrappingEncoder
        Encoder<Object> encoder = appender.getEncoder();
        assertNotNull(encoder, "Encoder should not be null after setLayout");
        assertTrue(encoder instanceof LayoutWrappingEncoder,
                "Encoder should be an instance of LayoutWrappingEncoder");
        LayoutWrappingEncoder<Object> lwe = (LayoutWrappingEncoder<Object>) encoder;
        // the layout inside the encoder must be exactly the one we passed (or null)
        assertSame(layout, lwe.getLayout(),
                "LayoutWrappingEncoder should contain the layout supplied to setLayout");
        // the encoder's context must be the same as the appender's context
        assertSame(context, lwe.getContext(),
                "Encoder should inherit the appender's context");
        // three warnings must have been added to the context's status manager
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        long warnCount = statuses.stream().filter(s -> s instanceof WarnStatus).count();
        assertEquals(3, warnCount, "Exactly three warning statuses should have been added by setLayout");
        // verify the content of each warning (more explicit)
        assertTrue(statuses.stream()
                        .anyMatch(s -> s.getMessage() != null && s.getMessage()
                                .contains("This appender no longer admits a layout as a sub-component")),
                "First deprecation warning must be present");
        assertTrue(statuses.stream()
                        .anyMatch(s -> s.getMessage() != null && s.getMessage()
                                .contains("wrapping your layout in LayoutWrappingEncoder")),
                "Second warning about LayoutWrappingEncoder must be present");
        assertTrue(statuses.stream()
                        .anyMatch(s -> s.getMessage() != null && s.getMessage()
                                .contains(CODES_URL) && s.getMessage().contains("#layoutInsteadOfEncoder")),
                "Third warning containing the documentation URL must be present");
    }

    /**
     * When the appender's {@link Context} is {@code null}, invoking {@code setLayout}
     * should result in a {@link NullPointerException} because the method tries to
     * call {@code LayoutWrappingEncoder#setContext(context)}.
     */
    @Test
    void testSetLayoutWithoutContextThrowsNPE() {
        // GIVEN – an appender that has never been given a context
        OutputStreamAppender<Object> freshAppender = new OutputStreamAppender<>();
        // WHEN / THEN – a NullPointerException is expected
        assertThrows(NullPointerException.class,
                () -> freshAppender.setLayout(mockLayout),
                "Calling setLayout with a null context should throw NullPointerException");
    }
}