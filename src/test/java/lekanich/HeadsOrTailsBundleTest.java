package lekanich;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class HeadsOrTailsBundleTest {
    @Test
    public void everyIntroKeyIsFound() {
        assertEquals(12, HeadsOrTailsBundle.getFunnyIntrosSize());
        assertEquals("", HeadsOrTailsBundle.getFunnyIntrosByIndex(0));
    }
}
