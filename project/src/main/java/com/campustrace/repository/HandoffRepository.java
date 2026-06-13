package com.campustrace.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.campustrace.entity.Handoff;
import com.campustrace.entity.MatchSuggestion;

public interface HandoffRepository extends JpaRepository<Handoff, Long> {
	Optional<Handoff> findByMatch(MatchSuggestion match);
}
