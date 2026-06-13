package com.campustrace.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.campustrace.enums.ItemCategory;
import com.campustrace.enums.ItemStatus;
import com.campustrace.enums.ItemType;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "item_report")
public class ItemReport {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ItemType type;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ItemCategory category;

	@Column(nullable = false, length = 200)
	private String locationName;

	@Column(nullable = false)
	private LocalDateTime itemTime;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ItemStatus status = ItemStatus.OPEN;

	@Column(nullable = false)
	private Boolean heldBySecurity = false;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	private LocalDateTime expiresAt;

	@OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ItemPhoto> photos = new ArrayList<>();

	@PrePersist
	void prePersist() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
		if (expiresAt == null) {
			expiresAt = createdAt.plusDays(30);
		}
		if (status == null) {
			status = ItemStatus.OPEN;
		}
		if (heldBySecurity == null) {
			heldBySecurity = false;
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public ItemType getType() {
		return type;
	}

	public void setType(ItemType type) {
		this.type = type;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public ItemCategory getCategory() {
		return category;
	}

	public void setCategory(ItemCategory category) {
		this.category = category;
	}

	public String getLocationName() {
		return locationName;
	}

	public void setLocationName(String locationName) {
		this.locationName = locationName;
	}

	public LocalDateTime getItemTime() {
		return itemTime;
	}

	public void setItemTime(LocalDateTime itemTime) {
		this.itemTime = itemTime;
	}

	public ItemStatus getStatus() {
		return status;
	}

	public void setStatus(ItemStatus status) {
		this.status = status;
	}

	public Boolean getHeldBySecurity() {
		return heldBySecurity;
	}

	public void setHeldBySecurity(Boolean heldBySecurity) {
		this.heldBySecurity = heldBySecurity;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(LocalDateTime expiresAt) {
		this.expiresAt = expiresAt;
	}

	public List<ItemPhoto> getPhotos() {
		return photos;
	}
}
