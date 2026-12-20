package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ViewStatusMessagesServletBase#printList(StringBuilder, StatusManager)}.
 */
public class ViewStatusMessagesServletBase_printList_3_STest {

    @Test
    public void testPrintList() {
        // ----- arrange -------------------------------------------------------
        // Create a concrete instance of the (normally abstract) servlet base.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            public String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // simple stub implementation – not used by the test
                return "stub title";
            }
        };

        // Mock a StatusManager that will return a known list of Status objects.
        StatusManager sm = Mockito.mock(StatusManager.class);

        // Two mock Status objects with distinct messages and timestamps.
        Status s1 = Mockito.mock(Status.class);
        Status s2 = Mockito.mock(Status.class);

        Date date1 = new Date(0L);                 // epoch
        Date date2 = new Date(123456789L);         // arbitrary non‑zero time

        Mockito.when(s1.getMessage()).thenReturn("<msg1>");
        Mockito.when(s1.getDate()).thenReturn(date1.getTime()); // getDate() returns long
        Mockito.when(s2.getMessage()).thenReturn("<msg2>");
        Mockito.when(s2.getDate()).thenReturn(date2.getTime());

        List<Status> statusList = Arrays.asList(s1, s2);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

        StringBuilder buf = new StringBuilder();

        // ----- act -----------------------------------------------------------
        servlet.printList(buf, sm);

        // ----- assert --------------------------------------------------------
        String output = buf.toString();

        // The messages must be HTML‑escaped.
        assertThat(output, Matchers.containsString("&lt;msg1&gt;"));
        assertThat(output, Matchers.containsString("&lt;msg2&gt;"));

        // The timestamps must be formatted by CachingDateFormatter.
        assertThat(output, Matchers.containsString(CachingDateFormatter.format(date1.getTime())));
        assertThat(output, Matchers.containsString(CachingDateFormatter.format(date2.getTime())));

        // The method renders each status as a table row (i.e. "<tr ...>").
        assertEquals(2, countOccurrences(output, "<tr"));
    }

    /**
     * Utility method that counts how many times {@code sub} occurs in {@code str}.
     */
    private static int countOccurrences(String str, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }
}
