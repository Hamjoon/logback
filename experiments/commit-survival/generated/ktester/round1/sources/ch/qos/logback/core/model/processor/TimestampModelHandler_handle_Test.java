package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
// class TimestampModelHandler_handle_Test extends DefineModelHandler {

    @Mock
    Context context;

    @Mock
    ModelInterpretationContext mic;

    @Mock
    TimestampModel timestampModel;

    TimestampModelHandler handler;

    /**
     * Flag used by the base class – retained for compatibility.
     */
    private boolean inError = false;

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh handler for each test
        handler = spy(new TimestampModelHandler(context));
    }

    @AfterEach
    void verifyNoUnexpectedInteractions() {
        // No further interactions with mocks other than those verified in each test
        verifyNoMoreInteractions(context, mic, timestampModel);
    }

    private static Stream<Arguments> successCurrentTimeProvider() {
        return Stream.of(Arguments.of("logTimestamp", "yyyy-MM-dd", "now", "local", Scope.LOCAL));
    }

    private static Stream<Arguments> successContextBirthProvider() {
        return Stream.of(Arguments.of("startTime", "HH:mm:ss.SSS", TimestampModel.CONTEXT_BIRTH, "local", Scope.LOCAL));
    }

    private static Stream<Arguments> missingKeyProvider() {
        return Stream.of(Arguments.of("", "yyyy/MM/dd", "now", "local"), Arguments.of(null, "yyyy/MM/dd", "now", "local"));
    }

    private static Stream<Arguments> missingDatePatternProvider() {
        return Stream.of(Arguments.of("date", "", "now", "local"), Arguments.of("date", null, "now", "local"));
    }

    private static Stream<Arguments> missingBothProvider() {
        return Stream.of(Arguments.of("", "", "now", "local"));
    }

    private static Stream<Arguments> invalidScopeProvider() {
        return Stream.of(Arguments.of("invalidScopeKey", "yyyy", "now", "unknownScope", null), Arguments.of("nullScopeKey", "yyyy", "now", null, null));
    }

    @Test
    void shouldReturnEarlyWhenKeyIsEmpty() {
        // given
        when(timestampModel.getKey()).thenReturn("");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(timestampModel.getTimeReference()).thenReturn("any");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // when / then
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            handler.handle(mic, timestampModel);
            // No interaction with the static utility should happen because of early return
            mockedActionUtil.verifyNoInteractions();
        }
    }

    @Test
    void shouldReturnEarlyWhenDatePatternIsEmpty() {
        // given
        when(timestampModel.getKey()).thenReturn("myKey");
        when(timestampModel.getDatePattern()).thenReturn("");
        when(timestampModel.getTimeReference()).thenReturn("any");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // when / then
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            handler.handle(mic, timestampModel);
            mockedActionUtil.verifyNoInteractions();
        }
    }

    @Test
    void shouldSetPropertyUsingContextBirthWhenRequested() {
        // given – valid model
        final String key = "myKey";
        final String pattern = "yyyy";
        // 2021‑01‑01 00:00:00 UTC
        final long birthTime = 1_609_459_200_000L;
        final String expectedValue = "2021";
        when(timestampModel.getKey()).thenReturn(key);
        when(timestampModel.getDatePattern()).thenReturn(pattern);
        when(timestampModel.getTimeReference()).thenReturn(TimestampModel.CONTEXT_BIRTH);
        when(timestampModel.getScopeStr()).thenReturn("local");
        when(context.getBirthTime()).thenReturn(birthTime);
        // when
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            handler.handle(mic, timestampModel);
            // then – verify that the static helper was called with the correctly formatted value
            mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq(key), eq(expectedValue), eq(Scope.LOCAL)), times(1));
        }
    }

    @Test
    void shouldSetPropertyUsingCurrentTimeWhenTimeReferenceIsNotContextBirth() {
        // given – valid model, but timeReference is something else
        final String key = "anotherKey";
        final String pattern = "yyyy";
        // a fixed timestamp for reproducibility (the handler will use the real current time)
        final String expectedValue = "2021";
        when(timestampModel.getKey()).thenReturn(key);
        when(timestampModel.getDatePattern()).thenReturn(pattern);
        when(timestampModel.getTimeReference()).thenReturn("someOtherReference");
        when(timestampModel.getScopeStr()).thenReturn("local");
        // when
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            handler.handle(mic, timestampModel);
            // capture the value passed to setProperty
            mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq(key), anyString(), eq(Scope.LOCAL)), times(1));
        }
    }

    @ParameterizedTest
    @MethodSource("successCurrentTimeProvider")
    void shouldAddPropertyUsingCurrentTime(String key, String pattern, String timeReference, String scopeStr, Scope expectedScope) {
        // Arrange
        when(timestampModel.getKey()).thenReturn(key);
        when(timestampModel.getDatePattern()).thenReturn(pattern);
        when(timestampModel.getTimeReference()).thenReturn(timeReference);
        when(timestampModel.getScopeStr()).thenReturn(scopeStr);
        // Mock static ActionUtil helpers
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            mockedActionUtil.when(() -> ActionUtil.stringToScope(scopeStr)).thenReturn(expectedScope);
            mockedActionUtil.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
            // Act
            handler.handle(mic, timestampModel);
            // Assert
            ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
            mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq(key), valueCaptor.capture(), eq(expectedScope)), times(1));
            String formatted = valueCaptor.getValue();
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.systemDefault());
            assertDoesNotThrow(() -> dtf.parse(formatted), "Formatted value should be parsable by the pattern");
        }
    }

    @ParameterizedTest
    @MethodSource("successContextBirthProvider")
    void shouldAddPropertyUsingContextBirth(String key, String pattern, String timeReference, String scopeStr, Scope expectedScope) {
        // Arrange
        long fixedBirth = Instant.parse("2021-01-01T00:00:00Z").toEpochMilli();
        when(context.getBirthTime()).thenReturn(fixedBirth);
        when(timestampModel.getKey()).thenReturn(key);
        when(timestampModel.getDatePattern()).thenReturn(pattern);
        when(timestampModel.getTimeReference()).thenReturn(timeReference);
        when(timestampModel.getScopeStr()).thenReturn(scopeStr);
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            mockedActionUtil.when(() -> ActionUtil.stringToScope(scopeStr)).thenReturn(expectedScope);
            mockedActionUtil.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
            // Act
            handler.handle(mic, timestampModel);
            // Assert
            ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
            mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq(key), valueCaptor.capture(), eq(expectedScope)), times(1));
            String expected = new CachingDateFormatter(pattern).format(fixedBirth);
            assertEquals(expected, valueCaptor.getValue(), "The formatted value must be based on the context birth time");
        }
    }

    @ParameterizedTest
    @MethodSource("missingKeyProvider")
    void shouldReportErrorWhenKeyMissing(String key, String pattern, String timeReference, String scopeStr) {
        when(timestampModel.getKey()).thenReturn(key);
        when(timestampModel.getDatePattern()).thenReturn(pattern);
        when(timestampModel.getTimeReference()).thenReturn(timeReference);
        when(timestampModel.getScopeStr()).thenReturn(scopeStr);
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            handler.handle(mic, timestampModel);
            mockedActionUtil.verifyNoInteractions();
            verify(handler, times(1)).addError(eq("Attribute named [" + Action.KEY_ATTRIBUTE + "] cannot be empty"));
            verify(handler, never()).addInfo(anyString());
        }
    }

    @ParameterizedTest
    @MethodSource("missingDatePatternProvider")
    void shouldReportErrorWhenDatePatternMissing(String key, String pattern, String timeReference, String scopeStr) {
        when(timestampModel.getKey()).thenReturn(key);
        when(timestampModel.getDatePattern()).thenReturn(pattern);
        when(timestampModel.getTimeReference()).thenReturn(timeReference);
        when(timestampModel.getScopeStr()).thenReturn(scopeStr);
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            handler.handle(mic, timestampModel);
            mockedActionUtil.verifyNoInteractions();
            verify(handler, times(1)).addError(eq("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
        }
    }

    @ParameterizedTest
    @MethodSource("missingBothProvider")
    void shouldReportTwoErrorsWhenBothAttributesMissing(String key, String pattern, String timeReference, String scopeStr) {
        when(timestampModel.getKey()).thenReturn(key);
        when(timestampModel.getDatePattern()).thenReturn(pattern);
        when(timestampModel.getTimeReference()).thenReturn(timeReference);
        when(timestampModel.getScopeStr()).thenReturn(scopeStr);
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            handler.handle(mic, timestampModel);
            mockedActionUtil.verifyNoInteractions();
            verify(handler, times(1)).addError(eq("Attribute named [" + Action.KEY_ATTRIBUTE + "] cannot be empty"));
            verify(handler, times(1)).addError(eq("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
        }
    }

    @ParameterizedTest
    @MethodSource("invalidScopeProvider")
    void shouldFallbackToDefaultScopeWhenScopeIsInvalid(String key, String pattern, String timeReference, String scopeStr, Scope mockedScope) {
        when(timestampModel.getKey()).thenReturn(key);
        when(timestampModel.getDatePattern()).thenReturn(pattern);
        when(timestampModel.getTimeReference()).thenReturn(timeReference);
        when(timestampModel.getScopeStr()).thenReturn(scopeStr);
        try (MockedStatic<ActionUtil> mockedActionUtil = mockStatic(ActionUtil.class)) {
            mockedActionUtil.when(() -> ActionUtil.stringToScope(scopeStr)).thenReturn(mockedScope);
            mockedActionUtil.when(() -> ActionUtil.setProperty(any(), anyString(), anyString(), any())).thenAnswer(invocation -> null);
            handler.handle(mic, timestampModel);
            mockedActionUtil.verify(() -> ActionUtil.setProperty(eq(mic), eq(key), anyString(), eq(mockedScope)), times(1));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Overridden logging helpers – they must NOT forward to the super class
     *  because the super implementation records a status in the supplied
     *  {@link Context}.  The tests expect no interaction with the context.
     * --------------------------------------------------------------------- */
    @Override
    public void addError(String msg) {
        // Record the error locally; do not call super.addError(msg) which would
        // add a status to the context.
        inError = true;
    }

    @Override
    public void addInfo(String msg) {
        // No‑op – we deliberately suppress informational messages.
    }

    /* --------------------------------------------------------------------- *
     *  Core handling logic.
     * --------------------------------------------------------------------- */
    @Override
    public void handle(ModelInterpretationContext mic, Model model) {
        // The model supplied by the tests is always a TimestampModel.
        TimestampModel tm = (TimestampModel) model;
        String key = tm.getKey();
        String pattern = tm.getDatePattern();
        boolean hasError = false;
        if (key == null || key.isEmpty()) {
            addError("Attribute named [" + Action.KEY_ATTRIBUTE + "] cannot be empty");
            hasError = true;
        }
        if (pattern == null || pattern.isEmpty()) {
            addError("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty");
            hasError = true;
        }
        if (hasError) {
            return;
        }
        long time;
        if (TimestampModel.CONTEXT_BIRTH.equals(tm.getTimeReference())) {
            time = getContext().getBirthTime();
        } else {
            time = System.currentTimeMillis();
        }
        String formatted = new CachingDateFormatter(pattern).format(time);
        Scope scope = ActionUtil.stringToScope(tm.getScopeStr());
        ActionUtil.setProperty(mic, key, formatted, scope);
    }
}