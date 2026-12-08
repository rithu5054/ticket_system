package com.ticketsystem.ai;

import com.ticketsystem.entity.Sentiment;
import com.ticketsystem.entity.TicketCategory;
import com.ticketsystem.entity.TicketPriority;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Intelligent mock AI implementation using rule-based Natural Language Processing.
 * Used during local development, offline demos, or when no external LLM API key is supplied.
 */
@Service("mockAIService")
public class MockAIService implements AIService {

    @Override
    public AIAnalysisResult analyzeTicket(String title, String description) {
        String combined = (title + " " + description).toLowerCase(Locale.ROOT);

        // 1. Determine Category
        TicketCategory category;
        if (combined.matches(".*\\b(charge|charged|bill|billing|invoice|refund|twice|payment|card|subscription|price)\\b.*")) {
            category = TicketCategory.BILLING;
        } else if (combined.matches(".*\\b(bug|crash|error|exception|broken|down|outage|failure|failed|timeout|500)\\b.*")) {
            category = TicketCategory.TECHNICAL;
        } else if (combined.matches(".*\\b(login|password|reset|account|2fa|auth|locked|unauthorized|register|signup)\\b.*")) {
            category = TicketCategory.ACCOUNT;
        } else if (combined.matches(".*\\b(feature|suggest|request|enhancement|improve|idea|add)\\b.*")) {
            category = TicketCategory.FEATURE_REQUEST;
        } else {
            category = TicketCategory.GENERAL;
        }

        // 2. Determine Sentiment
        Sentiment sentiment;
        if (combined.matches(".*\\b(angry|furious|terrible|worst|horrible|broken|frustrated|scam|unacceptable|urgent|immediately|danger)\\b.*")
                || combined.contains("twice") || combined.contains("charged twice")) {
            sentiment = Sentiment.NEGATIVE;
        } else if (combined.matches(".*\\b(thanks|thank you|great|appreciate|good|awesome|please|helpful)\\b.*")) {
            sentiment = Sentiment.POSITIVE;
        } else {
            sentiment = Sentiment.NEUTRAL;
        }

        // 3. Determine Priority
        TicketPriority priority;
        if (combined.matches(".*\\b(urgent|critical|emergency|immediately|outage|blocker|data loss)\\b.*")
                || (category == TicketCategory.TECHNICAL && sentiment == Sentiment.NEGATIVE)) {
            priority = TicketPriority.URGENT;
        } else if (category == TicketCategory.BILLING || category == TicketCategory.ACCOUNT || sentiment == Sentiment.NEGATIVE) {
            priority = TicketPriority.HIGH;
        } else if (category == TicketCategory.FEATURE_REQUEST) {
            priority = TicketPriority.LOW;
        } else {
            priority = TicketPriority.MEDIUM;
        }

        // 4. Generate Executive Summary
        String summary;
        if (category == TicketCategory.BILLING) {
            summary = "Customer reports a billing/payment inquiry: \"" + title + "\". Attention needed regarding payment reconciliation or refund eligibility.";
        } else if (category == TicketCategory.TECHNICAL) {
            summary = "Technical issue detected: \"" + title + "\". Possible system malfunction or software bug impacting customer workflow.";
        } else if (category == TicketCategory.ACCOUNT) {
            summary = "Account access request: \"" + title + "\". Customer requires verification or assistance with credentials/permissions.";
        } else if (category == TicketCategory.FEATURE_REQUEST) {
            summary = "Customer suggestion: \"" + title + "\". Product enhancement recommendation to be logged for review.";
        } else {
            summary = "General customer inquiry: \"" + title + "\". Routine support assistance required.";
        }

        // 5. Generate Professional Suggested Response (Human-in-the-loop review required)
        String suggestedResponse;
        if (category == TicketCategory.BILLING) {
            suggestedResponse = "Hello,\n\nThank you for reaching out. We sincerely apologize for any confusion or concern regarding your recent transaction for \"" + title + "\".\n\nOur billing team is currently reviewing your account details and payment history. If an erroneous or duplicate charge has occurred, we will initiate a prompt refund to your original payment method within 3-5 business days.\n\nCould you please confirm the date of the transaction and the last 4 digits of the card used? This will help us expedite resolution for you.\n\nBest regards,\nCustomer Support Team";
        } else if (category == TicketCategory.TECHNICAL) {
            suggestedResponse = "Hello,\n\nThank you for bringing this technical issue to our attention. We apologize for the inconvenience you are experiencing.\n\nOur engineering team is actively investigating the error described in \"" + title + "\". To help us diagnose and fix this as quickly as possible, could you please let us know:\n1. The device and browser version you are using\n2. Any specific error code or screenshot if available\n\nWe will update you as soon as our team has identified the root cause.\n\nWarm regards,\nSupport Engineering Team";
        } else if (category == TicketCategory.ACCOUNT) {
            suggestedResponse = "Hello,\n\nThank you for contacting support regarding your account inquiry: \"" + title + "\". We take account security and access very seriously.\n\nWe have initiated an account status verification on our end. Please verify that you still have access to the primary email registered with this account. If you are attempting a password reset, please check your spam folder for the secure reset link.\n\nPlease let us know if you need further assistance.\n\nBest regards,\nUser Operations Team";
        } else {
            suggestedResponse = "Hello,\n\nThank you for reaching out to us regarding \"" + title + "\". We appreciate you taking the time to write to us.\n\nWe have received your ticket and our team is reviewing your request. We aim to provide a comprehensive response shortly.\n\nIf you have any supplementary details to add in the meantime, please feel free to reply directly to this thread.\n\nKind regards,\nCustomer Support Team";
        }

        return new AIAnalysisResult(category, priority, sentiment, summary, suggestedResponse, true);
    }
}
