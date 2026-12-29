import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.org.ndovu.valuedash.ui.util.Basket

/** PrimeTestLab M-02: the same item in another case or with extra spaces is not added twice. */
class BasketTest {
    @Test fun sameItemInAnotherCaseIsFound() {
        assertTrue(Basket.contains(listOf("Milk", "Oats"), "milk"))
        assertTrue(Basket.contains(listOf("Greek Yogurt"), "  greek   yogurt "))
        assertFalse(Basket.contains(listOf("Milk"), "Oat milk"))
    }

    @Test fun dedupeKeepsFirstSpelling() {
        assertEquals(listOf("Milk", "Oats"), Basket.dedupe(listOf("Milk", "milk", "Oats", " ", "MILK")))
    }
}
