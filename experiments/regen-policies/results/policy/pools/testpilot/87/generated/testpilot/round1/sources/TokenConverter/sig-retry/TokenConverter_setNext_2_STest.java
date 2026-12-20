package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_setNext_2_STest {

    // Simple concrete subclass of the abstract TokenConverter for testing purposes.
    private static class DummyTokenConverter extends TokenConverter {
        // TokenConverter requires an int argument in its constructor.
        public DummyTokenConverter() {
            super(0); // the actual value is irrelevant for this test
        }

        @Override
        public String convert(String token) {
            // No transformation – just return the token unchanged.
            return token;
        }
    }

    @Test
    public void testSetNext() {
        // Create two distinct TokenConverter instances.
        DummyTokenConverter first = new DummyTokenConverter();
        DummyTokenConverter second = new DummyTokenConverter();

        // Initially, the 'next' reference should be null.
        assertNull("Initial next should be null", first.getNext());

        // Set the next converter and verify the link is established.
        first.setNext(second);
        assertSame("After setNext, getNext should return the same instance", second, first.getNext());

        // Verify that the second converter's next is still null (no side‑effects).
        assertNull("Second converter's next should still be null", second.getNext());

        // Setting next to null should clear the reference.
        first.setNext(null);
        assertNull("After clearing, next should be null again", first.getNext());
    }
}
