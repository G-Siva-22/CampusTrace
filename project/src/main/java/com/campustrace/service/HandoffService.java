package com.campustrace.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campustrace.dto.request.ResolveHandoffRequest;
import com.campustrace.dto.response.HandoffResponse;
import com.campustrace.dto.response.UserResponse;
import com.campustrace.entity.Handoff;
import com.campustrace.entity.MatchSuggestion;
import com.campustrace.entity.User;
import com.campustrace.enums.HandoffStatus;
import com.campustrace.enums.ItemStatus;
import com.campustrace.enums.MatchStatus;
import com.campustrace.exception.BadRequestException;
import com.campustrace.exception.ResourceNotFoundException;
import com.campustrace.repository.HandoffRepository;
import com.campustrace.repository.ItemReportRepository;
import com.campustrace.repository.MatchSuggestionRepository;
import com.campustrace.repository.UserRepository;

@Service
@Transactional
public class HandoffService {

	private final HandoffRepository handoffRepository;
	private final MatchSuggestionRepository matchRepository;
	private final ItemReportRepository reportRepository;
	private final UserRepository userRepository;
	private final MatchingService matchingService;

	public HandoffService(HandoffRepository handoffRepository, MatchSuggestionRepository matchRepository,
			ItemReportRepository reportRepository, UserRepository userRepository, MatchingService matchingService) {
		this.handoffRepository = handoffRepository;
		this.matchRepository = matchRepository;
		this.reportRepository = reportRepository;
		this.userRepository = userRepository;
		this.matchingService = matchingService;
	}

	public HandoffResponse claim(Long matchId, User claimer) {
		MatchSuggestion match = matchRepository.findById(matchId)
				.orElseThrow(() -> new ResourceNotFoundException("Match not found"));
		if (handoffRepository.findByMatch(match).isPresent()) {
			throw new BadRequestException("This match is already claimed");
		}
		match.setStatus(MatchStatus.CLAIMED);
		Handoff handoff = new Handoff();
		handoff.setMatch(match);
		handoff.setClaimer(claimer);
		handoff = handoffRepository.save(handoff);
		System.out.println("CampusTrace notification: match " + matchId + " claimed by " + claimer.getEmail());
		return toResponse(handoff);
	}

	@Transactional(readOnly = true)
	public HandoffResponse get(Long id) {
		return toResponse(handoffRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Handoff not found")));
	}

	public HandoffResponse resolve(Long id, ResolveHandoffRequest request) {
		Handoff handoff = handoffRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Handoff not found"));
		MatchSuggestion match = handoff.getMatch();
		handoff.setAgreedLocation(request.agreedLocation());
		handoff.setAgreedTime(request.agreedTime());
		handoff.setStatus(HandoffStatus.COMPLETED);
		handoff.setResolvedAt(LocalDateTime.now());
		match.setStatus(MatchStatus.RESOLVED);
		match.getLostReport().setStatus(ItemStatus.RESOLVED);
		match.getFoundReport().setStatus(ItemStatus.RESOLVED);
		User finder = match.getFoundReport().getUser();
		finder.setKarmaPoints(finder.getKarmaPoints() + 10);
		userRepository.save(finder);
		reportRepository.save(match.getLostReport());
		reportRepository.save(match.getFoundReport());
		matchRepository.save(match);
		return toResponse(handoffRepository.save(handoff));
	}

	public HandoffResponse toResponse(Handoff handoff) {
		User claimer = handoff.getClaimer();
		return new HandoffResponse(handoff.getId(), handoff.getMatch().getId(),
				new UserResponse(claimer.getId(), claimer.getName(), claimer.getEmail(), claimer.getRole(),
						claimer.getKarmaPoints()),
				matchingService.toResponse(handoff.getMatch(), null), handoff.getAgreedLocation(), handoff.getAgreedTime(),
				handoff.getStatus(), handoff.getResolvedAt(), handoff.getCreatedAt());
	}
}
