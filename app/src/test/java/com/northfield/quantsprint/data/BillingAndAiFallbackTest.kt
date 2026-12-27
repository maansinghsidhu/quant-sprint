package com.northfield.quantsprint.data

import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.Purchase
import com.northfield.quantsprint.data.ai.AiCoachRepository
import com.northfield.quantsprint.data.billing.BillingEntitlementState
import com.northfield.quantsprint.data.billing.BillingProducts
import com.northfield.quantsprint.data.billing.PurchaseStateResolver
import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.domain.model.OperationBucket
import com.northfield.quantsprint.domain.model.QuestionAttempt
import com.northfield.quantsprint.domain.model.SprintSummary
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {
    private fun fakePurchase(productId: String, purchaseStateCode: Int): Purchase {
        val json = JSONObject().apply {
            put("orderId", "GPA.1234")
            put("packageName", "com.northfield.quantsprint")
            put("productId", productId)
            put("purchaseTime", 1700000000000L)
            put("purchaseState", if (purchaseStateCode == Purchase.PurchaseState.PURCHASED) 0 else 4)
            put("purchaseToken", "tok_123")
            put("acknowledged", true)
        }
        return Purchase(json.toString(), "sig")
    }

    @Test
    fun pendingPurchaseDoesNotUnlockProAndPurchasedDoes() {
        val pending = fakePurchase(BillingProducts.PRO_YEARLY, Purchase.PurchaseState.PENDING)
        assertEquals(
            BillingEntitlementState.PENDING_PURCHASE,
            PurchaseStateResolver.resolveEntitlement(listOf(pending)),
        )

        val purchased = fakePurchase(BillingProducts.PRO_LIFETIME, Purchase.PurchaseState.PURCHASED)
        assertEquals(
            BillingEntitlementState.PRO_ACTIVE,
            PurchaseStateResolver.resolveEntitlement(listOf(purchased)),
        )

        assertEquals(
            BillingEntitlementState.FREE,
            PurchaseStateResolver.resolveEntitlement(emptyList()),
        )
    }

    @Test
    fun aiCoachFallsBackDeterministicallyOffline() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val repo = AiCoachRepository(context)

        val casePrompt = repo.generateIndustryCase("EV Charging", isPro = true)
        assertTrue(casePrompt.nodes.size >= 4)
        assertTrue(casePrompt.title.isNotBlank())

        val tree = repo.toFermiTree(casePrompt, 100L)
        assertEquals(casePrompt.nodes.size, tree.nodes.size)

        val session = SprintSummary(
            sessionId = "s1",
            timestampEpochMs = 100L,
            mode = DrillMode.PERCENTAGE_DELTA,
            durationSeconds = 60,
            selectedTier = DifficultyTier.ANALYST,
            score = 8,
            totalAnswered = 10,
            accuracyPct = 80,
            meanLatencyMs = 2800L,
            p95LatencyMs = 3900L,
            weakestBucket = OperationBucket.PCT_DELTA,
            attempts = listOf(
                QuestionAttempt("1", "200 +15%", "230", "220", OperationBucket.PCT_DELTA, 2, 3200L, false),
            ),
        )
        val advice = repo.diagnoseBottlenecks(listOf(session), isPro = true)
        assertTrue(advice.headline.isNotBlank())
        assertTrue(advice.prescription.isNotBlank())
    }
}
