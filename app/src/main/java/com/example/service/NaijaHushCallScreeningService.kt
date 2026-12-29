package com.example.service

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.TelecomManager
import com.example.NaijaHushApp
import com.example.data.SpamRuleMatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Silent offline call screening service.
 * 1) Inspects any incoming hidden/private/unknown call offline using only what the
 *    mobile network delivered (handle URI, display name, presentation). If any number
 *    or network name was actually included, it is saved locally with the date and time.
 * 2) When an incoming number matches an active block rule, the call is silently rejected
 *    (busy signal / voicemail) with no alerts or popups, remaining quietly as missed.
 */
class NaijaHushCallScreeningService : CallScreeningService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        val app = application as? NaijaHushApp
        if (app == null) {
            allowCall(callDetails)
            return
        }

        val rawNumber = callDetails.handle?.schemeSpecificPart?.trim()
        val displayName = callDetails.callerDisplayName?.trim()?.takeIf { it.isNotEmpty() }
        val presentation = callDetails.handlePresentation

        val isHiddenOrUnknown = rawNumber.isNullOrEmpty() ||
            presentation == TelecomManager.PRESENTATION_RESTRICTED ||
            presentation == TelecomManager.PRESENTATION_UNKNOWN ||
            presentation == TelecomManager.PRESENTATION_PAYPHONE

        serviceScope.launch {
            if (isHiddenOrUnknown) {
                val label = when (presentation) {
                    TelecomManager.PRESENTATION_RESTRICTED -> "Private number"
                    TelecomManager.PRESENTATION_PAYPHONE -> "Payphone"
                    else -> "Unknown caller"
                }
                // Only store a revealed number if the carrier actually included one offline
                val revealedNumber = rawNumber?.takeIf { candidate ->
                    candidate.any { it.isDigit() }
                }
                runCatching {
                    app.unknownCallerLogRepository.recordUnknownCall(
                        revealedNumber = revealedNumber,
                        displayName = displayName,
                        presentationLabel = label
                    )
                }
            }

            if (rawNumber.isNullOrEmpty()) {
                allowCall(callDetails)
                return@launch
            }

            val matchedRule = try {
                val activeRules = app.repository.getEnabledRulesDirect()
                SpamRuleMatcher.findMatchingRule(rawNumber, activeRules)
            } catch (_: Exception) {
                null
            }

            if (matchedRule != null) {
                val builder = CallResponse.Builder()
                    .setDisallowCall(true)
                    .setRejectCall(true)
                    .setSkipCallLog(false)
                    .setSkipNotification(true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    builder.setSilenceCall(true)
                }
                respondToCall(callDetails, builder.build())
            } else {
                allowCall(callDetails)
            }
        }
    }

    private fun allowCall(callDetails: Call.Details) {
        val allow = CallResponse.Builder()
            .setDisallowCall(false)
            .setRejectCall(false)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
        respondToCall(callDetails, allow)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
