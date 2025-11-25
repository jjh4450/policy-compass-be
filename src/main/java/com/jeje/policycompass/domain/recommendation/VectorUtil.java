package com.jeje.policycompass.domain.recommendation;

import com.jeje.policycompass.global.response.GeneralException;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class VectorUtil {

    /**
     * float[] → "[1.0, 2.0, 3.0, ...]" 문자열 변환
     */
    public static String toVectorString(float[] embedding) {
        if (embedding == null || embedding.length == 0) {
            throw new GeneralException(RecommendationErrorCode.EMPTY_INFO);
        }

        return IntStream.range(0, embedding.length)
                .mapToObj(i -> String.valueOf(embedding[i]))
                .collect(Collectors.joining(", ", "[", "]"));
    }

    /**
     * 문자열 → float[] 변환
     */
    public static float[] fromVectorString(String vectorStr) {
        if (vectorStr == null || vectorStr.isBlank()) {
            return new float[0];
        }

        String[] parts = vectorStr
                .replaceAll("[\\[\\]]", "")
                .split(",");

        float[] result = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Float.parseFloat(parts[i].trim());
        }
        return result;
    }
}
