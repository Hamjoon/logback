package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// import ch.qos.logback.core.rolling.FileNamePattern;
// import ch.qos.logback.core.pattern.DateTokenConverter;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_toString_Test {

    // Class under test
    private TimeBasedArchiveRemover remover;

    // Dependencies – mocked because the real implementations are not needed for this test
    @Mock
    private FileNamePattern mockFileNamePattern;

    @Mock
    private RollingCalendar mockRollingCalendar;

    // Additional mock required for the internal call chain
    @Mock
    private DateTokenConverter mockDateTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the behavior required by TimeBasedArchiveRemover's constructor.
        // 1. When the FileNamePattern asks for its primary DateTokenConverter, return the mock.
        when(mockFileNamePattern.getPrimaryDateTokenConverter()).thenReturn(mockDateTokenConverter);
        // 2. The DateTokenConverter must provide a non‑null date pattern; any pattern works.
        when(mockDateTokenConverter.getDatePattern()).thenReturn("yyyy-MM-dd");
        // Now we can safely create the instance under test.
        remover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
    }

    @Test
    void toString_returnsExpectedConstant() {
        // When
        String result = remover.toString();
        // Then
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", result, "TimeBasedArchiveRemover.toString() should return the fully‑qualified class identifier");
    }
}