package com.campustrace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.campustrace.entity.ItemReport;
import com.campustrace.entity.MatchSuggestion;
import com.campustrace.enums.MatchStatus;

public interface MatchSuggestionRepository extends JpaRepository<MatchSuggestion, Long> {
	boolean existsByLostReportAndFoundReport(ItemReport lostReport, ItemReport foundReport);

	Optional<MatchSuggestion> findByLostReportAndFoundReport(ItemReport lostReport, ItemReport foundReport);

	List<MatchSuggestion> findTop5ByLostReportOrFoundReportOrderByScoreDesc(ItemReport lostReport, ItemReport foundReport);

	List<MatchSuggestion> findByLostReportUserIdOrFoundReportUserIdOrderByCreatedAtDesc(Long lostUserId, Long foundUserId);

	@Query("select count(m) from MatchSuggestion m where (m.lostReport.user.id = :lostUserId or m.foundReport.user.id = :foundUserId) and m.status = :status")
	long countForUserByStatus(Long lostUserId, Long foundUserId, MatchStatus status);
}
