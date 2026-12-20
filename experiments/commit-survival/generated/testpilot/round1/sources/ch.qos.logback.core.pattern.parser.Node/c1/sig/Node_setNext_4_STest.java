package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Node_setNext_4_STest {

    @Test
    public void testSetNext() {
        // Create two Node instances using the public constructor (type is arbitrary)
        Node first = new Node(0);
        Node second = new Node(1);

        // Initially, next should be null
        assertThat(first.getNext(), is(nullValue()));

        // Set the next node and verify the reference is stored
        first.setNext(second);
        assertThat(first.getNext(), is(sameInstance(second)));

        // Setting next to null should clear the reference
        first.setNext(null);
        assertThat(first.getNext(), is(nullValue()));
    }
}
