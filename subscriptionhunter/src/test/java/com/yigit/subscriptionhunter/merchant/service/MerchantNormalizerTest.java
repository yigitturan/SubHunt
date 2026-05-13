package com.yigit.subscriptionhunter.merchant.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MerchantNormalizerTest {

    private final MerchantNormalizer merchantNormalizer = new MerchantNormalizer();

    @Test
    void normalize_bilinenMerchantVaryasyonlariniTekIsmeCevirir() {
        assertEquals("Netflix", merchantNormalizer.normalize("PAYPAL *NETFLIX"));
        assertEquals("Netflix", merchantNormalizer.normalize("NETFLIX.COM CA"));

        assertEquals("Spotify", merchantNormalizer.normalize("SPOTIFY AB STOCKHOLM"));

        assertEquals("Amazon", merchantNormalizer.normalize("AMZN MKTP"));
        assertEquals("Amazon", merchantNormalizer.normalize("AMAZON MARKETPLACE"));
    }

    @Test
    void normalize_bilinmeyenMerchantAdiniTemizleyerekDondurur() {
        assertEquals("ResumeBuilder California", merchantNormalizer.normalize("  ResumeBuilder_California  "));
    }

    @Test
    void normalize_sirketEkleriniTemizlerAmaOdemeSinyalleriniKorur() {
        assertEquals("ResumeBuilder", merchantNormalizer.normalize("ResumeBuilder_LLC"));
        assertEquals("ResumeBuilder", merchantNormalizer.normalize("ResumeBuilder INC"));
        assertEquals("ResumeBuilder", merchantNormalizer.normalize("ResumeBuilder LTD"));

        assertEquals("ResumeBuilder Subscription", merchantNormalizer.normalize("ResumeBuilder Subscription"));
        assertEquals("ResumeBuilder Payment", merchantNormalizer.normalize("ResumeBuilder Payment"));
    }

    @Test
    void normalize_bosVeyaNullDegeriOlduguGibiDondurur() {
        assertNull(merchantNormalizer.normalize(null));
        assertEquals("", merchantNormalizer.normalize(""));
        assertEquals("   ", merchantNormalizer.normalize("   "));
    }
}
