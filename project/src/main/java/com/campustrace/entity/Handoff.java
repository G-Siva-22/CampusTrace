package com.campustrace.entity;

import java.time.LocalDateTime;

import com.campustrace.enums.HandoffStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "handoff")
public class Handoff {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "match_id", nullable = false, unique = true)
	private MatchSuggestion match;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "claimer_id", nullable = false)
	private User claimer;

	@Column(length = 200)
	private String agreedLocation;

	private LocalDateTime agreedTime;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private HandoffStatus status = HandoffStatus.PENDING;

	private LocalDateTime resolvedAt;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@PrePersist
	void prePersist() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
		if (status == null) {
			status = HandoffStatus.PENDING;
		}
	}

	public Long getId() {
		return id;
	}

	public MatchSuggestion getMatch() {
		return match;
	}

	public void setMatch(MatchSuggestion match) {
		this.match = match;
	}

	public User getClaimer() {
		return claimer;
	}

	public void setClaimer(User claimer) {
		this.claimer = claimer;
	}

	public String getAgreedLocation() {
		return agreedLocation;
	}

	public void setAgreedLocation(String agreedLocation) {
		this.agreedLocation = agreedLocation;
	}

	public LocalDateTime getAgreedTime() {
		return agreedTime;
	}

	public void setAgreedTime(LocalDateTime agreedTime) {
		this.agreedTime = agreedTime;
	}

	public HandoffStatus getStatus() {
		return status;
	}

	public void setStatus(HandoffStatus status) {
		this.status = status;
	}

	public LocalDateTime getResolvedAt() {
		return resolvedAt;
	}

	public void setResolvedAt(LocalDateTime resolvedAt) {
		this.resolvedAt = resolvedAt;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}
