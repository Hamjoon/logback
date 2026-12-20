package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_STest {

    @Test
    public void testGetToList() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                // Not needed for this test
                return null;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String to) {
                // Very small PatternLayoutBase implementation that simply returns the address unchanged.
                return new PatternLayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        // The pattern layout is supposed to evaluate the pattern against the event.
                        // For the purpose of this test we just return the raw address string.
                        return to;
                    }
                };
            }
        };

        // 1. When the "to" property is null, the returned list should be empty
        appender.setTo(null);
        List<PatternLayoutBase<Object>> rawEmptyList = appender.getToList();
        assertNotNull("List must never be null", rawEmptyList);
        assertTrue("List should be empty when 'to' is null", rawEmptyList.isEmpty());

        // 2. When the "to" property contains a comma‑separated list,
        //    getToList() must return the trimmed individual addresses.
        String addresses = "alice@example.com, bob@example.com ,carol@example.com";
        appender.setTo(addresses);
        List<PatternLayoutBase<Object>> rawToList = appender.getToList();

        // Convert the PatternLayoutBase objects to the actual address strings
        List<String> toList = new ArrayList<>();
        for (PatternLayoutBase<Object> pl : rawToList) {
            toList.add(pl.doLayout(null));
        }

        assertNotNull(toList);
        assertEquals("Should parse three addresses", 3, toList.size());
        assertEquals("alice@example.com", toList.get(0));
        assertEquals("bob@example.com", toList.get(1));
        assertEquals("carol@example.com", toList.get(2));
    }
}
