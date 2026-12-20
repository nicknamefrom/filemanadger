package com.filemanadger.crypto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class EncryptionRulesConfig {
    private EncryptionAlgorithm defaultAlgorithm = EncryptionAlgorithm.AES_256_GCM;
    private List<EncryptionRule> rules = new ArrayList<>();

    @Getter
    @Setter
    public static class EncryptionRule {
        private int priority;
        private EncryptionAlgorithm algorithm;
        private RuleConditions conditions;
    }

    @Getter
    @Setter
    public static class RuleConditions {
        private Integer accessLevelEq;
        private Integer accessLevelGte;
        private Long fileSizeGt;
        private List<String> deviceContains;
        private String mediaTypeStartsWith;
    }
}
