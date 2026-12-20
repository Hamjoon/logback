package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfo_equals_10_SBTest {

    @Test
    public void testEquals() {
        // two objects with identical state must be equal
        FormatInfo a = new FormatInfo();
        a.setMin(5);
        a.setMax(10);
        a.setLeftPad(true);
        a.setLeftTruncate(false);

        FormatInfo b = new FormatInfo();
        b.setMin(5);
        b.setMax(10);
        b.setLeftPad(true);
        b.setLeftTruncate(false);

        assertTrue("Objects with same fields should be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));
        assertTrue("Reflexivity: object should equal itself", a.equals(a));

        // different min
        FormatInfo diffMin = new FormatInfo();
        diffMin.setMin(6);
        diffMin.setMax(10);
        diffMin.setLeftPad(true);
        diffMin.setLeftTruncate(false);
        assertFalse("Different min should make objects unequal", a.equals(diffMin));

        // different max
        FormatInfo diffMax = new FormatInfo();
        diffMax.setMin(5);
        diffMax.setMax(11);
        diffMax.setLeftPad(true);
        diffMax.setLeftTruncate(false);
        assertFalse("Different max should make objects unequal", a.equals(diffMax));

        // different leftPad
        FormatInfo diffLeftPad = new FormatInfo();
        diffLeftPad.setMin(5);
        diffLeftPad.setMax(10);
        diffLeftPad.setLeftPad(false);
        diffLeftPad.setLeftTruncate(false);
        assertFalse("Different leftPad should make objects unequal", a.equals(diffLeftPad));

        // different leftTruncate
        FormatInfo diffLeftTruncate = new FormatInfo();
        diffLeftTruncate.setMin(5);
        diffLeftTruncate.setMax(10);
        diffLeftTruncate.setLeftPad(true);
        diffLeftTruncate.setLeftTruncate(true);
        assertFalse("Different leftTruncate should make objects unequal", a.equals(diffLeftTruncate));

        // null comparison
        assertFalse("Object should not be equal to null", a.equals(null));

        // comparison with different class
        assertFalse("Object should not be equal to an instance of another class", a.equals("some string"));
    }
}
