package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * Tests the {@link CachingDateFormatter#format(long)} method.
 * The test replaces the internal {@link DateTimeFormatter} with a Mockito mock
 * to verify that the formatter is invoked only when the timestamp changes,
 * i.e. the caching behaviour works as expected.
 */
public class CachingDateFormatter_format_1_SBTest {

    @Test
    public void testFormat() throws Exception {
        // timestamps used in the test
        final long ts1 = 1609459200000L; // 2021‑01‑01T00:00:00Z
        final long ts2 = ts1 + 1;        // a different millisecond

        // create a mock DateTimeFormatter
        DateTimeFormatter dtfMock = Mockito.mock(DateTimeFormatter.class);
        Mockito.when(dtfMock.format(Mockito.eq(Instant.ofEpochMilli(ts1))))
               .thenReturn("mocked‑date‑1");
        Mockito.when(dtfMock.format(Mockito.eq(Instant.ofEpochMilli(ts2))))
               .thenReturn("mocked‑date‑2");

        // instantiate the class under test
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");

        // inject the mock into the private field 'dtf' via reflection
        Field dtfField = CachingDateFormatter.class.getDeclaredField("dtf");
        dtfField.setAccessible(true);
        dtfField.set(formatter, dtfMock);

        // first call with ts1 – formatter must be invoked
        String result1 = formatter.format(ts1);
        assertEquals("mocked‑date‑1", result1);
        Mockito.verify(dtfMock, Mockito.times(1))
               .format(Instant.ofEpochMilli(ts1));

        // second call with the same timestamp – should hit the cache, no extra call
        String result2 = formatter.format(ts1);
        assertEquals("mocked‑date‑1", result2);
        // still only one invocation for ts1
        Mockito.verify(dtfMock, Mockito.times(1))
               .format(Instant.ofEpochMilli(ts1));

        // third call with a different timestamp – formatter must be invoked again
        String result3 = formatter.format(ts2);
        assertEquals("mocked‑date‑2", result3);
        Mockito.verify(dtfMock, Mockito.times(1))
               .format(Instant.ofEpochMilli(ts2));

        // overall verification: exactly two calls in total (one per distinct timestamp)
        Mockito.verifyNoMoreInteractions(dtfMock);
    }
}
