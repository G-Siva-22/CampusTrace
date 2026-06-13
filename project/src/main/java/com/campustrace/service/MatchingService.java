package com.campustrace.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campustrace.dto.response.MatchResponse;
import com.campustrace.dto.response.ScoreBreakdown;
import com.campustrace.entity.ItemReport;
import com.campustrace.entity.MatchSuggestion;
import com.campustrace.enums.ItemStatus;
import com.campustrace.enums.ItemType;
import com.campustrace.enums.MatchStatus;
import com.campustrace.exception.BadRequestException;
import com.campustrace.exception.ResourceNotFoundException;
import com.campustrace.repository.ItemReportRepository;
import com.campustrace.repository.MatchSuggestionRepository;
import com.campustrace.util.MatchingAlgorithm;
import com.campustrace.util.MatchingAlgorithm.ScoreParts;

@Service
@Transactional
public class MatchingService {

	private final MatchSuggestionRepository matchRepository;
	private final ItemReportRepository reportRepository;
	private final MatchingAlgorithm algorithm;
	private final NotificationService notificationService;

	public MatchingService(MatchSuggestionRepository matchRepository, ItemReportRepository reportRepository,
			MatchingAlgorithm algorithm, NotificationService notificationService) {
		this.matchRepository = matchRepository;
		this.reportRepository = reportRepository;
		this.algorithm = algorithm;
		this.notificationService = notificationService;
	}

	public List<MatchSuggestion> matchNewReport(ItemReport newReport) {
		ItemType opposite = newReport.getType() == ItemType.LOST ? ItemType.FOUND : ItemType.LOST;
		List<ItemReport> candidates = reportRepository.findByTypeAndStatus(opposite, ItemStatus.OPEN);
		return candidates.stream()
				.map(candidate -> createIfMatch(newReport, candidate))
				.filter(match -> match != null)
				.sorted(Comparator.comparing(MatchSuggestion::getScore).reversed())
				.limit(5)
				.toList();
	}

	private MatchSuggestion createIfMatch(ItemReport newReport, ItemReport candidate) {
		ItemReport lost = newReport.getType() == ItemType.LOST ? newReport : candidate;
		ItemReport found = newReport.getType() == ItemType.FOUND ? newReport : candidate;
		ScoreParts parts = algorithm.computeParts(lost, found);
		if (parts.total() < 45f || matchRepository.existsByLostReportAndFoundReport(lost, found)) {
			return null;
		}
		MatchSuggestion match = new MatchSuggestion();
		match.setLostReport(lost);
		match.setFoundReport(found);
		match.setScore(algorithm.money(parts.total()));
		match.setCategoryScore(algorithm.money(parts.categoryScore()));
		match.setDescriptionScore(algorithm.money(parts.descriptionScore()));
		match.setLocationScore(algorithm.money(parts.locationScore()));
		match.setTimeScore(algorithm.money(parts.timeScore()));
		lost.setStatus(ItemStatus.MATCHED);
		found.setStatus(ItemStatus.MATCHED);
		reportRepository.save(lost);
		reportRepository.save(found);
		MatchSuggestion saved = matchRepository.save(match);
		notificationService.notifyNewMatch(saved);
		return saved;
	}

	public List<MatchResponse> matchesForReport(ItemReport report) {
		return matchRepository.findTop5ByLostReportOrFoundReportOrderByScoreDesc(report, report).stream()
				.map(match -> toResponse(match, report))
				.toList();
	}

	public List<MatchResponse> matchesForUser(Long userId) {
		return matchRepository.findByLostReportUserIdOrFoundReportUserIdOrderByCreatedAtDesc(userId, userId).stream()
				.map(match -> toResponse(match, null))
				.toList();
	}

	public MatchSuggestion updateStatus(Long id, MatchStatus status) {
		if (status != MatchStatus.REJECTED) {
			throw new BadRequestException("Only REJECTED can be set from this endpoint");
		}
		MatchSuggestion match = matchRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Match not found"));
		match.setStatus(status);
		return matchRepository.save(match);
	}

	public MatchSuggestion getMatch(Long id) {
		return matchRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Match not found"));
	}

	public MatchResponse toResponse(MatchSuggestion match, ItemReport perspective) {
		ReportMapper mapper = new ReportMapper();
		ItemReport opposing = null;
		if (perspective != null) {
			opposing = match.getLostReport().getId().equals(perspective.getId()) ? match.getFoundReport() : match.getLostReport();
		}
		return new MatchResponse(
				match.getId(),
				match.getScore(),
				match.getScore().doubleValue() >= 80 ? "STRONG" : "POSSIBLE",
				new ScoreBreakdown(match.getCategoryScore(), match.getDescriptionScore(), match.getLocationScore(),
						match.getTimeScore()),
				match.getStatus(),
				mapper.report(match.getLostReport(), null),
				mapper.report(match.getFoundReport(), null),
				opposing == null ? null : mapper.publicReport(opposing),
				match.getCreatedAt());
	}

	private static class ReportMapper {
		com.campustrace.dto.response.ReportResponse report(ItemReport report, Integer matchesFound) {
			List<String> photoUrls = report.getPhotos().stream().map(com.campustrace.entity.ItemPhoto::getStorageUrl).toList();
			return new com.campustrace.dto.response.ReportResponse(report.getId(), report.getUser().getId(),
					report.getUser().getName(), report.getType(), report.getTitle(), report.getDescription(),
					report.getCategory(), report.getLocationName(), report.getItemTime(), report.getStatus(),
					report.getHeldBySecurity(), !report.getPhotos().isEmpty(), photoUrls, report.getCreatedAt(),
					report.getExpiresAt(), matchesFound);
		}

		com.campustrace.dto.response.ReportResponse publicReport(ItemReport report) {
			List<String> photoUrls = report.getPhotos().stream().map(com.campustrace.entity.ItemPhoto::getStorageUrl).toList();
			return new com.campustrace.dto.response.ReportResponse(report.getId(), null, null, report.getType(),
					report.getTitle(), report.getDescription(), report.getCategory(), report.getLocationName(),
					report.getItemTime(), report.getStatus(), report.getHeldBySecurity(), !report.getPhotos().isEmpty(),
					photoUrls, report.getCreatedAt(), report.getExpiresAt(), null);
		}
	}
}
