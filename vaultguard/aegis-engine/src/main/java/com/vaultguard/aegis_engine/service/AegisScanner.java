package com.vaultguard.aegis_engine.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class AegisScanner {

    // ── API KEYS & SECRETS ──
    private static final Pattern API_KEY_PATTERN = Pattern.compile(
            "(api[_-]?key|apikey|api[_-]?secret)\\s*[=:\"'\\s]+([a-zA-Z0-9_\\-]{16,})",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "(password|passwd|pwd|secret|token|pass)\\s*[=:\"'\\s]+([^\\s\"']{6,})",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern AWS_KEY_PATTERN = Pattern.compile(
            "\\b(AKIA|AGPA|AROA|ASCA|ASIA)[A-Z0-9]{16}\\b"
    );

    private static final Pattern GITHUB_TOKEN_PATTERN = Pattern.compile(
            "ghp_[A-Za-z0-9]{36,}"
    );

    private static final Pattern STRIPE_KEY_PATTERN = Pattern.compile(
            "sk_(test|live)_[A-Za-z0-9]{24,}"
    );

    private static final Pattern JWT_TOKEN_PATTERN = Pattern.compile(
            "eyJ[A-Za-z0-9_\\-]+\\.[A-Za-z0-9_\\-]+\\.[A-Za-z0-9_\\-]+"
    );

    private static final Pattern PRIVATE_KEY_PATTERN = Pattern.compile(
            "-----BEGIN\\s*(RSA|EC|OPENSSH)?\\s*PRIVATE KEY-----"
    );

    private static final Pattern DB_CONNECTION_PATTERN = Pattern.compile(
            "(jdbc:|mongodb://|mysql://|postgresql://|redis://)[^\\s\"']+",
            Pattern.CASE_INSENSITIVE
    );

    // ── INDIA SPECIFIC PII ──
    private static final Pattern AADHAR_PATTERN = Pattern.compile(
            "\\b[2-9][0-9]{3}\\s*[-]?\\s*[0-9]{4}\\s*[-]?\\s*[0-9]{4}\\b"
    );

    private static final Pattern PAN_PATTERN = Pattern.compile(
            "\\b[A-Z]{5}[0-9]{4}[A-Z]\\b"
    );

    private static final Pattern PASSPORT_PATTERN = Pattern.compile(
            "\\b[A-Z][0-9]{7}\\b"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "\\b(\\+91[\\s\\-]?|91[\\s\\-]?|0)?[6-9][0-9]{9}\\b"
    );

    private static final Pattern IFSC_PATTERN = Pattern.compile(
            "\\b[A-Z]{4}0[A-Z0-9]{6}\\b"
    );

    private static final Pattern BANK_ACCOUNT_PATTERN = Pattern.compile(
            "\\b[0-9]{9,18}\\b"
    );
    // GPS Location
    private static final Pattern GPS_PATTERN = Pattern.compile(
            "\\b\\d{1,3}\\.\\d{4}°\\s*[NS],?\\s*\\d{1,3}\\.\\d{4}°\\s*[EW]\\b"
    );

    // GSTIN
    private static final Pattern GSTIN_PATTERN = Pattern.compile(
            "\\b[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]\\b"
    );

    // IBAN
    private static final Pattern IBAN_PATTERN = Pattern.compile(
            "\\b[A-Z]{2}[0-9]{2}[A-Z0-9]{4}[0-9]{7}([A-Z0-9]?){0,16}\\b"
    );

    // SWIFT/BIC
    private static final Pattern SWIFT_PATTERN = Pattern.compile(
            "\\b[A-Z]{4}[A-Z]{2}[A-Z0-9]{2}([A-Z0-9]{3})?\\b"
    );

    // Bitcoin wallet
    private static final Pattern BITCOIN_PATTERN = Pattern.compile(
            "\\b[13][a-km-zA-HJ-NP-Z1-9]{25,34}\\b"
    );

    // Ethereum wallet
    private static final Pattern ETHEREUM_PATTERN = Pattern.compile(
            "\\b0x[a-fA-F0-9]{40}\\b"
    );

    // Crypto seed phrase
    private static final Pattern SEED_PHRASE_PATTERN = Pattern.compile(
            "(seed.?phrase|mnemonic|recovery.?phrase)\\s*[=:\"'\\s]+([a-z]+\\s+){11,}[a-z]+",
            Pattern.CASE_INSENSITIVE
    );

    // Google GCP API key
    private static final Pattern GCP_KEY_PATTERN = Pattern.compile(
            "AIza[0-9A-Za-z\\-_]{35}"
    );

    // Slack token
    private static final Pattern SLACK_TOKEN_PATTERN = Pattern.compile(
            "xox[baprs]-[0-9]{12}-[0-9]{12,13}-[a-zA-Z0-9]{24,}"
    );

    // SSH Private key
    private static final Pattern SSH_KEY_PATTERN = Pattern.compile(
            "-----BEGIN RSA PRIVATE KEY-----[\\s\\S]*?-----END RSA PRIVATE KEY-----"
    );

    // Driving license India
    private static final Pattern DL_PATTERN = Pattern.compile(
            "\\bDL-?[0-9]{2}[0-9]{11,13}\\b",
            Pattern.CASE_INSENSITIVE
    );

    // Voter ID
    private static final Pattern VOTER_ID_PATTERN = Pattern.compile(
            "\\b[A-Z]{3}[0-9]{7}\\b"
    );

    // SSN (US)
    private static final Pattern SSN_PATTERN = Pattern.compile(
            "\\b[0-9]{3}-[0-9]{2}-[0-9]{4}\\b"
    );

    // EIN (US)
    private static final Pattern EIN_PATTERN = Pattern.compile(
            "\\b[0-9]{2}-[0-9]{7}\\b"
    );

    // Routing number
    private static final Pattern ROUTING_PATTERN = Pattern.compile(
            "\\b(routing.?number|ABA)\\s*[=:\"'\\s]+[0-9]{9}\\b",
            Pattern.CASE_INSENSITIVE
    );

    // Health insurance
    private static final Pattern HEALTH_INSURANCE_PATTERN = Pattern.compile(
            "(health.?insurance|policy.?number|LIC)\\s*[=:\"'\\s]+[A-Z0-9\\-]{8,}",
            Pattern.CASE_INSENSITIVE
    );

    // Bcrypt/MD5 hash
    private static final Pattern HASH_PATTERN = Pattern.compile(
            "(\\$2[ayb]\\$[0-9]{2}\\$[./A-Za-z0-9]{53}|\\b[a-f0-9]{32}\\b)"
    );
    // ── CARD DETAILS ──
    private static final Pattern CREDIT_CARD_PATTERN = Pattern.compile(
            "\\b[0-9]{4}[\\s\\-]?[0-9]{4}[\\s\\-]?[0-9]{4}[\\s\\-]?[0-9]{4}\\b"
    );

    private static final Pattern CVV_PATTERN = Pattern.compile(
            "(cvv|cvc|cvv2|security.?code)\\s*[=:\"'\\s]+[0-9]{3,4}",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern CARD_EXPIRY_PATTERN = Pattern.compile(
            "(expiry|expiration|exp|card_expiry|valid.?till)\\s*[=:\"'\\s]+" +
                    "(0[1-9]|1[0-2])[/\\-]([0-9]{2,4})",
            Pattern.CASE_INSENSITIVE
    );

    // ── NETWORK & SYSTEM ──
    private static final Pattern IP_ADDRESS_PATTERN = Pattern.compile(
            "\\b(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}" +
                    "(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\b"
    );

    private static final Pattern MAC_ADDRESS_PATTERN = Pattern.compile(
            "\\b([0-9A-Fa-f]{2}[:\\-]){5}[0-9A-Fa-f]{2}\\b"
    );

    // ── CONTACT INFO ──
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}"
    );

    // ── SCAN METHOD ──
    public ScanResult scan(String code) {
        List<String> detectedPatterns = new ArrayList<>();
        String sensitivityType = "CLEAN";
        double riskScore = 0.0;
        String redactedCode = code;

        // API Key
        if (API_KEY_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("API Key detected");
            sensitivityType = "API_KEY";
            riskScore = Math.max(riskScore, 0.85);
            redactedCode = API_KEY_PATTERN.matcher(redactedCode)
                    .replaceAll("$1=[REDACTED_API_KEY]");
        }

        // Password
        if (PASSWORD_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Password / Secret detected");
            sensitivityType = "PASSWORD";
            riskScore = Math.max(riskScore, 0.90);
            redactedCode = PASSWORD_PATTERN.matcher(redactedCode)
                    .replaceAll("$1=[REDACTED_SECRET]");
        }

        // AWS Key
        if (AWS_KEY_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("AWS Access Key detected");
            sensitivityType = "API_KEY";
            riskScore = Math.max(riskScore, 0.95);
            redactedCode = AWS_KEY_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_AWS_KEY]");
        }

        // GitHub Token
        if (GITHUB_TOKEN_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("GitHub Personal Token detected");
            sensitivityType = "API_KEY";
            riskScore = Math.max(riskScore, 0.95);
            redactedCode = GITHUB_TOKEN_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_GITHUB_TOKEN]");
        }

        // Stripe Key
        if (STRIPE_KEY_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Stripe API Key detected");
            sensitivityType = "API_KEY";
            riskScore = Math.max(riskScore, 0.95);
            redactedCode = STRIPE_KEY_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_STRIPE_KEY]");
        }

        // JWT Token
        if (JWT_TOKEN_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("JWT Token detected");
            sensitivityType = "API_KEY";
            riskScore = Math.max(riskScore, 0.90);
            redactedCode = JWT_TOKEN_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_JWT]");
        }

        // Private Key
        if (PRIVATE_KEY_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Private Key detected");
            sensitivityType = "PRIVATE_KEY";
            riskScore = Math.max(riskScore, 0.99);
            redactedCode = redactedCode.replaceAll(
                    "-----BEGIN.*?PRIVATE KEY-----[\\s\\S]*?" +
                            "-----END.*?PRIVATE KEY-----",
                    "[REDACTED_PRIVATE_KEY]"
            );
        }

        // DB Connection
        if (DB_CONNECTION_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Database connection string detected");
            sensitivityType = "DB_SCHEMA";
            riskScore = Math.max(riskScore, 0.85);
            redactedCode = DB_CONNECTION_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_DB_URL]");
        }

        // Credit Card — pehle karo bank account se
        if (CREDIT_CARD_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Credit/Debit card number detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.99);
            redactedCode = CREDIT_CARD_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_CARD_NUMBER]");
        }

        // CVV
        if (CVV_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("CVV code detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.99);
            redactedCode = CVV_PATTERN.matcher(redactedCode)
                    .replaceAll("$1=[REDACTED_CVV]");
        }

        // Card Expiry
        if (CARD_EXPIRY_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Card expiry date detected");
            riskScore = Math.max(riskScore, 0.80);
            redactedCode = CARD_EXPIRY_PATTERN.matcher(redactedCode)
                    .replaceAll("$1=[REDACTED_EXPIRY]");
        }
        // GPS Location
        if (GPS_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("GPS location detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.75);
            redactedCode = GPS_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_GPS]");
        }

// GSTIN
        if (GSTIN_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("GSTIN number detected");
            riskScore = Math.max(riskScore, 0.80);
            redactedCode = GSTIN_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_GSTIN]");
        }

// IBAN
        if (IBAN_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("IBAN number detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.90);
            redactedCode = IBAN_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_IBAN]");
        }

// Bitcoin wallet
        if (BITCOIN_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Bitcoin wallet address detected");
            riskScore = Math.max(riskScore, 0.85);
            redactedCode = BITCOIN_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_BITCOIN_WALLET]");
        }

// Ethereum wallet
        if (ETHEREUM_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Ethereum wallet address detected");
            riskScore = Math.max(riskScore, 0.85);
            redactedCode = ETHEREUM_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_ETH_WALLET]");
        }

// Seed phrase
        if (SEED_PHRASE_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Crypto seed phrase detected");
            sensitivityType = "API_KEY";
            riskScore = Math.max(riskScore, 0.99);
            redactedCode = SEED_PHRASE_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_SEED_PHRASE]");
        }

// GCP Key
        if (GCP_KEY_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Google GCP API key detected");
            sensitivityType = "API_KEY";
            riskScore = Math.max(riskScore, 0.95);
            redactedCode = GCP_KEY_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_GCP_KEY]");
        }

// Slack token
        if (SLACK_TOKEN_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Slack bot token detected");
            sensitivityType = "API_KEY";
            riskScore = Math.max(riskScore, 0.95);
            redactedCode = SLACK_TOKEN_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_SLACK_TOKEN]");
        }

// SSH Key
        if (SSH_KEY_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("SSH Private key detected");
            sensitivityType = "PRIVATE_KEY";
            riskScore = Math.max(riskScore, 0.99);
            redactedCode = SSH_KEY_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_SSH_KEY]");
        }

// Driving License
        if (DL_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Driving license number detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.85);
            redactedCode = DL_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_DL]");
        }

// Voter ID
        if (VOTER_ID_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Voter ID detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.85);
            redactedCode = VOTER_ID_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_VOTER_ID]");
        }

// SSN
        if (SSN_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("SSN detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.95);
            redactedCode = SSN_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_SSN]");
        }

// EIN
        if (EIN_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("EIN detected");
            riskScore = Math.max(riskScore, 0.80);
            redactedCode = EIN_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_EIN]");
        }

// Health insurance
        if (HEALTH_INSURANCE_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Health insurance number detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.80);
            redactedCode = HEALTH_INSURANCE_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_HEALTH_INSURANCE]");
        }

// Hash
        if (HASH_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Password hash detected");
            riskScore = Math.max(riskScore, 0.75);
            redactedCode = HASH_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_HASH]");
        }
        // Aadhar
        if (AADHAR_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Aadhar number detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.95);
            redactedCode = AADHAR_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_AADHAR]");
        }

        // PAN
        if (PAN_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("PAN card number detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.90);
            redactedCode = PAN_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_PAN]");
        }

        // Passport
        if (PASSPORT_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Passport number detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.90);
            redactedCode = PASSPORT_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_PASSPORT]");
        }

        // Phone
        if (PHONE_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Phone number detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.70);
            redactedCode = PHONE_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_PHONE]");
        }

        // IFSC
        if (IFSC_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("IFSC code detected");
            riskScore = Math.max(riskScore, 0.70);
            redactedCode = IFSC_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_IFSC]");
        }

        // Bank Account — baad mein karo credit card ke baad
        if (BANK_ACCOUNT_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("Bank account number detected");
            sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.90);
            redactedCode = BANK_ACCOUNT_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_ACCOUNT]");
        }

        // IP Address
        if (IP_ADDRESS_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("IP address detected");
            riskScore = Math.max(riskScore, 0.60);
            redactedCode = IP_ADDRESS_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_IP]");
        }

        // MAC Address
        if (MAC_ADDRESS_PATTERN.matcher(redactedCode).find()) {
            detectedPatterns.add("MAC address detected");
            riskScore = Math.max(riskScore, 0.60);
            redactedCode = MAC_ADDRESS_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_MAC]");
        }

        // Email — 2 se zyada ho toh PII
        Matcher emailMatcher = EMAIL_PATTERN.matcher(redactedCode);
        int emailCount = 0;
        while (emailMatcher.find()) emailCount++;
        if (emailCount >= 1) {
            detectedPatterns.add("Email address detected");
            if (sensitivityType.equals("CLEAN")) sensitivityType = "PII";
            riskScore = Math.max(riskScore, 0.65);
            redactedCode = EMAIL_PATTERN.matcher(redactedCode)
                    .replaceAll("[REDACTED_EMAIL]");
        }

        // Final result
        String result;
        String action;

        if (riskScore >= 0.85) {
            result = "BLOCKED";
            action = "Sensitive data removed — redacted code is safe to use";
        } else if (riskScore >= 0.5) {
            result = "SENSITIVE";
            action = "Sensitive parts redacted — use the cleaned version below";
        } else {
            result = "SAFE";
            action = "Code is clean — safe to use with AI tools";
            redactedCode = code;
        }

        log.info("Scan → Result: {} | Risk: {} | Patterns: {}",
                result, riskScore, detectedPatterns);

        return new ScanResult(
                result, sensitivityType, riskScore,
                redactedCode, detectedPatterns, action
        );
    }

    public static class ScanResult {
        public String result;
        public String sensitivityType;
        public double riskScore;
        public String redactedCode;
        public List<String> detectedPatterns;
        public String action;

        public ScanResult(String result, String sensitivityType,
                          double riskScore, String redactedCode,
                          List<String> detectedPatterns, String action) {
            this.result = result;
            this.sensitivityType = sensitivityType;
            this.riskScore = riskScore;
            this.redactedCode = redactedCode;
            this.detectedPatterns = detectedPatterns;
            this.action = action;
        }
    }
}