package com.campustrace.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.campustrace.entity.ItemReport;

@Component
public class MatchingAlgorithm {

	private static final Set<String> STOPWORDS = Set.of("a", "an", "the", "is", "it", "in", "on", "at", "my", "i",
			"and", "or", "with", "was", "has", "have", "some", "near", "about", "around", "of", "to");

	public ScoreParts computeParts(ItemReport lost, ItemReport found) {
		if (found.getItemTime().isBefore(lost.getItemTime())) {
			return new ScoreParts(0, 0, 0, 0);
		}
		float category = lost.getCategory() == found.getCategory() ? 30f : 0f;
		float description = tfIdfCosine(lost.getDescription(), found.getDescription()) * 30f;
		float location = locationScore(lost.getLocationName(), found.getLocationName());
		float time = timeScore(lost, found);
		return new ScoreParts(category, description, location, time);
	}

	public float computeScore(ItemReport lost, ItemReport found) {
		ScoreParts parts = computeParts(lost, found);
		return parts.total();
	}

	private Set<String> tokens(String value) {
		return tokenList(value).stream().collect(Collectors.toSet());
	}

	private List<String> tokenList(String value) {
		return Arrays.stream(value.toLowerCase().split("[\\s\\p{Punct}]+"))
				.map(String::trim)
				.filter(token -> !token.isBlank())
				.filter(token -> !STOPWORDS.contains(token))
				.toList();
	}

	private float tfIdfCosine(String left, String right) {
		Map<String, Integer> leftTerms = termFrequency(left);
		Map<String, Integer> rightTerms = termFrequency(right);
		if (leftTerms.isEmpty() || rightTerms.isEmpty()) {
			return 0f;
		}
		Set<String> vocabulary = new java.util.HashSet<>(leftTerms.keySet());
		vocabulary.addAll(rightTerms.keySet());

		double dot = 0d;
		double leftNorm = 0d;
		double rightNorm = 0d;
		for (String term : vocabulary) {
			int documentFrequency = 0;
			if (leftTerms.containsKey(term)) {
				documentFrequency++;
			}
			if (rightTerms.containsKey(term)) {
				documentFrequency++;
			}
			double idf = Math.log((2d + 1d) / (documentFrequency + 1d)) + 1d;
			double leftWeight = leftTerms.getOrDefault(term, 0) * idf;
			double rightWeight = rightTerms.getOrDefault(term, 0) * idf;
			dot += leftWeight * rightWeight;
			leftNorm += leftWeight * leftWeight;
			rightNorm += rightWeight * rightWeight;
		}
		if (leftNorm == 0d || rightNorm == 0d) {
			return 0f;
		}
		return (float) (dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm)));
	}

	private Map<String, Integer> termFrequency(String value) {
		Map<String, Integer> frequencies = new HashMap<>();
		for (String token : tokenList(value)) {
			frequencies.merge(token, 1, Integer::sum);
		}
		return frequencies;
	}

	private float locationScore(String left, String right) {
		String a = left.toLowerCase().trim();
		String b = right.toLowerCase().trim();
		if (a.equals(b)) {
			return 25f;
		}
		if (a.contains(b) || b.contains(a)) {
			return 15f;
		}
		Set<String> aWords = tokens(a);
		Set<String> bWords = tokens(b);
		if (aWords.isEmpty() || bWords.isEmpty()) {
			return 0f;
		}
		long shared = aWords.stream().filter(bWords::contains).count();
		int maxWords = Math.max(aWords.size(), bWords.size());
		return ((float) shared / maxWords) * 12f;
	}

	private float timeScore(ItemReport lost, ItemReport found) {
		long hours = Duration.between(lost.getItemTime(), found.getItemTime()).toHours();
		if (hours < 0) {
			return 0f;
		}
		if (hours <= 24) {
			return 15f;
		}
		if (hours <= 72) {
			return 10f;
		}
		if (hours <= 168) {
			return 5f;
		}
		return 2f;
	}

	public BigDecimal money(float score) {
		return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
	}

	public record ScoreParts(float categoryScore, float descriptionScore, float locationScore, float timeScore) {
		public float total() {
			return categoryScore + descriptionScore + locationScore + timeScore;
		}
	}
}
