package com.bird.flysword.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Extracts key points from a physiology transcript.
 * Each key point is represented by the full quoted sentence(s) from the transcript
 * that contain recognised physiological terms.
 */
public class TranscriptKeyPointExtractor {

    /** Physiology-related keywords used to identify key sentences. */
    private static final List<String> PHYSIOLOGY_KEYWORDS = Arrays.asList(
        // Cardiovascular
        "heart", "cardiac", "cardiovascular", "artery", "arteries", "vein", "veins",
        "capillary", "capillaries", "blood pressure", "heart rate", "stroke volume",
        "cardiac output", "ventricle", "atrium", "aorta", "circulation",
        // Respiratory
        "lung", "lungs", "respiration", "respiratory", "breathing", "breath",
        "oxygen", "carbon dioxide", "alveoli", "alveolus", "diaphragm",
        "tidal volume", "vital capacity", "gas exchange",
        // Muscular
        "muscle", "muscles", "muscular", "contraction", "myosin", "actin",
        "sarcomere", "motor unit", "twitch", "tetanus", "hypertrophy",
        // Nervous
        "neuron", "nerve", "nervous", "synapse", "synaptic", "action potential",
        "neurotransmitter", "axon", "dendrite", "myelin", "reflex",
        "depolarisation", "depolarization", "repolarisation", "repolarization",
        // Renal
        "kidney", "kidneys", "renal", "nephron", "filtration", "glomerulus",
        "tubule", "urine", "excretion",
        // Endocrine
        "hormone", "hormones", "endocrine", "gland", "insulin", "glucagon",
        "cortisol", "adrenaline", "epinephrine", "thyroid", "pituitary",
        // Cellular / Metabolic
        "cell", "cells", "membrane", "receptor", "metabolism", "metabolic",
        "atp", "glucose", "glycolysis", "krebs", "oxidative phosphorylation",
        "mitochondria", "mitochondrion",
        // Digestive / Immune
        "digestion", "digestive", "absorption", "enzyme", "gut", "intestine",
        "immune", "immunity", "antibody", "lymphocyte", "inflammation",
        // Thermoregulation / Homeostasis
        "homeostasis", "thermoregulation", "temperature", "feedback",
        "vasodilation", "vasoconstriction", "sweating",
        // Physiology general
        "physiology", "physiological", "anatomy", "anatomical", "tissue",
        "organ", "system", "function", "regulation"
    );

    /**
     * Represents a single extracted key point with its quote from the transcript.
     */
    public static class KeyPoint {
        private final String quote;
        private final String matchedKeyword;

        public KeyPoint(String quote, String matchedKeyword) {
            this.quote = quote;
            this.matchedKeyword = matchedKeyword;
        }

        /** The full quoted sentence from the transcript. */
        public String getQuote() {
            return quote;
        }

        /** The physiological keyword that triggered this key point. */
        public String getMatchedKeyword() {
            return matchedKeyword;
        }
    }

    /**
     * Splits a transcript into sentences and returns every sentence that contains
     * at least one physiology keyword, preserving the original wording verbatim.
     *
     * @param transcript the raw transcript text
     * @return list of {@link KeyPoint} objects, one per matching sentence
     */
    public List<KeyPoint> extractKeyPoints(String transcript) {
        List<KeyPoint> keyPoints = new ArrayList<>();
        if (transcript == null || transcript.trim().isEmpty()) {
            return keyPoints;
        }

        // Split on sentence-ending punctuation that is followed by whitespace and then an
        // uppercase letter or a digit, which reduces false splits on abbreviations (e.g.
        // "Dr.", "etc.") and decimal numbers while still covering most sentence boundaries.
        String[] sentences = transcript.split("(?<=[.!?])\\s+(?=[A-Z0-9])");

        for (String sentence : sentences) {
            String trimmed = sentence.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String lower = trimmed.toLowerCase();
            for (String keyword : PHYSIOLOGY_KEYWORDS) {
                if (lower.contains(keyword)) {
                    keyPoints.add(new KeyPoint(trimmed, keyword));
                    break; // one entry per sentence even if multiple keywords match
                }
            }
        }

        return keyPoints;
    }
}
