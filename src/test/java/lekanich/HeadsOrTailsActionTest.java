package lekanich;

import static org.junit.Assert.assertEquals;

import lekanich.HeadsOrTailsAction.Coin;
import org.junit.Test;

public class HeadsOrTailsActionTest {
    @Test
    public void zeroIsEdge() {
        assertEquals(Coin.EDGE, HeadsOrTailsAction.flipCoin(0.0));
    }

    @Test
    public void lowerHalfIsHead() {
        assertEquals(Coin.HEAD, HeadsOrTailsAction.flipCoin(0.25));
    }

    @Test
    public void upperHalfIsTail() {
        assertEquals(Coin.TAIL, HeadsOrTailsAction.flipCoin(0.75));
    }

    @Test
    public void boundariesBelongToExpectedCoin() {
        assertEquals(Coin.EDGE, HeadsOrTailsAction.flipCoin(1.0E-9));
        assertEquals(Coin.HEAD, HeadsOrTailsAction.flipCoin(0.5));
        assertEquals(Coin.TAIL, HeadsOrTailsAction.flipCoin(0.9999999));
    }

    @Test
    public void randomFlipsGiveBalancedResult() {
        int total = 1_000_000;
        int heads = 0;
        for (int i = 0; i < total; i++) {
            if (HeadsOrTailsAction.flipCoin() == Coin.HEAD) {
                heads++;
            }
        }
        // Normal spread is about 500. The limit is 10 times larger.
        assertEquals(total / 2.0, heads, 5_000);
    }
}
